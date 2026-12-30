package java.lang;

/** The model of java.lang.Double: boxes (no cache, as the JDK's), the bits of a value, comparisons with NaN and -0.0 ordered. */
public final class Double extends Number implements Comparable<Double> {
    public static final double POSITIVE_INFINITY = 1.0 / 0.0;
    public static final double NEGATIVE_INFINITY = -1.0 / 0.0;
    public static final double NaN = 0.0d / 0.0;
    public static final double MAX_VALUE = 0x1.fffffffffffffP+1023;
    public static final double MIN_VALUE = 0x0.0000000000001P-1022;
    public static final double MIN_NORMAL = 0x1.0p-1022;
    public static final int MAX_EXPONENT = 1023;
    public static final int MIN_EXPONENT = -1022;
    public static final int SIZE = 64;
    public static final int PRECISION = 53;
    public static final int BYTES = 8;
    @SuppressWarnings("unchecked")
    public static final Class<Double> TYPE = (Class<Double>) Class.jPrimitive('D');

    private final double value;

    public Double(double value) {
        this.value = value;
    }

    public Double(String s) throws NumberFormatException {
        this.value = parseDouble(s);
    }

    public static Double valueOf(double d) {
        return new Double(d);
    }

    /** The nearest double to the text FloatingText.read gives. */
    static native double jParse(String text);

    public static double parseDouble(String s) {
        if (FloatingText.isHexFloat(s)) return FloatingText.parseHexDouble(s);
        return jParse(FloatingText.read(s));
    }

    public static Double valueOf(String s) {
        return new Double(parseDouble(s));
    }

    @Override
    public byte byteValue() {
        return (byte) value;
    }

    @Override
    public short shortValue() {
        return (short) value;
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

    public static boolean isNaN(double v) {
        return v != v;
    }

    public boolean isNaN() {
        return isNaN(value);
    }

    public static boolean isInfinite(double v) {
        return v == 1.0 / 0.0 || v == -1.0 / 0.0;
    }

    public boolean isInfinite() {
        return isInfinite(value);
    }

    public static boolean isFinite(double v) {
        return !isNaN(v) && !isInfinite(v);
    }

    /** Its bits, every NaN as the one canonical NaN. */
    public static native long doubleToLongBits(double value);

    public static native long doubleToRawLongBits(double value);


    public static int compare(double f1, double f2) {
        if (f1 < f2) return -1;
        if (f1 > f2) return 1;
        long a = doubleToLongBits(f1), b = doubleToLongBits(f2);
        return a == b ? 0 : (a < b ? -1 : 1);
    }

    public int compareTo(Double other) {
        return compare(value, other.value);
    }

    public boolean equals(Object obj) {
        return obj instanceof Double other && doubleToLongBits(other.value) == doubleToLongBits(value);
    }

    public static String toString(double d) {
        return String.doubleText(d);
    }

    public static String toHexString(double d) {
        if (!isFinite(d)) return toString(d);
        long bits = doubleToLongBits(d);
        boolean neg = (bits < 0L);
        int rawExp = (int) ((bits >>> 52) & 0x7ffL);
        long frac = bits & 0x000fffffffffffffL;
        StringBuilder out = new StringBuilder(24);
        if (neg) out.append('-');
        out.append("0x");
        if (rawExp == 0 && frac == 0L) {
            return out.append("0.0p0").toString();
        }
        int exp;
        if (rawExp == 0) {
            out.append("0.");
            exp = MIN_EXPONENT;
        } else {
            out.append("1.");
            exp = rawExp - 1023;
        }
        if (frac == 0L) {
            out.append('0');
        } else {
            char[] hex = new char[13];
            for (int i = 12; i >= 0; i--) {
                hex[i] = "0123456789abcdef".charAt((int) (frac & 0xfL));
                frac >>>= 4;
            }
            int end = 13;
            while (end > 1 && hex[end - 1] == '0') end--;
            out.append(hex, 0, end);
        }
        return out.append('p').append(exp).toString();
    }

    public String toString() {
        return toString(value);
    }

    public static double sum(double a, double b) {
        return a + b;
    }

    public static double max(double a, double b) {
        return Math.max(a, b);
    }

    public static double min(double a, double b) {
        return Math.min(a, b);
    }

    public static native double longBitsToDouble(long bits);

    public static int hashCode(double value) {
        long bits = doubleToLongBits(value);
        return (int) (bits ^ (bits >>> 32));
    }

    public int hashCode() {
        return hashCode(value);
    }

    public java.util.Optional<Double> describeConstable() {
        return java.util.Optional.of(this);
    }
}
