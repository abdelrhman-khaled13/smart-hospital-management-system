package data;

import common.Logging;
import common.NamedValue;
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

    
    public static final class LoadSource extends NamedValue {
        public static final LoadSource PRIMARY = new LoadSource("PRIMARY");
        public static final LoadSource BACKUP = new LoadSource("BACKUP");
        public static final LoadSource SEED = new LoadSource("SEED");
        public static final LoadSource EMPTY = new LoadSource("EMPTY");

        private static final LoadSource[] VALUES = {PRIMARY, BACKUP, SEED, EMPTY};

        private LoadSource(String name) {
            super(name);
        }

        public static LoadSource[] values() {
            return VALUES.clone();
        }

        public static LoadSource valueOf(String name) {
            return (LoadSource) NamedValue.valueOf(name, VALUES, "LoadSource");
        }
    }

   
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
    private boolean needsRepair;
    private boolean externalInvalid;
    private boolean reloading;
    private boolean transactionLocked;
    private FileStamp stamp;
    private Runnable onReload;
    private java.util.function.Function<Entity, String> uniqueKey;
    private String uniqueLabel;

    private record FileStamp(java.nio.file.attribute.FileTime modified, long size) {}

    public Store(String name, Path file, Path backup, RowCodec codec) {
        this(name, file, backup, codec, List::of);
    }

    public Store(String name, String fileName, RowCodec codec) {
        this(name,
                Path.of("data").resolve(fileName),
                Path.of("data").resolve("backup").resolve(fileName + ".bak"),
                codec);
    }

    
    public Store(
            String name,
            Path file,
            Path backup,
            RowCodec codec,
            Supplier<? extends List<? extends Entity>> seed) {
        this.name = Objects.requireNonNull(name, "name");
        this.file = Objects.requireNonNull(file, "file");
        this.backup = Objects.requireNonNull(backup, "backup");
        this.codec = Objects.requireNonNull(codec, "codec");
        load(Objects.requireNonNull(seed, "seed"));
        try { stamp = fileStamp(); } catch (java.io.IOException ex) {
            loadWarning = name + ": could not check the data file: " + ex.getMessage();
        }
    }

    // ---- reads ----

    public String name() {
        return name;
    }

    
    public List<Entity> findAll() {
        reloadIfChanged();
        return new ArrayList<>(items.values());
    }

    public Optional<Entity> findById(String id) {
        reloadIfChanged();
        return Optional.ofNullable(items.get(id));
    }

    public List<Entity> find(Predicate<? super Entity> filter) {
        reloadIfChanged();
        List<Entity> result = new ArrayList<>();
        for (Entity item : items.values()) {
            if (filter.test(item)) {
                result.add(item);
            }
        }
        return result;
    }

    public boolean exists(String id) {
        reloadIfChanged();
        return items.containsKey(id);
    }

    public int count() {
        reloadIfChanged();
        return items.size();
    }

    // ---- writes (memory only) ----

    
    public Entity save(Entity entity) {
        Objects.requireNonNull(entity, "entity");
        String id = entity.getId();
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Entity id must not be blank");
        }
        items.put(id, entity);
        dirty = true;
        return entity;
    }

    
    public boolean delete(String id) {
        boolean removed = items.remove(id) != null;
        if (removed) {
            dirty = true;
        }
        return removed;
    }

    // ---- persistence ----

    public boolean isDirty() {
        return dirty;
    }

    
    public void markDirty() {
        dirty = true;
    }

   
    public void persist() throws StorageException {
        if (!dirty) return;
        if (needsRepair || externalInvalid)
            throw new StorageException(name + ": repair the CSV before saving changes.");
        try {
            if (!Objects.equals(stamp, fileStamp()))
                throw new StorageException(name + ": the CSV changed during the operation. Reload and try again.");
        } catch (java.io.IOException ex) {
            throw new StorageException(name + ": could not check the CSV before saving.", ex);
        }
        List<String[]> rows = new ArrayList<>(items.size() + 1);
        rows.add(codec.header().toArray(new String[0]));
        for (Entity item : items.values()) {
            rows.add(codec.toRow(item));
        }
        SafeFileWriter.writeAtomically(file, backup, Csv.format(rows), primaryTrusted);
        dirty = false;
        primaryTrusted = true;
        try { stamp = fileStamp(); } catch (java.io.IOException ex) {
            throw new StorageException(name + ": could not check the saved CSV.", ex);
        }
    }

    // ---- Memento ----

    public Snapshot snapshot() {
        List<String[]> rows = new ArrayList<>(items.size());
        for (Entity item : items.values()) {
            rows.add(codec.toRow(item));
        }
        return new Snapshot(rows, dirty);
    }

    public void restore(Snapshot snapshot) {
        Objects.requireNonNull(snapshot, "snapshot");
        items.clear();
        for (String[] row : snapshot.rows) {
            Entity entity = codec.fromRow(row);
            items.put(entity.getId(), entity);
        }
        dirty = snapshot.dirty;
    }

    // ---- startup information ----

    public LoadSource getLoadSource() {
        return loadSource;
    }

    
    public String getLoadWarning() {
        return loadWarning;
    }

    public void setUniqueKeyExtractor(java.util.function.Function<Entity, String> extractor, String label) {
        uniqueKey = extractor;
        uniqueLabel = label;
        reload(true);
    }

    public void setOnReload(Runnable callback) { onReload = callback; }
    public void setTransactionLocked(boolean locked) { transactionLocked = locked; }

    public boolean reloadIfChanged() { return reload(false); }
    public boolean forceReload() { return reload(true); }

    private FileStamp fileStamp() throws java.io.IOException {
        if (!java.nio.file.Files.exists(file)) return null;
        return new FileStamp(java.nio.file.Files.getLastModifiedTime(file), java.nio.file.Files.size(file));
    }

    private boolean reload(boolean force) {
        if (dirty || reloading || transactionLocked) return false;
        try {
            FileStamp current = fileStamp();
            if (!force && Objects.equals(current, stamp)) return false;
            if (current == null && stamp == null && !externalInvalid) return false;
            reloading = true;
            stamp = current;
            Attempt attempt = tryRead(file);
            if (STATUS_OK.equals(attempt.status())) {
                needsRepair = !attempt.issues().isEmpty();
                externalInvalid = false;
                String warning = needsRepair ? name + ": skipped records. "
                        + String.join("; ", attempt.issues()) + " (repair the CSV before saving)." : null;
                adopt(attempt.entities(), LoadSource.PRIMARY, false, !needsRepair, warning);
            } else {
                externalInvalid = true;
                loadWarning = name + ": external CSV change could not be loaded ("
                        + attempt.problem() + "). Keeping the last valid records.";
                LOG.warning(loadWarning);
            }
            if (onReload != null) onReload.run();
            return !externalInvalid;
        } catch (java.io.IOException ex) {
            LOG.warning(name + ": could not check data file: " + ex.getMessage());
            return false;
        } finally {
            reloading = false;
        }
    }

    public boolean needsRepair() { return needsRepair; }

    public void repairAndSave() throws StorageException {
        if (!needsRepair) return;
        // Preserve the original, including rows that could not be loaded.
        Path original = file.resolveSibling(file.getFileName() + ".before-clean-" + System.currentTimeMillis());
        try {
            java.nio.file.Files.copy(file, original);
        } catch (java.io.IOException ex) {
            throw new StorageException("Could not preserve the original " + file.getFileName(), ex);
        }
        boolean wasDirty = dirty;
        needsRepair = false;
        dirty = true;
        primaryTrusted = false;
        try {
            persist();
            loadWarning = null;
        } catch (StorageException ex) {
            needsRepair = true;
            dirty = wasDirty;
            throw ex;
        }
    }

    // ---- loading ----

    private static final String STATUS_MISSING = "MISSING";
    private static final String STATUS_OK = "OK";
    private static final String STATUS_UNREADABLE = "UNREADABLE";

    private record Attempt(String status, List<Entity> entities, String problem, List<String> issues) {
    }

    private void load(Supplier<? extends List<? extends Entity>> seed) {
        Attempt primary = tryRead(file);
        if (STATUS_OK.equals(primary.status())) {
            needsRepair = !primary.issues().isEmpty();
            String warning = needsRepair ? name + ": skipped records. " + String.join("; ", primary.issues())
                    + " (repair the CSV before saving)." : null;
            adopt(primary.entities(), LoadSource.PRIMARY, false, !needsRepair, warning);
            return;
        }

        Attempt fallback = tryRead(backup);
        boolean primaryBad = STATUS_UNREADABLE.equals(primary.status());
        if (primaryBad) {
            SafeFileWriter.quarantine(file);
        }

        if (STATUS_OK.equals(fallback.status())) {
            String warning = primaryBad
                    ? name + ": data file is damaged (" + primary.problem() + "); restored from backup."
                    : name + ": data file is missing; restored from backup.";
            adopt(fallback.entities(), LoadSource.BACKUP, true, !primaryBad, warning);
            return;
        }

        String warning = null;
        if (primaryBad) {
            warning = name + ": data file is damaged (" + primary.problem() + ") and no usable backup exists; starting fresh.";
        } else if (STATUS_UNREADABLE.equals(fallback.status())) {
            warning = name + ": backup is damaged (" + fallback.problem() + "); starting fresh.";
        }

        List<? extends Entity> seeded = seed.get();
        if (seeded != null && !seeded.isEmpty()) {
            adopt(seeded, LoadSource.SEED, true, !primaryBad, warning);
        } else {
            adopt(List.of(), LoadSource.EMPTY, false, !primaryBad, warning);
        }
    }

    private void adopt(
            List<? extends Entity> entities,
            LoadSource source,
            boolean needsWrite,
            boolean trusted,
            String warning) {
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
                return new Attempt(STATUS_MISSING, List.of(), null, List.of());
            }
            content = read.get();
        } catch (StorageException e) {
            return new Attempt(STATUS_UNREADABLE, List.of(), e.getMessage(), List.of());
        }

        try {
            List<String[]> rows = Csv.parse(content);
            if (rows.isEmpty()) {
                throw new IllegalArgumentException("file is empty");
            }
            String[] header = rows.get(0);
            if (!codec.acceptsHeader(header)) {
                throw new IllegalArgumentException("unexpected header " + List.of(header));
            }
            Map<String, Entity> loaded = new LinkedHashMap<>();
            List<String> issues = new ArrayList<>();
            java.util.Set<String> keys = new java.util.HashSet<>();
            for (int i = 1; i < rows.size(); i++) {
                String[] row = rows.get(i);
                if (row.length == 1 && row[0].isEmpty()) continue;
                try {
                    Entity entity = codec.fromRow(row);
                    if (entity.getId() == null || entity.getId().isBlank())
                        throw new IllegalArgumentException("ID is required");
                    if (loaded.containsKey(entity.getId()))
                        throw new IllegalArgumentException("duplicate ID " + entity.getId());
                    if (uniqueKey != null) {
                        String key = uniqueKey.apply(entity);
                        if (key != null && !key.isBlank() && !keys.add(key.trim().toLowerCase(java.util.Locale.ROOT)))
                            throw new IllegalArgumentException("duplicate " + uniqueLabel);
                    }
                    loaded.put(entity.getId(), entity);
                } catch (RuntimeException ex) {
                    issues.add("record " + (i + 1) + ": " + ex.getMessage());
                }
            }
            return new Attempt(STATUS_OK, new ArrayList<>(loaded.values()), null, issues);
        } catch (RuntimeException e) {
            return new Attempt(STATUS_UNREADABLE, List.of(), e.getMessage(), List.of());
        }
    }
}
