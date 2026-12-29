package org.joml;

/** The stand-in for JOML's Math, after its code (MIT), without its options (fast sine, fused multiplications): on floats, the JDK's rounded. */
public class Math {
    public static final double PI = 3.141592653589793;
    static final float PI_TIMES_2_f = 6.2831855F;
    static final float PI_f = 3.1415927F;
    static final float PI_OVER_2_f = 1.5707964F;

    public static float sin(float rad) {
        return (float) java.lang.Math.sin(rad);
    }

    public static float cos(float rad) {
        return (float) java.lang.Math.cos(rad);
    }

    /** The cosine of an angle whose sine is known: from their squares' sum, its sign by the angle. */
    public static float cosFromSin(float sin, float angle) {
        float cos = sqrt(1.0F - sin * sin);
        float a = angle + PI_OVER_2_f;
        float b = a - (int) (a / PI_TIMES_2_f) * PI_TIMES_2_f;
        if (b < 0.0) b = PI_TIMES_2_f + b;
        return b >= PI_f ? -cos : cos;
    }

    public static float sqrt(float r) {
        return (float) java.lang.Math.sqrt(r);
    }

    public static float invsqrt(float r) {
        return 1.0F / (float) java.lang.Math.sqrt(r);
    }

    public static float fma(float a, float b, float c) {
        return a * b + c;
    }

    public static float min(float a, float b) {
        return a < b ? a : b;
    }

    public static float max(float a, float b) {
        return a > b ? a : b;
    }

    public static float abs(float r) {
        return java.lang.Math.abs(r);
    }

    public static float toRadians(float angles) {
        return (float) java.lang.Math.toRadians(angles);
    }

    static boolean absEqualsOne(float r) {
        return (Float.floatToRawIntBits(r) & 0x7FFFFFFF) == 0x3F800000;
    }

    public static double sin(double rad) {
        return java.lang.Math.sin(rad);
    }

    public static double cosFromSin(double sin, double angle) {
        double cos = java.lang.Math.sqrt(1.0 - sin * sin);
        double a = angle + 1.5707963267948966;
        double b = a - (int) (a / 6.283185307179586) * 6.283185307179586;
        if (b < 0.0) b = 6.283185307179586 + b;
        return b >= 3.141592653589793 ? -cos : cos;
    }
}
