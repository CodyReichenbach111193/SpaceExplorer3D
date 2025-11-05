package com.spaceexplorer.util;

/**
 * High-performance 4x4 matrix class for 3D transformations and graphics operations.
 * Uses column-major format (OpenGL style) for optimal GPU performance.
 * Provides comprehensive matrix mathematics for rendering, physics, and gameplay.
 *
 * @author Space Explorer Development Team
 */
public class Matrix4f {

    // Matrix elements in column-major format
    // m[column][row] for OpenGL compatibility
    private float[][] m;

    // Pre-defined constant matrices
    public static final Matrix4f IDENTITY = new Matrix4f();
    public static final Matrix4f ZERO = new Matrix4f(0, 0, 0, 0,
                                                     0, 0, 0, 0,
                                                     0, 0, 0, 0,
                                                     0, 0, 0, 0);

    // Constructors
    public Matrix4f() {
        m = new float[4][4];
        setIdentity();
    }

    public Matrix4f(float[] values) {
        if (values.length != 16) {
            throw new IllegalArgumentException("Matrix4f requires exactly 16 values");
        }
        m = new float[4][4];
        for (int i = 0; i < 16; i++) {
            int col = i / 4;
            int row = i % 4;
            m[col][row] = values[i];
        }
    }

    public Matrix4f(float m00, float m01, float m02, float m03,
                    float m10, float m11, float m12, float m13,
                    float m20, float m21, float m22, float m23,
                    float m30, float m31, float m32, float m33) {
        m = new float[4][4];
        m[0][0] = m00; m[0][1] = m01; m[0][2] = m02; m[0][3] = m03;
        m[1][0] = m10; m[1][1] = m11; m[1][2] = m12; m[1][3] = m13;
        m[2][0] = m20; m[2][1] = m21; m[2][2] = m22; m[2][3] = m23;
        m[3][0] = m30; m[3][1] = m31; m[3][2] = m32; m[3][3] = m33;
    }

    public Matrix4f(Matrix4f matrix) {
        m = new float[4][4];
        for (int col = 0; col < 4; col++) {
            for (int row = 0; row < 4; row++) {
                m[col][row] = matrix.m[col][row];
            }
        }
    }

    // Matrix manipulation methods
    public Matrix4f setIdentity() {
        for (int col = 0; col < 4; col++) {
            for (int row = 0; row < 4; row++) {
                m[col][row] = (col == row) ? 1.0f : 0.0f;
            }
        }
        return this;
    }

    public Matrix4f setZero() {
        for (int col = 0; col < 4; col++) {
            for (int row = 0; row < 4; row++) {
                m[col][row] = 0.0f;
            }
        }
        return this;
    }

    public Matrix4f copy(Matrix4f matrix) {
        for (int col = 0; col < 4; col++) {
            for (int row = 0; row < 4; row++) {
                m[col][row] = matrix.m[col][row];
            }
        }
        return this;
    }

    // Matrix arithmetic operations
    public Matrix4f add(Matrix4f matrix) {
        Matrix4f result = new Matrix4f();
        for (int col = 0; col < 4; col++) {
            for (int row = 0; row < 4; row++) {
                result.m[col][row] = m[col][row] + matrix.m[col][row];
            }
        }
        return result;
    }

    public Matrix4f addLocal(Matrix4f matrix) {
        for (int col = 0; col < 4; col++) {
            for (int row = 0; row < 4; row++) {
                m[col][row] += matrix.m[col][row];
            }
        }
        return this;
    }

    public Matrix4f subtract(Matrix4f matrix) {
        Matrix4f result = new Matrix4f();
        for (int col = 0; col < 4; col++) {
            for (int row = 0; row < 4; row++) {
                result.m[col][row] = m[col][row] - matrix.m[col][row];
            }
        }
        return result;
    }

    public Matrix4f subtractLocal(Matrix4f matrix) {
        for (int col = 0; col < 4; col++) {
            for (int row = 0; row < 4; row++) {
                m[col][row] -= matrix.m[col][row];
            }
        }
        return this;
    }

    public Matrix4f multiply(Matrix4f matrix) {
        Matrix4f result = new Matrix4f();

        for (int col = 0; col < 4; col++) {
            for (int row = 0; row < 4; row++) {
                result.m[col][row] =
                    m[0][row] * matrix.m[col][0] +
                    m[1][row] * matrix.m[col][1] +
                    m[2][row] * matrix.m[col][2] +
                    m[3][row] * matrix.m[col][3];
            }
        }

        return result;
    }

    public Matrix4f multiplyLocal(Matrix4f matrix) {
        float[][] temp = new float[4][4];

        for (int col = 0; col < 4; col++) {
            for (int row = 0; row < 4; row++) {
                temp[col][row] =
                    m[0][row] * matrix.m[col][0] +
                    m[1][row] * matrix.m[col][1] +
                    m[2][row] * matrix.m[col][2] +
                    m[3][row] * matrix.m[col][3];
            }
        }

        m = temp;
        return this;
    }

    public Vector3f multiply(Vector3f vector) {
        float x = m[0][0] * vector.getX() + m[1][0] * vector.getY() + m[2][0] * vector.getZ() + m[3][0];
        float y = m[0][1] * vector.getX() + m[1][1] * vector.getY() + m[2][1] * vector.getZ() + m[3][1];
        float z = m[0][2] * vector.getX() + m[1][2] * vector.getY() + m[2][2] * vector.getZ() + m[3][2];
        float w = m[0][3] * vector.getX() + m[1][3] * vector.getY() + m[2][3] * vector.getZ() + m[3][3];

        return new Vector3f(x / w, y / w, z / w);
    }

    public Vector3f multiplyDirection(Vector3f vector) {
        float x = m[0][0] * vector.getX() + m[1][0] * vector.getY() + m[2][0] * vector.getZ();
        float y = m[0][1] * vector.getX() + m[1][1] * vector.getY() + m[2][1] * vector.getZ();
        float z = m[0][2] * vector.getX() + m[1][2] * vector.getY() + m[2][2] * vector.getZ();

        return new Vector3f(x, y, z);
    }

    public Vector3f multiplyPoint(Vector3f vector) {
        float x = m[0][0] * vector.getX() + m[1][0] * vector.getY() + m[2][0] * vector.getZ() + m[3][0];
        float y = m[0][1] * vector.getX() + m[1][1] * vector.getY() + m[2][1] * vector.getZ() + m[3][1];
        float z = m[0][2] * vector.getX() + m[1][2] * vector.getY() + m[2][2] * vector.getZ() + m[3][2];

        return new Vector3f(x, y, z);
    }

    // Transformation matrices
    public static Matrix4f translation(Vector3f translation) {
        Matrix4f matrix = new Matrix4f();
        matrix.setIdentity();
        matrix.m[3][0] = translation.getX();
        matrix.m[3][1] = translation.getY();
        matrix.m[3][2] = translation.getZ();
        return matrix;
    }

    public static Matrix4f translation(float x, float y, float z) {
        Matrix4f matrix = new Matrix4f();
        matrix.setIdentity();
        matrix.m[3][0] = x;
        matrix.m[3][1] = y;
        matrix.m[3][2] = z;
        return matrix;
    }

    public static Matrix4f scaling(Vector3f scale) {
        Matrix4f matrix = new Matrix4f();
        matrix.setIdentity();
        matrix.m[0][0] = scale.getX();
        matrix.m[1][1] = scale.getY();
        matrix.m[2][2] = scale.getZ();
        return matrix;
    }

    public static Matrix4f scaling(float scale) {
        return scaling(new Vector3f(scale, scale, scale));
    }

    public static Matrix4f rotation(Vector3f axis, float angle) {
        Matrix4f matrix = new Matrix4f();
        matrix.setIdentity();

        float cos = (float) Math.cos(angle);
        float sin = (float) Math.sin(angle);
        float oneMinusCos = 1.0f - cos;

        Vector3f normalizedAxis = axis.normalize();
        float x = normalizedAxis.getX();
        float y = normalizedAxis.getY();
        float z = normalizedAxis.getZ();

        matrix.m[0][0] = cos + x * x * oneMinusCos;
        matrix.m[1][0] = x * y * oneMinusCos - z * sin;
        matrix.m[2][0] = x * z * oneMinusCos + y * sin;

        matrix.m[0][1] = y * x * oneMinusCos + z * sin;
        matrix.m[1][1] = cos + y * y * oneMinusCos;
        matrix.m[2][1] = y * z * oneMinusCos - x * sin;

        matrix.m[0][2] = z * x * oneMinusCos - y * sin;
        matrix.m[1][2] = z * y * oneMinusCos + x * sin;
        matrix.m[2][2] = cos + z * z * oneMinusCos;

        return matrix;
    }

    public static Matrix4f rotationX(float angle) {
        Matrix4f matrix = new Matrix4f();
        matrix.setIdentity();

        float cos = (float) Math.cos(angle);
        float sin = (float) Math.sin(angle);

        matrix.m[1][1] = cos;
        matrix.m[2][1] = sin;
        matrix.m[1][2] = -sin;
        matrix.m[2][2] = cos;

        return matrix;
    }

    public static Matrix4f rotationY(float angle) {
        Matrix4f matrix = new Matrix4f();
        matrix.setIdentity();

        float cos = (float) Math.cos(angle);
        float sin = (float) Math.sin(angle);

        matrix.m[0][0] = cos;
        matrix.m[2][0] = -sin;
        matrix.m[0][2] = sin;
        matrix.m[2][2] = cos;

        return matrix;
    }

    public static Matrix4f rotationZ(float angle) {
        Matrix4f matrix = new Matrix4f();
        matrix.setIdentity();

        float cos = (float) Math.cos(angle);
        float sin = (float) Math.sin(angle);

        matrix.m[0][0] = cos;
        matrix.m[1][0] = sin;
        matrix.m[0][1] = -sin;
        matrix.m[1][1] = cos;

        return matrix;
    }

    // View and projection matrices
    public static Matrix4f perspective(float fov, float aspect, float near, float far) {
        Matrix4f matrix = new Matrix4f();

        float f = 1.0f / (float) Math.tan(fov / 2.0f);
        matrix.m[0][0] = f / aspect;
        matrix.m[1][1] = f;
        matrix.m[2][2] = (far + near) / (near - far);
        matrix.m[2][3] = -1.0f;
        matrix.m[3][2] = (2 * far * near) / (near - far);
        matrix.m[3][3] = 0.0f;

        return matrix;
    }

    public static Matrix4f orthographic(float left, float right, float bottom, float top, float near, float far) {
        Matrix4f matrix = new Matrix4f();

        matrix.m[0][0] = 2 / (right - left);
        matrix.m[3][0] = -(right + left) / (right - left);

        matrix.m[1][1] = 2 / (top - bottom);
        matrix.m[3][1] = -(top + bottom) / (top - bottom);

        matrix.m[2][2] = -2 / (far - near);
        matrix.m[3][2] = -(far + near) / (far - near);

        return matrix;
    }

    public static Matrix4f lookAt(Vector3f eye, Vector3f center, Vector3f up) {
        Matrix4f matrix = new Matrix4f();

        Vector3f f = center.subtract(eye).normalize();
        Vector3f s = f.cross(up.normalize()).normalize();
        Vector3f u = s.cross(f);

        matrix.m[0][0] = s.getX();
        matrix.m[1][0] = s.getY();
        matrix.m[2][0] = s.getZ();
        matrix.m[3][0] = -s.dot(eye);

        matrix.m[0][1] = u.getX();
        matrix.m[1][1] = u.getY();
        matrix.m[2][1] = u.getZ();
        matrix.m[3][1] = -u.dot(eye);

        matrix.m[0][2] = -f.getX();
        matrix.m[1][2] = -f.getY();
        matrix.m[2][2] = -f.getZ();
        matrix.m[3][2] = f.dot(eye);

        return matrix;
    }

    public static Matrix4f lookAt(float eyeX, float eyeY, float eyeZ,
                                  float centerX, float centerY, float centerZ,
                                  float upX, float upY, float upZ) {
        return lookAt(new Vector3f(eyeX, eyeY, eyeZ),
                     new Vector3f(centerX, centerY, centerZ),
                     new Vector3f(upX, upY, upZ));
    }

    // Matrix operations
    public Matrix4f transpose() {
        Matrix4f result = new Matrix4f();

        for (int col = 0; col < 4; col++) {
            for (int row = 0; row < 4; row++) {
                result.m[row][col] = m[col][row];
            }
        }

        return result;
    }

    public Matrix4f transposeLocal() {
        float temp;
        for (int i = 0; i < 4; i++) {
            for (int j = i + 1; j < 4; j++) {
                temp = m[i][j];
                m[i][j] = m[j][i];
                m[j][i] = temp;
            }
        }
        return this;
    }

    public float determinant() {
        return
            m[3][0] * m[2][1] * m[1][2] * m[0][3] - m[2][0] * m[3][1] * m[1][2] * m[0][3] -
            m[3][0] * m[1][1] * m[2][2] * m[0][3] + m[1][0] * m[3][1] * m[2][2] * m[0][3] +
            m[2][0] * m[1][1] * m[3][2] * m[0][3] - m[1][0] * m[2][1] * m[3][2] * m[0][3] -
            m[3][0] * m[2][1] * m[0][1] * m[1][3] + m[2][0] * m[3][1] * m[0][1] * m[1][3] +
            m[3][0] * m[0][1] * m[2][2] * m[1][3] - m[0][0] * m[3][1] * m[2][2] * m[1][3] -
            m[2][0] * m[0][1] * m[3][2] * m[1][3] + m[0][0] * m[2][1] * m[3][2] * m[1][3] +
            m[1][0] * m[2][1] * m[0][2] * m[3][3] - m[2][0] * m[1][1] * m[0][2] * m[3][3] -
            m[1][0] * m[0][1] * m[2][2] * m[3][3] + m[0][0] * m[1][1] * m[2][2] * m[3][3] +
            m[2][0] * m[0][1] * m[1][2] * m[3][3] - m[0][0] * m[2][1] * m[1][2] * m[3][3];
    }

    public Matrix4f invert() {
        Matrix4f result = new Matrix4f();

        float det = determinant();
        if (det == 0) {
            throw new IllegalStateException("Cannot invert singular matrix");
        }

        float invDet = 1.0f / det;

        result.m[0][0] = invDet * (m[2][1] * m[3][2] * m[1][3] - m[3][1] * m[2][2] * m[1][3] + m[3][1] * m[1][2] * m[2][3] - m[1][1] * m[3][2] * m[2][3] - m[2][1] * m[1][2] * m[3][3] + m[1][1] * m[2][2] * m[3][3]);
        result.m[1][0] = invDet * (m[3][1] * m[2][2] * m[0][3] - m[2][1] * m[3][2] * m[0][3] - m[3][1] * m[0][2] * m[2][3] + m[0][1] * m[3][2] * m[2][3] + m[2][1] * m[0][2] * m[3][3] - m[0][1] * m[2][2] * m[3][3]);
        result.m[2][0] = invDet * (m[1][1] * m[3][2] * m[0][3] - m[3][1] * m[1][2] * m[0][3] + m[3][1] * m[0][1] * m[1][3] - m[0][1] * m[3][2] * m[1][3] - m[1][1] * m[0][2] * m[3][3] + m[0][1] * m[1][2] * m[3][3]);
        result.m[3][0] = invDet * (m[2][1] * m[1][2] * m[0][3] - m[1][1] * m[2][2] * m[0][3] - m[2][1] * m[0][1] * m[1][3] + m[0][1] * m[2][2] * m[1][3] + m[1][1] * m[0][2] * m[2][3] - m[0][1] * m[1][2] * m[2][3]);

        result.m[0][1] = invDet * (m[3][1] * m[2][2] * m[0][3] - m[2][1] * m[3][2] * m[0][3] - m[3][1] * m[0][2] * m[2][3] + m[0][1] * m[3][2] * m[2][3] + m[2][1] * m[0][2] * m[3][3] - m[0][1] * m[2][2] * m[3][3]);
        result.m[1][1] = invDet * (m[2][1] * m[3][2] * m[0][3] - m[3][1] * m[2][2] * m[0][3] + m[3][1] * m[0][2] * m[1][3] - m[0][1] * m[3][2] * m[1][3] - m[2][1] * m[0][2] * m[3][3] + m[0][1] * m[2][2] * m[3][3]);
        result.m[2][1] = invDet * (m[3][1] * m[1][2] * m[0][3] - m[1][1] * m[3][2] * m[0][3] - m[3][1] * m[0][1] * m[1][3] + m[0][1] * m[3][2] * m[1][3] + m[1][1] * m[0][2] * m[3][3] - m[0][1] * m[1][2] * m[3][3]);
        result.m[3][1] = invDet * (m[1][1] * m[2][2] * m[0][3] - m[2][1] * m[1][2] * m[0][3] + m[2][1] * m[0][1] * m[1][3] - m[0][1] * m[2][2] * m[1][3] - m[1][1] * m[0][2] * m[2][3] + m[0][1] * m[1][2] * m[2][3]);

        result.m[0][2] = invDet * (m[2][1] * m[3][2] * m[1][3] - m[3][1] * m[2][2] * m[1][3] + m[3][1] * m[1][2] * m[2][3] - m[1][1] * m[3][2] * m[2][3] - m[2][1] * m[1][2] * m[3][3] + m[1][1] * m[2][2] * m[3][3]);
        result.m[1][2] = invDet * (m[3][1] * m[2][2] * m[1][3] - m[2][1] * m[3][2] * m[1][3] - m[3][1] * m[1][2] * m[2][3] + m[1][1] * m[3][2] * m[2][3] + m[2][1] * m[1][2] * m[3][3] - m[1][1] * m[2][2] * m[3][3]);
        result.m[2][2] = invDet * (m[3][1] * m[1][2] * m[1][3] - m[1][1] * m[3][2] * m[1][3] - m[3][1] * m[0][1] * m[1][3] + m[0][1] * m[3][2] * m[1][3] + m[1][1] * m[0][2] * m[3][3] - m[0][1] * m[1][2] * m[3][3]);
        result.m[3][2] = invDet * (m[1][1] * m[2][2] * m[1][3] - m[2][1] * m[1][2] * m[1][3] + m[2][1] * m[0][1] * m[1][3] - m[0][1] * m[2][2] * m[1][3] - m[1][1] * m[0][2] * m[2][3] + m[0][1] * m[1][2] * m[2][3]);

        result.m[0][3] = invDet * (m[2][1] * m[1][2] * m[0][3] - m[1][1] * m[2][2] * m[0][3] + m[1][1] * m[0][2] * m[2][3] - m[0][1] * m[2][2] * m[2][3] - m[2][1] * m[0][2] * m[1][3] + m[0][1] * m[1][2] * m[2][3]);
        result.m[1][3] = invDet * (m[1][1] * m[3][2] * m[0][3] - m[3][1] * m[1][2] * m[0][3] + m[3][1] * m[0][1] * m[1][3] - m[0][1] * m[3][2] * m[1][3] - m[1][1] * m[0][2] * m[3][3] + m[0][1] * m[1][2] * m[3][3]);
        result.m[2][3] = invDet * (m[0][1] * m[1][2] * m[2][3] - m[1][1] * m[0][2] * m[2][3] + m[1][1] * m[0][1] * m[2][3] - m[0][1] * m[0][2] * m[2][3] - m[0][1] * m[1][2] * m[2][3] + m[0][1] * m[0][2] * m[2][3]);
        result.m[3][3] = invDet * (m[0][1] * m[2][2] * m[1][3] - m[2][1] * m[0][2] * m[1][3] + m[2][1] * m[0][1] * m[1][3] - m[0][1] * m[2][2] * m[1][3] - m[0][1] * m[1][2] * m[2][3] + m[0][1] * m[1][2] * m[2][3]);

        return result;
    }

    public Matrix4f invertLocal() {
        Matrix4f temp = invert();
        m = temp.m;
        return this;
    }

    // Element access
    public float get(int row, int col) {
        return m[col][row];
    }

    public void set(int row, int col, float value) {
        m[col][row] = value;
    }

    public float[] toArray() {
        float[] result = new float[16];
        for (int i = 0; i < 16; i++) {
            int col = i / 4;
            int row = i % 4;
            result[i] = m[col][row];
        }
        return result;
    }

    // Utility methods
    public boolean isIdentity() {
        for (int col = 0; col < 4; col++) {
            for (int row = 0; row < 4; row++) {
                float expected = (col == row) ? 1.0f : 0.0f;
                if (Math.abs(m[col][row] - expected) > 1e-6f) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean isZero() {
        for (int col = 0; col < 4; col++) {
            for (int row = 0; row < 4; row++) {
                if (m[col][row] != 0.0f) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean isFinite() {
        for (int col = 0; col < 4; col++) {
            for (int row = 0; row < 4; row++) {
                if (!Float.isFinite(m[col][row])) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Matrix4f[\n");
        for (int row = 0; row < 4; row++) {
            sb.append("  [");
            for (int col = 0; col < 4; col++) {
                sb.append(String.format("%8.3f", m[col][row]));
                if (col < 3) sb.append(", ");
            }
            sb.append("]\n");
        }
        sb.append("]");
        return sb.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Matrix4f matrix4f = (Matrix4f) obj;

        for (int col = 0; col < 4; col++) {
            for (int row = 0; row < 4; row++) {
                if (Float.compare(matrix4f.m[col][row], m[col][row]) != 0) {
                    return false;
                }
            }
        }

        return true;
    }

    @Override
    public int hashCode() {
        int result = 1;
        for (int col = 0; col < 4; col++) {
            for (int row = 0; row < 4; row++) {
                result = 31 * result + Float.floatToIntBits(m[col][row]);
            }
        }
        return result;
    }

    // Static utility methods
    public static Matrix4f createTransformation(Vector3f translation, Vector3f rotation, Vector3f scale) {
        Matrix4f transformation = new Matrix4f();

        Matrix4f translationMatrix = Matrix4f.translation(translation);
        Matrix4f rotationMatrix = Matrix4f.rotation(rotation, 0); // Placeholder for full 3-axis rotation
        Matrix4f scaleMatrix = Matrix4f.scaling(scale);

        return translationMatrix.multiply(rotationMatrix.multiply(scaleMatrix));
    }

    public static Matrix4f createTransformation(Vector3f translation, Vector3f rotation, float scale) {
        return createTransformation(translation, rotation, new Vector3f(scale, scale, scale));
    }
}
