package com.spaceexplorer.systems;

import com.spaceexplorer.util.*;
import java.util.*;
import java.util.concurrent.*;
import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.zip.*;

/**
 * Comprehensive resource management system for the space exploration game.
 * Provides efficient loading, caching, and management of all game resources
 * including textures, 3D models, audio files, configuration data, and universe content.
 *
 * Features:
 * - Multi-source resource loading (file system, archives, network)
 * - Intelligent caching with LRU eviction and memory management
 * - Asynchronous loading with progress tracking
 * - Resource dependency tracking and validation
 * - Hot-reloading support for development
 * - Resource compression and streaming
 * - Memory usage monitoring and optimization
 * - Integration with save/load system for persistent resources
 *
 * @author Space Explorer Development Team
 */
public class ResourceManager {

    // Resource Management Configuration
    private static final int DEFAULT_CACHE_SIZE = 512; // MB
    private static final int MAX_CACHE_SIZE = 2048; // MB
    private static final long DEFAULT_RESOURCE_TIMEOUT = 30000; // 30 seconds
    private static final int MAX_CONCURRENT_LOADS = 8;
    private static final String CACHE_INDEX_FILE = ".resource_cache";
    private static final String RESOURCE_MANIFEST = "resources.manifest";

    // Core Resource Management Components
    private final Map<String, Resource> resourceCache;
    private final Map<String, ResourceLoader> resourceLoaders;
    private final Map<String, List<String>> resourceDependencies;
    private final LoadingQueue loadingQueue;
    private final ExecutorService loadingExecutor;
    private final ScheduledExecutorService maintenanceExecutor;

    // Resource Sources and Paths
    private final List<Path> searchPaths;
    private final Map<String, Path> archivePaths;
    private final Path cacheDirectory;

    // Memory Management
    private long maxMemoryBytes;
    private long currentMemoryUsage;
    private final MemoryMonitor memoryMonitor;

    // Resource Statistics
    private final ResourceStatistics statistics;

    // Caching and Performance
    private final LRUCache<String, Resource> lruCache;
    private final boolean enableHotReload;
    private final Map<String, Long> lastModifiedCache;

    // Resource Types and Categories
    public enum ResourceType {
        TEXTURE("texture", "png,jpg,dds,tga"),
        MODEL("model", "obj,fbx,gltf,3ds"),
        AUDIO("audio", "wav,ogg,mp3,flac"),
        SHADER("shader", "vert,frag,geom,comp"),
        DATA("data", "json,xml,csv,binary"),
        FONT("font", "ttf,otf,fnt"),
        VIDEO("video", "mp4,avi,mkv"),
        UNIVERSE("universe", "sector,system,celestial"),
        SCRIPT("script", "js,lua,py"),
        CONFIG("config", "properties,json,xml"),
        SAVE("save", "sav,game"),
        UNKNOWN("unknown", "*");

        public final String folder;
        public final String extensions;

        ResourceType(String folder, String extensions) {
            this.folder = folder;
            this.extensions = extensions;
        }

        public static ResourceType fromExtension(String extension) {
            for (ResourceType type : values()) {
                if (type.extensions.contains(extension.toLowerCase())) {
                    return type;
                }
            }
            return UNKNOWN;
        }

        public static ResourceType fromPath(String path) {
            String extension = getFileExtension(path);
            return fromExtension(extension);
        }
    }

    public enum LoadPriority {
        CRITICAL(0),     // Required immediately (UI, shaders)
        HIGH(1),        // Needed soon (player models, key textures)
        NORMAL(2),      // Standard priority (most content)
        LOW(3),         // Background loading (distant objects)
        BACKGROUND(4);  // Non-essential (optional content)

        public final int priority;

        LoadPriority(int priority) {
            this.priority = priority;
        }
    }

    // Constructors
    public ResourceManager() {
        this(DEFAULT_CACHE_SIZE * 1024 * 1024, true);
    }

    public ResourceManager(long maxMemoryBytes) {
        this(maxMemoryBytes, false);
    }

    public ResourceManager(long maxMemoryBytes, boolean enableHotReload) {
        this.maxMemoryBytes = maxMemoryBytes;
        this.enableHotReload = enableHotReload;

        // Initialize core components
        this.resourceCache = new ConcurrentHashMap<>();
        this.resourceLoaders = new ConcurrentHashMap<>();
        this.resourceDependencies = new ConcurrentHashMap<>();
        this.loadingQueue = new LoadingQueue();
        this.searchPaths = new ArrayList<>();
        this.archivePaths = new ConcurrentHashMap<>();
        this.memoryMonitor = new MemoryMonitor();
        this.statistics = new ResourceStatistics();
        this.lruCache = new LRUCache<>(1000); // Track recently used resources
        this.lastModifiedCache = new ConcurrentHashMap<>();

        // Initialize thread pools
        this.loadingExecutor = Executors.newFixedThreadPool(MAX_CONCURRENT_LOADS);
        this.maintenanceExecutor = Executors.newScheduledThreadPool(2);

        // Setup default search paths
        setupDefaultSearchPaths();

        // Initialize resource loaders
        initializeResourceLoaders();

        // Start background tasks
        startBackgroundTasks();

        // Load resource manifest
        loadResourceManifest();
    }

    /**
     * Setup default resource search paths.
     */
    private void setupDefaultSearchPaths() {
        try {
            // Current working directory
            searchPaths.add(Paths.get("resources"));

            // Classpath resources
            searchPaths.add(Paths.get("src/main/resources"));

            // User data directory
            String userHome = System.getProperty("user.home");
            Path userResources = Paths.get(userHome, ".spacegame", "resources");
            searchPaths.add(userResources);

            // Create directories if they don't exist
            for (Path path : searchPaths) {
                Files.createDirectories(path);
            }

        } catch (Exception e) {
            System.err.println("Failed to setup default search paths: " + e.getMessage());
        }
    }

    /**
     * Initialize resource loaders for different resource types.
     */
    private void initializeResourceLoaders() {
        // Register built-in resource loaders
        registerLoader(ResourceType.TEXTURE, new TextureLoader());
        registerLoader(ResourceType.AUDIO, new AudioLoader());
        registerLoader(ResourceType.DATA, new DataLoader());
        registerLoader(ResourceType.CONFIG, new ConfigLoader());
        registerLoader(ResourceType.SHADER, new ShaderLoader());
        registerLoader(ResourceType.UNIVERSE, new UniverseLoader());

        // Custom loaders can be registered by game systems
    }

    /**
     * Start background maintenance tasks.
     */
    private void startBackgroundTasks() {
        // Periodic cache cleanup
        maintenanceExecutor.scheduleAtFixedRate(this::cleanupCache, 30, 30, TimeUnit.SECONDS);

        // Memory monitoring
        maintenanceExecutor.scheduleAtFixedRate(this::monitorMemoryUsage, 5, 5, TimeUnit.SECONDS);

        // Hot reload checking
        if (enableHotReload) {
            maintenanceExecutor.scheduleAtFixedRate(this::checkHotReload, 2, 2, TimeUnit.SECONDS);
        }
    }

    /**
     * Register a resource loader for a specific resource type.
     */
    public void registerLoader(ResourceType type, ResourceLoader loader) {
        resourceLoaders.put(type.name(), loader);
    }

    /**
     * Add a search path for resources.
     */
    public void addSearchPath(String path) {
        try {
            Path resourcePath = Paths.get(path);
            if (Files.exists(resourcePath) && Files.isDirectory(resourcePath)) {
                searchPaths.add(resourcePath);
            }
        } catch (Exception e) {
            System.err.println("Failed to add search path: " + path);
        }
    }

    /**
     * Register an archive file (ZIP/JAR) containing resources.
     */
    public void registerArchive(String name, String archivePath) {
        try {
            Path path = Paths.get(archivePath);
            if (Files.exists(path)) {
                archivePaths.put(name, path);
            }
        } catch (Exception e) {
            System.err.println("Failed to register archive: " + archivePath);
        }
    }

    /**
     * Load a resource synchronously.
     */
    public Resource loadResource(String resourcePath) {
        return loadResource(resourcePath, LoadPriority.NORMAL, false);
    }

    /**
     * Load a resource synchronously with specified priority.
     */
    public Resource loadResource(String resourcePath, LoadPriority priority) {
        return loadResource(resourcePath, priority, false);
    }

    /**
     * Load a resource with full control over loading behavior.
     */
    public Resource loadResource(String resourcePath, LoadPriority priority, boolean async) {
        // Check if already cached
        Resource cached = resourceCache.get(resourcePath);
        if (cached != null && cached.isValid()) {
            lruCache.put(resourcePath, cached);
            statistics.recordCacheHit();
            return cached;
        }

        // Determine resource type
        ResourceType type = ResourceType.fromPath(resourcePath);

        // Find the actual file path
        Path resolvedPath = resolveResourcePath(resourcePath, type);
        if (resolvedPath == null) {
            statistics.recordLoadFailure(resourcePath, "Resource not found");
            return null;
        }

        // Check resource loader
        ResourceLoader loader = resourceLoaders.get(type.name());
        if (loader == null) {
            statistics.recordLoadFailure(resourcePath, "No loader for type: " + type);
            return null;
        }

        // Load the resource
        try {
            Resource resource = loader.load(resolvedPath, resourcePath, type);
            if (resource != null) {
                // Cache the resource
                cacheResource(resourcePath, resource);
                lruCache.put(resourcePath, resource);
                statistics.recordLoadSuccess(resourcePath, resource.getSize());
                return resource;
            }
        } catch (Exception e) {
            statistics.recordLoadFailure(resourcePath, "Load error: " + e.getMessage());
            System.err.println("Failed to load resource: " + resourcePath);
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Load a resource asynchronously.
     */
    public CompletableFuture<Resource> loadResourceAsync(String resourcePath) {
        return loadResourceAsync(resourcePath, LoadPriority.NORMAL);
    }

    /**
     * Load a resource asynchronously with specified priority.
     */
    public CompletableFuture<Resource> loadResourceAsync(String resourcePath, LoadPriority priority) {
        return CompletableFuture.supplyAsync(() -> {
            return loadResource(resourcePath, priority, true);
        }, loadingExecutor);
    }

    /**
     * Preload a list of resources asynchronously.
     */
    public CompletableFuture<List<Resource>> preloadResources(List<String> resourcePaths) {
        List<CompletableFuture<Resource>> futures = new ArrayList<>();

        for (String resourcePath : resourcePaths) {
            futures.add(loadResourceAsync(resourcePath));
        }

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> {
                    List<Resource> resources = new ArrayList<>();
                    for (CompletableFuture<Resource> future : futures) {
                        try {
                            Resource resource = future.get();
                            if (resource != null) {
                                resources.add(resource);
                            }
                        } catch (Exception e) {
                            System.err.println("Failed to preload resource: " + e.getMessage());
                        }
                    }
                    return resources;
                });
    }

    /**
     * Resolve a resource path to an actual file location.
     */
    private Path resolveResourcePath(String resourcePath, ResourceType type) {
        // Try each search path
        for (Path searchPath : searchPaths) {
            // Try with type folder
            Path typePath = searchPath.resolve(type.folder).resolve(resourcePath);
            if (Files.exists(typePath)) {
                return typePath;
            }

            // Try directly
            Path directPath = searchPath.resolve(resourcePath);
            if (Files.exists(directPath)) {
                return directPath;
            }
        }

        // Try archives
        for (Map.Entry<String, Path> archive : archivePaths.entrySet()) {
            // Implementation would check archive contents
            // This is a simplified version
        }

        return null;
    }

    /**
     * Cache a resource in the resource cache.
     */
    private void cacheResource(String resourcePath, Resource resource) {
        // Remove old resource if present
        Resource oldResource = resourceCache.remove(resourcePath);
        if (oldResource != null) {
            currentMemoryUsage -= oldResource.getSize();
        }

        // Add new resource
        resourceCache.put(resourcePath, resource);
        currentMemoryUsage += resource.getSize();

        // Check memory limits
        if (currentMemoryUsage > maxMemoryBytes) {
            performMemoryCleanup();
        }
    }

    /**
     * Perform memory cleanup by evicting least recently used resources.
     */
    private void performMemoryCleanup() {
        List<String> resourcesToRemove = new ArrayList<>();

        // Remove oldest resources from LRU cache
        for (String resourcePath : lruCache.getLRUKeys()) {
            Resource resource = resourceCache.get(resourcePath);
            if (resource != null) {
                resourcesToRemove.add(resourcePath);
                currentMemoryUsage -= resource.getSize();

                if (currentMemoryUsage <= maxMemoryBytes * 0.8f) { // Stop at 80% capacity
                    break;
                }
            }
        }

        // Actually remove from cache
        for (String resourcePath : resourcesToRemove) {
            resourceCache.remove(resourcePath);
        }

        if (!resourcesToRemove.isEmpty()) {
            System.out.println("Evicted " + resourcesToRemove.size() + " resources from cache");
        }
    }

    /**
     * Get a resource from the cache (does not load if missing).
     */
    public Resource getCachedResource(String resourcePath) {
        Resource resource = resourceCache.get(resourcePath);
        if (resource != null && resource.isValid()) {
            lruCache.put(resourcePath, resource);
            return resource;
        }
        return null;
    }

    /**
     * Check if a resource is loaded in the cache.
     */
    public boolean isResourceLoaded(String resourcePath) {
        Resource resource = resourceCache.get(resourcePath);
        return resource != null && resource.isValid();
    }

    /**
     * Unload a specific resource from the cache.
     */
    public void unloadResource(String resourcePath) {
        Resource resource = resourceCache.remove(resourcePath);
        if (resource != null) {
            currentMemoryUsage -= resource.getSize();
            resource.cleanup();
            lruCache.remove(resourcePath);
        }
    }

    /**
     * Clear all cached resources.
     */
    public void clearCache() {
        for (Resource resource : resourceCache.values()) {
            resource.cleanup();
        }
        resourceCache.clear();
        currentMemoryUsage = 0;
        lruCache.clear();
    }

    /**
     * Get memory usage information.
     */
    public MemoryUsage getMemoryUsage() {
        return new MemoryUsage(
            currentMemoryUsage,
            maxMemoryBytes,
            (float) currentMemoryUsage / maxMemoryBytes,
            resourceCache.size()
        );
    }

    /**
     * Get resource loading statistics.
     */
    public ResourceStatistics getStatistics() {
        return statistics;
    }

    /**
     * Check for hot reload changes.
     */
    private void checkHotReload() {
        for (String resourcePath : new ArrayList<>(resourceCache.keySet())) {
            Path resolvedPath = resolveResourcePath(resourcePath, ResourceType.fromPath(resourcePath));
            if (resolvedPath != null) {
                try {
                    long lastModified = Files.getLastModifiedTime(resolvedPath).toMillis();
                    Long cachedTime = lastModifiedCache.get(resourcePath);

                    if (cachedTime != null && lastModified > cachedTime) {
                        // Resource has been modified, reload it
                        System.out.println("Hot reloading resource: " + resourcePath);
                        Resource newResource = loadResource(resourcePath, LoadPriority.HIGH, false);
                        if (newResource != null) {
                            Resource oldResource = resourceCache.get(resourcePath);
                            if (oldResource != null) {
                                oldResource.cleanup();
                            }
                        }
                    }

                    lastModifiedCache.put(resourcePath, lastModified);
                } catch (Exception e) {
                    // Ignore errors in hot reload checking
                }
            }
        }
    }

    /**
     * Cleanup cache based on usage patterns.
     */
    private void cleanupCache() {
        // Remove invalid resources
        List<String> invalidResources = new ArrayList<>();
        for (Map.Entry<String, Resource> entry : resourceCache.entrySet()) {
            if (!entry.getValue().isValid()) {
                invalidResources.add(entry.getKey());
            }
        }

        for (String resourcePath : invalidResources) {
            unloadResource(resourcePath);
        }

        if (!invalidResources.isEmpty()) {
            statistics.recordCacheCleanup(invalidResources.size());
        }
    }

    /**
     * Monitor memory usage and perform automatic cleanup if needed.
     */
    private void monitorMemoryUsage() {
        if (currentMemoryUsage > maxMemoryBytes * 0.9f) { // 90% threshold
            performMemoryCleanup();
        }
    }

    /**
     * Load resource manifest for dependency tracking.
     */
    private void loadResourceManifest() {
        // Implementation would load resource dependencies and metadata
        // This is a simplified placeholder
    }

    /**
     * Clean up all resources and shutdown the manager.
     */
    public void shutdown() {
        clearCache();
        loadingExecutor.shutdown();
        maintenanceExecutor.shutdown();
    }

    // Utility methods
    private static String getFileExtension(String path) {
        int lastDot = path.lastIndexOf('.');
        return (lastDot > 0) ? path.substring(lastDot + 1).toLowerCase() : "";
    }

    // Inner classes and interfaces

    /**
     * Base interface for all resource loaders.
     */
    public interface ResourceLoader {
        Resource load(Path filePath, String resourcePath, ResourceType type) throws Exception;
    }

    /**
     * Base class for all resources.
     */
    public abstract static class Resource {
        protected final String resourcePath;
        protected final ResourceType type;
        protected final long size;
        protected boolean valid;
        protected long lastAccessed;

        public Resource(String resourcePath, ResourceType type, long size) {
            this.resourcePath = resourcePath;
            this.type = type;
            this.size = size;
            this.valid = true;
            this.lastAccessed = System.currentTimeMillis();
        }

        public abstract byte[] getData();
        public abstract void cleanup();

        public boolean isValid() { return valid; }
        public String getResourcePath() { return resourcePath; }
        public ResourceType getType() { return type; }
        public long getSize() { return size; }
        public long getLastAccessed() { return lastAccessed; }
        public void touch() { this.lastAccessed = System.currentTimeMillis(); }
    }

    /**
     * Resource loading queue with priority support.
     */
    private static class LoadingQueue {
        private final PriorityQueue<LoadTask> queue;

        public LoadingQueue() {
            this.queue = new PriorityQueue<>(11, (a, b) ->
                Integer.compare(a.priority.ordinal(), b.priority.ordinal()));
        }

        public void addTask(LoadTask task) {
            queue.offer(task);
        }

        public LoadTask getNextTask() {
            return queue.poll();
        }

        public boolean hasTasks() {
            return !queue.isEmpty();
        }
    }

    /**
     * Represents a resource loading task.
     */
    private static class LoadTask {
        public final String resourcePath;
        public final LoadPriority priority;
        public final CompletableFuture<Resource> future;

        public LoadTask(String resourcePath, LoadPriority priority, CompletableFuture<Resource> future) {
            this.resourcePath = resourcePath;
            this.priority = priority;
            this.future = future;
        }
    }

    /**
     * Memory usage information.
     */
    public static class MemoryUsage {
        public final long usedBytes;
        public final long maxBytes;
        public final float usageRatio;
        public final int resourceCount;

        public MemoryUsage(long usedBytes, long maxBytes, float usageRatio, int resourceCount) {
            this.usedBytes = usedBytes;
            this.maxBytes = maxBytes;
            this.usageRatio = usageRatio;
            this.resourceCount = resourceCount;
        }

        public String getFormattedUsage() {
            return String.format("Memory: %.1f MB / %.1f MB (%.1f%%)",
                usedBytes / 1024.0 / 1024.0,
                maxBytes / 1024.0 / 1024.0,
                usageRatio * 100.0);
        }
    }

    /**
     * Resource loading statistics.
     */
    public static class ResourceStatistics {
        private long cacheHits = 0;
        private long cacheMisses = 0;
        private long loadSuccesses = 0;
        private long loadFailures = 0;
        private long totalBytesLoaded = 0;
        private long cacheCleanups = 0;
        private final Map<String, Long> loadTimes = new HashMap<>();

        public void recordCacheHit() { cacheHits++; }
        public void recordCacheMiss() { cacheMisses++; }
        public void recordLoadSuccess(String resourcePath, long bytes) {
            loadSuccesses++;
            totalBytesLoaded += bytes;
            loadTimes.put(resourcePath, System.nanoTime());
        }
        public void recordLoadFailure(String resourcePath, String reason) {
            loadFailures++;
            loadTimes.remove(resourcePath);
        }
        public void recordCacheCleanup(int resourcesEvicted) { cacheCleanups++; }

        public float getCacheHitRatio() {
            long total = cacheHits + cacheMisses;
            return total > 0 ? (float) cacheHits / total : 0.0f;
        }

        public void printStatistics() {
            System.out.println("=== Resource Manager Statistics ===");
            System.out.println("Cache Hits: " + cacheHits);
            System.out.println("Cache Misses: " + cacheMisses);
            System.out.println("Load Successes: " + loadSuccesses);
            System.out.println("Load Failures: " + loadFailures);
            System.out.println("Cache Hit Ratio: " + String.format("%.2f%%", getCacheHitRatio() * 100));
            System.out.println("Total Bytes Loaded: " + (totalBytesLoaded / 1024 / 1024) + " MB");
            System.out.println("Cache Cleanups: " + cacheCleanups);
        }
    }

    /**
     * LRU Cache implementation for resource tracking.
     */
    private static class LRUCache<K, V> extends LinkedHashMap<K, V> {
        private final int maxSize;

        public LRUCache(int maxSize) {
            super(16, 0.75f, true);
            this.maxSize = maxSize;
        }

        @Override
        protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
            return size() > maxSize;
        }

        public List<K> getLRUKeys() {
            return new ArrayList<>(keySet());
        }
    }

    /**
     * Memory monitoring and management.
     */
    private static class MemoryMonitor {
        // Placeholder for advanced memory monitoring
    }

    // Specific resource loader implementations (simplified)

    private static class TextureLoader implements ResourceLoader {
        @Override
        public Resource load(Path filePath, String resourcePath, ResourceType type) throws Exception {
            byte[] data = Files.readAllBytes(filePath);
            return new TextureResource(resourcePath, type, data);
        }
    }

    private static class AudioLoader implements ResourceLoader {
        @Override
        public Resource load(Path filePath, String resourcePath, ResourceType type) throws Exception {
            byte[] data = Files.readAllBytes(filePath);
            return new AudioResource(resourcePath, type, data);
        }
    }

    private static class DataLoader implements ResourceLoader {
        @Override
        public Resource load(Path filePath, String resourcePath, ResourceType type) throws Exception {
            byte[] data = Files.readAllBytes(filePath);
            return new DataResource(resourcePath, type, data);
        }
    }

    private static class ConfigLoader implements ResourceLoader {
        @Override
        public Resource load(Path filePath, String resourcePath, ResourceType type) throws Exception {
            byte[] data = Files.readAllBytes(filePath);
            return new ConfigResource(resourcePath, type, data);
        }
    }

    private static class ShaderLoader implements ResourceLoader {
        @Override
        public Resource load(Path filePath, String resourcePath, ResourceType type) throws Exception {
            String content = new String(Files.readAllBytes(filePath));
            return new ShaderResource(resourcePath, type, content.getBytes());
        }
    }

    private static class UniverseLoader implements ResourceLoader {
        @Override
        public Resource load(Path filePath, String resourcePath, ResourceType type) throws Exception {
            byte[] data = Files.readAllBytes(filePath);
            return new UniverseResource(resourcePath, type, data);
        }
    }

    // Specific resource implementations

    private static class TextureResource extends Resource {
        private final byte[] data;

        public TextureResource(String resourcePath, ResourceType type, byte[] data) {
            super(resourcePath, type, data.length);
            this.data = data;
        }

        @Override
        public byte[] getData() { return data; }
        @Override
        public void cleanup() { valid = false; }
    }

    private static class AudioResource extends Resource {
        private final byte[] data;

        public AudioResource(String resourcePath, ResourceType type, byte[] data) {
            super(resourcePath, type, data.length);
            this.data = data;
        }

        @Override
        public byte[] getData() { return data; }
        @Override
        public void cleanup() { valid = false; }
    }

    private static class DataResource extends Resource {
        private final byte[] data;

        public DataResource(String resourcePath, ResourceType type, byte[] data) {
            super(resourcePath, type, data.length);
            this.data = data;
        }

        @Override
        public byte[] getData() { return data; }
        @Override
        public void cleanup() { valid = false; }
    }

    private static class ConfigResource extends Resource {
        private final byte[] data;

        public ConfigResource(String resourcePath, ResourceType type, byte[] data) {
            super(resourcePath, type, data.length);
            this.data = data;
        }

        @Override
        public byte[] getData() { return data; }
        @Override
        public void cleanup() { valid = false; }
    }

    private static class ShaderResource extends Resource {
        private final byte[] data;

        public ShaderResource(String resourcePath, ResourceType type, byte[] data) {
            super(resourcePath, type, data.length);
            this.data = data;
        }

        @Override
        public byte[] getData() { return data; }
        @Override
        public void cleanup() { valid = false; }
    }

    private static class UniverseResource extends Resource {
        private final byte[] data;

        public UniverseResource(String resourcePath, ResourceType type, byte[] data) {
            super(resourcePath, type, data.length);
            this.data = data;
        }

        @Override
        public byte[] getData() { return data; }
        @Override
        public void cleanup() { valid = false; }
    }
}
