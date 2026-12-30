package org.example.openlib;

/** Record in an open library (uses ObjectMethods bootstrap for equals, hashCode, toString). */
public record Point(int x, long y, double weight, String label) {
    public Point translate(int dx, long dy) {
        return new Point(x + dx, y + dy, weight, label);
    }

    public double normSq() {
        return (double) x * (double) x + (double) y * (double) y + weight * weight;
    }
}
