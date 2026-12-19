package data;

import common.Logging;
import common.StorageException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;


public final class UnitOfWork {

    @FunctionalInterface
    public interface Work {
        void run() throws StorageException;
    }

    @FunctionalInterface
    public interface AfterCommitAction {
        void run();
    }

    private static final Logger LOG = Logging.get(UnitOfWork.class);

    private final List<Store> stores = new ArrayList<>();
    private int depth;
    private boolean rollbackOnly;
    private Map<Store, Store.Snapshot> snapshots = new LinkedHashMap<>();
    private final List<AfterCommitAction> afterCommit = new ArrayList<>();

    public UnitOfWork(Store... stores) {
        for (Store store : stores) {
            register(store);
        }
    }

    public void register(Store store) {
        Objects.requireNonNull(store, "store");
        if (depth > 0) {
            throw new IllegalStateException("Cannot register a store while a unit of work is running");
        }
        if (!stores.contains(store)) {
            stores.add(store);
        }
    }

    public void execute(Work work) throws StorageException {
        Objects.requireNonNull(work, "work");
        boolean outermost = depth == 0;
        try {
            if (outermost) {
                for (Store store : stores) store.reloadIfChanged();
                for (Store store : stores) store.setTransactionLocked(true);
                snapshots = takeSnapshots();
                rollbackOnly = false;
                afterCommit.clear();
            }
            depth++;
            try {
                work.run();
            } catch (StorageException | RuntimeException | Error failure) {
                rollbackOnly = true;
                depth--;
                if (outermost) {
                    finish(true);
                }
                throw failure;
            }
            depth--;
            if (!outermost) {
                return;
            }
            if (rollbackOnly) {
                finish(true);
                return;
            }
            commit();
            List<AfterCommitAction> callbacks = new ArrayList<>(afterCommit);
            afterCommit.clear();
            for (AfterCommitAction callback : callbacks) {
                try {
                    callback.run();
                } catch (RuntimeException e) {
                    LOG.log(Level.WARNING, "After-commit callback failed: " + e.getMessage(), e);
                }
            }
        } finally {
            if (outermost) for (Store store : stores) store.setTransactionLocked(false);
        }
    }

    public void markRollbackOnly() {
        if (depth == 0) {
            throw new IllegalStateException("No unit of work is running");
        }
        rollbackOnly = true;
    }

    public void afterCommit(AfterCommitAction callback) {
        Objects.requireNonNull(callback, "callback");
        if (depth > 0) {
            afterCommit.add(callback);
        } else {
            callback.run();
        }
    }

    public boolean isActive() {
        return depth > 0;
    }

    private void commit() throws StorageException {
        List<Store> written = new ArrayList<>();
        try {
            for (Store store : stores) {
                if (store.isDirty()) {
                    store.persist();
                    written.add(store);
                }
            }
        } catch (StorageException failure) {
            LOG.log(Level.SEVERE, "Commit failed, rolling back: " + failure.getMessage(), failure);
            rollbackMemory();
            for (Store store : written) {
                store.markDirty();
                try {
                    store.persist();
                } catch (StorageException secondary) {
                    failure.addSuppressed(secondary);
                    LOG.log(Level.SEVERE, "Could not restore file for " + store.name(), secondary);
                }
            }
            finish(false);
            throw failure;
        }
        finish(false);
    }

    
    private void finish(boolean restore) {
        if (restore) {
            rollbackMemory();
            afterCommit.clear();
        }
        snapshots = new LinkedHashMap<>();
        rollbackOnly = false;
    }

    private Map<Store, Store.Snapshot> takeSnapshots() {
        Map<Store, Store.Snapshot> taken = new LinkedHashMap<>();
        for (Store store : stores) {
            taken.put(store, store.snapshot());
        }
        return taken;
    }

    private void rollbackMemory() {
        for (Map.Entry<Store, Store.Snapshot> entry : snapshots.entrySet()) {
            entry.getKey().restore(entry.getValue());
        }
        afterCommit.clear();
    }
}
