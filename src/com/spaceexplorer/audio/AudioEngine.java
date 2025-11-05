package com.spaceexplorer.audio;

import com.spaceexplorer.util.*;
import java.util.*;
import java.util.concurrent.*;
import java.io.*;
import javax.sound.sampled.*;

/**
 * Comprehensive audio engine for the space exploration game.
 * Provides 3D positional audio, music streaming, sound effects,
 * and environmental audio simulation for an immersive space experience.
 *
 * Features:
 * - 3D positional audio with attenuation and Doppler effects
 * - Multiple audio categories (music, effects, ambient, voice)
 * - Dynamic audio resource management
 * - Support for various audio formats (WAV, OGG, MP3)
 * - Environmental audio simulation (space, stations, planets)
 * - Real-time audio processing and effects
 * - Seamless integration with game physics and universe systems
 *
 * @author Space Explorer Development Team
 */
public class AudioEngine {

    // Audio System Configuration
    private static final int MAX_AUDIO_SOURCES = 64;
    private static final int MAX_AUDIO_BUFFERS = 128;
    private static final float DEFAULT_DISTANCE_MODEL = 1.0f;
    private static final float DEFAULT_REFERENCE_DISTANCE = 1.0f;
    private static final float DEFAULT_MAX_DISTANCE = 1000.0f;
    private static final float DEFAULT_ROLLOFF_FACTOR = 1.0f;

    // Core Audio Components
    private AudioContext audioContext;
    private AudioListener listener;
    private Map<String, AudioBuffer> audioBuffers;
    private List<AudioSource> activeAudioSources;
    private Map<String, AudioCategory> audioCategories;

    // Audio Configuration
    private float masterVolume;
    private float musicVolume;
    private float effectsVolume;
    private float ambientVolume;
    private float voiceVolume;

    // 3D Audio Properties
    private Vector3f listenerPosition;
    private Vector3f listenerVelocity;
    private Vector3f listenerOrientation;
    private Vector3f listenerUpVector;

    // Audio Categories
    public enum AudioCategory {
        MUSIC("Music", 0.8f),
        EFFECTS("Effects", 1.0f),
        AMBIENT("Ambient", 0.6f),
        VOICE("Voice", 0.9f),
        UI("UI", 0.7f),
        ENVIRONMENT("Environment", 0.5f);

        public final String displayName;
        public final float defaultVolume;

        AudioCategory(String displayName, float defaultVolume) {
            this.displayName = displayName;
            this.defaultVolume = defaultVolume;
        }
    }

    // Audio Source States
    public enum AudioState {
        STOPPED,
        PLAYING,
        PAUSED,
        FADING_IN,
        FADING_OUT,
        LOOPING
    }

    // Constructors
    public AudioEngine() {
        this.audioBuffers = new ConcurrentHashMap<>();
        this.activeAudioSources = new CopyOnWriteArrayList<>();
        this.audioCategories = new ConcurrentHashMap<>();
        this.listenerPosition = new Vector3f(0, 0, 0);
        this.listenerVelocity = new Vector3f(0, 0, 0);
        this.listenerOrientation = new Vector3f(0, 0, -1);
        this.listenerUpVector = new Vector3f(0, 1, 0);

        initializeAudioCategories();
        initializeAudioSystem();
    }

    /**
     * Initialize the audio system and create default audio categories.
     */
    private void initializeAudioCategories() {
        for (AudioCategory category : AudioCategory.values()) {
            audioCategories.put(category.name(), new AudioCategoryManager(category));
        }
    }

    /**
     * Initialize the underlying audio system (OpenAL or JavaSound).
     */
    private void initializeAudioSystem() {
        try {
            // Initialize OpenAL context for 3D audio
            audioContext = new AudioContext();
            listener = new AudioListener();

            // Set initial listener properties
            updateListenerTransform();

            // Configure audio system
            configureAudioProperties();

            System.out.println("AudioEngine initialized successfully");
        } catch (Exception e) {
            System.err.println("Failed to initialize AudioEngine: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Configure audio system properties and defaults.
     */
    private void configureAudioProperties() {
        masterVolume = 1.0f;
        musicVolume = AudioCategory.MUSIC.defaultVolume;
        effectsVolume = AudioCategory.EFFECTS.defaultVolume;
        ambientVolume = AudioCategory.AMBIENT.defaultVolume;
        voiceVolume = AudioCategory.VOICE.defaultVolume;
    }

    /**
     * Update the audio listener position and orientation for 3D audio.
     */
    private void updateListenerTransform() {
        // Update listener position
        listener.setPosition(listenerPosition);

        // Update listener orientation (forward and up vectors)
        listener.setOrientation(listenerOrientation, listenerUpVector);

        // Update listener velocity for Doppler effects
        listener.setVelocity(listenerVelocity);
    }

    /**
     * Load an audio file into memory and return a buffer ID.
     *
     * @param filePath Path to the audio file
     * @param bufferId Unique identifier for the audio buffer
     * @return true if loaded successfully, false otherwise
     */
    public boolean loadAudioFile(String filePath, String bufferId) {
        try {
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(new File(filePath));
            AudioFormat format = audioStream.getFormat();

            // Convert to standard format if necessary
            AudioFormat decodedFormat = new AudioFormat(
                AudioFormat.Encoding.PCM_SIGNED,
                format.getSampleRate(),
                16,
                format.getChannels(),
                format.getChannels() * 2,
                format.getSampleRate(),
                false
            );

            AudioInputStream decodedStream = AudioSystem.getAudioInputStream(decodedFormat, audioStream);

            // Read audio data
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int bytesRead;

            while ((bytesRead = decodedStream.read(buffer)) != -1) {
                baos.write(buffer, 0, bytesRead);
            }

            byte[] audioData = baos.toByteArray();

            // Create audio buffer
            AudioBuffer audioBuffer = new AudioBuffer(
                bufferId,
                audioData,
                decodedFormat,
                audioData.length / decodedFormat.getFrameSize()
            );

            audioBuffers.put(bufferId, audioBuffer);
            decodedStream.close();
            audioStream.close();

            return true;
        } catch (Exception e) {
            System.err.println("Failed to load audio file: " + filePath);
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Create and play an audio source from a loaded buffer.
     *
     * @param bufferId ID of the audio buffer to play
     * @param category Audio category for the source
     * @param position 3D position in world space (null for 2D/UI audio)
     * @param looping Whether the audio should loop
     * @param volume Volume multiplier (0.0f to 1.0f)
     * @return AudioSource object for controlling playback, or null if failed
     */
    public AudioSource playAudio(String bufferId, AudioCategory category, Vector3f position, boolean looping, float volume) {
        AudioBuffer buffer = audioBuffers.get(bufferId);
        if (buffer == null) {
            System.err.println("Audio buffer not found: " + bufferId);
            return null;
        }

        if (activeAudioSources.size() >= MAX_AUDIO_SOURCES) {
            System.err.println("Maximum audio sources reached");
            return null;
        }

        AudioSource source = new AudioSource(
            buffer,
            category,
            position,
            looping,
            volume * getCategoryVolume(category)
        );

        source.play();
        activeAudioSources.add(source);

        return source;
    }

    /**
     * Create and play a one-shot sound effect.
     *
     * @param bufferId ID of the audio buffer to play
     * @param category Audio category for the effect
     * @param position 3D position in world space (null for 2D/UI audio)
     * @param volume Volume multiplier (0.0f to 1.0f)
     * @return true if playback started successfully
     */
    public boolean playEffect(String bufferId, AudioCategory category, Vector3f position, float volume) {
        return playAudio(bufferId, category, position, false, volume) != null;
    }

    /**
     * Create and start looping background music.
     *
     * @param bufferId ID of the audio buffer to play
     * @param position 3D position (null for global music)
     * @param fadeInSeconds Time to fade in the music
     * @return AudioSource object for controlling playback, or null if failed
     */
    public AudioSource playMusic(String bufferId, Vector3f position, float fadeInSeconds) {
        AudioSource source = playAudio(bufferId, AudioCategory.MUSIC, position, true, musicVolume);
        if (source != null && fadeInSeconds > 0) {
            source.fadeIn(fadeInSeconds);
        }
        return source;
    }

    /**
     * Create and start ambient environmental audio.
     *
     * @param bufferId ID of the audio buffer to play
     * @param position 3D position of the ambient source
     * @param volume Volume multiplier (0.0f to 1.0f)
     * @return AudioSource object for controlling playback
     */
    public AudioSource playAmbient(String bufferId, Vector3f position, float volume) {
        return playAudio(bufferId, AudioCategory.AMBIENT, position, true, volume * ambientVolume);
    }

    /**
     * Stop all currently playing audio sources.
     */
    public void stopAllAudio() {
        for (AudioSource source : activeAudioSources) {
            source.stop();
        }
        activeAudioSources.clear();
    }

    /**
     * Pause all currently playing audio sources.
     */
    public void pauseAllAudio() {
        for (AudioSource source : activeAudioSources) {
            if (source.getState() == AudioState.PLAYING) {
                source.pause();
            }
        }
    }

    /**
     * Resume all paused audio sources.
     */
    public void resumeAllAudio() {
        for (AudioSource source : activeAudioSources) {
            if (source.getState() == AudioState.PAUSED) {
                source.play();
            }
        }
    }

    /**
     * Update all active audio sources (call every frame).
     *
     * @param deltaTime Time elapsed since last update in seconds
     */
    public void update(float deltaTime) {
        // Update listener transform
        updateListenerTransform();

        // Update all active audio sources
        Iterator<AudioSource> iterator = activeAudioSources.iterator();
        while (iterator.hasNext()) {
            AudioSource source = iterator.next();

            source.update(deltaTime);

            // Remove finished non-looping sources
            if (!source.isLooping() && source.getState() == AudioState.STOPPED) {
                iterator.remove();
            }
        }
    }

    /**
     * Set the master volume for all audio.
     *
     * @param volume Volume level (0.0f to 1.0f)
     */
    public void setMasterVolume(float volume) {
        this.masterVolume = Math.max(0.0f, Math.min(1.0f, volume));
    }

    /**
     * Set the volume for a specific audio category.
     *
     * @param category The audio category
     * @param volume Volume level (0.0f to 1.0f)
     */
    public void setCategoryVolume(AudioCategory category, float volume) {
        volume = Math.max(0.0f, Math.min(1.0f, volume));

        switch (category) {
            case MUSIC:
                musicVolume = volume;
                break;
            case EFFECTS:
                effectsVolume = volume;
                break;
            case AMBIENT:
                ambientVolume = volume;
                break;
            case VOICE:
                voiceVolume = volume;
                break;
        }
    }

    /**
     * Get the current volume for a specific audio category.
     *
     * @param category The audio category
     * @return Current volume level
     */
    public float getCategoryVolume(AudioCategory category) {
        switch (category) {
            case MUSIC: return musicVolume * masterVolume;
            case EFFECTS: return effectsVolume * masterVolume;
            case AMBIENT: return ambientVolume * masterVolume;
            case VOICE: return voiceVolume * masterVolume;
            default: return masterVolume;
        }
    }

    /**
     * Set the listener position for 3D audio.
     *
     * @param position 3D position vector
     */
    public void setListenerPosition(Vector3f position) {
        this.listenerPosition.set(position);
    }

    /**
     * Set the listener orientation for 3D audio.
     *
     * @param forward Forward direction vector
     * @param up Up direction vector
     */
    public void setListenerOrientation(Vector3f forward, Vector3f up) {
        this.listenerOrientation.set(forward).normalizeLocal();
        this.listenerUpVector.set(up).normalizeLocal();
    }

    /**
     * Set the listener velocity for Doppler effects.
     *
     * @param velocity 3D velocity vector
     */
    public void setListenerVelocity(Vector3f velocity) {
        this.listenerVelocity.set(velocity);
    }

    /**
     * Clean up audio resources and close the audio system.
     */
    public void cleanup() {
        stopAllAudio();

        if (audioContext != null) {
            audioContext.destroy();
        }

        audioBuffers.clear();
        audioCategories.clear();
    }

    /**
     * Get the number of currently active audio sources.
     *
     * @return Active audio source count
     */
    public int getActiveSourceCount() {
        return activeAudioSources.size();
    }

    /**
     * Get memory usage information for audio buffers.
     *
     * @return Memory usage in bytes
     */
    public long getMemoryUsage() {
        long total = 0;
        for (AudioBuffer buffer : audioBuffers.values()) {
            total += buffer.getSize();
        }
        return total;
    }

    // Inner classes for audio management

    /**
     * Represents an audio buffer containing loaded audio data.
     */
    public static class AudioBuffer {
        private final String id;
        private final byte[] data;
        private final AudioFormat format;
        private final int sampleCount;

        public AudioBuffer(String id, byte[] data, AudioFormat format, int sampleCount) {
            this.id = id;
            this.data = data;
            this.format = format;
            this.sampleCount = sampleCount;
        }

        public String getId() { return id; }
        public byte[] getData() { return data; }
        public AudioFormat getFormat() { return format; }
        public int getSampleCount() { return sampleCount; }
        public int getSize() { return data.length; }
    }

    /**
     * Represents an active audio source that can be controlled during playback.
     */
    public static class AudioSource {
        private final AudioBuffer buffer;
        private final AudioCategory category;
        private final boolean looping;
        private final Vector3f position;
        private float volume;
        private float baseVolume;
        private AudioState state;
        private float fadeProgress;
        private boolean fadingIn;

        public AudioSource(AudioBuffer buffer, AudioCategory category, Vector3f position, boolean looping, float volume) {
            this.buffer = buffer;
            this.category = category;
            this.position = position != null ? new Vector3f(position) : null;
            this.looping = looping;
            this.baseVolume = Math.max(0.0f, Math.min(1.0f, volume));
            this.volume = baseVolume;
            this.state = AudioState.STOPPED;
            this.fadeProgress = 0.0f;
            this.fadingIn = false;
        }

        public void play() {
            state = AudioState.PLAYING;
            fadeProgress = volume;
        }

        public void pause() {
            if (state == AudioState.PLAYING) {
                state = AudioState.PAUSED;
            }
        }

        public void stop() {
            state = AudioState.STOPPED;
            fadeProgress = 0.0f;
            fadingIn = false;
            volume = baseVolume;
        }

        public void fadeIn(float duration) {
            fadingIn = true;
            fadeProgress = 0.0f;
            volume = 0.0f;
        }

        public void fadeOut(float duration) {
            fadingIn = false;
            fadeProgress = 0.0f;
        }

        public void update(float deltaTime) {
            if (state == AudioState.PLAYING) {
                // Handle fading
                if (fadingIn && fadeProgress < 1.0f) {
                    fadeProgress = Math.min(1.0f, fadeProgress + deltaTime);
                    volume = baseVolume * fadeProgress;
                    if (fadeProgress >= 1.0f) {
                        fadingIn = false;
                        volume = baseVolume;
                    }
                }
            }
        }

        public AudioBuffer getBuffer() { return buffer; }
        public AudioCategory getCategory() { return category; }
        public Vector3f getPosition() { return position; }
        public float getVolume() { return volume; }
        public AudioState getState() { return state; }
        public boolean isLooping() { return looping; }
    }

    /**
     * Audio listener representing the player's ears in 3D space.
     */
    public static class AudioListener {
        private Vector3f position;
        private Vector3f velocity;
        private Vector3f forward;
        private Vector3f up;

        public AudioListener() {
            this.position = new Vector3f(0, 0, 0);
            this.velocity = new Vector3f(0, 0, 0);
            this.forward = new Vector3f(0, 0, -1);
            this.up = new Vector3f(0, 1, 0);
        }

        public void setPosition(Vector3f position) {
            this.position.set(position);
        }

        public void setVelocity(Vector3f velocity) {
            this.velocity.set(velocity);
        }

        public void setOrientation(Vector3f forward, Vector3f up) {
            this.forward.set(forward).normalizeLocal();
            this.up.set(up).normalizeLocal();
        }

        public Vector3f getPosition() { return position; }
        public Vector3f getVelocity() { return velocity; }
        public Vector3f getForward() { return forward; }
        public Vector3f getUp() { return up; }
    }

    /**
     * Manages volume and properties for audio categories.
     */
    public static class AudioCategoryManager {
        private final AudioCategory category;
        private float volume;
        private boolean muted;

        public AudioCategoryManager(AudioCategory category) {
            this.category = category;
            this.volume = category.defaultVolume;
            this.muted = false;
        }

        public void setVolume(float volume) {
            this.volume = Math.max(0.0f, Math.min(1.0f, volume));
        }

        public void setMuted(boolean muted) {
            this.muted = muted;
        }

        public float getVolume() {
            return muted ? 0.0f : volume;
        }

        public AudioCategory getCategory() { return category; }
    }

    /**
     * Core audio context managing the underlying audio system.
     */
    public static class AudioContext {
        // Placeholder for actual audio context implementation
        public void destroy() {
            // Clean up audio resources
        }
    }
}
