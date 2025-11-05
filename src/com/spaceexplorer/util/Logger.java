package com.spaceexplorer.util;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * High-performance logging system for the space game.
 * Supports multiple log levels, destinations, and threading scenarios.
 * Provides structured logging for debugging and production monitoring.
 *
 * @author Space Explorer Development Team
 */
public class Logger {

    // Log levels
    public enum Level {
        TRACE(0, "TRACE"),
        DEBUG(1, "DEBUG"),
        INFO(2, "INFO"),
        WARN(3, "WARN"),
        ERROR(4, "ERROR"),
        FATAL(5, "FATAL");

        public final int priority;
        public final String name;

        Level(int priority, String name) {
            this.priority = priority;
            this.name = name;
        }

        public boolean isEnabled(Level currentLevel) {
            return priority >= currentLevel.priority;
        }
    }

    // Log destinations
    public enum Destination {
        CONSOLE,
        FILE,
        BOTH,
        NONE
    }

    // Log entry structure
    private static class LogEntry {
        public final long timestamp;
        public final Level level;
        public final String category;
        public final String message;
        public final String threadName;
        public final Throwable throwable;

        public LogEntry(long timestamp, Level level, String category, String message, String threadName, Throwable throwable) {
            this.timestamp = timestamp;
            this.level = level;
            this.category = category;
            this.message = message;
            this.threadName = threadName;
            this.throwable = throwable;
        }

        public String format(String pattern) {
            String formatted = pattern;

            // Replace common placeholders
            formatted = formatted.replace("{timestamp}", formatTimestamp(timestamp));
            formatted = formatted.replace("{level}", level.name);
            formatted = formatted.replace("{category}", category);
            formatted = formatted.replace("{message}", message);
            formatted = formatted.replace("{thread}", threadName);

            if (throwable != null) {
                formatted += "\n" + formatThrowable(throwable);
            }

            return formatted;
        }

        private String formatTimestamp(long timestamp) {
            return dateFormat.format(new Date(timestamp));
        }

        private String formatThrowable(Throwable throwable) {
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            throwable.printStackTrace(pw);
            return sw.toString();
        }
    }

    // Configuration
    public static class Config {
        private Level minLevel = Level.DEBUG;
        private Destination destination = Destination.CONSOLE;
        private String filePath = "logs/spacegame.log";
        private String datePattern = "yyyy-MM-dd HH:mm:ss.SSS";
        private String logPattern = "[{timestamp}] [{level}] [{category}] [{thread}] {message}";
        private boolean async = true;
        private int bufferSize = 1000;
        private boolean autoFlush = true;
        private boolean includeStackTraces = true;
        private Set<String> enabledCategories = new HashSet<>();

        public Config minLevel(Level level) {
            this.minLevel = level;
            return this;
        }

        public Config destination(Destination destination) {
            this.destination = destination;
            return this;
        }

        public Config filePath(String filePath) {
            this.filePath = filePath;
            return this;
        }

        public Config datePattern(String pattern) {
            this.datePattern = pattern;
            return this;
        }

        public Config logPattern(String pattern) {
            this.logPattern = pattern;
            return this;
        }

        public Config async(boolean async) {
            this.async = async;
            return this;
        }

        public Config bufferSize(int bufferSize) {
            this.bufferSize = bufferSize;
            return this;
        }

        public Config autoFlush(boolean autoFlush) {
            this.autoFlush = autoFlush;
            return this;
        }

        public Config includeStackTraces(boolean include) {
            this.includeStackTraces = include;
            return this;
        }

        public Config enableCategory(String category) {
            enabledCategories.add(category);
            return this;
        }

        public Config disableCategory(String category) {
            enabledCategories.remove(category);
            return this;
        }
    }

    // Static configuration and global logger
    private static Config globalConfig = new Config();
    private static Logger globalLogger;
    private static final Object globalLock = new Object();

    // Format
    private static SimpleDateFormat dateFormat;

    // Instance variables
    private final String name;
    private final Config config;
    private final BlockingQueue<LogEntry> logQueue;
    private final ExecutorService logExecutor;
    private final AtomicBoolean running = new AtomicBoolean(true);
    private final List<PrintWriter> fileWriters;

    // ThreadLocal for thread-safe logging
    private static final ThreadLocal<Logger> threadLogger = new ThreadLocal<>();

    // Constructors
    public Logger(String name) {
        this(name, new Config());
    }

    public Logger(String name, Config config) {
        this.name = name;
        this.config = config;
        this.logQueue = new LinkedBlockingQueue<>(config.bufferSize);
        this.logExecutor = createExecutor();
        this.fileWriters = new ArrayList<>();
        this.dateFormat = new SimpleDateFormat(config.datePattern);

        if (config.destination == Destination.FILE || config.destination == Destination.BOTH) {
            initializeFileWriters();
        }

        if (config.async) {
            startAsyncWriter();
        }
    }

    private ExecutorService createExecutor() {
        return config.async ?
            Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "LogWriter-" + name);
                t.setDaemon(true);
                return t;
            }) : null;
    }

    private void initializeFileWriters() {
        try {
            File logDir = new File("logs");
            if (!logDir.exists()) {
                logDir.mkdirs();
            }

            File logFile = new File(config.filePath);
            PrintWriter fileWriter = new PrintWriter(
                new BufferedWriter(new FileWriter(logFile, true)),
                true
            );
            fileWriters.add(fileWriter);

        } catch (IOException e) {
            // Fallback to console if file logging fails
            System.err.println("Failed to initialize file logging: " + e.getMessage());
            config.destination = Destination.CONSOLE;
        }
    }

    private void startAsyncWriter() {
        logExecutor.submit(() -> {
            while (running.get()) {
                try {
                    LogEntry entry = logQueue.poll(100, TimeUnit.MILLISECONDS);
                    if (entry != null) {
                        writeLogEntry(entry);

                        if (config.autoFlush) {
                            flush();
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    // Prevent writer thread from dying
                    System.err.println("Error in log writer: " + e.getMessage());
                }
            }
        });
    }

    // Global logger methods
    public static Logger getGlobal() {
        synchronized (globalLock) {
            if (globalLogger == null) {
                globalLogger = new Logger("Global", globalConfig);
            }
            return globalLogger;
        }
    }

    public static void configureGlobal(Config config) {
        synchronized (globalLock) {
            globalConfig = config;
            if (globalLogger != null) {
                globalLogger.shutdown();
                globalLogger = new Logger("Global", config);
            }
        }
    }

    // Static convenience methods for global logger
    public static void trace(String category, String message) {
        getGlobal().log(Level.TRACE, category, message);
    }

    public static void debug(String category, String message) {
        getGlobal().log(Level.DEBUG, category, message);
    }

    public static void info(String category, String message) {
        getGlobal().log(Level.INFO, category, message);
    }

    public static void warn(String category, String message) {
        getGlobal().log(Level.WARN, category, message);
    }

    public static void error(String category, String message) {
        getGlobal().log(Level.ERROR, category, message);
    }

    public static void fatal(String category, String message) {
        getGlobal().log(Level.FATAL, category, message);
    }

    public static void trace(String category, String message, Throwable throwable) {
        getGlobal().log(Level.TRACE, category, message, throwable);
    }

    public static void debug(String category, String message, Throwable throwable) {
        getGlobal().log(Level.DEBUG, category, message, throwable);
    }

    public static void info(String category, String message, Throwable throwable) {
        getGlobal().log(Level.INFO, category, message, throwable);
    }

    public static void warn(String category, String message, Throwable throwable) {
        getGlobal().log(Level.WARN, category, message, throwable);
    }

    public static void error(String category, String message, Throwable throwable) {
        getGlobal().log(Level.ERROR, category, message, throwable);
    }

    public static void fatal(String category, String message, Throwable throwable) {
        getGlobal().log(Level.FATAL, category, message, throwable);
    }

    // Instance logging methods
    public void log(Level level, String category, String message) {
        log(level, category, message, null);
    }

    public void log(Level level, String category, String message, Throwable throwable) {
        if (!shouldLog(level, category)) {
            return;
        }

        LogEntry entry = new LogEntry(
            System.currentTimeMillis(),
            level,
            category,
            message,
            Thread.currentThread().getName(),
            config.includeStackTraces ? throwable : null
        );

        if (config.async) {
            try {
                logQueue.offer(entry, 10, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                writeLogEntry(entry); // Fallback to synchronous
            }
        } else {
            writeLogEntry(entry);
        }
    }

    public void trace(String category, String message) {
        log(Level.TRACE, category, message);
    }

    public void debug(String category, String message) {
        log(Level.DEBUG, category, message);
    }

    public void info(String category, String message) {
        log(Level.INFO, category, message);
    }

    public void warn(String category, String message) {
        log(Level.WARN, category, message);
    }

    public void error(String category, String message) {
        log(Level.ERROR, category, message);
    }

    public void fatal(String category, String message) {
        log(Level.FATAL, category, message);
    }

    public void trace(String category, String message, Throwable throwable) {
        log(Level.TRACE, category, message, throwable);
    }

    public void debug(String category, String message, Throwable throwable) {
        log(Level.DEBUG, category, message, throwable);
    }

    public void info(String category, String message, Throwable throwable) {
        log(Level.INFO, category, message, throwable);
    }

    public void warn(String category, String message, Throwable throwable) {
        log(Level.WARN, category, message, throwable);
    }

    public void error(String category, String message, Throwable throwable) {
        log(Level.ERROR, category, message, throwable);
    }

    public void fatal(String category, String message, Throwable throwable) {
        log(Level.FATAL, category, message, throwable);
    }

    // Conditional logging
    public void debugIf(boolean condition, String category, String message) {
        if (condition) {
            debug(category, message);
        }
    }

    public void infoIf(boolean condition, String category, String message) {
        if (condition) {
            info(category, message);
        }
    }

    public void warnIf(boolean condition, String category, String message) {
        if (condition) {
            warn(category, message);
        }
    }

    public void errorIf(boolean condition, String category, String message) {
        if (condition) {
            error(category, message);
        }
    }

    private boolean shouldLog(Level level, String category) {
        if (!level.isEnabled(config.minLevel)) {
            return false;
        }

        if (!config.enabledCategories.isEmpty() && !config.enabledCategories.contains(category)) {
            return false;
        }

        return true;
    }

    private void writeLogEntry(LogEntry entry) {
        String formattedMessage = entry.format(config.logPattern);

        if (config.destination == Destination.CONSOLE || config.destination == Destination.BOTH) {
            writeToConsole(entry.level, formattedMessage);
        }

        if (config.destination == Destination.FILE || config.destination == Destination.BOTH) {
            writeToFile(formattedMessage);
        }
    }

    private void writeToConsole(Level level, String message) {
        switch (level) {
            case TRACE:
            case DEBUG:
                System.out.print(message + "\n");
                break;
            case INFO:
                System.out.print(message + "\n");
                break;
            case WARN:
                System.err.print(message + "\n");
                break;
            case ERROR:
            case FATAL:
                System.err.print(message + "\n");
                break;
        }
    }

    private void writeToFile(String message) {
        for (PrintWriter writer : fileWriters) {
            writer.println(message);
        }
    }

    // Utility methods
    public void flush() {
        for (PrintWriter writer : fileWriters) {
            writer.flush();
        }
    }

    public void setDateFormat(SimpleDateFormat format) {
        dateFormat = format;
    }

    public Config getConfig() {
        return config;
    }

    public String getName() {
        return name;
    }

    // Thread-local logger for performance
    public static Logger getThreadLogger() {
        Logger logger = threadLogger.get();
        if (logger == null) {
            logger = getGlobal();
            threadLogger.set(logger);
        }
        return logger;
    }

    public static void setThreadLogger(Logger logger) {
        threadLogger.set(logger);
    }

    // Shutdown
    public void shutdown() {
        if (running.compareAndSet(true, false)) {
            // Flush remaining queue
            List<LogEntry> remaining = new ArrayList<>();
            logQueue.drainTo(remaining);
            for (LogEntry entry : remaining) {
                writeLogEntry(entry);
            }

            // Close file writers
            for (PrintWriter writer : fileWriters) {
                writer.close();
            }
            fileWriters.clear();

            // Shutdown executor
            if (logExecutor != null && !logExecutor.isShutdown()) {
                logExecutor.shutdown();
                try {
                    if (!logExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                        logExecutor.shutdownNow();
                    }
                } catch (InterruptedException e) {
                    logExecutor.shutdownNow();
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    // Static shutdown
    public static void shutdownGlobal() {
        synchronized (globalLock) {
            if (globalLogger != null) {
                globalLogger.shutdown();
                globalLogger = null;
            }
        }
    }
}
