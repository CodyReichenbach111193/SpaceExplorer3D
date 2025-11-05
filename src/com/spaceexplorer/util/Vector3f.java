package com.spaceexplorer.util;

/**
 * High-performance 3D vector class for spatial calculations in the space game.
 * Provides efficient vector mathematics for physics, rendering, and gameplay.
 *
 * @author Space Explorer Development Team
 */
public class Vector3f {

    // Vector components
    public float x;
    public float y;
    public float z;

    // Pre-defined constants
    public static final Vector3f ZERO = new Vector3f(0, 0, 0);
    public static final Vector3f ONE = new Vector3f(1, 1, 1);
    public static final Vector3f UNIT_X = new Vector3f(1, 0, 0);
    public static final Vector3f UNIT_Y = new Vector3f(0, 1, 0);
    public static final Vector3f UNIT_Z = new Vector3f(0, 0, 1);
    public static final Vector3f NEGATIVE_UNIT_X = new Vector3f(-1, 0, 0);
    public static final Vector3f NEGATIVE_UNIT_Y = new Vector3f(0, -1, 0);
    public static final Vector3f NEGATIVE_UNIT_Z = new Vector3f(0, 0, -1);
    public static final Vector3f UP = UNIT_Y;
    public static final Vector3f DOWN = NEGATIVE_UNIT_Y;
    public static final Vector3f FORWARD = UNIT_Z;
    public static final Vector3f BACKWARD = NEGATIVE_UNIT_Z;
    public static final Vector3f RIGHT = UNIT_X;
    public static final Vector3f LEFT = NEGATIVE_UNIT_X;

    // Constructors
    public Vector3f() {
        this.x = 0;
        this.y = 0;
        this.z = 0;
    }

    public Vector3f(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Vector3f(Vector3f v) {
        this.x = v.x;
        this.y = v.y;
        this.z = v.z;
    }

    public Vector3f(float value) {
        this.x = value;
        this.y = value;
        this.z = value;
    }

    // Vector operations
    public Vector3f add(Vector3f v) {
        return new Vector3f(x + v.x, y + v.y, z + v.z);
    }

    public Vector3f add(float value) {
        return new Vector3f(x + value, y + value, z + value);
    }

    public Vector3f add(float x, float y, float z) {
        return new Vector3f(this.x + x, this.y + y, this.z + z);
    }

    public Vector3f subtract(Vector3f v) {
        return new Vector3f(x - v.x, y - v.y, z - v.z);
    }

    public Vector3f subtract(float value) {
        return new Vector3f(x - value, y - value, z - value);
    }

    public Vector3f subtract(float x, float y, float z) {
        return new Vector3f(this.x - x, this.y - y, this.z - z);
    }

    public Vector3f multiply(Vector3f v) {
        return new Vector3f(x * v.x, y * v.y, z * v.z);
    }

    public Vector3f multiply(float value) {
        return new Vector3f(x * value, y * value, z * value);
    }

    public Vector3f multiply(float x, float y, float z) {
        return new Vector3f(this.x * x, this.y * y, this.z * z);
    }

    public Vector3f divide(Vector3f v) {
        if (v.x == 0 || v.y == 0 || v.z == 0) {
            throw new IllegalArgumentException("Division by zero vector");
        }
        return new Vector3f(x / v.x, y / v.y, z / v.z);
    }

    public Vector3f divide(float value) {
        if (value == 0) {
            throw new IllegalArgumentException("Division by zero");
        }
        return new Vector3f(x / value, y / value, z / value);
    }

    public Vector3f divide(float x, float y, float z) {
        if (x == 0 || y == 0 || z == 0) {
            throw new IllegalArgumentException("Division by zero");
        }
        return new Vector3f(this.x / x, this.y / y, this.z / z);
    }

    // In-place operations (modifies current vector)
    public Vector3f addLocal(Vector3f v) {
        this.x += v.x;
        this.y += v.y;
        this.z += v.z;
        return this;
    }

    public Vector3f addLocal(float value) {
        this.x += value;
        this.y += value;
        this.z += value;
        return this;
    }

    public Vector3f addLocal(float x, float y, float z) {
        this.x += x;
        this.y += y;
        this.z += z;
        return this;
    }

    public Vector3f subtractLocal(Vector3f v) {
        this.x -= v.x;
        this.y -= v.y;
        this.z -= v.z;
        return this;
    }

    public Vector3f subtractLocal(float value) {
        this.x -= value;
        this.y -= value;
        this.z -= value;
        return this;
    }

    public Vector3f subtractLocal(float x, float y, float z) {
        this.x -= x;
        this.y -= y;
        this.z -= z;
        return this;
    }

    public Vector3f multiplyLocal(Vector3f v) {
        this.x *= v.x;
        this.y *= v.y;
        this.z *= v.z;
        return this;
    }

    public Vector3f multiplyLocal(float value) {
        this.x *= value;
        this.y *= value;
        this.z *= value;
        return this;
    }

    public Vector3f multiplyLocal(float x, float y, float z) {
        this.x *= x;
        this.y *= y;
        this.z *= z;
        return this;
    }

    public Vector3f divideLocal(Vector3f v) {
        if (v.x == 0 || v.y == 0 || v.z == 0) {
            throw new IllegalArgumentException("Division by zero vector");
        }
        this.x /= v.x;
        this.y /= v.y;
        this.z /= v.z;
        return this;
    }

    public Vector3f divideLocal(float value) {
        if (value == 0) {
            throw new IllegalArgumentException("Division by zero");
        }
        this.x /= value;
        this.y /= value;
        this.z /= value;
        return this;
    }

    public Vector3f divideLocal(float x, float y, float z) {
        if (x == 0 || y == 0 || z == 0) {
            throw new IllegalArgumentException("Division by zero");
        }
        this.x /= x;
        this.y /= y;
        this.z /= z;
        return this;
    }

    // Vector calculations
    public float length() {
        return (float) Math.sqrt(x * x + y * y + z * z);
    }

    public float lengthSquared() {
        return x * x + y * y + z * z;
    }

    public float distance(Vector3f v) {
        return subtract(v).length();
    }

    public float distanceSquared(Vector3f v) {
        return subtract(v).lengthSquared();
    }

    public Vector3f normalize() {
        float length = length();
        if (length == 0) {
            return new Vector3f(0, 0, 0);
        }
        return divide(length);
    }

    public Vector3f normalizeLocal() {
        float length = length();
        if (length == 0) {
            this.x = 0;
            this.y = 0;
            this.z = 0;
        } else {
            divideLocal(length);
        }
        return this;
    }

    public float dot(Vector3f v) {
        return x * v.x + y * v.y + z * v.z;
    }

    public Vector3f cross(Vector3f v) {
        return new Vector3f(
            y * v.z - z * v.y,
            z * v.x - x * v.z,
            x * v.y - y * v.x
        );
    }

    // Linear interpolation
    public Vector3f lerp(Vector3f target, float factor) {
        if (factor <= 0) return new Vector3f(this);
        if (factor >= 1) return new Vector3f(target);

        return new Vector3f(
            x + (target.x - x) * factor,
            y + (target.y - y) * factor,
            z + (target.z - z) * factor
        );
    }

    public Vector3f lerpLocal(Vector3f target, float factor) {
        if (factor <= 0) return this;
        if (factor >= 1) {
            this.x = target.x;
            this.y = target.y;
            this.z = target.z;
            return this;
        }

        this.x += (target.x - this.x) * factor;
        this.y += (target.y - this.y) * factor;
        this.z += (target.z - this.z) * factor;
        return this;
    }

    // Projection
    public Vector3f project(Vector3f target) {
        float targetLengthSq = target.lengthSquared();
        if (targetLengthSq == 0) return new Vector3f(0, 0, 0);

        float projectionScalar = this.dot(target) / targetLengthSq;
        return target.multiply(projectionScalar);
    }

    // Reflection
    public Vector3f reflect(Vector3f normal) {
        // reflection = vector - 2 * dot(vector, normal) * normal
        float dotProduct = this.dot(normal);
        return subtract(normal.multiply(2 * dotProduct));
    }

    // Utility methods
    public boolean isZero() {
        return x == 0 && y == 0 && z == 0;
    }

    public boolean isZero(float tolerance) {
        return Math.abs(x) <= tolerance &&
               Math.abs(y) <= tolerance &&
               Math.abs(z) <= tolerance;
    }

    public boolean isNormalised() {
        return Math.abs(lengthSquared() - 1.0f) < 1e-6f;
    }

    public Vector3f clamp(float min, float max) {
        return new Vector3f(
            Math.max(min, Math.min(max, x)),
            Math.max(min, Math.min(max, y)),
            Math.max(min, Math.min(max, z))
        );
    }

    public Vector3f clampLocal(float min, float max) {
        this.x = Math.max(min, Math.min(max, this.x));
        this.y = Math.max(min, Math.min(max, this.y));
        this.z = Math.max(min, Math.min(max, this.z));
        return this;
    }

    public Vector3f abs() {
        return new Vector3f(Math.abs(x), Math.abs(y), Math.abs(z));
    }

    public Vector3f absLocal() {
        this.x = Math.abs(this.x);
        this.y = Math.abs(this.y);
        this.z = Math.abs(this.z);
        return this;
    }

    // Component access
    public float getX() { return x; }
    public float getY() { return y; }
    public float getZ() { return z; }

    public void setX(float x) { this.x = x; }
    public void setY(float y) { this.y = y; }
    public void setZ(float z) { this.z = z; }

    public void set(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public void set(Vector3f v) {
        this.x = v.x;
        this.y = v.y;
        this.z = v.z;
    }

    // String representation
    @Override
    public String toString() {
        return String.format("Vector3f(%.3f, %.3f, %.3f)", x, y, z);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Vector3f vector3f = (Vector3f) obj;

        return Float.compare(vector3f.x, x) == 0 &&
               Float.compare(vector3f.y, y) == 0 &&
               Float.compare(vector3f.z, z) == 0;
    }

    @Override
    public int hashCode() {
        int result = (x != +0.0f ? Float.floatToIntBits(x) : 0);
        result = 31 * result + (y != +0.0f ? Float.floatToIntBits(y) : 0);
        result = 31 * result + (z != +0.0f ? Float.floatToIntBits(z) : 0);
        return result;
    }

    // Static utility methods
    public static Vector3f random(float min, float max) {
        return new Vector3f(
            min + (float) (Math.random() * (max - min)),
            min + (float) (Math.random() * (max - min)),
            min + (float) (Math.random() * (max - min))
        );
    }

    public static Vector3f randomUnit() {
        float theta = (float) (Math.random() * 2 * Math.PI);
        float phi = (float) Math.acos(2 * Math.random() - 1);

        return new Vector3f(
            (float) (Math.sin(phi) * Math.cos(theta)),
            (float) Math.cos(phi),
            (float) (Math.sin(phi) * Math.sin(theta))
        );
    }

    public static Vector3f fromSpherical(float radius, float theta, float phi) {
        return new Vector3f(
            radius * (float) (Math.sin(phi) * Math.cos(theta)),
            radius * (float) Math.cos(phi),
            radius * (float) (Math.sin(phi) * Math.sin(theta))
        );
    }
}
