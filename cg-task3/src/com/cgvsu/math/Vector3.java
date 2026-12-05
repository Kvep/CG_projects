package com.cgvsu.math;

public class Vector3 {
    public float x;
    public float y;
    public float z;
    private final static float EPS = 1e-7f;

    public Vector3(float x, float y, float z) {
        if (!Float.isFinite(x)
                || !Float.isFinite(y)
                || !Float.isFinite(z)) {
            throw new IllegalArgumentException(
                    "Vector coordinates must be finite"
            );
        }
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Vector3 add(Vector3 vec) {
        return new Vector3(x + vec.x, y + vec.y, z + vec.z);
    }

    public void addInPlace(Vector3 vec) {
        this.x += vec.x;
        this.y += vec.y;
        this.z += vec.z;
    }

    public Vector3 sub(Vector3 vec) {
        return new Vector3(x - vec.x, y - vec.y, z - vec.z);
    }

    public float length() {
        return (float) Math.sqrt(lengthSquared());
    }

    public float lengthSquared() {
        return x * x + y * y + z * z;
    }

    public float distance(Vector3 vec) {
        float dx = x - vec.x;
        float dy = y - vec.y;
        float dz = z - vec.z;

        return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    public Vector3 multiply(float scalar) {
        return new Vector3(scalar * x, scalar * y, scalar * z);
    }

    public Vector3 divide(float scalar) {
        if (scalar == 0) {
            throw new IllegalArgumentException("Cannot divide vector by zero");
        }

        return new Vector3(x / scalar, y / scalar, z / scalar);
    }

    public Vector3 normalized() {
        float len = length();
        if (len < EPS) {
            throw new ArithmeticException("Cannot normalize zero vector");
        }

        return new Vector3(x / len, y / len, z / len);
    }

    public float dot(Vector3 vec) {
        return x * vec.x + y * vec.y + z * vec.z;
    }

    public Vector3 cross(Vector3 vec){
        return new Vector3(y * vec.z - z * vec.y,
                            z * vec.x - x * vec.z,
                            x * vec.y - y * vec.x);
    }

    @Override
    public String toString() {
        return String.format("Vector3f {x=%.3f, y=%.3f, z=%.3f}", x, y, z);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Vector3)) {
            return false;
        }

        Vector3 other = (Vector3) obj;

        float eps = 1e-6f;

        return Math.abs(x - other.x) <= eps
                && Math.abs(y - other.y) <= eps
                && Math.abs(z - other.z) <= eps;
    }

    @Override
    public int hashCode() {
        return 0;
    }
}
