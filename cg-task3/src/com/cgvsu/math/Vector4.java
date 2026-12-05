package com.cgvsu.math;

public class Vector4 {
    public float x;
    public float y;
    public float z;
    public float w;
    private final static float EPS = 1e-9f;


    public Vector4(float x, float y, float z, float w) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.w = w;
    }

    public Vector4 add(Vector4 vec) {
        return new Vector4(x + vec.x, y + vec.y, z + vec.z, w + vec.w);
    }

    public void addInPlace(Vector4 vec) {
        // тупой метод я написал его сюда просто чтобы был
        this.x += vec.x;
        this.y += vec.y;
        this.z += vec.z;
        this.w += vec.w;
    }

    public Vector4 sub(Vector4 vec) {
        return new Vector4(x - vec.x, y - vec.y, z - vec.z, w - vec.w);
    }

    public float length() {
        return (float) Math.sqrt(lengthSquared());
    }

    public float lengthSquared() {
        return x * x + y * y + z * z + w * w;
    }

    public float distance(Vector4 vec) {
        float dx = x - vec.x;
        float dy = y - vec.y;
        float dz = z - vec.z;
        float dw = w - vec.w;

        return (float) Math.sqrt(dx * dx + dy * dy + dz * dz + dw * dw);
    }

    public Vector4 multiply(float scalar) {
        return new Vector4(scalar * x, scalar * y, scalar * z, scalar * w);
    }

    public Vector4 divide(float scalar) {
        if (scalar == 0) {
            throw new IllegalArgumentException("Cannot divide vector by zero");
        }

        return new Vector4(x / scalar, y / scalar, z / scalar, w / scalar);
    }

    public Vector4 normalized() {
        float len = length();
        if (len < EPS) {
            throw new ArithmeticException("Cannot normalize zero vector");
        }

        return new Vector4(x / len, y / len, z / len, w / len);
    }

    public float dot(Vector4 vec) {
        return x * vec.x + y * vec.y + z * vec.z + w * vec.w;
    }

    public Vector4 cross(Vector4 vec){
        return new Vector4
                (y * vec.z - z * vec.y,
                z * vec.x - x * vec.z,
                x * vec.y - y * vec.x,
                0.0f);
    }

    @Override
    public String toString() {
        return String.format("Vector4f {x=%.3f, y=%.3f, z=%.3f, w=%.3f}", x, y, z, w);
    }
}
