package java.lang;

/** The model of java.lang.Float: boxes (no cache, as the JDK's), the bits of a value, comparisons with NaN and -0.0 ordered. */
public final class Float extends Number implements Comparable<Float> {
    public static final float POSITIVE_INFINITY = 1.0f / 0.0f;
    public static final float NEGATIVE_INFINITY = -1.0f / 0.0f;
    public static final float NaN = 0.0f / 0.0f;
    public static final float MAX_VALUE = 0x1.fffffeP+127f;
    public static final float MIN_VALUE = 0x0.000002P-126f;
    public static final float MIN_NORMAL = 0x1.0p-126f;
    public static final int MAX_EXPONENT = 127;
    public static final int MIN_EXPONENT = -126;
    public static final int SIZE = 32;
    public static final int PRECISION = 24;
    public static final int BYTES = 4;
    @SuppressWarnings("unchecked")
    public static final Class<Float> TYPE = (Class<Float>) Class.jPrimitive('F');

    private final float value;

    public Float(float value) {
        this.value = value;
    }

    public Float(double value) {
        this.value = (float) value;
    }

    public Float(String s) throws NumberFormatException {
        this.value = parseFloat(s);
    }

    public static Float valueOf(float d) {
        return new Float(d);
    }

    /** The nearest float to the text FloatingText.read gives. */
    static native float jParse(String text);

    public static float parseFloat(String s) {
        if (FloatingText.isHexFloat(s)) return FloatingText.parseHexFloat(s);
        return jParse(FloatingText.read(s));
    }

    public static Float valueOf(String s) {
        return new Float(parseFloat(s));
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

    public static boolean isNaN(float v) {
        return v != v;
    }

    public boolean isNaN() {
        return isNaN(value);
    }

    public static boolean isInfinite(float v) {
        return v == 1.0 / 0.0 || v == -1.0 / 0.0;
    }

    public boolean isInfinite() {
        return isInfinite(value);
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

    public static String toHexString(float f) {
        if (!isFinite(f)) return toString(f);
        int bits = floatToIntBits(f);
        boolean neg = (bits < 0);
        int rawExp = (bits >>> 23) & 0xff;
        int frac = bits & 0x7fffff;
        StringBuilder out = new StringBuilder(16);
        if (neg) out.append('-');
        out.append("0x");
        if (rawExp == 0 && frac == 0) {
            return out.append("0.0p0").toString();
        }
        int exp;
        if (rawExp == 0) {
            out.append("0.");
            exp = MIN_EXPONENT;
        } else {
            out.append("1.");
            exp = rawExp - 127;
        }
        if (frac == 0) {
            out.append('0');
        } else {
            int aligned = frac << 1; // 24 bits = 6 hex nibbles
            char[] hex = new char[6];
            for (int i = 5; i >= 0; i--) {
                hex[i] = "0123456789abcdef".charAt(aligned & 0xf);
                aligned >>>= 4;
            }
            int end = 6;
            while (end > 1 && hex[end - 1] == '0') end--;
            out.append(hex, 0, end);
        }
        return out.append('p').append(exp).toString();
    }

    /** IEEE 754 binary16 to binary32 conversion. */
    public static float float16ToFloat(short floatBinary16) {
        int h = floatBinary16 & 0xffff;
        int sign = (h & 0x8000) << 16;
        int exp = (h >>> 10) & 0x1f;
        int mant = h & 0x3ff;
        if (exp == 0) {
            if (mant == 0) return intBitsToFloat(sign);
            int e = -14;
            while ((mant & 0x400) == 0) {
                mant <<= 1;
                e--;
            }
            mant &= 0x3ff;
            return intBitsToFloat(sign | ((e + 127) << 23) | (mant << 13));
        }
        if (exp == 31) {
            int nanBits = mant == 0 ? 0 : (0x00400000 | (mant << 13));
            return intBitsToFloat(sign | 0x7f800000 | nanBits);
        }
        return intBitsToFloat(sign | ((exp - 15 + 127) << 23) | (mant << 13));
    }

    /** IEEE 754 binary32 to binary16 conversion with round-to-nearest-even. */
    public static short floatToFloat16(float f) {
        int bits = floatToRawIntBits(f);
        int sign = (bits >>> 16) & 0x8000;
        int exp = ((bits >>> 23) & 0xff) - 127;
        int mant = bits & 0x7fffff;
        if (exp == 128) {
            if (mant == 0) return (short) (sign | 0x7c00);
            int payload = (mant >>> 13) | 0x0200;
            return (short) (sign | 0x7c00 | payload);
        }
        if (exp > 15) return (short) (sign | 0x7c00);
        if (exp < -14) {
            if (exp < -25) return (short) sign;
            int full = mant | 0x800000;
            int shift = -14 - exp + 13;
            int rounded = full >>> shift;
            int remMask = (1 << shift) - 1;
            int rem = full & remMask;
            int halfway = 1 << (shift - 1);
            if (rem > halfway || (rem == halfway && (rounded & 1) != 0)) rounded++;
            return (short) (sign | rounded);
        }
        int rounded = mant >>> 13;
        int rem = mant & 0x1fff;
        if (rem > 0x1000 || (rem == 0x1000 && (rounded & 1) != 0)) {
            rounded++;
            if (rounded == 0x400) {
                rounded = 0;
                exp++;
                if (exp > 15) return (short) (sign | 0x7c00);
            }
        }
        return (short) (sign | ((exp + 15) << 10) | rounded);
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

    public java.util.Optional<Float> describeConstable() {
        return java.util.Optional.of(this);
    }
}
