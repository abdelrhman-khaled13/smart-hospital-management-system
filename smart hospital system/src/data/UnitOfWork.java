package data;

import common.Logging;
import common.StorageException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;


public final class UnitOfWork {

    private static final Logger LOG = Logging.get(UnitOfWork.class);

    private final List stores = new ArrayList();
    private final ReentrantLock lock = new ReentrantLock();

    
    private int depth;
    private boolean rollbackOnly;
    private Map snapshots = new LinkedHashMap();
    private final List afterCommit = new ArrayList();

    public UnitOfWork(Store... stores) {
        for (Store store : stores) {
            register(store);
        }
    }

    public void register(Store store) {
        Objects.requireNonNull(store, "store");
        lock.lock();
        try {
            if (depth > 0) {
                throw new IllegalStateException("Cannot register a store while a unit of work is running");
            }
            if (!stores.contains(store)) {
                stores.add(store);
            }
        } finally {
            lock.unlock();
        }
    }

    public void execute(Runnable work) throws StorageException {
        Objects.requireNonNull(work, "work");
        execute(() -> {
            work.run();
            return null;
        });
    }

    public Object execute(Supplier work) throws StorageException {
        Objects.requireNonNull(work, "work");
        List callbacks = List.of();
        Object result;
        lock.lock();
        try {
            result = runLocked(work);
            if (depth == 0) {
                callbacks = new ArrayList(afterCommit);
                afterCommit.clear();
            }
        } finally {
            lock.unlock();
        }
        for (Object value : callbacks) {
            Runnable callback = (Runnable) value;
            try {
                callback.run();
            } catch (RuntimeException e) {
                LOG.log(Level.WARNING, "After-commit callback failed: " + e.getMessage(), e);
            }
        }
        return result;
    }

    
    public void markRollbackOnly() {
        if (!lock.isHeldByCurrentThread() || depth == 0) {
            throw new IllegalStateException("No unit of work is running on this thread");
        }
        rollbackOnly = true;
    }

   
    public void afterCommit(Runnable callback) {
        Objects.requireNonNull(callback, "callback");
        if (lock.isHeldByCurrentThread() && depth > 0) {
            afterCommit.add(callback);
        } else {
            callback.run();
        }
    }

    public boolean isActive() {
        return lock.isHeldByCurrentThread() && depth > 0;
    }

    // ---- internals (lock held) ----

    private Object runLocked(Supplier work) throws StorageException {
        boolean outermost = depth == 0;
        if (outermost) {
            snapshots = takeSnapshots();
            rollbackOnly = false;
            afterCommit.clear();
        }
        depth++;
        Object result;
        try {
            result = work.get();
        } catch (RuntimeException | Error e) {
            rollbackOnly = true;
            depth--;
            if (outermost) {
                finish(true);
            }
            throw e;
        }
        depth--;
        if (outermost) {
            if (rollbackOnly) {
                finish(true);
            } else {
                commit();
            }
        }
        return result;
    }

    private void commit() throws StorageException {
        List written = new ArrayList();
        try {
            for (Object value : stores) {
                Store store = (Store) value;
                if (store.isDirty()) {
                    store.persist();
                    written.add(store);
                }
            }
        } catch (StorageException failure) {
            LOG.log(Level.SEVERE, "Commit failed, rolling back: " + failure.getMessage(), failure);
            rollbackMemory();
            for (Object value : written) {
                Store store = (Store) value;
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
        snapshots = new LinkedHashMap();
        rollbackOnly = false;
    }

    private Map takeSnapshots() {
        Map taken = new LinkedHashMap();
        for (Object value : stores) {
            Store store = (Store) value;
            taken.put(store, store.snapshot());
        }
        return taken;
    }

    private void rollbackMemory() {
        for (Object value : snapshots.entrySet()) {
            Map.Entry entry = (Map.Entry) value;
            ((Store) entry.getKey()).restore((Store.Snapshot) entry.getValue());
        }
        afterCommit.clear();
    }
}
