package com.spaceexplorer.util;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Comprehensive mathematical utilities class for space game calculations.
 * Provides mathematical constants, functions, and operations optimized for
 * space simulation, physics, graphics, and game mechanics.
 *
 * @author Space Explorer Development Team
 */
public class MathUtil {

    // Mathematical constants
    public static final float PI = 3.14159265358979323846f;
    public static final float TWO_PI = 6.28318530717958647692f;
    public static final float HALF_PI = 1.57079632679489661923f;
    public static final float QUARTER_PI = 0.78539816339744830962f;
    public static final float INV_PI = 0.31830988618379067154f;
    public static final float INV_TWO_PI = 0.15915494309189533577f;

    public static final float E = 2.71828182845904523536f;
    public static final float SQRT_2 = 1.41421356237309504880f;
    public static final float SQRT_3 = 1.73205080756887729353f;
    public static final float SQRT_5 = 2.23606797749978969640f;
    public static final float SQRT_6 = 2.44948974278317809820f;
    public static final float SQRT_7 = 2.64575131106459059050f;
    public static final float SQRT_8 = 2.82842712474619009760f;

    public static final float GOLDEN_RATIO = 1.61803398874989484820f;
    public static final float SILVER_RATIO = 2.41421356237309504880f;

    // Physics constants (in appropriate units)
    public static final float SPEED_OF_LIGHT = 299792458.0f; // m/s
    public static final float GRAVITATIONAL_CONSTANT = 6.67430e-11f; // m³/(kg⋅s²)
    public static final float EARTH_MASS = 5.972e24f; // kg
    public static final float EARTH_RADIUS = 6371000.0f; // m
    public static final float ASTRONOMICAL_UNIT = 1.496e11f; // m
    public static final float LUNAR_DISTANCE = 384400000.0f; // m
    public static final float EARTH_SURFACE_GRAVITY = 9.81f; // m/s²

    // Space game scale constants
    public static final float GALACTIC_RADIUS = 5.0e20f; // m (approximate)
    public static final float SOLAR_SYSTEM_RADIUS = 1.0e13f; // m (far edge of solar system)
    public static final float PLANETARY_RADIUS_RANGE = 0.1f; // relative to Earth
    public static final float STELLAR_MASS_RANGE = 0.1f; // relative to Sun
    public static final float ORBITAL_VELOCITY_MIN = 1000.0f; // m/s
    public static final float ORBITAL_VELOCITY_MAX = 70000.0f; // m/s

    // Numerical constants
    public static final float EPSILON = 1e-6f;
    public static final float FLOAT_EPSILON = 1.1920929e-7f;
    public static final double DOUBLE_EPSILON = 2.220446049250313e-16;
    public static final float INFINITY = Float.POSITIVE_INFINITY;
    public static final float NEG_INFINITY = Float.NEGATIVE_INFINITY;
    public static final float NaN = Float.NaN;

    // Golden angle for spiral distributions
    public static final float GOLDEN_ANGLE = PI * (3 - SQRT_5); // 2.39996322972865332

    // Conversion factors
    public static final float DEGREES_TO_RADIANS = PI / 180.0f;
    public static final float RADIANS_TO_DEGREES = 180.0f / PI;
    public static final float METERS_TO_AU = 1.0f / ASTRONOMICAL_UNIT;
    public static final float AU_TO_METERS = ASTRONOMICAL_UNIT;
    public static final float KILOMETERS_TO_AU = 1.0f / (ASTRONOMICAL_UNIT / 1000.0f);
    public static final float SECONDS_TO_YEAR = 1.0f / (365.25f * 24.0f * 3600.0f);

    // Common fractions
    public static final float ONE_THIRD = 1.0f / 3.0f;
    public static final float TWO_THIRDS = 2.0f / 3.0f;
    public static final float ONE_HALF = 0.5f;
    public static final float THREE_HALFS = 1.5f;
    public static final float FOUR_THIRDS = 4.0f / 3.0f;
    public static final float THREE_QUARTERS = 0.75f;

    // Statistical distributions
    public static final float NORMAL_DISTRIBUTION_SQRT_2PI = (float) Math.sqrt(2 * Math.PI);

    // Private constructor to prevent instantiation
    private MathUtil() {
        throw new AssertionError("MathUtil should not be instantiated");
    }

    // Basic mathematical operations
    public static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    public static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    public static long clamp(long value, long min, long max) {
        return Math.max(min, Math.min(max, value));
    }

    public static float saturate(float value) {
        return clamp(value, 0.0f, 1.0f);
    }

    public static float lerp(float a, float b, float t) {
        return a + (b - a) * clamp(t, 0.0f, 1.0f);
    }

    public static double lerp(double a, double b, double t) {
        return a + (b - a) * clamp(t, 0.0, 1.0);
    }

    public static Vector3f lerp(Vector3f a, Vector3f b, float t) {
        return a.lerp(b, t);
    }

    public static float invLerp(float a, float b, float value) {
        if (Math.abs(b - a) < EPSILON) return 0.0f;
        return clamp((value - a) / (b - a), 0.0f, 1.0f);
    }

    public static float remap(float value, float fromMin, float fromMax, float toMin, float toMax) {
        float t = invLerp(fromMin, fromMax, value);
        return lerp(toMin, toMax, t);
    }

    // Sign and absolute value operations
    public static int sign(int value) {
        return (value > 0) - (value < 0);
    }

    public static float sign(float value) {
        return (value > 0) ? 1.0f : (value < 0) ? -1.0f : 0.0f;
    }

    public static double sign(double value) {
        return (value > 0) ? 1.0 : (value < 0) ? -1.0 : 0.0;
    }

    public static float abs(int value) {
        return Math.abs(value);
    }

    public static float abs(float value) {
        return Math.abs(value);
    }

    public static double abs(double value) {
        return Math.abs(value);
    }

    public static Vector3f abs(Vector3f v) {
        return v.abs();
    }

    // Power and root operations
    public static float pow2(float x) {
        return x * x;
    }

    public static float pow3(float x) {
        return x * x * x;
    }

    public static float pow4(float x) {
        float x2 = x * x;
        return x2 * x2;
    }

    public static float pow5(float x) {
        float x2 = x * x;
        return x2 * x2 * x;
    }

    public static float pow(float base, float exponent) {
        return (float) Math.pow(base, exponent);
    }

    public static float sqrt(float x) {
        return (float) Math.sqrt(x);
    }

    public static float cbrt(float x) {
        return (float) Math.cbrt(x);
    }

    public static float hypot(float x, float y) {
        return (float) Math.hypot(x, y);
    }

    public static float hypot(float x, float y, float z) {
        return (float) Math.sqrt(x * x + y * y + z * z);
    }

    public static float invSqrt(float x) {
        return 1.0f / (float) Math.sqrt(x);
    }

    // Trigonometric operations with degrees support
    public static float sin(float angle) {
        return (float) Math.sin(angle);
    }

    public static float cos(float angle) {
        return (float) Math.cos(angle);
    }

    public static float tan(float angle) {
        return (float) Math.tan(angle);
    }

    public static float asin(float value) {
        return (float) Math.asin(value);
    }

    public static float acos(float value) {
        return (float) Math.acos(value);
    }

    public static float atan(float value) {
        return (float) Math.atan(value);
    }

    public static float atan2(float y, float x) {
        return (float) Math.atan2(y, x);
    }

    // Degrees/radians conversion
    public static float toRadians(float degrees) {
        return degrees * DEGREES_TO_RADIANS;
    }

    public static float toDegrees(float radians) {
        return radians * RADIANS_TO_DEGREES;
    }

    public static float wrapAngle(float angle) {
        // Wrap angle to [-PI, PI]
        angle = (float) Math.IEEEremainder(angle, TWO_PI);
        if (angle <= -PI) angle += TWO_PI;
        else if (angle > PI) angle -= TWO_PI;
        return angle;
    }

    public static float wrapAngleDegrees(float degrees) {
        // Wrap angle to [-180, 180]
        degrees = degrees % 360.0f;
        if (degrees <= -180.0f) degrees += 360.0f;
        else if (degrees > 180.0f) degrees -= 360.0f;
        return degrees;
    }

    public static float normalizeAngle(float angle) {
        // Normalize angle to [0, 2PI)
        angle = angle % TWO_PI;
        if (angle < 0) angle += TWO_PI;
        return angle;
    }

    public static float normalizeAngleDegrees(float degrees) {
        // Normalize angle to [0, 360)
        degrees = degrees % 360.0f;
        if (degrees < 0) degrees += 360.0f;
        return degrees;
    }

    // Exponential and logarithmic operations
    public static float exp(float x) {
        return (float) Math.exp(x);
    }

    public static float exp2(float x) {
        return (float) Math.pow(2.0, x);
    }

    public static float log(float x) {
        return (float) Math.log(x);
    }

    public static float log2(float x) {
        return (float) (Math.log(x) / Math.log(2.0));
    }

    public static float log10(float x) {
        return (float) Math.log10(x);
    }

    public static float log(float base, float value) {
        return (float) (Math.log(value) / Math.log(base));
    }

    public static float ln1p(float x) {
        return (float) Math.log1p(x);
    }

    public static float expm1(float x) {
        return (float) Math.expm1(x);
    }

    // Interpolation and easing functions
    public static float smoothStep(float edge0, float edge1, float x) {
        float t = saturate(invLerp(edge0, edge1, x));
        return t * t * (3.0f - 2.0f * t);
    }

    public static float smootherStep(float edge0, float edge1, float x) {
        float t = saturate(invLerp(edge0, edge1, x));
        return t * t * t * (t * (t * 6.0f - 15.0f) + 10.0f);
    }

    public static float smoothPulse(float edge0, float edge1, float edge2, float edge3, float x) {
        return smoothStep(edge0, edge1, x) - smoothStep(edge2, edge3, x);
    }

    public static float easeInQuad(float t) {
        return t * t;
    }

    public static float easeOutQuad(float t) {
        return 1.0f - (1.0f - t) * (1.0f - t);
    }

    public static float easeInOutQuad(float t) {
        return t < 0.5f ? 2.0f * t * t : 1.0f - (float) Math.pow(-2.0f * t + 2.0f, 2.0f) / 2.0f;
    }

    public static float easeInCubic(float t) {
        return t * t * t;
    }

    public static float easeOutCubic(float t) {
        return 1.0f - (float) Math.pow(1.0f - t, 3.0f);
    }

    public static float easeInOutCubic(float t) {
        return t < 0.5f ? 4.0f * t * t * t : 1.0f - (float) Math.pow(-2.0f * t + 2.0f, 3.0f) / 2.0f;
    }

    public static float easeInSine(float t) {
        return 1.0f - cos(t * HALF_PI);
    }

    public static float easeOutSine(float t) {
        return sin(t * HALF_PI);
    }

    public static float easeInOutSine(float t) {
        return -(cos(PI * t) - 1.0f) / 2.0f;
    }

    public static float easeInExpo(float t) {
        return t == 0.0f ? 0.0f : pow2(10.0f * (t - 1.0f));
    }

    public static float easeOutExpo(float t) {
        return t == 1.0f ? 1.0f : 1.0f - pow2(-10.0f * t);
    }

    public static float easeInOutExpo(float t) {
        return t == 0.0f || t == 1.0f ? t :
               t < 0.5f ? pow2(20.0f * t - 10.0f) / 2.0f :
               (2.0f - pow2(-20.0f * t + 10.0f)) / 2.0f;
    }

    // Statistical functions
    public static float min(float a, float b) {
        return Math.min(a, b);
    }

    public static float min(float a, float b, float c) {
        return Math.min(a, Math.min(b, c));
    }

    public static float min(float... values) {
        if (values.length == 0) return 0.0f;
        float min = values[0];
        for (int i = 1; i < values.length; i++) {
            min = Math.min(min, values[i]);
        }
        return min;
    }

    public static float max(float a, float b) {
        return Math.max(a, b);
    }

    public static float max(float a, float b, float c) {
        return Math.max(a, Math.max(b, c));
    }

    public static float max(float... values) {
        if (values.length == 0) return 0.0f;
        float max = values[0];
        for (int i = 1; i < values.length; i++) {
            max = Math.max(max, values[i]);
        }
        return max;
    }

    public static float sum(float... values) {
        float sum = 0.0f;
        for (float value : values) {
            sum += value;
        }
        return sum;
    }

    public static float average(float... values) {
        if (values.length == 0) return 0.0f;
        return sum(values) / values.length;
    }

    public static float variance(float... values) {
        float avg = average(values);
        float variance = 0.0f;
        for (float value : values) {
            float diff = value - avg;
            variance += diff * diff;
        }
        return variance / values.length;
    }

    public static float standardDeviation(float... values) {
        return (float) Math.sqrt(variance(values));
    }

    public static float median(float... values) {
        if (values.length == 0) return 0.0f;

        float[] sorted = values.clone();
        Arrays.sort(sorted);

        int middle = sorted.length / 2;
        if (sorted.length % 2 == 0) {
            return (sorted[middle - 1] + sorted[middle]) / 2.0f;
        } else {
            return sorted[middle];
        }
    }

    // Geometric functions
    public static float distance(float x1, float y1, float x2, float y2) {
        return hypot(x2 - x1, y2 - y1);
    }

    public static float distance(float x1, float y1, float z1, float x2, float y2, float z2) {
        return hypot(x2 - x1, y2 - y1, z2 - z1);
    }

    public static float distanceSquared(float x1, float y1, float x2, float y2) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        return dx * dx + dy * dy;
    }

    public static float distanceSquared(float x1, float y1, float z1, float x2, float y2, float z2) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float dz = z2 - z1;
        return dx * dx + dy * dy + dz * dz;
    }

    public static float angleBetween(float x1, float y1, float x2, float y2) {
        return (float) Math.atan2(y2 - y1, x2 - x1);
    }

    public static float angleBetween(Vector3f a, Vector3f b) {
        return (float) Math.acos(clamp(a.dot(b) / (a.length() * b.length()), -1.0f, 1.0f));
    }

    public static Vector3f sphericalToCartesian(float radius, float theta, float phi) {
        // theta: azimuthal angle (0 to 2π), phi: polar angle (0 to π)
        float sinPhi = sin(phi);
        return new Vector3f(
            radius * sinPhi * cos(theta),
            radius * cos(phi),
            radius * sinPhi * sin(theta)
        );
    }

    public static Vector3f cartesianToSpherical(Vector3f v) {
        float radius = v.length();
        if (radius < EPSILON) {
            return new Vector3f(0, 0, 0);
        }

        float theta = (float) Math.atan2(v.getZ(), v.getX()); // azimuthal
        float phi = (float) Math.acos(clamp(v.getY() / radius, -1.0f, 1.0f)); // polar

        return new Vector3f(radius, theta, phi);
    }

    public static Vector3f polarToCartesian(float radius, float angle) {
        return new Vector3f(
            radius * cos(angle),
            radius * sin(angle),
            0
        );
    }

    public static Vector3f cartesianToPolar(Vector3f v) {
        float radius = hypot(v.getX(), v.getY());
        float angle = (float) Math.atan2(v.getY(), v.getX());
        return new Vector3f(radius, angle, 0);
    }

    // Space-specific calculations
    public static float orbitalVelocity(float mass, float radius) {
        // v = sqrt(GM/r) for circular orbit
        return (float) Math.sqrt(GRAVITATIONAL_CONSTANT * mass / radius);
    }

    public static float escapeVelocity(float mass, float radius) {
        // v = sqrt(2GM/r)
        return (float) Math.sqrt(2 * GRAVITATIONAL_CONSTANT * mass / radius);
    }

    public static float orbitalPeriod(float semiMajorAxis, float centralMass) {
        // T = 2π * sqrt(a³/GM)
        return TWO_PI * (float) Math.sqrt(Math.pow(semiMajorAxis, 3) / (GRAVITATIONAL_CONSTANT * centralMass));
    }

    public static float keplerEccentricAnomaly(float meanAnomaly, float eccentricity, int iterations) {
        // Solve Kepler's equation: M = E - e*sin(E)
        float eccentricAnomaly = meanAnomaly;

        for (int i = 0; i < iterations; i++) {
            float derivative = 1.0f - eccentricity * cos(eccentricAnomaly);
            float function = eccentricAnomaly - eccentricity * sin(eccentricAnomaly) - meanAnomaly;
            eccentricAnomaly -= function / derivative;
        }

        return eccentricAnomaly;
    }

    public static Vector3f orbitalPosition(float semiMajorAxis, float eccentricity, float inclination,
                                         float longitudeOfAscendingNode, float argumentOfPeriapsis,
                                         float meanAnomaly, int iterations) {
        // Calculate position in orbital plane
        float eccentricAnomaly = keplerEccentricAnomaly(meanAnomaly, eccentricity, iterations);
        float trueAnomaly = 2.0f * (float) Math.atan2(
            sqrt(1 + eccentricity) * sin(eccentricAnomaly / 2.0f),
            sqrt(1 - eccentricity) * cos(eccentricAnomaly / 2.0f)
        );

        float radius = semiMajorAxis * (1 - eccentricity * eccentricity) / (1 + eccentricity * cos(trueAnomaly));

        // Position in orbital plane
        Vector3f orbitalPos = new Vector3f(
            radius * cos(trueAnomaly),
            radius * sin(trueAnomaly),
            0
        );

        // Apply rotations to get position in 3D space
        Quaternion q1 = new Quaternion(longitudeOfAscendingNode, 0, 0); // Ω
        Quaternion q2 = new Quaternion(inclination, 0, 0);              // i
        Quaternion q3 = new Quaternion(argumentOfPeriapsis, 0, 0);      // ω

        Quaternion totalRotation = q3.multiply(q2).multiply(q1);
        return totalRotation.rotate(orbitalPos);
    }

    public static float atmosphericDensity(float altitude, float scaleHeight, float seaLevelDensity) {
        // Exponential atmospheric model: ρ = ρ0 * exp(-h/H)
        return seaLevelDensity * (float) Math.exp(-altitude / scaleHeight);
    }

    public static float gravitationalAcceleration(float mass, float distance) {
        // g = GM/r²
        return GRAVITATIONAL_CONSTANT * mass / (distance * distance);
    }

    public static float dopplerShift(float emittedFrequency, float relativeVelocity) {
        // Non-relativistic Doppler shift: f' = f * (c + vr) / c
        return emittedFrequency * (SPEED_OF_LIGHT + relativeVelocity) / SPEED_OF_LIGHT;
    }

    // Random utility functions
    public static float random(float min, float max) {
        return ThreadLocalRandom.current().nextFloat() * (max - min) + min;
    }

    public static int random(int min, int max) {
        return ThreadLocalRandom.current().nextInt(min, max + 1);
    }

    public static boolean randomBoolean() {
        return ThreadLocalRandom.current().nextBoolean();
    }

    public static float randomGaussian(float mean, float stdDev) {
        return mean + (float) ThreadLocalRandom.current().nextGaussian() * stdDev;
    }

    // Coordinate system conversions
    public static Vector3f eclipticToGalactic(Vector3f eclipticCoords) {
        // Transform from ecliptic to galactic coordinates
        float obliquity = toRadians(23.43928f); // Earth's axial tilt
        return new Vector3f(
            eclipticCoords.getX(),
            eclipticCoords.getY() * cos(obliquity) - eclipticCoords.getZ() * sin(obliquity),
            eclipticCoords.getY() * sin(obliquity) + eclipticCoords.getZ() * cos(obliquity)
        );
    }

    public static Vector3f galacticToEcliptic(Vector3f galacticCoords) {
        // Transform from galactic to ecliptic coordinates
        float obliquity = toRadians(23.43928f);
        return new Vector3f(
            galacticCoords.getX(),
            galacticCoords.getY() * cos(obliquity) + galacticCoords.getZ() * sin(obliquity),
            -galacticCoords.getY() * sin(obliquity) + galacticCoords.getZ() * cos(obliquity)
        );
    }

    // Number theory functions
    public static boolean isPowerOf2(int value) {
        return value > 0 && (value & (value - 1)) == 0;
    }

    public static int nextPowerOf2(int value) {
        if (isPowerOf2(value)) return value;

        int power = 1;
        while (power < value) {
            power <<= 1;
        }
        return power;
    }

    public static int previousPowerOf2(int value) {
        if (isPowerOf2(value)) return value;

        int power = 1;
        while (power * 2 < value) {
            power <<= 1;
        }
        return power;
    }

    public static int gcd(int a, int b) {
        a = Math.abs(a);
        b = Math.abs(b);
        while (b != 0) {
            int temp = b;
            b = a % b;
            a = temp;
        }
        return a;
    }

    public static int lcm(int a, int b) {
        return Math.abs(a * b) / gcd(a, b);
    }

    public static boolean isPrime(int value) {
        if (value < 2) return false;
        if (value == 2) return true;
        if (value % 2 == 0) return false;

        int sqrt = (int) Math.sqrt(value);
        for (int i = 3; i <= sqrt; i += 2) {
            if (value % i == 0) return false;
        }
        return true;
    }

    // Utility functions
    public static boolean approximatelyEqual(float a, float b, float epsilon) {
        return abs(a - b) <= epsilon;
    }

    public static boolean approximatelyZero(float value, float epsilon) {
        return abs(value) <= epsilon;
    }

    public static float degreesToCompass(float degrees) {
        // Convert degrees to compass direction (0-360)
        degrees = normalizeAngleDegrees(degrees);
        if (degrees >= 337.5f || degrees < 22.5f) return 0.0f; // North
        else if (degrees < 67.5f) return 45.0f;  // Northeast
        else if (degrees < 112.5f) return 90.0f; // East
        else if (degrees < 157.5f) return 135.0f; // Southeast
        else if (degrees < 202.5f) return 180.0f; // South
        else if (degrees < 247.5f) return 225.0f; // Southwest
        else if (degrees < 292.5f) return 270.0f; // West
        else return 315.0f; // Northwest
    }

    public static String formatScientific(float value, int decimalPlaces) {
        if (value == 0.0f) return "0";

        int exponent = (int) Math.floor(Math.log10(Math.abs(value)));
        float mantissa = value / (float) Math.pow(10, exponent);

        return String.format(Locale.US, "%." + decimalPlaces + "fe%d", mantissa, exponent);
    }

    public static String formatDistance(float distance) {
        if (distance >= ASTRONOMICAL_UNIT) {
            return String.format("%.2f AU", distance * METERS_TO_AU);
        } else if (distance >= 1e9f) {
            return String.format("%.2f billion km", distance / 1e9f);
        } else if (distance >= 1e6f) {
            return String.format("%.2f million km", distance / 1e6f);
        } else if (distance >= 1000.0f) {
            return String.format("%.2f thousand km", distance / 1000.0f);
        } else if (distance >= 1.0f) {
            return String.format("%.2f km", distance);
        } else {
            return String.format("%.2f m", distance);
        }
    }

    public static String formatVelocity(float velocity) {
        if (velocity >= 1000.0f) {
            return String.format("%.2f km/s", velocity / 1000.0f);
        } else {
            return String.format("%.2f m/s", velocity);
        }
    }

    public static String formatMass(float mass) {
        if (mass >= 1e24f) {
            return String.format("%.2f × 10²⁴ kg", mass / 1e24f);
        } else if (mass >= 1e21f) {
            return String.format("%.2f × 10²¹ kg", mass / 1e21f);
        } else if (mass >= 1e18f) {
            return String.format("%.2f × 10¹⁸ kg", mass / 1e18f);
        } else if (mass >= 1e15f) {
            return String.format("%.2f × 10¹⁵ kg", mass / 1e15f);
        } else {
            return String.format("%.2f kg", mass);
        }
    }

    public static String formatTime(float timeSeconds) {
        if (timeSeconds >= 365.25f * 24.0f * 3600.0f) {
            return String.format("%.2f years", timeSeconds * SECONDS_TO_YEAR);
        } else if (timeSeconds >= 24.0f * 3600.0f) {
            return String.format("%.2f days", timeSeconds / (24.0f * 3600.0f));
        } else if (timeSeconds >= 3600.0f) {
            return String.format("%.2f hours", timeSeconds / 3600.0f);
        } else if (timeSeconds >= 60.0f) {
            return String.format("%.2f minutes", timeSeconds / 60.0f);
        } else {
            return String.format("%.2f seconds", timeSeconds);
        }
    }

    // Barycentric coordinates for triangle interpolation
    public static float[] barycentricCoordinates(Vector3f p, Vector3f a, Vector3f b, Vector3f c) {
        Vector3f v0 = b.subtract(a);
        Vector3f v1 = c.subtract(a);
        Vector3f v2 = p.subtract(a);

        float d00 = v0.dot(v0);
        float d01 = v0.dot(v1);
        float d11 = v1.dot(v1);
        float d20 = v2.dot(v0);
        float d21 = v2.dot(v1);

        float denominator = d00 * d11 - d01 * d01;
        float v = (d11 * d20 - d01 * d21) / denominator;
        float w = (d00 * d21 - d01 * d20) / denominator;
        float u = 1.0f - v - w;

        return new float[]{u, v, w};
    }

    public static Vector3f interpolateBarycentric(Vector3f a, Vector3f b, Vector3f c, float[] weights) {
        return new Vector3f(
            a.getX() * weights[0] + b.getX() * weights[1] + c.getX() * weights[2],
            a.getY() * weights[0] + b.getY() * weights[1] + c.getY() * weights[2],
            a.getZ() * weights[0] + b.getZ() * weights[1] + c.getZ() * weights[2]
        );
    }

    // Color space conversions (for completeness)
    public static Vector3f rgbToHsv(Vector3f rgb) {
        float r = rgb.getX(), g = rgb.getY(), b = rgb.getZ();
        float max = max(r, g, b);
        float min = min(r, g, b);
        float delta = max - min;

        float h = 0, s = max == 0 ? 0 : delta / max;
        float v = max;

        if (delta > EPSILON) {
            if (max == r) {
                h = (g - b) / delta + (g < b ? 6.0f : 0.0f);
            } else if (max == g) {
                h = (b - r) / delta + 2.0f;
            } else {
                h = (r - g) / delta + 4.0f;
            }
            h *= 60.0f;
        }

        return new Vector3f(h, s, v);
    }

    public static Vector3f hsvToRgb(Vector3f hsv) {
        float h = hsv.getX(), s = hsv.getY(), v = hsv.getZ();

        float c = v * s;
        float x = c * (1.0f - Math.abs((h / 60.0f) % 2.0f - 1.0f));
        float m = v - c;

        float r = 0, g = 0, b = 0;

        if (h < 60.0f) {
            r = c; g = x; b = 0;
        } else if (h < 120.0f) {
            r = x; g = c; b = 0;
        } else if (h < 180.0f) {
            r = 0; g = c; b = x;
        } else if (h < 240.0f) {
            r = 0; g = x; b = c;
        } else if (h < 300.0f) {
            r = x; g = 0; b = c;
        } else {
            r = c; g = 0; b = x;
        }

        return new Vector3f(r + m, g + m, b + m);
    }
}
