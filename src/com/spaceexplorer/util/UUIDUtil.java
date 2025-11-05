package com.spaceexplorer.util;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Comprehensive UUID utility class for game object identification and management.
 * Provides various UUID generation methods, conversion utilities, and formatting
 * functions optimized for space game object tracking and serialization.
 *
 * @author Space Explorer Development Team
 */
public class UUIDUtil {

    // Thread-safe UUID generation counter for deterministic UUIDs
    private static final AtomicLong UUID_COUNTER = new AtomicLong(System.nanoTime());
    private static final AtomicLong SHORT_UUID_COUNTER = new AtomicLong(0);

    // UUID version and variant constants
    private static final int UUID_VERSION_4 = 4;
    private static final int UUID_VARIANT_MASK = 0xC000;
    private static final int UUID_VARIANT_SHIFT = 12;

    // Base62 alphabet for short UUID encoding
    private static final String BASE62_ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final char[] BASE62_CHARS = BASE62_ALPHABET.toCharArray();

    // UUID prefixes for different object types (for better organization)
    public enum ObjectType {
        STAR("star"),
        PLANET("planet"),
        MOON("moon"),
        ASTEROID("ast"),
        COMET("com"),
        NEBULA("neb"),
        BLACK_HOLE("bh"),
        SPACE_STATION("station"),
        SPACECRAFT("ship"),
        SATELLITE("sat"),
        COLONY("col"),
        FACTION("fac"),
        PLAYER("player"),
        NPC("npc"),
        RESOURCE_NODE("res"),
        GAME_EVENT("evt"),
        SAVE_GAME("save"),
        UNIVERSE("uni"),
        GALAXY("gal");

        private final String prefix;

        ObjectType(String prefix) {
            this.prefix = prefix;
        }

        public String getPrefix() {
            return prefix;
        }
    }

    // Private constructor to prevent instantiation
    private UUIDUtil() {
        throw new AssertionError("UUIDUtil should not be instantiated");
    }

    /**
     * Generate a random UUID
     */
    public static UUID random() {
        return UUID.randomUUID();
    }

    /**
     * Generate a version 4 UUID with time-based randomization
     */
    public static UUID randomV4() {
        return UUID.randomUUID();
    }

    /**
     * Generate a deterministic UUID based on multiple string inputs
     * This ensures the same inputs always generate the same UUID
     */
    public static UUID deterministic(String... inputs) {
        if (inputs.length == 0) {
            return random();
        }

        // Use a simple hash-based approach for deterministic generation
        long hash = 1469598103934665603L; // FNV-1a hash seed

        for (String input : inputs) {
            for (int i = 0; i < input.length(); i++) {
                hash ^= input.charAt(i);
                hash *= 1099511628211L; // FNV prime
            }
            hash ^= Long.MAX_VALUE; // Separator
        }

        // Convert hash to UUID format
        Random random = new Random(hash);
        long mostSigBits = random.nextLong();
        long leastSigBits = random.nextLong();

        // Set version and variant bits
        mostSigBits &= 0x0fffffffffffffffL;
        mostSigBits |= (UUID_VERSION_4L << 52);
        leastSigBits &= 0x3fffffffffffffffL;
        leastSigBits |= (0x2L << 62);

        return new UUID(mostSigBits, leastSigBits);
    }

    /**
     * Generate a UUID with object type prefix encoded in the most significant bits
     */
    public static UUID typed(ObjectType type) {
        UUID baseUuid = random();
        return encodeTypeInUUID(baseUuid, type);
    }

    /**
     * Generate a UUID with object type prefix and additional identifier
     */
    public static UUID typed(ObjectType type, String identifier) {
        UUID baseUuid = deterministic(type.getPrefix(), identifier);
        return encodeTypeInUUID(baseUuid, type);
    }

    /**
     * Generate a time-based UUID for ordering and temporal sorting
     */
    public static UUID timeBased() {
        // Create a time-based UUID similar to version 1 but more predictable
        long timestamp = System.currentTimeMillis();
        long counter = UUID_COUNTER.incrementAndGet();

        // Combine timestamp and counter to create unique sequence
        long mostSigBits = (timestamp << 32) ^ (counter & 0xffffffffL);
        long leastSigBits = ThreadLocalRandom.current().nextLong();

        // Set version (4) and variant bits
        mostSigBits &= 0x0fffffffffffffffL;
        mostSigBits |= (UUID_VERSION_4L << 52);
        leastSigBits &= 0x3fffffffffffffffL;
        leastSigBits |= (0x2L << 62);

        return new UUID(mostSigBits, leastSigBits);
    }

    /**
     * Generate a short UUID suitable for display and URLs (Base62 encoded)
     */
    public static String shortId() {
        long id = SHORT_UUID_COUNTER.incrementAndGet();
        return encodeBase62(id);
    }

    /**
     * Generate a short UUID with type prefix
     */
    public static String shortId(ObjectType type) {
        return type.getPrefix() + "_" + shortId();
    }

    /**
     * Generate multiple short IDs
     */
    public static String[] shortIds(int count) {
        String[] ids = new String[count];
        for (int i = 0; i < count; i++) {
            ids[i] = shortId();
        }
        return ids;
    }

    /**
     * Generate short IDs for multiple objects
     */
    public static String[] shortIds(ObjectType type, int count) {
        String[] ids = new String[count];
        for (int i = 0; i < count; i++) {
            ids[i] = shortId(type);
        }
        return ids;
    }

    /**
     * Convert UUID to Base62 encoded string
     */
    public static String toBase62(UUID uuid) {
        return encodeBase62(uuid.getMostSignificantBits()) +
               encodeBase62(uuid.getLeastSignificantBits());
    }

    /**
     * Convert Base62 encoded string back to UUID
     */
    public static UUID fromBase62(String base62) {
        if (base62 == null || base62.length() != 22) {
            throw new IllegalArgumentException("Invalid Base62 UUID format");
        }

        long mostSigBits = decodeBase62(base62.substring(0, 11));
        long leastSigBits = decodeBase62(base62.substring(11));

        return new UUID(mostSigBits, leastSigBits);
    }

    /**
     * Get the object type encoded in a UUID
     */
    public static ObjectType getObjectType(UUID uuid) {
        long mostSigBits = uuid.getMostSignificantBits();

        // Extract type information from the most significant 8 bits
        int typeCode = (int) ((mostSigBits >> 56) & 0xFF);

        for (ObjectType type : ObjectType.values()) {
            if (type.getPrefix().hashCode() & 0xFF == typeCode) {
                return type;
            }
        }

        return null;
    }

    /**
     * Check if a UUID contains type information
     */
    public static boolean hasObjectType(UUID uuid) {
        return getObjectType(uuid) != null;
    }

    /**
     * Extract additional identifier from a typed UUID
     */
    public String extractIdentifier(UUID uuid) {
        // This would require storing additional data in the UUID
        // For now, return null as this requires more complex encoding
        return null;
    }

    /**
     * Generate a user-friendly display ID from UUID
     */
    public static String toDisplayString(UUID uuid) {
        return toBase62(uuid).substring(0, 8).toUpperCase();
    }

    /**
     * Generate a shorter display ID (4 characters)
     */
    public static String toShortDisplayString(UUID uuid) {
        return toBase62(uuid).substring(0, 4).toUpperCase();
    }

    /**
     * Parse a display ID back to UUID (for user input)
     */
    public static UUID fromDisplayString(String displayId) {
        if (displayId == null || displayId.length() != 8) {
            throw new IllegalArgumentException("Display ID must be 8 characters long");
        }

        // Pad the display ID back to full Base62 UUID
        String padded = displayId + "vvvvvvvvvvvv";
        return fromBase62(padded);
    }

    /**
     * Generate a file-system safe UUID string
     */
    public static String toFileSystemSafe(UUID uuid) {
        return uuid.toString().replace('-', '_');
    }

    /**
     * Parse a file-system safe UUID string
     */
    public static UUID fromFileSystemSafe(String safeUuid) {
        String formatted = safeUuid.replace('_', '-');
        return UUID.fromString(formatted);
    }

    /**
     * Create a namespace-based UUID for DNS-like hierarchical identification
     */
    public static UUID namespace(String namespace, String name) {
        return deterministic(namespace, name);
    }

    /**
     * Generate a range of sequential UUIDs
     */
    public static UUID[] sequential(int count) {
        UUID[] uuids = new UUID[count];
        for (int i = 0; i < count; i++) {
            uuids[i] = timeBased();
        }
        return uuids;
    }

    /**
     * Generate sequential UUIDs with type prefix
     */
    public static UUID[] sequential(ObjectType type, int count) {
        UUID[] uuids = new UUID[count];
        for (int i = 0; i < count; i++) {
            uuids[i] = typed(type);
        }
        return uuids;
    }

    /**
     * Validate if a string is a valid UUID
     */
    public static boolean isValid(String uuidString) {
        if (uuidString == null) return false;

        try {
            UUID.fromString(uuidString);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Validate if a string is a valid Base62 UUID
     */
    public static boolean isValidBase62(String base62Uuid) {
        if (base62Uuid == null || base62Uuid.length() != 22) {
            return false;
        }

        try {
            fromBase62(base62Uuid);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get the timestamp from a time-based UUID
     */
    public static long getTimestamp(UUID uuid) {
        return (uuid.getMostSignificantBits() >> 32) & 0xffffffffL;
    }

    /**
     * Get the sequence number from a time-based UUID
     */
    public static long getSequence(UUID uuid) {
        return uuid.getMostSignificantBits() & 0xffffffffL;
    }

    /**
     * Check if this UUID was generated before another UUID (for ordering)
     */
    public static boolean isBefore(UUID uuid1, UUID uuid2) {
        return getTimestamp(uuid1) < getTimestamp(uuid2);
    }

    /**
     * Check if this UUID was generated after another UUID
     */
    public static boolean isAfter(UUID uuid1, UUID uuid2) {
        return getTimestamp(uuid1) > getTimestamp(uuid2);
    }

    /**
     * Generate a compact string representation for serialization
     */
    public static String serialize(UUID uuid) {
        return toBase62(uuid);
    }

    /**
     * Deserialize a compact string representation back to UUID
     */
    public static UUID deserialize(String serialized) {
        return fromBase62(serialized);
    }

    /**
     * Generate a batch of UUIDs for testing or bulk operations
     */
    public static UUID[] generateBatch(int count) {
        UUID[] uuids = new UUID[count];
        for (int i = 0; i < count; i++) {
            uuids[i] = random();
        }
        return uuids;
    }

    /**
     * Generate a batch of typed UUIDs
     */
    public static UUID[] generateBatch(ObjectType type, int count) {
        UUID[] uuids = new UUID[count];
        for (int i = 0; i < count; i++) {
            uuids[i] = typed(type);
        }
        return uuids;
    }

    /**
     * Convert UUID to bytes for binary serialization
     */
    public static byte[] toBytes(UUID uuid) {
        long mostSig = uuid.getMostSignificantBits();
        long leastSig = uuid.getLeastSignificantBits();

        byte[] bytes = new byte[16];
        for (int i = 0; i < 8; i++) {
            bytes[i] = (byte) ((mostSig >>> (56 - (i * 8))) & 0xff);
        }
        for (int i = 0; i < 8; i++) {
            bytes[i + 8] = (byte) ((leastSig >>> (56 - (i * 8))) & 0xff);
        }

        return bytes;
    }

    /**
     * Convert bytes back to UUID
     */
    public static UUID fromBytes(byte[] bytes) {
        if (bytes.length != 16) {
            throw new IllegalArgumentException("UUID requires exactly 16 bytes");
        }

        long mostSig = 0;
        long leastSig = 0;

        for (int i = 0; i < 8; i++) {
            mostSig = (mostSig << 8) | (bytes[i] & 0xff);
        }
        for (int i = 0; i < 8; i++) {
            leastSig = (leastSig << 8) | (bytes[i + 8] & 0xff);
        }

        return new UUID(mostSig, leastSig);
    }

    // Private helper methods

    private static UUID encodeTypeInUUID(UUID baseUuid, ObjectType type) {
        long mostSigBits = baseUuid.getMostSignificantBits();
        long leastSigBits = baseUuid.getLeastSignificantBits();

        // Encode type in the most significant byte
        int typeCode = type.getPrefix().hashCode() & 0xFF;
        mostSigBits &= 0x00ffffffffffffffL; // Clear most significant byte
        mostSigBits |= ((long) typeCode << 56);

        return new UUID(mostSigBits, leastSigBits);
    }

    private static String encodeBase62(long value) {
        if (value == 0) return "0";

        StringBuilder sb = new StringBuilder();
        long num = value;

        while (num > 0) {
            int remainder = (int) (num % 62);
            sb.append(BASE62_CHARS[remainder]);
            num = num / 62;
        }

        return sb.reverse().toString();
    }

    private static long decodeBase62(String base62) {
        long result = 0;
        long multiplier = 1;

        for (int i = base62.length() - 1; i >= 0; i--) {
            int digit = BASE62_ALPHABET.indexOf(base62.charAt(i));
            if (digit == -1) {
                throw new IllegalArgumentException("Invalid Base62 character: " + base62.charAt(i));
            }
            result += digit * multiplier;
            multiplier *= 62;
        }

        return result;
    }
}
