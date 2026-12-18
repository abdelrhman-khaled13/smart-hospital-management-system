package data;

import common.Logging;
import common.StorageException;
import data.codecs.Csv;
import data.codecs.RowCodec;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.logging.Logger;


public final class Store {

    
    public enum LoadSource { PRIMARY, BACKUP, SEED, EMPTY }

   
    public static final class Snapshot {
        private final List<String[]> rows;
        private final boolean dirty;

        private Snapshot(List<String[]> rows, boolean dirty) {
            this.rows = rows;
            this.dirty = dirty;
        }
    }

    private static final Logger LOG = Logging.get(Store.class);

    private final String name;
    private final Path file;
    private final Path backup;
    private final RowCodec codec;
    private final Map<String, Entity> items = new LinkedHashMap<>();

    private boolean dirty;
    private boolean primaryTrusted;
    private LoadSource loadSource;
    private String loadWarning;

    public Store(String name, Path file, Path backup, RowCodec codec) {
        this(name, file, backup, codec, List::of);
    }

    
    public Store(String name, Path file, Path backup, RowCodec codec, Supplier<List<Entity>> seed) {
        this.name = Objects.requireNonNull(name, "name");
        this.file = Objects.requireNonNull(file, "file");
        this.backup = Objects.requireNonNull(backup, "backup");
        this.codec = Objects.requireNonNull(codec, "codec");
        load(Objects.requireNonNull(seed, "seed"));
    }

    // ---- reads ----

    public String name() {
        return name;
    }

    
    public synchronized List<Entity> findAll() {
        return new ArrayList<>(items.values());
    }

    public synchronized Optional<Entity> findById(String id) {
        return Optional.ofNullable(items.get(id));
    }

    public synchronized List<Entity> find(Predicate<Entity> filter) {
        List<Entity> result = new ArrayList<>();
        for (Entity item : items.values()) {
            if (filter.test(item)) {
                result.add(item);
            }
        }
        return result;
    }

    public synchronized boolean exists(String id) {
        return items.containsKey(id);
    }

    public synchronized int count() {
        return items.size();
    }

    // ---- writes (memory only) ----

    
    public synchronized Entity save(Entity entity) {
        Objects.requireNonNull(entity, "entity");
        String id = entity.getId();
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Entity id must not be blank");
        }
        items.put(id, entity);
        dirty = true;
        return entity;
    }

    
    public synchronized boolean delete(String id) {
        boolean removed = items.remove(id) != null;
        if (removed) {
            dirty = true;
        }
        return removed;
    }

    // ---- persistence ----

    public synchronized boolean isDirty() {
        return dirty;
    }

    
    public synchronized void markDirty() {
        dirty = true;
    }

   
    public synchronized void persist() throws StorageException {
        if (!dirty) {
            return;
        }
        List<String[]> rows = new ArrayList<>(items.size() + 1);
        rows.add(codec.header().toArray(new String[0]));
        for (Entity item : items.values()) {
            rows.add(codec.toRow(item));
        }
        SafeFileWriter.writeAtomically(file, backup, Csv.format(rows), primaryTrusted);
        dirty = false;
        primaryTrusted = true;
    }

    // ---- Memento ----

    public synchronized Snapshot snapshot() {
        List<String[]> rows = new ArrayList<>(items.size());
        for (Entity item : items.values()) {
            rows.add(codec.toRow(item));
        }
        return new Snapshot(rows, dirty);
    }

    public synchronized void restore(Snapshot snapshot) {
        Objects.requireNonNull(snapshot, "snapshot");
        items.clear();
        for (String[] row : snapshot.rows) {
            Entity entity = codec.fromRow(row);
            items.put(entity.getId(), entity);
        }
        dirty = snapshot.dirty;
    }

    // ---- startup information ----

    public synchronized LoadSource getLoadSource() {
        return loadSource;
    }

    
    public synchronized String getLoadWarning() {
        return loadWarning;
    }

    // ---- loading ----

    private enum Status { MISSING, OK, UNREADABLE }

    private record Attempt(Status status, List<Entity> entities, String problem) {
    }

    private void load(Supplier<List<Entity>> seed) {
        Attempt primary = tryRead(file);
        if (primary.status() == Status.OK) {
            adopt(primary.entities(), LoadSource.PRIMARY, false, true, null);
            return;
        }

        Attempt fallback = tryRead(backup);
        boolean primaryBad = primary.status() == Status.UNREADABLE;
        if (primaryBad) {
            SafeFileWriter.quarantine(file);
        }

        if (fallback.status() == Status.OK) {
            String warning = primaryBad
                    ? name + ": data file is damaged (" + primary.problem() + "); restored from backup."
                    : name + ": data file is missing; restored from backup.";
            adopt(fallback.entities(), LoadSource.BACKUP, true, !primaryBad, warning);
            return;
        }

        String warning = null;
        if (primaryBad) {
            warning = name + ": data file is damaged (" + primary.problem() + ") and no usable backup exists; starting fresh.";
        } else if (fallback.status() == Status.UNREADABLE) {
            warning = name + ": backup is damaged (" + fallback.problem() + "); starting fresh.";
        }

        List<Entity> seeded = seed.get();
        if (seeded != null && !seeded.isEmpty()) {
            adopt(seeded, LoadSource.SEED, true, !primaryBad, warning);
        } else {
            adopt(List.of(), LoadSource.EMPTY, false, !primaryBad, warning);
        }
    }

    private void adopt(List<Entity> entities, LoadSource source, boolean needsWrite, boolean trusted, String warning) {
        items.clear();
        for (Entity entity : entities) {
            items.put(entity.getId(), entity);
        }
        this.loadSource = source;
        this.dirty = needsWrite;
        this.primaryTrusted = trusted;
        this.loadWarning = warning;
        if (warning != null) {
            LOG.warning(warning);
        } else {
            LOG.fine(name + ": loaded " + items.size() + " rows from " + source);
        }
    }

    private Attempt tryRead(Path path) {
        String content;
        try {
            Optional<String> read = SafeFileWriter.read(path);
            if (read.isEmpty()) {
                return new Attempt(Status.MISSING, List.of(), null);
            }
            content = read.get();
        } catch (StorageException e) {
            return new Attempt(Status.UNREADABLE, List.of(), e.getMessage());
        }

        try {
            List<String[]> rows = Csv.parse(content);
            if (rows.isEmpty()) {
                throw new IllegalArgumentException("file is empty");
            }
            if (!List.of(rows.get(0)).equals(codec.header())) {
                throw new IllegalArgumentException("unexpected header " + List.of(rows.get(0)));
            }
            Map<String, Entity> loaded = new LinkedHashMap<>();
            for (int i = 1; i < rows.size(); i++) {
                String[] row = rows.get(i);
                if (row.length == 1 && row[0].isEmpty()) {
                    continue; // blank line
                }
                Entity entity = codec.fromRow(row);
                if (loaded.put(entity.getId(), entity) != null) {
                    throw new IllegalArgumentException("duplicate id " + entity.getId());
                }
            }
            return new Attempt(Status.OK, new ArrayList<>(loaded.values()), null);
        } catch (RuntimeException e) {
            return new Attempt(Status.UNREADABLE, List.of(), e.getMessage());
        }
    }
}
