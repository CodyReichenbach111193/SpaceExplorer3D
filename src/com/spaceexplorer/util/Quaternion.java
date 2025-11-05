package com.spaceexplorer.util;

/**
 * High-performance quaternion class for 3D rotations without gimbal lock.
 * Provides efficient rotation mathematics for gameplay, physics, and rendering.
 * Supports rotation interpolation, composition, and conversion to/from other formats.
 *
 * @author Space Explorer Development Team
 */
public class Quaternion {

    // Quaternion components (w, x, y, z)
    // where w is the scalar part and (x, y, z) is the vector part
    public float w;
    public float x;
    public float y;
    public float z;

    // Pre-defined constant quaternions
    public static final Quaternion IDENTITY = new Quaternion(1, 0, 0, 0);
    public static final Quaternion ZERO = new Quaternion(0, 0, 0, 0);
    public static final Quaternion UNIT_X = new Quaternion(0, 1, 0, 0);
    public static final Quaternion UNIT_Y = new Quaternion(0, 0, 1, 0);
    public static final Quaternion UNIT_Z = new Quaternion(0, 0, 0, 1);

    // Constructors
    public Quaternion() {
        this.w = 1;
        this.x = 0;
        this.y = 0;
        this.z = 0;
    }

    public Quaternion(float w, float x, float y, float z) {
        this.w = w;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Quaternion(Quaternion q) {
        this.w = q.w;
        this.x = q.x;
        this.y = q.y;
        this.z = q.z;
    }

    public Quaternion(Vector3f axis, float angle) {
        float halfAngle = angle * 0.5f;
        float sinHalfAngle = (float) Math.sin(halfAngle);

        this.w = (float) Math.cos(halfAngle);
        this.x = axis.getX() * sinHalfAngle;
        this.y = axis.getY() * sinHalfAngle;
        this.z = axis.getZ() * sinHalfAngle;
    }

    public Quaternion(float yaw, float pitch, float roll) {
        // Yaw (Y-axis rotation), Pitch (X-axis rotation), Roll (Z-axis rotation)
        float cy = (float) Math.cos(yaw * 0.5f);
        float sy = (float) Math.sin(yaw * 0.5f);
        float cp = (float) Math.cos(pitch * 0.5f);
        float sp = (float) Math.sin(pitch * 0.5f);
        float cr = (float) Math.cos(roll * 0.5f);
        float sr = (float) Math.sin(roll * 0.5f);

        this.w = cr * cp * cy + sr * sp * sy;
        this.x = cr * sp * cy + sr * cp * sy;
        this.y = cr * cp * sy - sr * sp * cy;
        this.z = sr * cp * cy - cr * sp * sy;
    }

    public Quaternion(Matrix4f rotationMatrix) {
        // Extract rotation quaternion from 4x4 matrix
        float trace = rotationMatrix.get(0, 0) + rotationMatrix.get(1, 1) + rotationMatrix.get(2, 2);

        if (trace > 0) {
            float s = (float) Math.sqrt(trace + 1.0f) * 2f;
            this.w = 0.25f * s;
            this.x = (rotationMatrix.get(2, 1) - rotationMatrix.get(1, 2)) / s;
            this.y = (rotationMatrix.get(0, 2) - rotationMatrix.get(2, 0)) / s;
            this.z = (rotationMatrix.get(1, 0) - rotationMatrix.get(0, 1)) / s;
        } else if ((rotationMatrix.get(0, 0) > rotationMatrix.get(1, 1)) &&
                   (rotationMatrix.get(0, 0) > rotationMatrix.get(2, 2))) {
            float s = (float) Math.sqrt(1.0f + rotationMatrix.get(0, 0) - rotationMatrix.get(1, 1) - rotationMatrix.get(2, 2)) * 2f;
            this.w = (rotationMatrix.get(2, 1) - rotationMatrix.get(1, 2)) / s;
            this.x = 0.25f * s;
            this.y = (rotationMatrix.get(0, 1) + rotationMatrix.get(1, 0)) / s;
            this.z = (rotationMatrix.get(0, 2) + rotationMatrix.get(2, 0)) / s;
        } else if (rotationMatrix.get(1, 1) > rotationMatrix.get(2, 2)) {
            float s = (float) Math.sqrt(1.0f + rotationMatrix.get(1, 1) - rotationMatrix.get(0, 0) - rotationMatrix.get(2, 2)) * 2f;
            this.w = (rotationMatrix.get(0, 2) - rotationMatrix.get(2, 0)) / s;
            this.x = (rotationMatrix.get(0, 1) + rotationMatrix.get(1, 0)) / s;
            this.y = 0.25f * s;
            this.z = (rotationMatrix.get(1, 2) + rotationMatrix.get(2, 1)) / s;
        } else {
            float s = (float) Math.sqrt(1.0f + rotationMatrix.get(2, 2) - rotationMatrix.get(0, 0) - rotationMatrix.get(1, 1)) * 2f;
            this.w = (rotationMatrix.get(1, 0) - rotationMatrix.get(0, 1)) / s;
            this.x = (rotationMatrix.get(0, 2) + rotationMatrix.get(2, 0)) / s;
            this.y = (rotationMatrix.get(1, 2) + rotationMatrix.get(2, 1)) / s;
            this.z = 0.25f * s;
        }
    }

    // Basic quaternion operations
    public Quaternion add(Quaternion q) {
        return new Quaternion(
            w + q.w,
            x + q.x,
            y + q.y,
            z + q.z
        );
    }

    public Quaternion addLocal(Quaternion q) {
        this.w += q.w;
        this.x += q.x;
        this.y += q.y;
        this.z += q.z;
        return this;
    }

    public Quaternion subtract(Quaternion q) {
        return new Quaternion(
            w - q.w,
            x - q.x,
            y - q.y,
            z - q.z
        );
    }

    public Quaternion subtractLocal(Quaternion q) {
        this.w -= q.w;
        this.x -= q.x;
        this.y -= q.y;
        this.z -= q.z;
        return this;
    }

    public Quaternion multiply(Quaternion q) {
        // Quaternion multiplication: q1 * q2
        float newW = w * q.w - x * q.x - y * q.y - z * q.z;
        float newX = w * q.x + x * q.w + y * q.z - z * q.y;
        float newY = w * q.y - x * q.z + y * q.w + z * q.x;
        float newZ = w * q.z + x * q.y - y * q.x + z * q.w;

        return new Quaternion(newW, newX, newY, newZ);
    }

    public Quaternion multiplyLocal(Quaternion q) {
        float newW = w * q.w - x * q.x - y * q.y - z * q.z;
        float newX = w * q.x + x * q.w + y * q.z - z * q.y;
        float newY = w * q.y - x * q.z + y * q.w + z * q.x;
        float newZ = w * q.z + x * q.y - y * q.x + z * q.w;

        this.w = newW;
        this.x = newX;
        this.y = newY;
        this.z = newZ;
        return this;
    }

    public Quaternion multiply(float scalar) {
        return new Quaternion(
            w * scalar,
            x * scalar,
            y * scalar,
            z * scalar
        );
    }

    public Quaternion multiplyLocal(float scalar) {
        this.w *= scalar;
        this.x *= scalar;
        this.y *= scalar;
        this.z *= scalar;
        return this;
    }

    public Quaternion conjugate() {
        return new Quaternion(w, -x, -y, -z);
    }

    public Quaternion conjugateLocal() {
        this.x = -this.x;
        this.y = -this.y;
        this.z = -this.z;
        return this;
    }

    public float magnitude() {
        return (float) Math.sqrt(w * w + x * x + y * y + z * z);
    }

    public float magnitudeSquared() {
        return w * w + x * x + y * y + z * z;
    }

    public Quaternion normalize() {
        float mag = magnitude();
        if (mag > 0) {
            float invMag = 1.0f / mag;
            return new Quaternion(
                w * invMag,
                x * invMag,
                y * invMag,
                z * invMag
            );
        }
        return new Quaternion();
    }

    public Quaternion normalizeLocal() {
        float mag = magnitude();
        if (mag > 0) {
            float invMag = 1.0f / mag;
            this.w *= invMag;
            this.x *= invMag;
            this.y *= invMag;
            this.z *= invMag;
        }
        return this;
    }

    public Quaternion invert() {
        float magSq = magnitudeSquared();
        if (magSq > 0) {
            float invMagSq = 1.0f / magSq;
            return new Quaternion(
                w * invMagSq,
                -x * invMagSq,
                -y * invMagSq,
                -z * invMagSq
            );
        }
        return new Quaternion();
    }

    public Quaternion invertLocal() {
        float magSq = magnitudeSquared();
        if (magSq > 0) {
            float invMagSq = 1.0f / magSq;
            this.w *= invMagSq;
            this.x *= -invMagSq;
            this.y *= -invMagSq;
            this.z *= -invMagSq;
        }
        return this;
    }

    // Vector rotation
    public Vector3f rotate(Vector3f v) {
        // Rotate vector v by this quaternion: q * v * q^-1
        Quaternion vectorQuat = new Quaternion(0, v.getX(), v.getY(), v.getZ());
        Quaternion result = this.multiply(vectorQuat).multiply(this.conjugate());
        return new Vector3f(result.x, result.y, result.z);
    }

    public Vector3f rotate(float vx, float vy, float vz) {
        return rotate(new Vector3f(vx, vy, vz));
    }

    // Static creation methods
    public static Quaternion fromEuler(float yaw, float pitch, float roll) {
        return new Quaternion(yaw, pitch, roll);
    }

    public static Quaternion fromEuler(Vector3f euler) {
        return new Quaternion(euler.getX(), euler.getY(), euler.getZ());
    }

    public static Quaternion fromAxisAngle(Vector3f axis, float angle) {
        return new Quaternion(axis, angle);
    }

    public static Quaternion fromAxisAngle(float ax, float ay, float az, float angle) {
        return new Quaternion(new Vector3f(ax, ay, az), angle);
    }

    public static Quaternion fromMatrix(Matrix4f matrix) {
        return new Quaternion(matrix);
    }

    // Interpolation
    public Quaternion slerp(Quaternion target, float factor) {
        if (factor <= 0) return new Quaternion(this);
        if (factor >= 1) return new Quaternion(target);

        // Ensure we take the shortest path
        Quaternion targetCopy = new Quaternion(target);
        float dot = this.dot(targetCopy);
        if (dot < 0) {
            targetCopy.w = -targetCopy.w;
            targetCopy.x = -targetCopy.x;
            targetCopy.y = -targetCopy.y;
            targetCopy.z = -targetCopy.z;
            dot = -dot;
        }

        if (dot > 0.9995f) {
            // Quaternions are very close - use linear interpolation
            Quaternion result = this.add(targetCopy.subtract(this).multiply(factor));
            return result.normalize();
        } else {
            // Use spherical linear interpolation
            float theta0 = (float) Math.acos(Math.abs(dot));
            float theta = theta0 * factor;
            float sinTheta = (float) Math.sin(theta);
            float sinTheta0 = (float) Math.sin(theta0);

            float s0 = (float) Math.cos(theta) - dot * sinTheta / sinTheta0;
            float s1 = sinTheta / sinTheta0;

            return new Quaternion(
                this.w * s0 + targetCopy.w * s1,
                this.x * s0 + targetCopy.x * s1,
                this.y * s0 + targetCopy.y * s1,
                this.z * s0 + targetCopy.z * s1
            );
        }
    }

    public Quaternion slerpLocal(Quaternion target, float factor) {
        Quaternion result = slerp(target, factor);
        this.w = result.w;
        this.x = result.x;
        this.y = result.y;
        this.z = result.z;
        return this;
    }

    public Quaternion nlerp(Quaternion target, float factor) {
        if (factor <= 0) return new Quaternion(this);
        if (factor >= 1) return new Quaternion(target);

        Quaternion result = this.add(target.subtract(this).multiply(factor));
        return result.normalize();
    }

    public Quaternion nlerpLocal(Quaternion target, float factor) {
        Quaternion result = nlerp(target, factor);
        this.w = result.w;
        this.x = result.x;
        this.y = result.y;
        this.z = result.z;
        return this;
    }

    // Conversion methods
    public Matrix4f toMatrix() {
        float xx = x * x;
        float xy = x * y;
        float xz = x * z;
        float xw = x * w;

        float yy = y * y;
        float yz = y * z;
        float yw = y * w;

        float zz = z * z;
        float zw = z * w;

        Matrix4f matrix = new Matrix4f();

        matrix.set(0, 0, 1 - 2 * (yy + zz));
        matrix.set(0, 1, 2 * (xy + zw));
        matrix.set(0, 2, 2 * (xz - yw));

        matrix.set(1, 0, 2 * (xy - zw));
        matrix.set(1, 1, 1 - 2 * (xx + zz));
        matrix.set(1, 2, 2 * (yz + xw));

        matrix.set(2, 0, 2 * (xz + yw));
        matrix.set(2, 1, 2 * (yz - xw));
        matrix.set(2, 2, 1 - 2 * (xx + yy));

        return matrix;
    }

    public Vector3f toEuler() {
        // Convert quaternion to Euler angles (yaw, pitch, roll)
        float yaw, pitch, roll;

        // Roll (Z-axis rotation)
        float sinr_cosp = 2 * (w * z + x * y);
        float cosr_cosp = 1 - 2 * (y * y + z * z);
        roll = (float) Math.atan2(sinr_cosp, cosr_cosp);

        // Pitch (X-axis rotation)
        float sinp = 2 * (w * y - z * x);
        if (Math.abs(sinp) >= 1) {
            pitch = (float) Math.signum(sinp) * Math.PI / 2;
        } else {
            pitch = (float) Math.asin(sinp);
        }

        // Yaw (Y-axis rotation)
        float siny_cosp = 2 * (w * z + x * y);
        float cosy_cosp = 1 - 2 * (x * x + z * z);
        yaw = (float) Math.atan2(siny_cosp, cosy_cosp);

        return new Vector3f(yaw, pitch, roll);
    }

    public void toAxisAngle(Vector3f axis, float[] angle) {
        float sqw = w * w;
        float sqx = x * x;
        float sqy = y * y;
        float sqz = z * z;

        angle[0] = 2 * (float) Math.acos(Math.sqrt(sqw / (sqw + sqx + sqy + sqz)));

        if (angle[0] > 0) {
            float invS = 1.0f / (float) Math.sqrt(sqx + sqy + sqz);
            axis.setX(x * invS);
            axis.setY(y * invS);
            axis.setZ(z * invS);
        } else {
            axis.set(1, 0, 0);
        }
    }

    public float dot(Quaternion q) {
        return w * q.w + x * q.x + y * q.y + z * q.z;
    }

    // Utility methods
    public boolean isZero() {
        return w == 0 && x == 0 && y == 0 && z == 0;
    }

    public boolean isZero(float tolerance) {
        return Math.abs(w) <= tolerance &&
               Math.abs(x) <= tolerance &&
               Math.abs(y) <= tolerance &&
               Math.abs(z) <= tolerance;
    }

    public boolean isUnit() {
        return Math.abs(magnitudeSquared() - 1.0f) < 1e-6f;
    }

    public boolean isFinite() {
        return Float.isFinite(w) && Float.isFinite(x) && Float.isFinite(y) && Float.isFinite(z);
    }

    // Component access
    public float getW() { return w; }
    public float getX() { return x; }
    public float getY() { return y; }
    public float getZ() { return z; }

    public void setW(float w) { this.w = w; }
    public void setX(float x) { this.x = x; }
    public void setY(float y) { this.y = y; }
    public void setZ(float z) { this.z = z; }

    public void set(float w, float x, float y, float z) {
        this.w = w;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public void set(Quaternion q) {
        this.w = q.w;
        this.x = q.x;
        this.y = q.y;
        this.z = q.z;
    }

    // String representation
    @Override
    public String toString() {
        return String.format("Quaternion(w=%.3f, x=%.3f, y=%.3f, z=%.3f)", w, x, y, z);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Quaternion quaternion = (Quaternion) obj;

        return Float.compare(quaternion.w, w) == 0 &&
               Float.compare(quaternion.x, x) == 0 &&
               Float.compare(quaternion.y, y) == 0 &&
               Float.compare(quaternion.z, z) == 0;
    }

    @Override
    public int hashCode() {
        int result = (w != +0.0f ? Float.floatToIntBits(w) : 0);
        result = 31 * result + (x != +0.0f ? Float.floatToIntBits(x) : 0);
        result = 31 * result + (y != +0.0f ? Float.floatToIntBits(y) : 0);
        result = 31 * result + (z != +0.0f ? Float.floatToIntBits(z) : 0);
        return result;
    }

    // Static utility methods
    public static Quaternion identity() {
        return new Quaternion(1, 0, 0, 0);
    }

    public static Quaternion random() {
        // Generate random unit quaternion using Marsaglia method
        float u1 = (float) Math.random();
        float u2 = (float) Math.random();
        float u3 = (float) Math.random();

        float sqrt1MinusU1 = (float) Math.sqrt(1 - u1);
        float sqrtU1 = (float) Math.sqrt(u1);

        return new Quaternion(
            (float) Math.cos(2 * Math.PI * u3) * sqrtU1,
            (float) Math.sin(2 * Math.PI * u2) * sqrt1MinusU1,
            (float) Math.cos(2 * Math.PI * u2) * sqrt1MinusU1,
            (float) Math.sin(2 * Math.PI * u3) * sqrtU1
        );
    }

    public static Quaternion fromToRotation(Vector3f from, Vector3f to) {
        Vector3f f = from.normalize();
        Vector3f t = to.normalize();

        float dot = f.dot(t);

        if (dot >= 1.0f) {
            return identity();
        } else if (dot <= -1.0f) {
            // 180 degree rotation
            Vector3f axis = f.cross(Vector3f.RIGHT);
            if (axis.length() < 1e-6f) {
                axis = f.cross(Vector3f.UP);
            }
            return new Quaternion(axis.normalize(), (float) Math.PI);
        } else {
            Vector3f cross = f.cross(t);
            return new Quaternion(
                1 + dot,
                cross.getX(),
                cross.getY(),
                cross.getZ()
            ).normalize();
        }
    }

    public static Quaternion lookRotation(Vector3f forward, Vector3f up) {
        // Create rotation quaternion that looks in the given direction
        Vector3f f = forward.normalize();
        Vector3f r = up.normalize().cross(f).normalize();
        Vector3f u = f.cross(r);

        Matrix4f m = new Matrix4f();
        m.setIdentity();
        m.set(0, 0, r.getX());
        m.set(0, 1, r.getY());
        m.set(0, 2, r.getZ());

        m.set(1, 0, u.getX());
        m.set(1, 1, u.getY());
        m.set(1, 2, u.getZ());

        m.set(2, 0, f.getX());
        m.set(2, 1, f.getY());
        m.set(2, 2, f.getZ());

        return new Quaternion(m);
    }

    public static Quaternion lookRotation(float fx, float fy, float fz, float ux, float uy, float uz) {
        return lookRotation(new Vector3f(fx, fy, fz), new Vector3f(ux, uy, uz));
    }
}
