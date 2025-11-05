package com.spaceexplorer.util;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Comprehensive random utilities class for procedural generation and random number generation.
 * Provides high-performance, thread-safe random generation with support for various distributions,
 * seeded generation for reproducibility, and specialized methods for space game procedural content.
 *
 * @author Space Explorer Development Team
 */
public class RandomUtil {

    // Thread-safe random instance with global seed for reproducibility
    private static final AtomicLong GLOBAL_SEED = new AtomicLong(System.nanoTime());
    private static final ThreadLocal<Random> THREAD_RANDOM = ThreadLocal.withInitial(RandomUtil::createRandom);

    // Predefined seeds for different systems
    public static final long UNIVERSE_SEED = 123456789L;
    public static final long TERRAIN_SEED = 987654321L;
    public static final long STELLAR_SEED = 456789123L;
    public static final long FACTION_SEED = 789123456L;
    public static final long PLANET_SEED = 321654987L;
    public static final long LIFE_SEED = 654321789L;

    /**
     * Create a random number generator with a specific seed for reproducibility
     */
    public static Random createSeededRandom(long seed) {
        return new Random(seed);
    }

    /**
     * Create a random number generator with the global seed
     */
    public static Random createRandom() {
        return new Random(GLOBAL_SEED.getAndIncrement());
    }

    /**
     * Get the thread-local random number generator
     */
    public static Random getThreadRandom() {
        return THREAD_RANDOM.get();
    }

    /**
     * Set the global seed for all random number generators
     */
    public static void setGlobalSeed(long seed) {
        GLOBAL_SEED.set(seed);
        THREAD_RANDOM.remove(); // Clear thread-local to use new seed
    }

    /**
     * Basic random number generation methods
     */
    public static int nextInt() {
        return getThreadRandom().nextInt();
    }

    public static int nextInt(int bound) {
        return getThreadRandom().nextInt(bound);
    }

    public static int nextInt(int origin, int bound) {
        return getThreadRandom().nextInt(origin, bound);
    }

    public static long nextLong() {
        return getThreadRandom().nextLong();
    }

    public static long nextLong(long bound) {
        return getThreadRandom().nextLong(bound);
    }

    public static long nextLong(long origin, long bound) {
        return getThreadRandom().nextLong(origin, bound);
    }

    public static float nextFloat() {
        return getThreadRandom().nextFloat();
    }

    public static float nextFloat(float origin, float bound) {
        return origin + nextFloat() * (bound - origin);
    }

    public static double nextDouble() {
        return getThreadRandom().nextDouble();
    }

    public static double nextDouble(double origin, double bound) {
        return origin + nextDouble() * (bound - origin);
    }

    public static boolean nextBoolean() {
        return getThreadRandom().nextBoolean();
    }

    /**
     * Generate random bytes
     */
    public static void nextBytes(byte[] bytes) {
        getThreadRandom().nextBytes(bytes);
    }

    /**
     * Gaussian distribution (Normal distribution)
     */
    public static double nextGaussian() {
        return getThreadRandom().nextGaussian();
    }

    public static double nextGaussian(double mean, double stdDev) {
        return mean + nextGaussian() * stdDev;
    }

    /**
     * Exponential distribution
     */
    public static double nextExponential(double lambda) {
        return -Math.log(1.0 - nextDouble()) / lambda;
    }

    /**
     * Uniform distribution between min and max
     */
    public static int nextUniformInt(int min, int max) {
        return nextInt(min, max + 1);
    }

    public static float nextUniformFloat(float min, float max) {
        return nextFloat(min, max);
    }

    public static double nextUniformDouble(double min, double max) {
        return nextDouble(min, max);
    }

    /**
     * Poisson distribution for discrete events
     */
    public static int nextPoisson(double lambda) {
        if (lambda <= 0) return 0;
        if (lambda < 30) {
            // Use direct method for small lambda
            int k = 0;
            double p = 1.0;
            double L = Math.exp(-lambda);
            do {
                k++;
                p *= nextDouble();
            } while (p > L);
            return k - 1;
        } else {
            // Use normal approximation for large lambda
            return (int) Math.round(nextGaussian(lambda, Math.sqrt(lambda)));
        }
    }

    /**
     * Gamma distribution
     */
    public static double nextGamma(double shape, double scale) {
        if (shape <= 0 || scale <= 0) {
            throw new IllegalArgumentException("Shape and scale must be positive");
        }

        if (shape < 1) {
            // Use boost method for shape < 1
            return nextGamma(shape + 1, scale) * Math.pow(nextDouble(), 1.0 / shape);
        }

        // Use Marsaglia and Tsang method for shape >= 1
        Random random = getThreadRandom();
        double d = shape - 1.0/3.0;
        double c = 1.0 / Math.sqrt(9.0 * d);

        while (true) {
            double x = nextGaussian();
            double v = 1.0 + c * x;

            if (v <= 0) continue;
            v = v * v * v;
            double u = nextDouble();

            if (u < 1 - 0.0331 * x * x * x * x) {
                return d * v * scale;
            }

            if (Math.log(u) < 0.5 * x * x + d * (1 - v + Math.log(v))) {
                return d * v * scale;
            }
        }
    }

    /**
     * Beta distribution
     */
    public static double nextBeta(double alpha, double beta) {
        if (alpha <= 0 || beta <= 0) {
            throw new IllegalArgumentException("Alpha and beta must be positive");
        }

        double x = nextGamma(alpha, 1);
        double y = nextGamma(beta, 1);
        return x / (x + y);
    }

    /**
     * Dirichlet distribution for multiple probabilities
     */
    public static double[] nextDirichlet(double... alpha) {
        double[] sample = new double[alpha.length];
        double sum = 0;

        for (int i = 0; i < alpha.length; i++) {
            sample[i] = nextGamma(alpha[i], 1);
            sum += sample[i];
        }

        for (int i = 0; i < sample.length; i++) {
            sample[i] /= sum;
        }

        return sample;
    }

    /**
     * Selection utilities
     */
    @SafeVarargs
    public static <T> T nextChoice(T... choices) {
        if (choices.length == 0) {
            throw new IllegalArgumentException("Choices array cannot be empty");
        }
        return choices[nextInt(choices.length)];
    }

    public static <T> T nextChoice(List<T> choices) {
        if (choices.isEmpty()) {
            throw new IllegalArgumentException("Choices list cannot be empty");
        }
        return choices.get(nextInt(choices.size()));
    }

    public static <T> T nextChoice(Set<T> choices) {
        if (choices.isEmpty()) {
            throw new IllegalArgumentException("Choices set cannot be empty");
        }
        int index = nextInt(choices.size());
        int i = 0;
        for (T choice : choices) {
            if (i++ == index) {
                return choice;
            }
        }
        return null; // Should never reach here
    }

    /**
     * Weighted random selection
     */
    public static <T> T nextWeightedChoice(Map<T, Double> weights) {
        if (weights.isEmpty()) {
            throw new IllegalArgumentException("Weights map cannot be empty");
        }

        double totalWeight = 0;
        for (Double weight : weights.values()) {
            totalWeight += weight;
        }

        double randomWeight = nextDouble() * totalWeight;
        double cumulativeWeight = 0;

        for (Map.Entry<T, Double> entry : weights.entrySet()) {
            cumulativeWeight += entry.getValue();
            if (randomWeight <= cumulativeWeight) {
                return entry.getKey();
            }
        }

        return weights.keySet().iterator().next(); // Fallback
    }

    /**
     * Random sampling without replacement
     */
    public static int[] nextSample(int n, int k) {
        if (k > n) {
            throw new IllegalArgumentException("Sample size cannot be larger than population");
        }

        int[] population = new int[n];
        for (int i = 0; i < n; i++) {
            population[i] = i;
        }

        int[] sample = new int[k];
        for (int i = 0; i < k; i++) {
            int j = nextInt(i, n);
            sample[i] = population[j];
            population[j] = population[i];
        }

        Arrays.sort(sample);
        return sample;
    }

    public static <T> List<T> nextSample(List<T> list, int k) {
        if (k > list.size()) {
            throw new IllegalArgumentException("Sample size cannot be larger than list size");
        }

        List<T> result = new ArrayList<>(k);
        int[] indices = nextSample(list.size(), k);

        for (int index : indices) {
            result.add(list.get(index));
        }

        return result;
    }

    /**
     * Random shuffling
     */
    public static void shuffle(int[] array) {
        Random random = getThreadRandom();
        for (int i = array.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int temp = array[i];
            array[i] = array[j];
            array[j] = temp;
        }
    }

    public static <T> void shuffle(List<T> list) {
        getThreadRandom().shuffle(list);
    }

    public static <T> List<T> shuffled(List<T> list) {
        List<T> result = new ArrayList<>(list);
        shuffle(result);
        return result;
    }

    /**
     * Space-specific random generation utilities
     */

    /**
     * Generate a random unit vector on a sphere
     */
    public static Vector3f nextUnitVector3() {
        float theta = nextFloat(0, (float) (2 * Math.PI));
        float z = nextFloat(-1, 1);
        float r = (float) Math.sqrt(1 - z * z);

        return new Vector3f(
            r * (float) Math.cos(theta),
            r * (float) Math.sin(theta),
            z
        );
    }

    /**
     * Generate a random vector within a sphere
     */
    public static Vector3f nextVector3InSphere(float radius) {
        return nextUnitVector3().multiply(nextFloat(0, radius));
    }

    /**
     * Generate a random vector within a cube
     */
    public static Vector3f nextVector3InCube(float min, float max) {
        return new Vector3f(
            nextUniformFloat(min, max),
            nextUniformFloat(min, max),
            nextUniformFloat(min, max)
        );
    }

    /**
     * Generate a random color
     */
    public static Color nextColor() {
        return new Color(
            nextUniformFloat(0, 1),
            nextUniformFloat(0, 1),
            nextUniformFloat(0, 1),
            1.0f
        );
    }

    /**
     * Generate a random color in a specific range
     */
    public static Color nextColor(float minR, float maxR, float minG, float maxG, float minB, float maxB) {
        return new Color(
            nextUniformFloat(minR, maxR),
            nextUniformFloat(minG, maxG),
            nextUniformFloat(minB, maxB),
            1.0f
        );
    }

    /**
     * Generate a random star color based on spectral type
     */
    public static Color nextStarColor() {
        double[] spectralTypeWeights = {
            0.00003, // O5
            0.00013, // B0
            0.006,   // A0
            0.06,    // F0
            0.3,     // G0
            0.76,    // K0
            3.2,     // M0
            0.0      // Remaining types
        };

        // Create cumulative weights
        double totalWeight = 0;
        for (double weight : spectralTypeWeights) {
            totalWeight += weight;
        }

        double randomWeight = nextDouble() * totalWeight;
        double cumulativeWeight = 0;

        // Color ranges for different spectral types
        float[] redRange, greenRange, blueRange;

        for (int i = 0; i < spectralTypeWeights.length; i++) {
            cumulativeWeight += spectralTypeWeights[i];
            if (randomWeight <= cumulativeWeight) {
                // Assign color ranges based on spectral type
                switch (i) {
                    case 0: // O5 - Blue
                        redRange = new float[]{0.2f, 0.4f};
                        greenRange = new float[]{0.4f, 0.6f};
                        blueRange = new float[]{0.8f, 1.0f};
                        break;
                    case 1: // B0 - Blue-white
                        redRange = new float[]{0.4f, 0.6f};
                        greenRange = new float[]{0.6f, 0.8f};
                        blueRange = new float[]{0.8f, 1.0f};
                        break;
                    case 2: // A0 - White
                        redRange = new float[]{0.8f, 1.0f};
                        greenRange = new float[]{0.8f, 1.0f};
                        blueRange = new float[]{0.8f, 1.0f};
                        break;
                    case 3: // F0 - Yellow-white
                        redRange = new float[]{1.0f, 1.0f};
                        greenRange = new float[]{0.9f, 1.0f};
                        blueRange = new float[]{0.7f, 0.9f};
                        break;
                    case 4: // G0 - Yellow (like Sun)
                        redRange = new float[]{1.0f, 1.0f};
                        greenRange = new float[]{0.8f, 0.9f};
                        blueRange = new float[]{0.4f, 0.6f};
                        break;
                    case 5: // K0 - Orange
                        redRange = new float[]{1.0f, 1.0f};
                        greenRange = new float[]{0.5f, 0.8f};
                        blueRange = new float[]{0.1f, 0.4f};
                        break;
                    case 6: // M0 - Red
                        redRange = new float[]{0.8f, 1.0f};
                        greenRange = new float[]{0.1f, 0.3f};
                        blueRange = new float[]{0.0f, 0.2f};
                        break;
                    default: // Red
                        redRange = new float[]{0.6f, 1.0f};
                        greenRange = new float[]{0.0f, 0.2f};
                        blueRange = new float[]{0.0f, 0.1f};
                        break;
                }

                return nextColor(redRange[0], redRange[1], greenRange[0], greenRange[1],
                                blueRange[0], blueRange[1]);
            }
        }

        return nextColor(); // Fallback
    }

    /**
     * Generate a random planet mass in Earth masses
     */
    public static double nextPlanetMass() {
        // Use a log-normal distribution for planet masses
        // Most planets are small (Earth-like) with occasional gas giants
        double logMass = nextGaussian(0.0, 1.0); // Log-normal distribution
        return Math.exp(logMass) * 1.0; // Center around 1 Earth mass
    }

    /**
     * Generate a random orbital radius in AU (Astronomical Units)
     */
    public static double nextOrbitalRadiusAU() {
        // Use a power law distribution for orbital radii
        // Many planets close to star, fewer farther out
        double power = -1.5; // Power law exponent
        double minRadius = 0.1;
        double maxRadius = 50.0;

        double u = nextDouble();
        double radius = Math.pow(
            u * (Math.pow(maxRadius, power + 1) - Math.pow(minRadius, power + 1)) + Math.pow(minRadius, power + 1),
            1.0 / (power + 1)
        );

        return Math.max(minRadius, Math.min(maxRadius, radius));
    }

    /**
     * Generate a random name using syllable combination
     */
    public static String nextName() {
        String[] consonants = {"b", "c", "d", "f", "g", "h", "j", "k", "l", "m", "n", "p", "q", "r", "s", "t", "v", "w", "x", "y", "z",
                              "br", "cr", "dr", "fr", "gr", "pr", "tr", "kl", "pl", "gl", "th", "sh", "ch", "ph", "st"};
        String[] vowels = {"a", "e", "i", "o", "u", "ae", "ai", "au", "ea", "ei", "ie", "oa", "oi", "oo", "ou", "ua", "ue", "ui"};
        String[] endings = {"", "", "", "on", "us", "ax", "ex", "ix", "ox", "um", "an", "en", "in", "on", "un", "ar", "er", "ir", "or", "ur"};

        int syllableCount = nextInt(2, 4);
        StringBuilder name = new StringBuilder();

        for (int i = 0; i < syllableCount; i++) {
            if (i == 0) {
                // First syllable - capital letter
                String consonant = nextChoice(consonants);
                String vowel = nextChoice(vowels);
                name.append(Character.toUpperCase(consonant.charAt(0))).append(consonant.substring(1)).append(vowel);
            } else {
                name.append(nextChoice(consonants)).append(nextChoice(vowels));
            }
        }

        name.append(nextChoice(endings));
        return name.toString();
    }

    /**
     * Generate a random galaxy name
     */
    public static String nextGalaxyName() {
        String[] prefixes = {"NGC", "IC", "M", "PGC", "UGC", "ESO", "MCG", "IRAS", "UGC", "CGCG", "ZWG", "KUG", "VV", "Arp", "MCN"};
        String[] descriptors = {"Spiral", "Elliptical", "Irregular", "Dwarf", "Giant", "Cluster", "Nebula", "Cloud", "Galaxy", "System"};
        String[] uniqueIdentifiers = {"Alpha", "Beta", "Gamma", "Delta", "Sigma", "Omega", "Prime", "Major", "Minor", "Central", "Edge"};

        double choice = nextDouble();

        if (choice < 0.3) {
            // NGC-style designation
            int number = nextInt(1, 999999);
            return nextChoice(prefixes) + " " + number;
        } else if (choice < 0.6) {
            // Descriptive name
            return nextChoice(descriptors) + " " + nextName();
        } else {
            // Unique identifier
            return nextChoice(uniqueIdentifiers) + " " + nextName();
        }
    }

    /**
     * Utility method to create a random permutation of integers
     */
    public static int[] permutation(int n) {
        int[] array = new int[n];
        for (int i = 0; i < n; i++) {
            array[i] = i;
        }
        shuffle(array);
        return array;
    }

    /**
     * Generate a random UUID-like identifier for game objects
     */
    public static String nextObjectId() {
        return String.format("%016x", nextLong()) + String.format("%016x", nextLong());
    }

    /**
     * Generate a random seed based on current time and system properties
     */
    public static long generateSeed() {
        Random random = new Random();
        random.setSeed(System.nanoTime());
        random.setSeed(random.nextLong() ^ System.currentTimeMillis());
        random.setSeed(random.nextLong() ^ Runtime.getRuntime().freeMemory());
        return random.nextLong();
    }

    /**
     * Create a deterministic seed from multiple sources
     */
    public static long createDeterministicSeed(Object... sources) {
        Random random = new Random(UNIVERSE_SEED);
        for (Object source : sources) {
            random.setSeed(source.hashCode() ^ random.nextLong());
        }
        return random.nextLong();
    }
}
