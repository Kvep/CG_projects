package com.cgvsu.math;

import com.cgvsu.model.Model;

import java.util.ArrayList;
import java.util.List;

import static com.cgvsu.math.Matrix3x3.inverseTranspose;

public class AffineTransform {

    private static final float EPS = 1e-9f;

    private float translationX = 0f;
    private float translationY = 0f;
    private float translationZ = 0f;

    private float scaleX = 1f;
    private float scaleY = 1f;
    private float scaleZ = 1f;

    private float rotationX = 0f;
    private float rotationY = 0f;
    private float rotationZ = 0f;

    public void setScale(float x, float y, float z) {
        this.scaleX = x;
        this.scaleY = y;
        this.scaleZ = z;
    }

    public void setTranslation(float x, float y, float z) {
        this.translationX = x;
        this.translationY = y;
        this.translationZ = z;
    }

    public void setRotation(float x, float y, float z) {
        this.rotationX = x;
        this.rotationY = y;
        this.rotationZ = z;
    }

    // Применение преобразования к модели
    public Model apply(Model model) {
        if (model == null) {
            throw new IllegalArgumentException(
                    "Model must not be null"
            );
        }

        if (Math.abs(scaleX) < EPS
                || Math.abs(scaleY) < EPS
                || Math.abs(scaleZ) < EPS) {
            throw new IllegalArgumentException(
                    "Scale values must not be zero"
            );
        }

        Matrix4x4 matrix = getMatrix();

        // матрица 3x3
        Matrix3x3 matrix3x3 = new Matrix3x3(new float[][]{
                {matrix.data[0][0], matrix.data[0][1], matrix.data[0][2]},
                {matrix.data[1][0], matrix.data[1][1], matrix.data[1][2]},
                {matrix.data[2][0], matrix.data[2][1], matrix.data[2][2]}
        });

        // Матрица нормалей — обратная транспонированная к матрице 3x3.
        Matrix3x3 normalMatrix = inverseTranspose(matrix3x3);

        List<Vector3> transformedVertices = new ArrayList<>();
        List<Vector3> transformedNormals = new ArrayList<>();

        // Сначала вычисляем новые вершины.
        for (Vector3 vertex : model.getVertices()) {
            Vector4 point = new Vector4(
                    vertex.x,
                    vertex.y,
                    vertex.z,
                    1.0f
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

            if (!Float.isFinite(transformed.x)
                    || !Float.isFinite(transformed.y)
                    || !Float.isFinite(transformed.z)) {
                throw new ArithmeticException(
                        "Invalid transformed normal"
                );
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

        return model;
    }

    // Матрица преобразования
    public Matrix4x4 getMatrix() {

        Matrix4x4 translationMatrix = translation(
                translationX, translationY, translationZ
        );

        Matrix4x4 scalingMatrix = scaling(
                scaleX, scaleY, scaleZ
        );

        Matrix4x4 rotationMatrix = rotation(
                rotationX, rotationY, rotationZ
        );

        // Масштабирование, поворот, перенос
        return translationMatrix.multiply(rotationMatrix).multiply(scalingMatrix);
    }

    // Перемещение
    private Matrix4x4 translation(float x, float y, float z) {
        Matrix4x4 matrix = Matrix4x4.identity();

        matrix.data[0][3] = x;
        matrix.data[1][3] = y;
        matrix.data[2][3] = z;

        return matrix;
    }

    // Масштабирование
    private Matrix4x4 scaling(float x, float y, float z) {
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
    private Matrix4x4 rotationY(float angleDegrees) {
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
    private Matrix4x4 rotationZ(float angleDegrees) {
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

    private Matrix4x4 rotation(float angleX, float angleY, float angleZ) {
        double x = Math.toRadians(angleX);
        double y = Math.toRadians(angleY);
        double z = Math.toRadians(angleZ);

        float sinX = (float) Math.sin(x);
        float cosX = (float) Math.cos(x);

        float sinY = (float) Math.sin(y);
        float cosY = (float) Math.cos(y);

        float sinZ = (float) Math.sin(z);
        float cosZ = (float) Math.cos(z);

        Matrix4x4 rx = new Matrix4x4(new float[][]{
                {1, 0, 0, 0},
                {0, cosX, -sinX, 0},
                {0, sinX, cosX, 0},
                {0, 0, 0, 1}
        });

        Matrix4x4 ry = new Matrix4x4(new float[][]{
                {cosY, 0, sinY, 0},
                {0, 1, 0, 0},
                {-sinY, 0, cosY, 0},
                {0, 0, 0, 1}
        });

        Matrix4x4 rz = new Matrix4x4(new float[][]{
                {cosZ, -sinZ, 0, 0},
                {sinZ, cosZ, 0, 0},
                {0, 0, 1, 0},
                {0, 0, 0, 1}
        });

        // Сначала X, затем Y, затем Z
        return rz.multiply(ry).multiply(rx);
    }
}