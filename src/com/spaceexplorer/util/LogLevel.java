package com.spaceexplorer.util;

/**
 * Log levels for the space game logging system.
 * Defines the priority and severity levels for log messages.
 * Matches the Level enum structure used in the Logger class.
 *
 * @author Space Explorer Development Team
 */
public enum LogLevel {
    TRACE(0, "TRACE"),
    DEBUG(1, "DEBUG"),
    INFO(2, "INFO"),
    WARN(3, "WARN"),
    ERROR(4, "ERROR"),
    FATAL(5, "FATAL");

    public final int priority;
    public final String name;

    LogLevel(int priority, String name) {
        this.priority = priority;
        this.name = name;
    }

    /**
     * Check if this log level is enabled given a current log level.
     * A log level is enabled if its priority is greater than or equal to the current level's priority.
     *
     * @param currentLevel The current log level threshold
     * @return true if this level should be logged
     */
    public boolean isEnabled(LogLevel currentLevel) {
        return priority >= currentLevel.priority;
    }

    /**
     * Get the LogLevel enum value from a priority integer.
     *
     * @param priority The priority value (0-5)
     * @return The corresponding LogLevel, or null if invalid
     */
    public static LogLevel fromPriority(int priority) {
        for (LogLevel level : values()) {
            if (level.priority == priority) {
                return level;
            }
        }
        return null;
    }

    /**
     * Get the LogLevel enum value from a string name (case-insensitive).
     *
     * @param name The log level name (e.g., "DEBUG", "info")
     * @return The corresponding LogLevel, or null if not found
     */
    public static LogLevel fromString(String name) {
        if (name == null) return null;

        for (LogLevel level : values()) {
            if (level.name.equalsIgnoreCase(name.trim())) {
                return level;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return name;
    }
}
