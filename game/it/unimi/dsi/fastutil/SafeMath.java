package it.unimi.dsi.fastutil;

/** The stand-in for fastutil's SafeMath: numbers narrowed, one that doesn't fit refused with fastutil's own exception. */
public final class SafeMath {
    private SafeMath() {}

    public static short safeIntToShort(int value) {
        if (value < Short.MIN_VALUE || Short.MAX_VALUE < value) throw new IllegalArgumentException(value + " can't be represented as short (out of range)");
        return (short) value;
    }

    public static float safeDoubleToFloat(double value) {
        if (Double.isNaN(value)) return Float.NaN;
        if (Double.isInfinite(value)) return value < 0 ? Float.NEGATIVE_INFINITY : Float.POSITIVE_INFINITY;
        if (value < -Float.MAX_VALUE || Float.MAX_VALUE < value) throw new IllegalArgumentException(value + " can't be represented as float (out of range)");
        return (float) value;
    }
}
