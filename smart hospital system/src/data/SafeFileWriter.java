package data;

import common.StorageException;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Optional;


public final class SafeFileWriter {

    private SafeFileWriter() {
    }

    
    public static void writeAtomically(Path target, Path backup, String content, boolean backupExisting)
            throws StorageException {
        Path temp = target.resolveSibling(target.getFileName() + ".tmp");
        try {
            ensureDirectories(target.toAbsolutePath().getParent());
            if (backup != null) {
                ensureDirectories(backup.toAbsolutePath().getParent());
            }

            try (FileChannel channel = FileChannel.open(temp,
                    StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING)) {
                ByteBuffer buffer = ByteBuffer.wrap(content.getBytes(StandardCharsets.UTF_8));
                while (buffer.hasRemaining()) {
                    channel.write(buffer);
                }
                channel.force(true);
            }

            if (backup != null && backupExisting && Files.exists(target)) {
                Files.copy(target, backup, StandardCopyOption.REPLACE_EXISTING);
            }

            try {
                Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException | RuntimeException e) {
            deleteQuietly(temp);
            throw new StorageException("Could not save " + target.getFileName() + ": " + describe(e), e);
        }
    }

   
    public static Optional<String> read(Path file) throws StorageException {
        if (!Files.exists(file)) {
            return Optional.empty();
        }
        try {
            return Optional.of(Files.readString(file, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new StorageException("Could not read " + file.getFileName() + ": " + describe(e), e);
        }
    }

    
    public static void ensureDirectories(Path... directories) throws StorageException {
        for (Path dir : directories) {
            if (dir == null) {
                continue;
            }
            try {
                Files.createDirectories(dir);
            } catch (IOException e) {
                throw new StorageException("Could not create folder " + dir + ": " + describe(e), e);
            }
        }
    }

   
    public static boolean quarantine(Path file) {
        try {
            if (Files.exists(file)) {
                Files.copy(file, file.resolveSibling(file.getFileName() + ".corrupt"),
                        StandardCopyOption.REPLACE_EXISTING);
                return true;
            }
        } catch (IOException | RuntimeException ignored) {
            // best effort
        }
        return false;
    }

    private static void deleteQuietly(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException | RuntimeException ignored) {
            // nothing more can be done
        }
    }

    private static String describe(Exception e) {
        String message = e.getMessage();
        return message == null || message.isBlank() ? e.getClass().getSimpleName() : message;
    }
}
