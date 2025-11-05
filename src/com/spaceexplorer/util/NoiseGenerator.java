package com.spaceexplorer.util;

import java.util.concurrent.ThreadLocalRandom;

/**
 * High-performance noise generation system for procedural terrain and space feature generation.
 * Provides multiple noise algorithms including Perlin, Simplex, Value noise, and fractal variants.
 * Optimized for space game procedural content generation including planets, asteroids, nebulae, and terrain.
 *
 * @author Space Explorer Development Team
 */
public class NoiseGenerator {

    // Noise types
    public enum NoiseType {
        PERLIN,
        SIMPLEX,
        VALUE,
        WORLEY,
        RIDGE,
        MARBLE,
        WOOD
    }

    // Fractal types
    public enum FractalType {
        FBM,           // Fractal Brownian Motion
        RIDGED,        // Ridged Multifractal
        HYBRID,        // Hybrid Multifractal
        HETERO,        // Heterogeneous Terrain
        HETERO_RIDGED  // Heterogeneous Ridged
    }

    // Seed for reproducible noise
    private final long seed;
    private final ThreadLocalRandom random;

    // Noise parameters
    private static final int PERM_SIZE = 256;
    private static final int PERM_MASK = PERM_SIZE - 1;
    private final byte[] permutation = new byte[PERM_SIZE * 2];
    private final float[] grad2 = {
         1,  1, -1,  1,  1, -1, -1, -1,
         1,  0, -1,  0,  0,  1,  0, -1,
         0.707f, 0.707f, -0.707f, 0.707f, 0.707f, -0.707f, -0.707f, -0.707f,
         1,  0, -1,  0,  0,  1,  0, -1
    };

    // Constructors
    public NoiseGenerator() {
        this(System.currentTimeMillis());
    }

    public NoiseGenerator(long seed) {
        this.seed = seed;
        this.random = ThreadLocalRandom.current();
        initializePermutation();
    }

    // Initialize permutation array with seeded randomness
    private void initializePermutation() {
        random.setSeed(seed);

        // Fill permutation array
        for (int i = 0; i < PERM_SIZE; i++) {
            permutation[i] = (byte) i;
        }

        // Shuffle using Fisher-Yates algorithm
        for (int i = PERM_SIZE - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            byte temp = permutation[i];
            permutation[i] = permutation[j];
            permutation[j] = temp;
        }

        // Duplicate the permutation
        for (int i = 0; i < PERM_SIZE; i++) {
            permutation[PERM_SIZE + i] = permutation[i];
        }
    }

    // Core Perlin noise functions
    private float fade(float t) {
        return t * t * t * (t * (t * 6 - 15) + 10);
    }

    private float lerp(float t, float a, float b) {
        return a + t * (b - a);
    }

    private float grad(int hash, float x, float y, float z) {
        int h = hash & 15;
        float u = h < 8 ? x : y;
        float v = h < 4 ? y : (h == 12 || h == 14 ? x : z);
        return ((h & 1) == 0 ? u : -u) + ((h & 2) == 0 ? v : -v);
    }

    // 2D Perlin noise
    public float perlin2(float x, float y) {
        int X = (int) Math.floor(x) & PERM_MASK;
        int Y = (int) Math.floor(y) & PERM_MASK;

        x -= Math.floor(x);
        y -= Math.floor(y);

        float u = fade(x);
        float v = fade(y);

        int A = permutation[X] + Y;
        int AA = permutation[A];
        int AB = permutation[A + 1];
        int B = permutation[X + 1] + Y;
        int BA = permutation[B];
        int BB = permutation[B + 1];

        return lerp(v,
            lerp(u, grad(permutation[AA], x, y, 0), grad(permutation[BA], x - 1, y, 0)),
            lerp(u, grad(permutation[AB], x, y - 1, 0), grad(permutation[BB], x - 1, y - 1, 0))
        );
    }

    // 3D Perlin noise
    public float perlin3(float x, float y, float z) {
        int X = (int) Math.floor(x) & PERM_MASK;
        int Y = (int) Math.floor(y) & PERM_MASK;
        int Z = (int) Math.floor(z) & PERM_MASK;

        x -= Math.floor(x);
        y -= Math.floor(y);
        z -= Math.floor(z);

        float u = fade(x);
        float v = fade(y);
        float w = fade(z);

        int A = permutation[X] + Y;
        int AA = permutation[A] + Z;
        int AB = permutation[A + 1] + Z;
        int B = permutation[X + 1] + Y;
        int BA = permutation[B] + Z;
        int BB = permutation[B + 1] + Z;

        return lerp(w,
            lerp(v,
                lerp(u, grad(permutation[AA], x, y, z), grad(permutation[BA], x - 1, y, z)),
                lerp(u, grad(permutation[AB], x, y - 1, z), grad(permutation[BB], x - 1, y - 1, z))
            ),
            lerp(v,
                lerp(u, grad(permutation[AA + 1], x, y, z - 1), grad(permutation[BA + 1], x - 1, y, z - 1)),
                lerp(u, grad(permutation[AB + 1], x, y - 1, z - 1), grad(permutation[BB + 1], x - 1, y - 1, z - 1))
            )
        );
    }

    // Simplex noise (faster for higher dimensions)
    private static final float SQRT_3 = 1.7320508075688772935274463415059f;
    private static final float F2 = 0.5f * (SQRT_3 - 1);
    private static final float G2 = (3 - SQRT_3) / 6;

    public float simplex2(float xin, float yin) {
        float n0, n1, n2;
        float s = (xin + yin) * F2;
        int i = (int) Math.floor(xin + s);
        int j = (int) Math.floor(yin + s);
        float t = (i + j) * G2;
        float X0 = i - t;
        float Y0 = j - t;
        float x0 = xin - X0;
        float y0 = yin - Y0;

        int i1, j1;
        if (x0 > y0) {
            i1 = 1;
            j1 = 0;
        } else {
            i1 = 0;
            j1 = 1;
        }

        float x1 = x0 - i1 + G2;
        float y1 = y0 - j1 + G2;
        float x2 = x0 - 1 + 2 * G2;
        float y2 = y0 - 1 + 2 * G2;

        int ii = i & PERM_MASK;
        int jj = j & PERM_MASK;
        int gi0 = permutation[ii + permutation[jj]] % 12;
        int gi1 = permutation[ii + i1 + permutation[jj + j1]] % 12;
        int gi2 = permutation[ii + 1 + permutation[jj + 1]] % 12;

        float t0 = 0.5f - x0 * x0 - y0 * y0;
        if (t0 < 0) {
            n0 = 0.0f;
        } else {
            t0 *= t0;
            n0 = t0 * t0 * grad(gi0, x0, y0, 0);
        }

        float t1 = 0.5f - x1 * x1 - y1 * y1;
        if (t1 < 0) {
            n1 = 0.0f;
        } else {
            t1 *= t1;
            n1 = t1 * t1 * grad(gi1, x1, y1, 0);
        }

        float t2 = 0.5f - x2 * x2 - y2 * y2;
        if (t2 < 0) {
            n2 = 0.0f;
        } else {
            t2 *= t2;
            n2 = t2 * t2 * grad(gi2, x2, y2, 0);
        }

        return 70.0f * (n0 + n1 + n2);
    }

    // Value noise
    public float value2(float x, float y) {
        int xi = (int) Math.floor(x) & PERM_MASK;
        int yi = (int) Math.floor(y) & PERM_MASK;

        float xf = x - Math.floor(x);
        float yf = y - Math.floor(y);

        float u = fade(xf);
        float v = fade(yf);

        int aa = permutation[xi + permutation[yi]];
        int ab = permutation[xi + permutation[yi + 1]];
        int ba = permutation[xi + 1 + permutation[yi]];
        int bb = permutation[xi + 1 + permutation[yi + 1]];

        float x1 = lerp(u, aa & 255, ba & 255) / 255.0f;
        float x2 = lerp(u, ab & 255, bb & 255) / 255.0f;

        return lerp(v, x1, x2) * 2.0f - 1.0f;
    }

    // Worley (Cellular) noise
    public float worley2(float x, float y) {
        int xi = (int) Math.floor(x);
        int yi = (int) Math.floor(y);

        float minDist = Float.MAX_VALUE;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                int cx = xi + dx;
                int cy = yi + dy;

                int hx = (cx * 374761393 + cy * 668265263) & PERM_MASK;
                int hy = (cx * 668265263 + cy * 374761393) & PERM_MASK;
                int hash = permutation[permutation[hx] ^ hy];

                float fx = cx + (hash & 15) / 15.0f;
                float fy = cy + ((hash >> 4) & 15) / 15.0f;

                float dxp = fx - x;
                float dyp = fy - y;
                float dist = dxp * dxp + dyp * dyp;

                if (dist < minDist) {
                    minDist = dist;
                }
            }
        }

        return (float) Math.sqrt(minDist);
    }

    // Fractal noise generation
    public float fractal2(float x, float y, FractalType type, int octaves, float frequency, float amplitude, float lacunarity, float gain) {
        float sum = 0.0f;
        float freq = frequency;
        float amp = amplitude;
        float maxValue = 0.0f;

        for (int i = 0; i < octaves; i++) {
            switch (type) {
                case FBM:
                    sum += amp * perlin2(x * freq, y * freq);
                    maxValue += amp;
                    break;
                case RIDGED:
                    float n = perlin2(x * freq, y * freq);
                    sum += amp * (1.0f - Math.abs(n));
                    maxValue += amp;
                    break;
                case HYBRID:
                    float n1 = perlin2(x * freq, y * freq);
                    float n2 = perlin2(x * freq * 2, y * freq * 2);
                    sum += amp * (n1 + n2 * 0.5f);
                    maxValue += amp * 1.5f;
                    break;
                case HETERO:
                    float n3 = perlin2(x * freq, y * freq);
                    float n4 = perlin2(x * freq * 2, y * freq * 2);
                    sum += amp * (n3 + n4 * 0.5f + 0.5f);
                    maxValue += amp * 2.0f;
                    break;
                case HETERO_RIDGED:
                    float n5 = perlin2(x * freq, y * freq);
                    float ridged = 1.0f - Math.abs(n5);
                    sum += amp * ridged;
                    maxValue += amp;
                    break;
            }

            freq *= lacunarity;
            amp *= gain;
        }

        if (maxValue > 0) {
            sum /= maxValue;
        }

        return sum;
    }

    public float fractal3(float x, float y, float z, FractalType type, int octaves, float frequency, float amplitude, float lacunarity, float gain) {
        float sum = 0.0f;
        float freq = frequency;
        float amp = amplitude;
        float maxValue = 0.0f;

        for (int i = 0; i < octaves; i++) {
            switch (type) {
                case FBM:
                    sum += amp * perlin3(x * freq, y * freq, z * freq);
                    maxValue += amp;
                    break;
                case RIDGED:
                    float n = perlin3(x * freq, y * freq, z * freq);
                    sum += amp * (1.0f - Math.abs(n));
                    maxValue += amp;
                    break;
                case HYBRID:
                    float n1 = perlin3(x * freq, y * freq, z * freq);
                    float n2 = perlin3(x * freq * 2, y * freq * 2, z * freq * 2);
                    sum += amp * (n1 + n2 * 0.5f);
                    maxValue += amp * 1.5f;
                    break;
                case HETERO:
                    float n3 = perlin3(x * freq, y * freq, z * freq);
                    float n4 = perlin3(x * freq * 2, y * freq * 2, z * freq * 2);
                    sum += amp * (n3 + n4 * 0.5f + 0.5f);
                    maxValue += amp * 2.0f;
                    break;
                case HETERO_RIDGED:
                    float n5 = perlin3(x * freq, y * freq, z * freq);
                    float ridged = 1.0f - Math.abs(n5);
                    sum += amp * ridged;
                    maxValue += amp;
                    break;
            }

            freq *= lacunarity;
            amp *= gain;
        }

        if (maxValue > 0) {
            sum /= maxValue;
        }

        return sum;
    }

    // Domain warping for more complex patterns
    public float domainWarp2(float x, float y, float warpStrength, float warpScale) {
        float wx = perlin2(x * warpScale + 100.0f, y * warpScale + 100.0f);
        float wy = perlin2(x * warpScale + 200.0f, y * warpScale + 200.0f);

        return perlin2(x + wx * warpStrength, y + wy * warpStrength);
    }

    public float domainWarp3(float x, float y, float z, float warpStrength, float warpScale) {
        float wx = perlin3(x * warpScale + 100.0f, y * warpScale + 100.0f, z * warpScale + 100.0f);
        float wy = perlin3(x * warpScale + 200.0f, y * warpScale + 200.0f, z * warpScale + 200.0f);
        float wz = perlin3(x * warpScale + 300.0f, y * warpScale + 300.0f, z * warpScale + 300.0f);

        return perlin3(x + wx * warpStrength, y + wy * warpStrength, z + wz * warpStrength);
    }

    // Space-specific noise functions
    public float asteroidField2(float x, float y, float density) {
        // Creates clustered asteroid fields
        float base = value2(x * 0.1f, y * 0.1f);
        float clusters = fractal2(x, y, FractalType.FBM, 3, 0.5f, 0.5f, 2.0f, 0.5f);
        return base * clusters * density;
    }

    public float nebulaDensity2(float x, float y, float z) {
        // Creates nebula-like density fields
        float large = fractal3(x, y, z, FractalType.FBM, 4, 0.02f, 0.5f, 2.0f, 0.5f);
        float fine = fractal3(x, y, z, FractalType.HYBRID, 3, 0.1f, 0.3f, 2.0f, 0.5f);
        float warped = domainWarp3(x, y, z, 2.0f, 0.05f);

        return Math.max(0, (large + fine + warped * 0.5f) / 2.0f);
    }

    public float planetaryTerrain2(float x, float y, float continentScale, float detailScale) {
        // Large continental features
        float continents = fractal2(x * continentScale, y * continentScale, FractalType.HETERO, 6, 1.0f, 0.6f, 2.0f, 0.5f);

        // Fine terrain details
        float details = fractal2(x * detailScale, y * detailScale, FractalType.FBM, 4, 1.0f, 0.3f, 2.0f, 0.5f);

        // Ridge mountains
        float mountains = fractal2(x * detailScale * 2, y * detailScale * 2, FractalType.RIDGED, 5, 1.0f, 0.2f, 2.1f, 0.6f);

        return continents + details + mountains;
    }

    public float asteroidSize(float x, float y, float baseSize) {
        // Generates asteroid sizes based on position
        float sizeNoise = Math.abs(fractal2(x, y, FractalType.RIDGED, 3, 0.5f, 1.0f, 2.0f, 0.6f));
        return baseSize * (0.5f + sizeNoise * 0.5f);
    }

    public float stellarDensity3(float x, float y, float z, float clusterStrength) {
        // Creates stellar density variations
        float large = fractal3(x, y, z, FractalType.FBM, 3, 0.01f, 0.7f, 2.0f, 0.5f);
        float clusters = fractal3(x, y, z, FractalType.HYBRID, 2, 0.1f, 0.5f, 3.0f, 0.7f);

        return Math.max(0, large + clusters * clusterStrength);
    }

    public float gasGiantBands2(float x, float y, float bandWidth, float turbulence) {
        // Creates gas giant atmospheric bands
        float bands = (float) Math.sin(y * bandWidth) * 0.5f + 0.5f;
        float turbulenceNoise = fractal2(x * 2, y * 2, FractalType.FBM, 4, 1.0f, 0.3f, 2.0f, 0.5f);

        return bands * (1.0f + turbulenceNoise * turbulence);
    }

    public float crystalFormation3(float x, float y, float z, float scale) {
        // Creates crystalline formations
        float crystal = Math.abs(fractal3(x * scale, y * scale, z * scale, FractalType.RIDGED, 5, 1.0f, 1.0f, 2.0f, 0.7f));
        float growth = perlin3(x * scale * 0.5f, y * scale * 0.5f, z * scale * 0.5f);

        return crystal + growth * 0.3f;
    }

    public float energyFlux2(float x, float y, float frequency, float amplitude) {
        // Creates energy flux patterns
        float wave = (float) Math.sin(x * frequency) * (float) Math.cos(y * frequency);
        float noise = fractal2(x, y, FractalType.FBM, 3, 2.0f, 0.2f, 2.0f, 0.5f);

        return wave * amplitude + noise;
    }

    // Utility methods
    public float normalize(float value) {
        return (value + 1.0f) * 0.5f;
    }

    public float normalize(float value, float min, float max) {
        return Math.max(0, Math.min(1, (value - min) / (max - min)));
    }

    public float remap(float value, float fromMin, float fromMax, float toMin, float toMax) {
        return toMin + (value - fromMin) * (toMax - toMin) / (fromMax - fromMin);
    }

    public float smoothStep(float edge0, float edge1, float x) {
        float t = Math.max(0, Math.min(1, (x - edge0) / (edge1 - edge0)));
        return t * t * (3 - 2 * t);
    }

    public float smootherStep(float edge0, float edge1, float x) {
        float t = Math.max(0, Math.min(1, (x - edge0) / (edge1 - edge0)));
        return t * t * t * (t * (t * 6 - 15) + 10);
    }

    // Static utility methods
    public static NoiseGenerator createSeeded(long seed) {
        return new NoiseGenerator(seed);
    }

    public static NoiseGenerator createRandom() {
        return new NoiseGenerator(System.currentTimeMillis());
    }

    public static NoiseGenerator createFromString(String seed) {
        long hash = seed.hashCode();
        if (hash == 0) hash = 1;
        return new NoiseGenerator(hash);
    }

    public long getSeed() {
        return seed;
    }

    // Conservative get/set for permutation array
    public byte[] getPermutation() {
        return permutation.clone();
    }

    public void setPermutation(byte[] permutation) {
        if (permutation.length >= PERM_SIZE * 2) {
            System.arraycopy(permutation, 0, this.permutation, 0, PERM_SIZE * 2);
        }
    }
}
