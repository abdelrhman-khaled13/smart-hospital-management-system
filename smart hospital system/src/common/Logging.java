package common;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.logging.ConsoleHandler;
import java.util.logging.Formatter;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;


public final class Logging {

    private static final String ROOT_NAME = "careflow";
    private static boolean consoleConfigured;

    private Logging() {
    }

    public static Logger get(Class<?> owner) {
        configureConsole();
        return Logger.getLogger(ROOT_NAME + "." + owner.getSimpleName());
    }

   
    private static void configureConsole() {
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
