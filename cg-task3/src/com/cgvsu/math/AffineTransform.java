package com.cgvsu.math;

import com.cgvsu.model.Model;

import java.util.ArrayList;
import java.util.List;

public class AffineTransform {

    private static final float EPS = 1e-9f;

    // Перемещение
    public static Matrix4x4 translation(float x, float y, float z) {
        Matrix4x4 matrix = Matrix4x4.identity();

        matrix.data[0][3] = x;
        matrix.data[1][3] = y;
        matrix.data[2][3] = z;

        return matrix;
    }

    // Масштабирование
    public static Matrix4x4 scaling(float x, float y, float z) {
        Matrix4x4 matrix = Matrix4x4.identity();

        matrix.data[0][0] = x;
        matrix.data[1][1] = y;
        matrix.data[2][2] = z;

        return matrix;
    }

    // Поворот вокруг X
    public static Matrix4x4 rotationX(float angleDegrees) {
        double angle = Math.toRadians(angleDegrees);

        float sin = (float) Math.sin(angle);
        float cos = (float) Math.cos(angle);

        return new Matrix4x4(new float[][]{
                {1, 0, 0, 0},
                {0, cos, -sin, 0},
                {0, sin, cos, 0},
                {0, 0, 0, 1}
        });
    }

    // Поворот вокруг Y
    public static Matrix4x4 rotationY(float angleDegrees) {
        double angle = Math.toRadians(angleDegrees);

        float sin = (float) Math.sin(angle);
        float cos = (float) Math.cos(angle);

        return new Matrix4x4(new float[][]{
                {cos, 0, sin, 0},
                {0, 1, 0, 0},
                {-sin, 0, cos, 0},
                {0, 0, 0, 1}
        });
    }

    // Поворот вокруг Z
    public static Matrix4x4 rotationZ(float angleDegrees) {
        double angle = Math.toRadians(angleDegrees);

        float sin = (float) Math.sin(angle);
        float cos = (float) Math.cos(angle);

        return new Matrix4x4(new float[][]{
                {cos, -sin, 0, 0},
                {sin, cos, 0, 0},
                {0, 0, 1, 0},
                {0, 0, 0, 1}
        });
    }

    // Применение преобразования к модели
    public static void apply(Model model, Matrix4x4 matrix) {
        if (model == null || matrix == null) {
            throw new IllegalArgumentException(
                    "Model and matrix must not be null"
            );
        }

        // Вычисление матрицы нормалей до изменения модели.
        Matrix3x3 normalMatrix = inverseTranspose3x3(matrix);

        List<Vector3> transformedVertices = new ArrayList<>();
        List<Vector3> transformedNormals = new ArrayList<>();

        // Сначала вычисляем новые вершины.
        for (Vector3 vertex : model.getVertices()) {
            Vector4 point = new Vector4(
                    vertex.x,
                    vertex.y,
                    vertex.z,
                    1
            );

            Vector4 result = matrix.multiply(point); // преобразование

            if (!Float.isFinite(result.w) || Math.abs(result.w) < EPS) {
                throw new ArithmeticException(
                        "Invalid homogeneous coordinate"
                );
            }

            transformedVertices.add(
                    new Vector3(
                            result.x / result.w,
                            result.y / result.w,
                            result.z / result.w
                    )
            );
        }

        // Вычисляем новые нормали.
        for (Vector3 normal : model.getNormals()) {

            Vector3 transformed = normalMatrix.multiply(normal);

            float length = transformed.length();

            if (length > EPS) {
                transformed = transformed.divide(length);
            }

            transformedNormals.add(transformed);
        }

        // Изменяем модель только после успешных вычислений.
        for (int i = 0; i < transformedVertices.size(); i++) {
            Vector3 original = model.getVertices().get(i);
            Vector3 transformed = transformedVertices.get(i);

            original.x = transformed.x;
            original.y = transformed.y;
            original.z = transformed.z;
        }

        for (int i = 0; i < transformedNormals.size(); i++) {
            Vector3 original = model.getNormals().get(i);
            Vector3 transformed = transformedNormals.get(i);

            original.x = transformed.x;
            original.y = transformed.y;
            original.z = transformed.z;
        }
    }

    // Обратная транспонированная матрица линейной части.
    private static Matrix3x3 inverseTranspose3x3(Matrix4x4 matrix) {
        float a = matrix.data[0][0];
        float b = matrix.data[0][1];
        float c = matrix.data[0][2];

        float d = matrix.data[1][0];
        float e = matrix.data[1][1];
        float f = matrix.data[1][2];

        float g = matrix.data[2][0];
        float h = matrix.data[2][1];
        float i = matrix.data[2][2];
        
        float det = a * e * i + c * d * h + b * f * g
                        - c * e * g - a * f * h - b * d * i;

        if (!Float.isFinite(det) || Math.abs(det) < EPS) {
            throw new IllegalArgumentException(
                    "Transformation matrix is singular"
            );
        }

        float invDet = 1.0f / det;

        return new Matrix3x3(new float[][]{
                {
                        (e * i - f * h) * invDet,
                        (f * g - d * i) * invDet,
                        (d * h - e * g) * invDet
                },
                {
                        (c * h - b * i) * invDet,
                        (a * i - c * g) * invDet,
                        (b * g - a * h) * invDet
                },
                {
                        (b * f - c * e) * invDet,
                        (c * d - a * f) * invDet,
                        (a * e - b * d) * invDet
                }
        });
    }
}