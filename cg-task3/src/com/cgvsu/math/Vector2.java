package com.cgvsu.math;

public class Vector2 {
    public float x;
    public float y;
    private final static float EPS = 1e-7f;

    public Vector2(float x, float y) {
        if (!Float.isFinite(x) || !Float.isFinite(y)) {
            throw new IllegalArgumentException(
                    "Vector coordinates must be finite"
            );
        }

        this.x = x;
        this.y = y;
    }

    public Vector2 add(Vector2 vec) {
        return new Vector2(x + vec.x, y + vec.y);
    }

    public Vector2 sub(Vector2 vec) {
        return new Vector2(x - vec.x, y - vec.y);
    }

    public float length() {
        return  (float) Math.sqrt(x * x + y * y);
    }

    public void addInPlace(Vector2 vec) {
        this.x += vec.x;
        this.y += vec.y;
    }
    public float lengthSquared(){
        return x * x + y * y;
    }

    public float distance(Vector2 vec){
        float dx = x - vec.x;
        float dy = y - vec.y;

        return  (float) Math.sqrt(dx * dx + dy * dy);
    }

    public Vector2 multiply(float scalar) {
        return new Vector2(scalar * x, scalar * y);
    }

    public Vector2 divide(float scalar) {
        if (scalar == 0) {
            throw new IllegalArgumentException("ZeroDivisionError");
        }

        return new Vector2(x / scalar, y / scalar);
    }

    public Vector2 normalized() {
        float len = length();
        if (len < EPS) {
            throw new ArithmeticException("Cannot normalize zero vector");
        }

        return new Vector2(x / len, y / len);
    }

    public float dot(Vector2 vec) {
        return x * vec.x + y * vec.y;
    }

    @Override
    public String toString() {
        return String.format("Vector2f {x=%.3f, y=%.3f}", x, y);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Vector2)) {
            return false;
        }

        Vector2 other = (Vector2) obj;

        return Math.abs(x - other.x) <= EPS
                && Math.abs(y - other.y) <= EPS;
    }

    @Override
    public int hashCode() {
        return 0;
    }
}
