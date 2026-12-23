package java.lang;

/** The model of java.lang.Float: boxes (no cache, as the JDK's), the bits of a value, comparisons with NaN and -0.0 ordered. */
public final class Float extends Number implements Comparable<Float> {
    public static final float POSITIVE_INFINITY = 1.0f / 0.0f;
    public static final float NEGATIVE_INFINITY = -1.0f / 0.0f;
    public static final float NaN = 0.0f / 0.0f;
    public static final float MAX_VALUE = 0x1.fffffeP+127f;
    public static final float MIN_VALUE = 0x0.000002P-126f;
    public static final float MIN_NORMAL = 0x1.0p-126f;
    @SuppressWarnings("unchecked")
    public static final Class<Float> TYPE = (Class<Float>) Class.jPrimitive('F');

    private final float value;

    public Float(float value) {
        this.value = value;
    }

    public static Float valueOf(float d) {
        return new Float(d);
    }

    /** The nearest float to the text FloatingText.read gives. */
    static native float jParse(String text);

    public static float parseFloat(String s) {
        return jParse(FloatingText.read(s));
    }

    public static Float valueOf(String s) {
        return new Float(parseFloat(s));
    }

    public int intValue() {
        return (int) value;
    }

    public long longValue() {
        return (long) value;
    }

    public float floatValue() {
        return (float) value;
    }

    public double doubleValue() {
        return (double) value;
    }

    public static boolean isNaN(float v) {
        return v != v;
    }

    public boolean isNaN() {
        return isNaN(value);
    }

    public static boolean isInfinite(float v) {
        return v == 1.0 / 0.0 || v == -1.0 / 0.0;
    }

    public static boolean isFinite(float v) {
        return !isNaN(v) && !isInfinite(v);
    }

    /** Its bits, every NaN as the one canonical NaN. */
    public static native int floatToIntBits(float value);

    public static native int floatToRawIntBits(float value);


    public static int compare(float f1, float f2) {
        if (f1 < f2) return -1;
        if (f1 > f2) return 1;
        int a = floatToIntBits(f1), b = floatToIntBits(f2);
        return a == b ? 0 : (a < b ? -1 : 1);
    }

    public int compareTo(Float other) {
        return compare(value, other.value);
    }

    public boolean equals(Object obj) {
        return obj instanceof Float other && floatToIntBits(other.value) == floatToIntBits(value);
    }

    public static String toString(float d) {
        return String.floatText(d);
    }

    public String toString() {
        return toString(value);
    }

    public static float sum(float a, float b) {
        return a + b;
    }

    public static float max(float a, float b) {
        return Math.max(a, b);
    }

    public static float min(float a, float b) {
        return Math.min(a, b);
    }

    public static native float intBitsToFloat(int bits);

    public static int hashCode(float value) {
        return floatToIntBits(value);
    }

    public int hashCode() {
        return hashCode(value);
    }
}
