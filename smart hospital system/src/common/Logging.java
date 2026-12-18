package com.careflow.common;

import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Formatter;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * Thin wrapper over {@code java.util.logging}. Every CareFlow logger lives under the
 * "careflow" root so one place configures console and file output.
 *
 * <p>Rule 2 keeps java.io/java.nio inside the data layer, so this class never touches
 * the file system itself: {@code java.util.logging.FileHandler} does. The caller
 * (AppContext) must make sure the {@code logs/} directory exists first, e.g. with
 * {@code SafeFileWriter.ensureDirectories(Path.of("logs"))}, then call
 * {@link #initFileLogging(String)}.
 */
public final class Logging {

    private static final String ROOT_NAME = "careflow";
    private static Handler fileHandler;
    private static boolean consoleConfigured;

    private Logging() {
    }

    public static Logger get(Class owner) {
        configureConsole();
        return Logger.getLogger(ROOT_NAME + "." + owner.getSimpleName());
    }

    /**
     * Starts appending to the given log file (e.g. "logs/careflow.log").
     *
     * @return true when the file is being written; false when it could not be opened,
     *         in which case logging continues on the console only.
     */
    public static synchronized boolean initFileLogging(String path) {
        configureConsole();
        if (fileHandler != null) {
            return true;
        }
        try {
            FileHandler handler = new FileHandler(path, true);
            handler.setFormatter(new LineFormatter());
            handler.setLevel(Level.ALL);
            Logger.getLogger(ROOT_NAME).addHandler(handler);
            fileHandler = handler;
            return true;
        } catch (IOException | SecurityException | IllegalArgumentException e) {
            Logger.getLogger(ROOT_NAME).log(Level.WARNING, "File logging unavailable, using console only: " + e.getMessage());
            return false;
        }
    }

    /** Stops file logging (used by tests so temp directories can be deleted). */
    public static synchronized void closeFileLogging() {
        if (fileHandler != null) {
            Logger.getLogger(ROOT_NAME).removeHandler(fileHandler);
            fileHandler.close();
            fileHandler = null;
        }
    }

    private static synchronized void configureConsole() {
        if (consoleConfigured) {
            return;
        }
        Logger root = Logger.getLogger(ROOT_NAME);
        root.setUseParentHandlers(false);
        root.setLevel(Level.ALL);
        ConsoleHandler console = new ConsoleHandler();
        console.setLevel(Level.INFO);
        console.setFormatter(new LineFormatter());
        root.addHandler(console);
        consoleConfigured = true;
    }

    /** "2026-12-18 01:41:07 WARNING [Store] message", followed by a stack trace if there is one. */
    private static final class LineFormatter extends Formatter {
        private static final DateTimeFormatter TIME =
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());

        @Override
        public String format(LogRecord r) {
            StringBuilder sb = new StringBuilder();
            sb.append(TIME.format(Instant.ofEpochMilli(r.getMillis())))
                    .append(' ').append(r.getLevel().getName())
                    .append(" [").append(shortName(r.getLoggerName())).append("] ")
                    .append(formatMessage(r)).append(System.lineSeparator());
            if (r.getThrown() != null) {
                sb.append(r.getThrown()).append(System.lineSeparator());
            }
            return sb.toString();
        }

        private static String shortName(String name) {
            if (name == null) {
                return "?";
            }
            int dot = name.lastIndexOf('.');
            return dot >= 0 ? name.substring(dot + 1) : name;
        }
    }
}
