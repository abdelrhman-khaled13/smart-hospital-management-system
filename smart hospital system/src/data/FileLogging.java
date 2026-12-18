package data;

import common.StorageException;

import java.io.IOException;
import java.nio.file.Path;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class FileLogging {
    private static FileHandler handler;

    private FileLogging() {
    }

    public static void initialize() throws StorageException {
        if (handler != null) return;
        Path logFile = Path.of("logs", "careflow.log");
        SafeFileWriter.ensureDirectories(logFile.toAbsolutePath().getParent());
        try {
            handler = new FileHandler(logFile.toString(), true);
            handler.setLevel(Level.ALL);
            Logger.getLogger("careflow").addHandler(handler);
        } catch (IOException | SecurityException exception) {
            throw new StorageException("Could not initialize application logging.", exception);
        }
    }
}
