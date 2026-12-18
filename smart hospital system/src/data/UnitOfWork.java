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

    private final List<Store<?>> stores = new ArrayList<>();
    private final ReentrantLock lock = new ReentrantLock();

    // The fields below are only touched while holding the lock.
    private int depth;
    private boolean rollbackOnly;
    private Map<Store<?>, Store.Snapshot> snapshots = new LinkedHashMap<>();
    private final List<Runnable> afterCommit = new ArrayList<>();

    public UnitOfWork(Store<?>... stores) {
        for (Store<?> store : stores) {
            register(store);
        }
    }

    public void register(Store<?> store) {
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

    public <R> R execute(Supplier<R> work) throws StorageException {
        Objects.requireNonNull(work, "work");
        List<Runnable> callbacks = List.of();
        R result;
        lock.lock();
        try {
            result = runLocked(work);
            if (depth == 0) {
                callbacks = new ArrayList<>(afterCommit);
                afterCommit.clear();
            }
        } finally {
            lock.unlock();
        }
        for (Runnable callback : callbacks) {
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

    private <R> R runLocked(Supplier<R> work) throws StorageException {
        boolean outermost = depth == 0;
        if (outermost) {
            snapshots = takeSnapshots();
            rollbackOnly = false;
            afterCommit.clear();
        }
        depth++;
        R result;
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
        List<Store<?>> written = new ArrayList<>();
        try {
            for (Store<?> store : stores) {
                if (store.isDirty()) {
                    store.persist();
                    written.add(store);
                }
            }
        } catch (StorageException failure) {
            LOG.log(Level.SEVERE, "Commit failed, rolling back: " + failure.getMessage(), failure);
            rollbackMemory();
            for (Store<?> store : written) {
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

    private Map<Store<?>, Store.Snapshot> takeSnapshots() {
        Map<Store<?>, Store.Snapshot> taken = new LinkedHashMap<>();
        for (Store<?> store : stores) {
            taken.put(store, store.snapshot());
        }
        return taken;
    }

    private void rollbackMemory() {
        for (Map.Entry<Store<?>, Store.Snapshot> entry : snapshots.entrySet()) {
            entry.getKey().restore(entry.getValue());
        }
        afterCommit.clear();
    }
}
