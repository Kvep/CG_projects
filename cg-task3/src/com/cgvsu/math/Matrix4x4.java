package com.cgvsu.math;

public class Matrix4x4 {
    public float[][] data;

    public Matrix4x4() {
        this.data = new float[4][4];
    }

    public Matrix4x4(float[][] inputData) {
        if (inputData.length != 4 || inputData[0].length != 4) {
            throw new IllegalArgumentException("wrong input matrix");
        }
        this.data = new float[4][4];
        for (int row = 0; row < data.length; row++) {
            System.arraycopy(inputData[row], 0, data[row], 0, data.length);
        }
    }

    public static Matrix4x4 zeros() {
        return new Matrix4x4();
    }

    public static Matrix4x4 ones() {
        Matrix4x4 result = new Matrix4x4();
        for (int row = 0; row < result.data.length; row++) {
            for (int col = 0; col < result.data[0].length; col++) {
                result.data[row][col] = 1.0f;
            }
        }
        return result;
    }

    public static Matrix4x4 identity() {
        Matrix4x4 result = new Matrix4x4();
        for (int i = 0; i < result.data.length; i++) {
            result.data[i][i] = 1.0f;
        }
        return result;
    }

    public Matrix4x4 add(Matrix4x4 matrix) {
        if (matrix == null) {
            throw new IllegalArgumentException("matrix must not be null");
        }

        float[][] result = new float[4][4];

        for (int row = 0; row < data.length; row++) {
            for (int col = 0; col < data[0].length; col++) {
                result[row][col] = data[row][col] + matrix.data[row][col];
            }
        }

        return new Matrix4x4(result);
    }

    public Matrix4x4 sub(Matrix4x4 matrix) {
        if (matrix == null) {
            throw new IllegalArgumentException("matrix must not be null");
        }

        float[][] result = new float[4][4];
        for (int row = 0; row < data.length; row++) {
            for (int col = 0; col < data[0].length; col++) {
                result[row][col] = data[row][col] - matrix.data[row][col];
            }
        }

        return new Matrix4x4(result);
    }

    public Matrix4x4 multiply(Matrix4x4 matrix) {
        if (matrix == null) {
            throw new IllegalArgumentException("matrix must not be null");
        }

        float[][] result = new float[4][4];
        for (int i = 0; i < data.length; i++) {
            for (int j = 0; j < data[0].length; j++) {
                float sum = 0f;
                for (int k = 0; k < data.length; k++) {
                    sum += data[i][k] * matrix.data[k][j];
                }
                result[i][j] = sum;
            }
        }
        return new Matrix4x4(result);
    }

    public Vector4 multiply(Vector4 vec) {
        if (vec == null) {
            throw new IllegalArgumentException("vector must not be null");
        }

        float x = data[0][0] * vec.x + data[0][1] * vec.y + data[0][2] * vec.z + data[0][3] * vec.w;
        float y = data[1][0] * vec.x + data[1][1] * vec.y + data[1][2] * vec.z + data[1][3] * vec.w;
        float z = data[2][0] * vec.x + data[2][1] * vec.y + data[2][2] * vec.z + data[2][3] * vec.w;
        float w = data[3][0] * vec.x + data[3][1] * vec.y + data[3][2] * vec.z + data[3][3] * vec.w;

        return new Vector4(x, y, z, w);
    }

    public Matrix4x4 transpose() {
        Matrix4x4 result = new Matrix4x4();

        for (int i = 0; i < data.length; i++) {
            for (int j = 0; j < data[0].length; j++) {
                result.data[i][j] = data[j][i];
            }
        }
        return result;
    }

    public Matrix4x4 reverse() {
        float a = data[0][0], b = data[0][1], c = data[0][2], d = data[0][3];
        float e = data[1][0], f = data[1][1], g = data[1][2], h = data[1][3];
        float i = data[2][0], j = data[2][1], k = data[2][2], l = data[2][3];
        float m = data[3][0], n = data[3][1], o = data[3][2], p = data[3][3];

        float M00 = det3x3(f, g, h, j, k, l, m, o, p);
        float M01 = det3x3(e, g, h, i, k, l, m, o, p);
        float M02 = det3x3(e, f, h, i, j, l, m, n, p);
        float M03 = det3x3(e, f, g, i, j, k, m, n, o);

        float M10 = det3x3(b, c, d, j, k, l, n, o, p);
        float M11 = det3x3(a, c, d, i, k, l, m, o, p);
        float M12 = det3x3(a, b, d, i, j, l, m, n, p);
        float M13 = det3x3(a, b, c, i, j, k, m, n, o);

        float M20 = det3x3(b, c, d, f, g, h, n, o, p);
        float M21 = det3x3(a, c, d, e, g, h, m, o, p);
        float M22 = det3x3(a, b, d, e, f, h, m, n, p);
        float M23 = det3x3(a, b, c, e, f, g, m, n, o);

        float M30 = det3x3(b, c, d, f, g, h, j, k, l);
        float M31 = det3x3(a, c, d, e, g, h, i, k, l);
        float M32 = det3x3(a, b, d, e, f, h, i, j, l);
        float M33 = det3x3(a, b, c, e, f, g, i, j, k);

        float det = a * M00 - b * M01 + c * M02 - d * M03;

        float invDet = 1.0f / det;

        if (!Float.isFinite(det) || Math.abs(det) < 1e-7) {
            throw new IllegalArgumentException(
                    "Transformation matrix is singular"
            );
        }

        return new Matrix4x4(new float[][]{
                {M00 * invDet, -M10 * invDet, M20 * invDet, -M30 * invDet},
                {-M01 * invDet, M11 * invDet, -M21 * invDet, M31 * invDet},
                {M02 * invDet, -M12 * invDet, M22 * invDet, -M32 * invDet},
                {-M03 * invDet, M13 * invDet, -M23 * invDet, M33 * invDet}
        });
    }

    public Matrix4x4 inverseTranspose() {
        return reverse().transpose();
    }

    private static float det3x3(float a, float b, float c, float d, float e,
                                float f, float g, float h, float i) {

        return a * e * i + c * d * h + b * f * g
                - c * e * g - a * f * h - b * d * i;
    }

    public void print() {
        for (int row = 0; row < data.length; row++) {
            for (int col = 0; col < data[0].length; col++) {
                System.out.printf(" %6.2f", data[row][col]);
            }
            System.out.println();
        }
    }
}