package com.spaceexplorer.systems;

import com.spaceexplorer.util.*;
import java.util.*;
import java.io.*;
import java.nio.file.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Comprehensive settings management system for the space exploration game.
 * Handles all game configuration including graphics, audio, controls, gameplay,
 * and user preferences with support for hot-reloading and profile management.
 *
 * Features:
 * - Hierarchical settings organization (categories and subcategories)
 * - Multiple configuration profiles and presets
 * - Hot-reloading of settings during gameplay
 * - Validation and constraint checking for setting values
 * - Integration with UI for real-time setting updates
 * - Backup and restore functionality
 * - Import/export of configuration files
 * - Default value management and fallback handling
 *
 * @author Space Explorer Development Team
 */
public class SettingsManager {

    // Settings Storage and Organization
    private final Map<String, SettingCategory> categories;
    private final Map<String, Object> settingsValues;
    private final Map<String, SettingMetadata> settingsMetadata;
    private final LoadingQueue loadingQueue;

    // Configuration Files and Paths
    private final Path configDirectory;
    private final Path mainConfigFile;
    private final Path userConfigFile;
    private final Path defaultConfigFile;

    // Profile Management
    private String currentProfile;
    private final Map<String, Map<String, Object>> profiles;
    private final List<String> profilePresets;

    // Settings Change Management
    private final Map<String, List<SettingsChangeListener>> changeListeners;
    private final ExecutorService changeExecutor;
    private final AtomicBoolean hotReloadEnabled;

    // Performance and Caching
    private final Map<String, Object> settingsCache;
    private final long lastModifiedTime;
    private final boolean enableCaching;

    // Settings Categories
    public enum SettingType {
        BOOLEAN("Boolean", "true/false value"),
        INTEGER("Integer", "whole number value"),
        FLOAT("Float", "decimal number value"),
        STRING("String", "text value"),
        ENUM("Enum", "choice from predefined options"),
        COLOR("Color", "RGB color value"),
        KEYBINDING("KeyBinding", "keyboard/mouse binding"),
        PERCENTAGE("Percentage", "0-100 percentage value"),
        RESOLUTION("Resolution", "screen resolution"),
        AUDIO_LEVEL("AudioLevel", "audio volume level");

        public final String displayName;
        public final String description;

        SettingType(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }
    }

    public enum SettingScope {
        GLOBAL("Global", "applies to all users and profiles"),
        USER("User", "applies to current user"),
        PROFILE("Profile", "applies to current profile"),
        TEMPORARY("Temporary", "runtime only, not saved");

        public final String displayName;
        public final String description;

        SettingScope(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }
    }

    // Constructors
    public SettingsManager() {
        this(null);
    }

    public SettingsManager(GameConfig config) {
        // Initialize core components
        this.categories = new ConcurrentHashMap<>();
        this.settingsValues = new ConcurrentHashMap<>();
        this.settingsMetadata = new ConcurrentHashMap<>();
        this.changeListeners = new ConcurrentHashMap<>();
        this.profiles = new ConcurrentHashMap<>();
        this.profilePresets = new ArrayList<>();
        this.settingsCache = new ConcurrentHashMap<>();
        this.loadingQueue = new LoadingQueue();
        this.changeExecutor = Executors.newFixedThreadPool(2);
        this.hotReloadEnabled = new AtomicBoolean(true);
        this.enableCaching = true;

        // Setup configuration directory and files
        this.configDirectory = setupConfigDirectory();
        this.mainConfigFile = configDirectory.resolve("settings.json");
        this.userConfigFile = configDirectory.resolve("user_settings.json");
        this.defaultConfigFile = configDirectory.resolve("defaults.json");

        // Initialize settings categories
        initializeCategories();

        // Load configuration
        loadConfiguration();

        // Start background tasks
        startBackgroundTasks();

        System.out.println("SettingsManager initialized successfully");
    }

    /**
     * Setup the configuration directory and ensure it exists.
     */
    private Path setupConfigDirectory() {
        try {
            String userHome = System.getProperty("user.home");
            Path configDir = Paths.get(userHome, ".spacegame", "config");

            // Create directory structure
            Files.createDirectories(configDir);

            // Ensure write access
            if (!Files.isWritable(configDir)) {
                throw new SecurityException("Configuration directory is not writable: " + configDir);
            }

            return configDir;
        } catch (Exception e) {
            System.err.println("Failed to setup configuration directory: " + e.getMessage());
            // Fallback to current directory
            return Paths.get("config");
        }
    }

    /**
     * Initialize default settings categories.
     */
    private void initializeCategories() {
        // Graphics Settings
        addCategory("graphics", "Graphics", "Display and rendering settings");
        addSetting("graphics", "resolution", SettingType.RESOLUTION, SettingScope.USER, "1920x1080");
        addSetting("graphics", "fullscreen", SettingType.BOOLEAN, SettingScope.USER, false);
        addSetting("graphics", "vsync", SettingType.BOOLEAN, SettingScope.USER, true);
        addSetting("graphics", "target_fps", SettingType.INTEGER, SettingScope.USER, 60);
        addSetting("graphics", "msaa_samples", SettingType.ENUM, SettingScope.USER, "4x");
        addSetting("graphics", "texture_quality", SettingType.ENUM, SettingScope.USER, "High");
        addSetting("graphics", "shadow_quality", SettingType.ENUM, SettingScope.USER, "Medium");
        addSetting("graphics", "bloom_enabled", SettingType.BOOLEAN, SettingScope.USER, true);
        addSetting("graphics", "debug_context", SettingType.BOOLEAN, SettingScope.GLOBAL, false);

        // Audio Settings
        addCategory("audio", "Audio", "Sound and music settings");
        addSetting("audio", "master_volume", SettingType.AUDIO_LEVEL, SettingScope.USER, 1.0f);
        addSetting("audio", "music_volume", SettingType.AUDIO_LEVEL, SettingScope.USER, 0.8f);
        addSetting("audio", "effects_volume", SettingType.AUDIO_LEVEL, SettingScope.USER, 1.0f);
        addSetting("audio", "ambient_volume", SettingType.AUDIO_LEVEL, SettingScope.USER, 0.6f);
        addSetting("audio", "voice_volume", SettingType.AUDIO_LEVEL, SettingScope.USER, 0.9f);
        addSetting("audio", "mute_all", SettingType.BOOLEAN, SettingScope.USER, false);
        addSetting("audio", "audio_device", SettingType.STRING, SettingScope.USER, "default");

        // Controls Settings
        addCategory("controls", "Controls", "Input and control settings");
        addSetting("controls", "mouse_sensitivity", SettingType.FLOAT, SettingScope.USER, 1.0f);
        addSetting("controls", "invert_mouse_y", SettingType.BOOLEAN, SettingScope.USER, false);
        addSetting("controls", "enable_mouse_look", SettingType.BOOLEAN, SettingScope.USER, true);
        addSetting("controls", "cursor_locked", SettingType.BOOLEAN, SettingScope.USER, true);
        addSetting("controls", "gamepad_enabled", SettingType.BOOLEAN, SettingScope.USER, true);
        addSetting("controls", "gamepad_deadzone", SettingType.FLOAT, SettingScope.USER, 0.1f);

        // Gameplay Settings
        addCategory("gameplay", "Gameplay", "Game mechanics and behavior");
        addSetting("gameplay", "difficulty", SettingType.ENUM, SettingScope.USER, "Normal");
        addSetting("gameplay", "auto_save", SettingType.BOOLEAN, SettingScope.USER, true);
        addSetting("gameplay", "auto_save_interval", SettingType.INTEGER, SettingScope.USER, 300);
        addSetting("gameplay", "show_tutorial", SettingType.BOOLEAN, SettingScope.USER, true);
        addSetting("gameplay", "enable_cheats", SettingType.BOOLEAN, SettingScope.GLOBAL, false);
        addSetting("gameplay", "time_scale", SettingType.FLOAT, SettingScope.GLOBAL, 1.0f);

        // UI Settings
        addCategory("ui", "User Interface", "Interface and HUD settings");
        addSetting("ui", "show_fps", SettingType.BOOLEAN, SettingScope.USER, true);
        addSetting("ui", "show_coordinates", SettingType.BOOLEAN, SettingScope.USER, false);
        addSetting("ui", "theme", SettingType.ENUM, SettingScope.USER, "Dark");
        addSetting("ui", "font_size", SettingType.INTEGER, SettingScope.USER, 12);
        addSetting("ui", "language", SettingType.STRING, SettingScope.USER, "English");

        // Network Settings
        addCategory("network", "Network", "Online and multiplayer settings");
        addSetting("network", "online_enabled", SettingType.BOOLEAN, SettingScope.USER, true);
        addSetting("network", "auto_updates", SettingType.BOOLEAN, SettingScope.USER, true);
        addSetting("network", "server_region", SettingType.ENUM, SettingScope.USER, "Auto");
        addSetting("network", "bandwidth_limit", SettingType.INTEGER, SettingScope.USER, 0);
    }

    /**
     * Add a settings category.
     */
    public void addCategory(String key, String displayName, String description) {
        categories.put(key, new SettingCategory(key, displayName, description));
    }

    /**
     * Add a setting definition.
     */
    public void addSetting(String category, String key, SettingType type, SettingScope scope, Object defaultValue) {
        String settingKey = category + "." + key;
        SettingMetadata metadata = new SettingMetadata(settingKey, type, scope, defaultValue);
        settingsMetadata.put(settingKey, metadata);
        settingsValues.put(settingKey, defaultValue);
    }

    /**
     * Get a setting value with type safety.
     */
    @SuppressWarnings("unchecked")
    public <T> T getSetting(String category, String key, Class<T> type) {
        String settingKey = category + "." + key;
        Object value = settingsValues.get(settingKey);

        if (value == null) {
            SettingMetadata metadata = settingsMetadata.get(settingKey);
            if (metadata != null) {
                value = metadata.defaultValue;
            }
        }

        if (value == null) {
            return null;
        }

        // Type checking and conversion
        if (type.isInstance(value)) {
            return (T) value;
        }

        // Try to convert string representations
        if (value instanceof String) {
            return convertFromString((String) value, type);
        }

        return null;
    }

    /**
     * Get a setting value as String.
     */
    public String getString(String category, String key) {
        return getSetting(category, key, String.class);
    }

    /**
     * Get a setting value as Integer.
     */
    public Integer getInteger(String category, String key) {
        return getSetting(category, key, Integer.class);
    }

    /**
     * Get a setting value as Float.
     */
    public Float getFloat(String category, String key) {
        return getSetting(category, key, Float.class);
    }

    /**
     * Get a setting value as Boolean.
     */
    public Boolean getBoolean(String category, String key) {
        return getSetting(category, key, Boolean.class);
    }

    /**
     * Get a setting value with default fallback.
     */
    @SuppressWarnings("unchecked")
    public <T> T getSetting(String category, String key, Class<T> type, T defaultValue) {
        T value = getSetting(category, key, type);
        return value != null ? value : defaultValue;
    }

    /**
     * Set a setting value with validation.
     */
    public boolean setSetting(String category, String key, Object value) {
        String settingKey = category + "." + key;
        SettingMetadata metadata = settingsMetadata.get(settingKey);

        if (metadata == null) {
            System.err.println("Unknown setting: " + settingKey);
            return false;
        }

        // Validate the value
        if (!validateSettingValue(metadata, value)) {
            System.err.println("Invalid value for setting " + settingKey + ": " + value);
            return false;
        }

        // Convert if necessary
        Object convertedValue = convertValue(metadata.type, value);
        if (convertedValue == null) {
            return false;
        }

        // Store the old value for change notification
        Object oldValue = settingsValues.get(settingKey);
        settingsValues.put(settingKey, convertedValue);

        // Invalidate cache if enabled
        if (enableCaching) {
            settingsCache.remove(settingKey);
        }

        // Notify listeners
        notifySettingChanged(settingKey, oldValue, convertedValue);

        return true;
    }

    /**
     * Validate a setting value against its metadata.
     */
    private boolean validateSettingValue(SettingMetadata metadata, Object value) {
        if (value == null) {
            return metadata.allowNull;
        }

        // Type validation
        switch (metadata.type) {
            case BOOLEAN:
                return value instanceof Boolean;
            case INTEGER:
                if (value instanceof Integer) return true;
                if (value instanceof String) {
                    try {
                        Integer.parseInt((String) value);
                        return true;
                    } catch (NumberFormatException e) {
                        return false;
                    }
                }
                return false;
            case FLOAT:
                if (value instanceof Float) return true;
                if (value instanceof String) {
                    try {
                        Float.parseFloat((String) value);
                        return true;
                    } catch (NumberFormatException e) {
                        return false;
                    }
                }
                return false;
            case STRING:
                return value instanceof String;
            case ENUM:
                return metadata.allowedValues != null && metadata.allowedValues.contains(value.toString());
            default:
                return true; // Basic validation for other types
        }
    }

    /**
     * Convert a value to the correct type.
     */
    private Object convertValue(SettingType type, Object value) {
        if (value == null) return null;

        try {
            switch (type) {
                case BOOLEAN:
                    if (value instanceof Boolean) return value;
                    if (value instanceof String) return Boolean.parseBoolean((String) value);
                    break;
                case INTEGER:
                    if (value instanceof Integer) return value;
                    if (value instanceof String) return Integer.parseInt((String) value);
                    if (value instanceof Float) return ((Float) value).intValue();
                    break;
                case FLOAT:
                    if (value instanceof Float) return value;
                    if (value instanceof String) return Float.parseFloat((String) value);
                    if (value instanceof Integer) return ((Integer) value).floatValue();
                    break;
                case STRING:
                    return value.toString();
                case ENUM:
                    return value.toString();
            }
        } catch (Exception e) {
            System.err.println("Failed to convert value: " + value + " to type: " + type);
            return null;
        }

        return value;
    }

    /**
     * Convert from string representation to target type.
     */
    @SuppressWarnings("unchecked")
    private <T> T convertFromString(String stringValue, Class<T> type) {
        try {
            if (type == String.class) return (T) stringValue;
            if (type == Integer.class) return (T) Integer.valueOf(Integer.parseInt(stringValue));
            if (type == Float.class) return (T) Float.valueOf(Float.parseFloat(stringValue));
            if (type == Boolean.class) return (T) Boolean.valueOf(Boolean.parseBoolean(stringValue));
        } catch (NumberFormatException e) {
            return null;
        }
        return null;
    }

    /**
     * Load configuration from files.
     */
    public void loadConfiguration() {
        try {
            // Load default values first
            loadDefaults();

            // Load main configuration
            if (Files.exists(mainConfigFile)) {
                loadFromFile(mainConfigFile);
            }

            // Load user-specific configuration
            if (Files.exists(userConfigFile)) {
                loadFromFile(userConfigFile);
            }

            System.out.println("Configuration loaded successfully");
        } catch (Exception e) {
            System.err.println("Failed to load configuration: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Load default setting values.
     */
    private void loadDefaults() {
        for (SettingMetadata metadata : settingsMetadata.values()) {
            if (metadata.scope == SettingScope.GLOBAL || metadata.scope == SettingScope.USER) {
                settingsValues.put(metadata.key, metadata.defaultValue);
            }
        }
    }

    /**
     * Load settings from a configuration file.
     */
    private void loadFromFile(Path file) {
        try {
            String content = new String(Files.readAllBytes(file));

            // Simple JSON-like parsing (in a real implementation, use a proper JSON library)
            parseConfigurationContent(content);

        } catch (Exception e) {
            System.err.println("Failed to load configuration from: " + file);
            e.printStackTrace();
        }
    }

    /**
     * Parse configuration content from string.
     */
    private void parseConfigurationContent(String content) {
        // This is a simplified parser - in production, use JSON library
        String[] lines = content.split("\n");

        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;

            int equalsIndex = line.indexOf('=');
            if (equalsIndex > 0) {
                String key = line.substring(0, equalsIndex).trim();
                String value = line.substring(equalsIndex + 1).trim();

                // Remove quotes if present
                if (value.startsWith("\"") && value.endsWith("\"")) {
                    value = value.substring(1, value.length() - 1);
                }

                SettingMetadata metadata = settingsMetadata.get(key);
                if (metadata != null) {
                    Object convertedValue = convertValue(metadata.type, value);
                    if (convertedValue != null) {
                        settingsValues.put(key, convertedValue);
                    }
                }
            }
        }
    }

    /**
     * Save current configuration to files.
     */
    public void saveConfiguration() {
        try {
            // Save main configuration
            saveToFile(mainConfigFile, SettingScope.GLOBAL, SettingScope.USER);

            // Save user-specific configuration
            saveToFile(userConfigFile, SettingScope.USER);

            System.out.println("Configuration saved successfully");
        } catch (Exception e) {
            System.err.println("Failed to save configuration: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Save settings to a file with scope filtering.
     */
    private void saveToFile(Path file, SettingScope... allowedScopes) {
        try {
            StringBuilder content = new StringBuilder();
            content.append("# SpaceGame Configuration File\n");
            content.append("# Generated automatically - do not edit manually\n\n");

            for (Map.Entry<String, Object> entry : settingsValues.entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();

                SettingMetadata metadata = settingsMetadata.get(key);
                if (metadata == null) continue;

                // Check if this setting should be saved to this file
                boolean shouldSave = false;
                for (SettingScope scope : allowedScopes) {
                    if (metadata.scope == scope) {
                        shouldSave = true;
                        break;
                    }
                }

                if (!shouldSave) continue;

                // Format the value
                String valueStr;
                if (value instanceof String) {
                    valueStr = "\"" + value + "\"";
                } else {
                    valueStr = value.toString();
                }

                content.append(key).append(" = ").append(valueStr).append("\n");
            }

            // Write to file
            Files.write(file, content.toString().getBytes());

        } catch (Exception e) {
            System.err.println("Failed to save configuration to: " + file);
            e.printStackTrace();
        }
    }

    /**
     * Add a listener for setting changes.
     */
    public void addSettingsChangeListener(String settingKey, SettingsChangeListener listener) {
        changeListeners.computeIfAbsent(settingKey, k -> new ArrayList<>()).add(listener);
    }

    /**
     * Remove a settings change listener.
     */
    public void removeSettingsChangeListener(String settingKey, SettingsChangeListener listener) {
        List<SettingsChangeListener> listeners = changeListeners.get(settingKey);
        if (listeners != null) {
            listeners.remove(listener);
        }
    }

    /**
     * Notify listeners of a setting change.
     */
    private void notifySettingChanged(String key, Object oldValue, Object newValue) {
        List<SettingsChangeListener> listeners = changeListeners.get(key);
        if (listeners != null) {
            for (SettingsChangeListener listener : listeners) {
                changeExecutor.submit(() -> {
                    try {
                        listener.onSettingChanged(key, oldValue, newValue);
                    } catch (Exception e) {
                        System.err.println("Error in settings change listener: " + e.getMessage());
                    }
                });
            }
        }
    }

    /**
     * Start background maintenance tasks.
     */
    private void startBackgroundTasks() {
        // Auto-save timer
        // In a real implementation, this would schedule periodic saves
    }

    /**
     * Check for configuration file changes and reload if needed.
     */
    public void checkForChanges() {
        if (!hotReloadEnabled.get()) return;

        try {
            long currentModified = Files.getLastModifiedTime(mainConfigFile).toMillis();
            if (currentModified > lastModifiedTime) {
                System.out.println("Configuration file changed, reloading...");
                loadConfiguration();
            }
        } catch (Exception e) {
            // Ignore errors in change checking
        }
    }

    /**
     * Get all settings in a category.
     */
    public Map<String, Object> getCategorySettings(String category) {
        Map<String, Object> categorySettings = new HashMap<>();

        for (Map.Entry<String, Object> entry : settingsValues.entrySet()) {
            if (entry.getKey().startsWith(category + ".")) {
                String key = entry.getKey().substring(category.length() + 1);
                categorySettings.put(key, entry.getValue());
            }
        }

        return categorySettings;
    }

    /**
     * Reset all settings to defaults.
     */
    public void resetToDefaults() {
        for (SettingMetadata metadata : settingsMetadata.values()) {
            if (metadata.scope == SettingScope.GLOBAL || metadata.scope == SettingScope.USER) {
                settingsValues.put(metadata.key, metadata.defaultValue);
            }
        }
        saveConfiguration();
    }

    /**
     * Get setting metadata.
     */
    public SettingMetadata getSettingMetadata(String category, String key) {
        return settingsMetadata.get(category + "." + key);
    }

    /**
     * Get all available categories.
     */
    public Collection<SettingCategory> getCategories() {
        return categories.values();
    }

    /**
     * Enable or disable hot-reloading of settings.
     */
    public void setHotReloadEnabled(boolean enabled) {
        this.hotReloadEnabled.set(enabled);
    }

    /**
     * Clean up resources.
     */
    public void cleanup() {
        saveConfiguration();
        changeExecutor.shutdown();
        loadingQueue.shutdown();
    }

    // Inner classes and data structures

    /**
     * Represents a settings category.
     */
    public static class SettingCategory {
        public final String key;
        public final String displayName;
        public final String description;

        public SettingCategory(String key, String displayName, String description) {
            this.key = key;
            this.displayName = displayName;
            this.description = description;
        }
    }

    /**
     * Metadata for a setting.
     */
    public static class SettingMetadata {
        public final String key;
        public final SettingType type;
        public final SettingScope scope;
        public final Object defaultValue;
        public final List<String> allowedValues;
        public final boolean allowNull;

        public SettingMetadata(String key, SettingType type, SettingScope scope, Object defaultValue) {
            this.key = key;
            this.type = type;
            this.scope = scope;
            this.defaultValue = defaultValue;
            this.allowedValues = null; // Can be set for ENUM types
            this.allowNull = false;
        }

        public SettingMetadata(String key, SettingType type, SettingScope scope, Object defaultValue,
                             List<String> allowedValues, boolean allowNull) {
            this.key = key;
            this.type = type;
            this.scope = scope;
            this.defaultValue = defaultValue;
            this.allowedValues = allowedValues;
            this.allowNull = allowNull;
        }
    }

    /**
     * Interface for listening to setting changes.
     */
    public interface SettingsChangeListener {
        void onSettingChanged(String settingKey, Object oldValue, Object newValue);
    }

    /**
     * Loading queue for asynchronous configuration loading.
     */
    private static class LoadingQueue {
        // Placeholder for async loading implementation
        public void shutdown() {
            // Clean up resources
        }
    }
}
