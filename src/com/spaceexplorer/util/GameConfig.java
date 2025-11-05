package com.spaceexplorer.util;

import java.io.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Comprehensive configuration management system for the space game.
 * Handles all game settings, preferences, and parameters with support for
 * multiple configuration files, categories, validation, and real-time changes.
 * Provides a centralized system for managing all game configuration data.
 *
 * @author Space Explorer Development Team
 */
public class GameConfig {

    // Configuration categories
    public enum Category {
        GRAPHICS("graphics"),
        AUDIO("audio"),
        GAMEPLAY("gameplay"),
        PHYSICS("physics"),
        CONTROLS("controls"),
        NETWORK("network"),
        UI("ui"),
        PERFORMANCE("performance"),
        SAVE_GAME("save_game"),
        MODS("mods"),
        SYSTEM("system");

        public final String key;
        Category(String key) {
            this.key = key;
        }
    }

    // Configuration entry with type information
    public static class ConfigEntry {
        private final String key;
        private final Category category;
        private final Object value;
        private final Object defaultValue;
        private final String description;
        private final Class<?> type;
        private final boolean requiresRestart;
        private final List<String> validValues;

        public ConfigEntry(String key, Category category, Object value, Object defaultValue,
                          String description, Class<?> type, boolean requiresRestart, String... validValues) {
            this.key = key;
            this.category = category;
            this.value = value;
            this.defaultValue = defaultValue;
            this.description = description;
            this.type = type;
            this.requiresRestart = requiresRestart;
            this.validValues = validValues.length > 0 ? Arrays.asList(validValues) : null;
        }

        // Getters
        public String getKey() { return key; }
        public Category getCategory() { return category; }
        public Object getValue() { return value; }
        public Object getDefaultValue() { return defaultValue; }
        public String getDescription() { return description; }
        public Class<?> getType() { return type; }
        public boolean requiresRestart() { return requiresRestart; }
        public List<String> getValidValues() { return validValues; }

        // Value casting with validation
        @SuppressWarnings("unchecked")
        public <T> T getValueAs(Class<T> expectedType) {
            if (expectedType.isInstance(value)) {
                return (T) value;
            }
            try {
                if (expectedType == String.class) {
                    return (T) String.valueOf(value);
                } else if (expectedType == Integer.class) {
                    return (T) Integer.valueOf(value.toString());
                } else if (expectedType == Float.class) {
                    return (T) Float.valueOf(value.toString());
                } else if (expectedType == Boolean.class) {
                    return (T) Boolean.valueOf(value.toString());
                } else if (expectedType == Double.class) {
                    return (T) Double.valueOf(value.toString());
                }
            } catch (NumberFormatException e) {
                throw new ClassCastException("Cannot convert " + value + " to " + expectedType.getSimpleName());
            }
            throw new ClassCastException("Unsupported type conversion to " + expectedType.getSimpleName());
        }

        public boolean isValid() {
            if (validValues == null) return true;
            return validValues.contains(value.toString());
        }
    }

    // Configuration change listener
    public interface ConfigChangeListener {
        void onConfigChanged(String key, Object oldValue, Object newValue, boolean requiresRestart);
    }

    // Main configuration data
    private final Map<String, ConfigEntry> configMap;
    private final Map<Category, Map<String, ConfigEntry>> categorizedConfig;
    private final List<ConfigChangeListener> listeners;
    private final Properties properties;
    private final String configFilePath;
    private boolean dirty;

    // Default configurations for each category
    private static final Map<Category, Map<String, ConfigEntry>> DEFAULT_CONFIGS = new HashMap<>();

    static {
        initializeDefaultConfigs();
    }

    private static void initializeDefaultConfigs() {
        // Graphics configuration
        Map<String, ConfigEntry> graphics = new HashMap<>();
        graphics.put("screen_width", new ConfigEntry("screen_width", Category.GRAPHICS, 1920, 1920,
                "Screen width in pixels", Integer.class, false, "800", "1024", "1280", "1366", "1440", "1600", "1920", "2560", "3840"));
        graphics.put("screen_height", new ConfigEntry("screen_height", Category.GRAPHICS, 1080, 1080,
                "Screen height in pixels", Integer.class, false, "600", "720", "768", "900", "1080", "1440", "1600", "2160"));
        graphics.put("fullscreen", new ConfigEntry("fullscreen", Category.GRAPHICS, false, false,
                "Enable fullscreen mode", Boolean.class, true, "true", "false"));
        graphics.put("vsync", new ConfigEntry("vsync", Category.GRAPHICS, true, true,
                "Enable vertical synchronization", Boolean.class, true, "true", "false"));
        graphics.put("anti_aliasing", new ConfigEntry("anti_aliasing", Category.GRAPHICS, 4, 2,
                "Anti-aliasing level (0, 2, 4, 8)", Integer.class, false, "0", "2", "4", "8"));
        graphics.put("anisotropic_filtering", new ConfigEntry("anisotropic_filtering", Category.GRAPHICS, 16, 16,
                "Anisotropic filtering level (0, 2, 4, 8, 16)", Integer.class, false, "0", "2", "4", "8", "16"));
        graphics.put("shadow_quality", new ConfigEntry("shadow_quality", Category.GRAPHICS, "high", "medium",
                "Shadow rendering quality", String.class, false, "low", "medium", "high", "ultra"));
        graphics.put("texture_quality", new ConfigEntry("texture_quality", Category.GRAPHICS, "high", "medium",
                "Texture quality level", String.class, false, "low", "medium", "high", "ultra"));
        graphics.put("post_processing", new ConfigEntry("post_processing", Category.GRAPHICS, true, true,
                "Enable post-processing effects", Boolean.class, false, "true", "false"));
        graphics.put("bloom", new ConfigEntry("bloom", Category.GRAPHICS, true, true,
                "Enable bloom effect", Boolean.class, false, "true", "false"));
        graphics.put("motion_blur", new ConfigEntry("motion_blur", Category.GRAPHICS, false, false,
                "Enable motion blur effect", Boolean.class, false, "true", "false"));
        DEFAULT_CONFIGS.put(Category.GRAPHICS, graphics);

        // Audio configuration
        Map<String, ConfigEntry> audio = new HashMap<>();
        audio.put("master_volume", new ConfigEntry("master_volume", Category.AUDIO, 0.8, 0.8,
                "Master volume level (0.0 - 1.0)", Float.class, false));
        audio.put("music_volume", new ConfigEntry("music_volume", Category.AUDIO, 0.6, 0.6,
                "Music volume level (0.0 - 1.0)", Float.class, false));
        audio.put("sfx_volume", new ConfigEntry("sfx_volume", Category.AUDIO, 0.8, 0.8,
                "Sound effects volume level (0.0 - 1.0)", Float.class, false));
        audio.put("voice_volume", new ConfigEntry("voice_volume", Category.AUDIO, 0.9, 0.9,
                "Voice volume level (0.0 - 1.0)", Float.class, false));
        audio.put("ui_volume", new ConfigEntry("ui_volume", Category.AUDIO, 0.7, 0.7,
                "UI sound volume level (0.0 - 1.0)", Float.class, false));
        audio.put("3d_audio", new ConfigEntry("3d_audio", Category.AUDIO, true, true,
                "Enable 3D positional audio", Boolean.class, true, "true", "false"));
        audio.put("audio_device", new ConfigEntry("audio_device", Category.AUDIO, "default", "default",
                "Audio output device name", String.class, true));
        audio.put("audio_quality", new ConfigEntry("audio_quality", Category.AUDIO, "high", "high",
                "Audio quality level", String.class, true, "low", "medium", "high"));
        DEFAULT_CONFIGS.put(Category.AUDIO, audio);

        // Gameplay configuration
        Map<String, ConfigEntry> gameplay = new HashMap<>();
        gameplay.put("difficulty", new ConfigEntry("difficulty", Category.GAMEPLAY, "normal", "normal",
                "Game difficulty level", String.class, false, "easy", "normal", "hard", "expert"));
        gameplay.put("auto_save", new ConfigEntry("auto_save", Category.GAMEPLAY, true, true,
                "Enable automatic saving", Boolean.class, false, "true", "false"));
        gameplay.put("auto_save_interval", new ConfigEntry("auto_save_interval", Category.GAMEPLAY, 300, 300,
                "Auto-save interval in seconds", Integer.class, false));
        gameplay.put("max_save_games", new ConfigEntry("max_save_games", Category.GAMEPLAY, 10, 10,
                "Maximum number of save games to keep", Integer.class, false, "5", "10", "15", "20"));
        gameplay.put("difficulty_scaling", new ConfigEntry("difficulty_scaling", Category.GAMEPLAY, true, true,
                "Enable dynamic difficulty scaling", Boolean.class, false, "true", "false"));
        gameplay.put("permadeath", new ConfigEntry("permadeath", Category.GAMEPLAY, false, false,
                "Enable permanent death mode", Boolean.class, false, "true", "false"));
        gameplay.put("time_acceleration", new ConfigEntry("time_acceleration", Category.GAMEPLAY, 10, 1,
                "Time acceleration factor when away from game", Float.class, false));
        gameplay.put("tutorial_enabled", new ConfigEntry("tutorial_enabled", Category.GAMEPLAY, true, true,
                "Enable tutorial system", Boolean.class, false, "true", "false"));
        DEFAULT_CONFIGS.put(Category.GAMEPLAY, gameplay);

        // Physics configuration
        Map<String, ConfigEntry> physics = new HashMap<>();
        physics.put("physics_timestep", new ConfigEntry("physics_timestep", Category.PHYSICS, 1/60f, 1/60f,
                "Physics simulation timestep (seconds)", Float.class, false));
        physics.put("max_physics_steps", new ConfigEntry("max_physics_steps", Category.PHYSICS, 5, 5,
                "Maximum physics steps per frame", Integer.class, false, "1", "3", "5", "10"));
        physics.put("gravity_enabled", new ConfigEntry("gravity_enabled", Category.PHYSICS, true, true,
                "Enable gravitational physics", Boolean.class, false, "true", "false"));
        physics.put("collision_detection", new ConfigEntry("collision_detection", Category.PHYSICS, true, true,
                "Enable collision detection", Boolean.class, false, "true", "false"));
        physics.put("advanced_physics", new ConfigEntry("advanced_physics", Category.PHYSICS, true, true,
                "Enable advanced physics simulation", Boolean.class, false, "true", "false"));
        physics.put("orbital_mechanics", new ConfigEntry("orbital_mechanics", Category.PHYSICS, true, true,
                "Enable realistic orbital mechanics", Boolean.class, false, "true", "false"));
        physics.put("atmospheric_physics", new ConfigEntry("atmospheric_physics", Category.PHYSICS, true, true,
                "Enable atmospheric physics simulation", Boolean.class, false, "true", "false"));
        DEFAULT_CONFIGS.put(Category.PHYSICS, physics);

        // Controls configuration
        Map<String, ConfigEntry> controls = new HashMap<>();
        controls.put("mouse_sensitivity", new ConfigEntry("mouse_sensitivity", Category.CONTROLS, 1.0, 1.0,
                "Mouse sensitivity multiplier", Float.class, false));
        controls.put("invert_y_axis", new ConfigEntry("invert_y_axis", Category.CONTROLS, false, false,
                "Invert Y-axis for mouse look", Boolean.class, false, "true", "false"));
        controls.put("keybindings", new ConfigEntry("keybindings", Category.CONTROLS, "default", "default",
                "Keybinding preset", String.class, false, "default", "fps", "flight", "custom"));
        controls.put("controller_enabled", new ConfigEntry("controller_enabled", Category.CONTROLS, true, true,
                "Enable gamepad/controller support", Boolean.class, false, "true", "false"));
        controls.put("controller_sensitivity", new ConfigEntry("controller_sensitivity", Category.CONTROLS, 1.0, 1.0,
                "Controller sensitivity", Float.class, false));
        controls.put("dead_zone", new ConfigEntry("dead_zone", Category.CONTROLS, 0.1, 0.1,
                "Controller dead zone (0.0 - 0.5)", Float.class, false));
        controls.put("vibration_enabled", new ConfigEntry("vibration_enabled", Category.CONTROLS, true, true,
                "Enable controller vibration", Boolean.class, false, "true", "false"));
        DEFAULT_CONFIGS.put(Category.CONTROLS, controls);

        // Network configuration
        Map<String, ConfigEntry> network = new HashMap<>();
        network.put("max_players", new ConfigEntry("max_players", Category.NETWORK, 64, 64,
                "Maximum number of players in multiplayer", Integer.class, true, "8", "16", "32", "64", "128"));
        network.put("server_region", new ConfigEntry("server_region", Category.NETWORK, "auto", "auto",
                "Preferred server region", String.class, true, "auto", "na", "eu", "asia", "sa", "africa", "oceania"));
        network.put("network_quality", new ConfigEntry("network_quality", Category.NETWORK, "high", "high",
                "Network quality level", String.class, false, "low", "medium", "high"));
        network.put("voice_chat", new ConfigEntry("voice_chat", Category.NETWORK, true, true,
                "Enable voice chat", Boolean.class, false, "true", "false"));
        network.put("allow_friends", new ConfigEntry("allow_friends", Category.NETWORK, true, true,
                "Allow friend invitations", Boolean.class, false, "true", "false"));
        DEFAULT_CONFIGS.put(Category.NETWORK, network);

        // UI configuration
        Map<String, ConfigEntry> ui = new HashMap<>();
        ui.put("ui_scale", new ConfigEntry("ui_scale", Category.UI, 1.0, 1.0,
                "UI scaling factor", Float.class, false, "0.5", "0.75", "1.0", "1.25", "1.5", "2.0"));
        ui.put("show_fps", new ConfigEntry("show_fps", Category.UI, false, false,
                "Show frames per second counter", Boolean.class, false, "true", "false"));
        ui.put("show_coords", new ConfigEntry("show_coords", Category.UI, false, false,
                "Show coordinates display", Boolean.class, false, "true", "false"));
        ui.put("show_orbital_info", new ConfigEntry("show_orbital_info", Category.UI, true, true,
                "Show orbital mechanics information", Boolean.class, false, "true", "false"));
        ui.put("compact_ui", new ConfigEntry("compact_ui", Category.UI, false, false,
                "Use compact UI layout", Boolean.class, false, "true", "false"));
        ui.put("language", new ConfigEntry("language", Category.UI, "en", "en",
                "Game language code", String.class, true));
        ui.put("theme", new ConfigEntry("theme", Category.UI, "space_dark", "space_dark",
                "UI theme", String.class, false, "space_dark", "space_light", "classic", "minimal"));
        DEFAULT_CONFIGS.put(Category.UI, ui);

        // Performance configuration
        Map<String, ConfigEntry> performance = new HashMap<>();
        performance.put("target_fps", new ConfigEntry("target_fps", Category.PERFORMANCE, 60, 60,
                "Target frames per second", Integer.class, false, "30", "45", "60", "120", "144"));
        performance.put("resolution_scale", new ConfigEntry("resolution_scale", Category.PERFORMANCE, 1.0, 1.0,
                "Render resolution scale (0.5 - 2.0)", Float.class, false));
        performance.put("view_distance", new ConfigEntry("view_distance", Category.PERFORMANCE, "high", "medium",
                "View distance setting", String.class, false, "low", "medium", "high", "ultra"));
        performance.put("lod_bias", new ConfigEntry("lod_bias", Category.PERFORMANCE, 1.0, 1.0,
                "Level-of-detail bias", Float.class, false));
        performance.put("particle_density", new ConfigEntry("particle_density", Category.PERFORMANCE, 1.0, 1.0,
                "Particle system density multiplier", Float.class, false));
        performance.put("multithreading", new ConfigEntry("multithreading", Category.PERFORMANCE, true, true,
                "Enable multi-threaded rendering and physics", Boolean.class, true, "true", "false"));
        performance.put("gpu_acceleration", new ConfigEntry("gpu_acceleration", Category.PERFORMANCE, true, true,
                "Enable GPU-accelerated computing", Boolean.class, true, "true", "false"));
        DEFAULT_CONFIGS.put(Category.PERFORMANCE, performance);

        // Additional categories with basic defaults
        DEFAULT_CONFIGS.put(Category.SAVE_GAME, new HashMap<>());
        DEFAULT_CONFIGS.put(Category.MODS, new HashMap<>());
        DEFAULT_CONFIGS.put(Category.SYSTEM, new HashMap<>());
    }

    // Constructors
    public GameConfig() {
        this("config/spacegame.properties");
    }

    public GameConfig(String configFilePath) {
        this.configFilePath = configFilePath;
        this.configMap = new ConcurrentHashMap<>();
        this.categorizedConfig = new HashMap<>();
        this.listeners = new ArrayList<>();
        this.properties = new Properties();
        this.dirty = false;

        initializeDefaults();
    }

    private void initializeDefaults() {
        // Copy default configurations
        for (Map.Entry<Category, Map<String, ConfigEntry>> categoryEntry : DEFAULT_CONFIGS.entrySet()) {
            Category category = categoryEntry.getKey();
            Map<String, ConfigEntry> configs = categoryEntry.getValue();
            Map<String, ConfigEntry> categoryConfig = new HashMap<>();

            for (Map.Entry<String, ConfigEntry> configEntry : configs.entrySet()) {
                ConfigEntry entry = configEntry.getValue();
                configMap.put(configEntry.getKey(), entry);
                categoryConfig.put(configEntry.getKey(), entry);
            }

            categorizedConfig.put(category, categoryConfig);
        }
    }

    // Configuration management methods
    public ConfigEntry getConfig(String key) {
        return configMap.get(key);
    }

    public <T> T getValue(String key, Class<T> type) {
        ConfigEntry entry = configMap.get(key);
        if (entry == null) {
            throw new IllegalArgumentException("Configuration key not found: " + key);
        }
        return entry.getValueAs(type);
    }

    public Object getValue(String key) {
        ConfigEntry entry = configMap.get(key);
        if (entry == null) {
            throw new IllegalArgumentException("Configuration key not found: " + key);
        }
        return entry.getValue();
    }

    public Object getDefaultValue(String key) {
        ConfigEntry entry = configMap.get(key);
        if (entry == null) {
            throw new IllegalArgumentException("Configuration key not found: " + key);
        }
        return entry.getDefaultValue();
    }

    public boolean setValue(String key, Object value) {
        return setValue(key, value, false);
    }

    public boolean setValue(String key, Object value, boolean force) {
        ConfigEntry entry = configMap.get(key);
        if (entry == null) {
            throw new IllegalArgumentException("Configuration key not found: " + key);
        }

        // Validate the new value
        if (!force && !isValidValue(value, entry)) {
            throw new IllegalArgumentException("Invalid value for key " + key + ": " + value);
        }

        Object oldValue = entry.value;

        // Create new entry with updated value
        ConfigEntry newEntry = new ConfigEntry(
            entry.key,
            entry.category,
            value,
            entry.defaultValue,
            entry.description,
            entry.type,
            entry.requiresRestart,
            entry.validValues != null ? entry.validValues.toArray(new String[0]) : null
        );

        configMap.put(key, newEntry);
        categorizedConfig.get(entry.category).put(key, newEntry);

        // Update properties
        properties.setProperty(key, value.toString());
        dirty = true;

        // Notify listeners
        notifyListeners(key, oldValue, value, entry.requiresRestart);

        return true;
    }

    private boolean isValidValue(Object value, ConfigEntry entry) {
        // Type validation
        if (!entry.type.isInstance(value)) {
            return false;
        }

        // Valid values validation
        if (entry.validValues != null && !entry.validValues.contains(value.toString())) {
            return false;
        }

        // Range validation for numeric types
        if (value instanceof Number) {
            Number num = (Number) value;
            if (entry.key.contains("volume")) {
                float val = num.floatValue();
                return val >= 0.0f && val <= 1.0f;
            } else if (entry.key.contains("width") || entry.key.contains("height")) {
                int val = num.intValue();
                return val >= 800 && val <= 7680;
            } else if (entry.key.contains("sensitivity")) {
                float val = num.floatValue();
                return val >= 0.1f && val <= 5.0f;
            }
        }

        return true;
    }

    // Configuration category methods
    public Map<String, ConfigEntry> getCategoryConfig(Category category) {
        return new HashMap<>(categorizedConfig.get(category));
    }

    public List<String> getKeysByCategory(Category category) {
        Map<String, ConfigEntry> categoryConfig = categorizedConfig.get(category);
        return categoryConfig != null ? new ArrayList<>(categoryConfig.keySet()) : new ArrayList<>();
    }

    public boolean hasCategory(Category category) {
        return categorizedConfig.containsKey(category) && !categorizedConfig.get(category).isEmpty();
    }

    // Listener management
    public void addChangeListener(ConfigChangeListener listener) {
        listeners.add(listener);
    }

    public void removeChangeListener(ConfigChangeListener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners(String key, Object oldValue, Object newValue, boolean requiresRestart) {
        for (ConfigChangeListener listener : listeners) {
            try {
                listener.onConfigChanged(key, oldValue, newValue, requiresRestart);
            } catch (Exception e) {
                Logger.warn("Config", "Error notifying config change listener: " + e.getMessage());
            }
        }
    }

    // File operations
    public void save() throws IOException {
        if (!dirty) {
            return;
        }

        File configFile = new File(configFilePath);
        File parentDir = configFile.getParentFile();

        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        try (FileOutputStream out = new FileOutputStream(configFile)) {
            properties.store(out, "Space Game Configuration - Generated by Space Explorer");
            dirty = false;
        }

        Logger.info("Config", "Configuration saved to: " + configFilePath);
    }

    public void load() throws IOException {
        File configFile = new File(configFilePath);

        if (!configFile.exists()) {
            // Save default configuration if file doesn't exist
            save();
            return;
        }

        try (FileInputStream in = new FileInputStream(configFile)) {
            properties.load(in);
        }

        // Update configuration entries with loaded values
        for (String key : properties.stringPropertyNames()) {
            String value = properties.getProperty(key);
            ConfigEntry entry = configMap.get(key);

            if (entry != null) {
                try {
                    Object parsedValue = parseValue(value, entry.type);
                    if (isValidValue(parsedValue, entry)) {
                        setValue(key, parsedValue, true);
                    }
                } catch (Exception e) {
                    Logger.warn("Config", "Failed to parse config value for " + key + ": " + e.getMessage());
                }
            }
        }

        Logger.info("Config", "Configuration loaded from: " + configFilePath);
    }

    private Object parseValue(String value, Class<?> type) {
        if (type == String.class) {
            return value;
        } else if (type == Integer.class) {
            return Integer.parseInt(value);
        } else if (type == Float.class) {
            return Float.parseFloat(value);
        } else if (type == Boolean.class) {
            return Boolean.parseBoolean(value);
        } else if (type == Double.class) {
            return Double.parseDouble(value);
        }
        throw new IllegalArgumentException("Unsupported config type: " + type.getSimpleName());
    }

    // Utility methods
    public boolean isDirty() {
        return dirty;
    }

    public void markDirty() {
        dirty = true;
    }

    public void resetToDefaults() {
        for (ConfigEntry entry : configMap.values()) {
            setValue(entry.key, entry.defaultValue);
        }
    }

    public void resetCategoryToDefaults(Category category) {
        Map<String, ConfigEntry> categoryConfig = categorizedConfig.get(category);
        if (categoryConfig != null) {
            for (ConfigEntry entry : categoryConfig.values()) {
                setValue(entry.key, entry.defaultValue);
            }
        }
    }

    public Map<String, Object> getAllValues() {
        Map<String, Object> values = new HashMap<>();
        for (Map.Entry<String, ConfigEntry> entry : configMap.entrySet()) {
            values.put(entry.getKey(), entry.getValue().getValue());
        }
        return values;
    }

    public void setMultipleValues(Map<String, Object> values) {
        for (Map.Entry<String, Object> entry : values.entrySet()) {
            try {
                setValue(entry.getKey(), entry.getValue());
            } catch (Exception e) {
                Logger.warn("Config", "Failed to set config value for " + entry.getKey() + ": " + e.getMessage());
            }
        }
    }

    // Config presets
    public void applyPreset(String presetName) {
        switch (presetName.toLowerCase()) {
            case "low":
                applyLowQualityPreset();
                break;
            case "medium":
                applyMediumQualityPreset();
                break;
            case "high":
                applyHighQualityPreset();
                break;
            case "ultra":
                applyUltraQualityPreset();
                break;
            case "fps":
                applyFPSOptimizedPreset();
                break;
            default:
                throw new IllegalArgumentException("Unknown config preset: " + presetName);
        }
    }

    private void applyLowQualityPreset() {
        setValue("texture_quality", "low");
        setValue("shadow_quality", "low");
        setValue("anti_aliasing", 0);
        setValue("anisotropic_filtering", 0);
        setValue("view_distance", "low");
        setValue("post_processing", false);
        setValue("bloom", false);
        setValue("particle_density", 0.5f);
        setValue("target_fps", 30);
        setValue("resolution_scale", 0.75f);
    }

    private void applyMediumQualityPreset() {
        setValue("texture_quality", "medium");
        setValue("shadow_quality", "medium");
        setValue("anti_aliasing", 2);
        setValue("anisotropic_filtering", 4);
        setValue("view_distance", "medium");
        setValue("post_processing", true);
        setValue("bloom", true);
        setValue("particle_density", 0.75f);
        setValue("target_fps", 60);
        setValue("resolution_scale", 1.0f);
    }

    private void applyHighQualityPreset() {
        setValue("texture_quality", "high");
        setValue("shadow_quality", "high");
        setValue("anti_aliasing", 4);
        setValue("anisotropic_filtering", 8);
        setValue("view_distance", "high");
        setValue("post_processing", true);
        setValue("bloom", true);
        setValue("particle_density", 1.0f);
        setValue("target_fps", 60);
        setValue("resolution_scale", 1.0f);
    }

    private void applyUltraQualityPreset() {
        setValue("texture_quality", "ultra");
        setValue("shadow_quality", "ultra");
        setValue("anti_aliasing", 8);
        setValue("anisotropic_filtering", 16);
        setValue("view_distance", "ultra");
        setValue("post_processing", true);
        setValue("bloom", true);
        setValue("particle_density", 1.5f);
        setValue("target_fps", 60);
        setValue("resolution_scale", 1.0f);
    }

    private void applyFPSOptimizedPreset() {
        setValue("texture_quality", "medium");
        setValue("shadow_quality", "low");
        setValue("anti_aliasing", 2);
        setValue("anisotropic_filtering", 2);
        setValue("view_distance", "medium");
        setValue("post_processing", false);
        setValue("bloom", false);
        setValue("particle_density", 0.5f);
        setValue("target_fps", 120);
        setValue("resolution_scale", 0.9f);
    }

    // String representation
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("GameConfig[\n");

        for (Category category : Category.values()) {
            Map<String, ConfigEntry> categoryConfig = categorizedConfig.get(category);
            if (categoryConfig != null && !categoryConfig.isEmpty()) {
                sb.append("  ").append(category.key).append(":\n");

                for (ConfigEntry entry : categoryConfig.values()) {
                    sb.append("    ").append(entry.key).append(" = ")
                      .append(entry.value).append(" (")
                      .append(entry.description).append(")\n");
                }
            }
        }

        sb.append("]");
        return sb.toString();
    }

    // Static utility methods
    public static GameConfig loadDefault() throws IOException {
        GameConfig config = new GameConfig();
        config.load();
        return config;
    }

    public static GameConfig createLowQuality() throws IOException {
        GameConfig config = new GameConfig();
        config.applyPreset("low");
        return config;
    }

    public static GameConfig createHighQuality() throws IOException {
        GameConfig config = new GameConfig();
        config.applyPreset("high");
        return config;
    }
}
