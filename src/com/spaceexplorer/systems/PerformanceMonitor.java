package com.spaceexplorer.systems;

import com.spaceexplorer.util.*;
import java.util.*;
import java.util.concurrent.*;
import java.lang.management.*;

/**
 * Performance monitoring system for the space exploration game.
 * Tracks frame rates, memory usage, CPU usage, and other performance metrics
 * to help optimize game performance and identify bottlenecks.
 *
 * Basic stub implementation for compilation.
 *
 * @author Space Explorer Development Team
 */
public class PerformanceMonitor {

    // Performance Metrics
    private float currentFPS;
    private float averageFPS;
    private float minFPS;
    private float maxFPS;
    private long frameCount;
    private long totalFrameTime;

    // Memory Monitoring
    private long usedMemory;
    private long maxMemory;
    private long totalMemory;
    private float memoryUsagePercent;

    // Timing Information
    private long startTime;
    private long lastUpdateTime;
    private float deltaTime;

    // Thread Safety
    private final ReadWriteLock metricsLock;
    private final ExecutorService updateExecutor;

    // Performance Thresholds
    private float targetFPS = 60.0f;
    private float lowPerformanceThreshold = 30.0f;
    private float memoryWarningThreshold = 0.8f; // 80%

    // Statistics Collection
    private final List<Float> recentFrameTimes;
    private final int maxRecentFrameTimes = 60; // Store 1 second of frame times at 60 FPS

    // Monitoring State
    private boolean isMonitoring;
    private boolean enableDetailedMonitoring;

    /**
     * Constructor for PerformanceMonitor.
     */
    public PerformanceMonitor() {
        this.metricsLock = new ReentrantReadWriteLock();
        this.updateExecutor = Executors.newFixedThreadPool(1);
        this.recentFrameTimes = new ArrayList<>();
        this.startTime = System.currentTimeMillis();
        this.lastUpdateTime = startTime;
        this.currentFPS = 0.0f;
        this.averageFPS = 0.0f;
        this.minFPS = Float.MAX_VALUE;
        this.maxFPS = 0.0f;
        this.frameCount = 0;
        this.totalFrameTime = 0;
        this.isMonitoring = false;
        this.enableDetailedMonitoring = true;

        // Initialize memory monitoring
        updateMemoryStats();
    }

    /**
     * Start performance monitoring.
     */
    public void startMonitoring() {
        isMonitoring = true;
        System.out.println("Performance monitoring started");
    }

    /**
     * Stop performance monitoring.
     */
    public void stopMonitoring() {
        isMonitoring = false;
        System.out.println("Performance monitoring stopped");
    }

    /**
     * Update performance metrics (called every frame).
     *
     * @param deltaTime The time elapsed since the last frame in seconds
     */
    public void update(float deltaTime) {
        if (!isMonitoring) return;

        metricsLock.writeLock().lock();
        try {
            this.deltaTime = deltaTime;

            // Update FPS metrics
            if (deltaTime > 0) {
                currentFPS = 1.0f / deltaTime;
                updateFPSStats(currentFPS);
                updateFrameTimeTracking(deltaTime);
            }

            // Update memory stats
            if (enableDetailedMonitoring && frameCount % 60 == 0) { // Update every 60 frames
                updateMemoryStats();
            }

            frameCount++;
            lastUpdateTime = System.currentTimeMillis();

        } finally {
            metricsLock.writeLock().unlock();
        }
    }

    /**
     * Update FPS statistics.
     */
    private void updateFPSStats(float fps) {
        // Update min/max FPS
        if (fps < minFPS) minFPS = fps;
        if (fps > maxFPS) maxFPS = fps;

        // Update average FPS
        totalFrameTime += (1000.0f / fps); // Convert to milliseconds
        averageFPS = frameCount > 0 ? (1000.0f * frameCount) / totalFrameTime : 0.0f;
    }

    /**
     * Update frame time tracking for recent performance analysis.
     */
    private void updateFrameTimeTracking(float frameTimeMs) {
        recentFrameTimes.add(frameTimeMs);

        // Keep only the most recent frame times
        while (recentFrameTimes.size() > maxRecentFrameTimes) {
            recentFrameTimes.remove(0);
        }
    }

    /**
     * Update memory usage statistics.
     */
    private void updateMemoryStats() {
        Runtime runtime = Runtime.getRuntime();
        totalMemory = runtime.totalMemory();
        maxMemory = runtime.maxMemory();
        usedMemory = totalMemory - runtime.freeMemory();
        memoryUsagePercent = (float) usedMemory / maxMemory;
    }

    /**
     * Get current FPS.
     */
    public float getCurrentFPS() {
        metricsLock.readLock().lock();
        try {
            return currentFPS;
        } finally {
            metricsLock.readLock().unlock();
        }
    }

    /**
     * Get average FPS over the session.
     */
    public float getAverageFPS() {
        metricsLock.readLock().lock();
        try {
            return averageFPS;
        } finally {
            metricsLock.readLock().unlock();
        }
    }

    /**
     * Get minimum FPS recorded.
     */
    public float getMinFPS() {
        metricsLock.readLock().lock();
        try {
            return minFPS == Float.MAX_VALUE ? 0.0f : minFPS;
        } finally {
            metricsLock.readLock().unlock();
        }
    }

    /**
     * Get maximum FPS recorded.
     */
    public float getMaxFPS() {
        metricsLock.readLock().lock();
        try {
            return maxFPS;
        } finally {
            metricsLock.readLock().unlock();
        }
    }

    /**
     * Get current memory usage in bytes.
     */
    public long getUsedMemory() {
        metricsLock.readLock().lock();
        try {
            return usedMemory;
        } finally {
            metricsLock.readLock().unlock();
        }
    }

    /**
     * Get maximum memory in bytes.
     */
    public long getMaxMemory() {
        metricsLock.readLock().lock();
        try {
            return maxMemory;
        } finally {
            metricsLock.readLock().unlock();
        }
    }

    /**
     * Get memory usage as a percentage.
     */
    public float getMemoryUsagePercent() {
        metricsLock.readLock().lock();
        try {
            return memoryUsagePercent;
        } finally {
            metricsLock.readLock().unlock();
        }
    }

    /**
     * Get formatted memory usage string.
     */
    public String getFormattedMemoryUsage() {
        return String.format("Memory: %d MB / %d MB (%.1f%%)",
            usedMemory / 1024 / 1024,
            maxMemory / 1024 / 1024,
            memoryUsagePercent * 100.0f);
    }

    /**
     * Get formatted FPS string.
     */
    public String getFormattedFPS() {
        return String.format("FPS: %.1f (Avg: %.1f, Min: %.1f, Max: %.1f)",
            currentFPS, averageFPS, getMinFPS(), maxFPS);
    }

    /**
     * Get current frame time in milliseconds.
     */
    public float getCurrentFrameTime() {
        return deltaTime * 1000.0f; // Convert seconds to milliseconds
    }

    /**
     * Check if performance is below threshold.
     */
    public boolean isPerformanceLow() {
        return getCurrentFPS() < lowPerformanceThreshold;
    }

    /**
     * Check if memory usage is high.
     */
    public boolean isMemoryUsageHigh() {
        return memoryUsagePercent > memoryWarningThreshold;
    }

    /**
     * Get recent frame times for analysis.
     */
    public List<Float> getRecentFrameTimes() {
        metricsLock.readLock().lock();
        try {
            return new ArrayList<>(recentFrameTimes);
        } finally {
            metricsLock.readLock().unlock();
        }
    }

    /**
     * Get performance summary string.
     */
    public String getPerformanceSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("=== Performance Summary ===\n");
        summary.append(getFormattedFPS()).append("\n");
        summary.append(getFormattedMemoryUsage()).append("\n");
        summary.append("Frame Time: ").append(String.format("%.2f ms", getCurrentFrameTime())).append("\n");
        summary.append("Frame Count: ").append(frameCount).append("\n");
        summary.append("Uptime: ").append(getFormattedUptime()).append("\n");

        if (isPerformanceLow()) {
            summary.append("WARNING: Performance below threshold!\n");
        }

        if (isMemoryUsageHigh()) {
            summary.append("WARNING: Memory usage is high!\n");
        }

        return summary.toString();
    }

    /**
     * Get formatted uptime string.
     */
    public String getFormattedUptime() {
        long uptime = System.currentTimeMillis() - startTime;
        long seconds = uptime / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;

        return String.format("%02d:%02d:%02d", hours, minutes % 60, seconds % 60);
    }

    /**
     * Print performance report to console.
     */
    public void printReport() {
        System.out.println(getPerformanceSummary());
    }

    /**
     * Reset performance statistics.
     */
    public void resetStatistics() {
        metricsLock.writeLock().lock();
        try {
            currentFPS = 0.0f;
            averageFPS = 0.0f;
            minFPS = Float.MAX_VALUE;
            maxFPS = 0.0f;
            frameCount = 0;
            totalFrameTime = 0;
            recentFrameTimes.clear();
            startTime = System.currentTimeMillis();
            lastUpdateTime = startTime;
        } finally {
            metricsLock.writeLock().unlock();
        }
    }

    /**
     * Set performance thresholds.
     */
    public void setThresholds(float targetFPS, float lowPerformanceThreshold, float memoryWarningThreshold) {
        this.targetFPS = targetFPS;
        this.lowPerformanceThreshold = lowPerformanceThreshold;
        this.memoryWarningThreshold = memoryWarningThreshold;
    }

    /**
     * Enable or disable detailed monitoring.
     */
    public void setDetailedMonitoringEnabled(boolean enabled) {
        this.enableDetailedMonitoring = enabled;
    }

    /**
     * Get total frame count.
     */
    public long getFrameCount() {
        metricsLock.readLock().lock();
        try {
            return frameCount;
        } finally {
            metricsLock.readLock().unlock();
        }
    }

    /**
     * Check if monitoring is active.
     */
    public boolean isMonitoringActive() {
        return isMonitoring;
    }

    /**
     * Clean up resources.
     */
    public void cleanup() {
        stopMonitoring();
        updateExecutor.shutdown();
    }
}
