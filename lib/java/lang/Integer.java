package java.lang;

import java.util.Objects;

/** The model of java.lang.Integer: boxes (valueOf's cache from -128 to 127 included), bit operations, and texts. */
public final class Integer extends Number implements Comparable<Integer> {
    @SuppressWarnings("unchecked")
    public static final Class<Integer> TYPE = (Class<Integer>) Class.jPrimitive('I');

    public static final int MIN_VALUE = 0x80000000;
    public static final int MAX_VALUE = 0x7fffffff;
    public static final int SIZE = 32;
    public static final int BYTES = 4;

    private static final String RADIX_DIGITS = "0123456789abcdefghijklmnopqrstuvwxyz";

    private final int value;

    public Integer(int value) {
        this.value = value;
    }

    public Integer(String s) throws NumberFormatException {
        this.value = parseInt(s, 10);
    }

    /** The objects valueOf gives from -128 to 127: always the same ones, as the JDK's cache. */
    private static final Integer[] CACHE = new Integer[127 - (-128) + 1];

    static {
        for (int i = 0; i < CACHE.length; i++) CACHE[i] = new Integer(i - 128);
    }

    public static Integer valueOf(int i) {
        if (i >= -128 && i <= 127) return CACHE[i + 128];
        return new Integer(i);
    }

    @Override
    public byte byteValue() {
        return (byte) value;
    }

    @Override
    public short shortValue() {
        return (short) value;
    }

    @Override
    public int intValue() {
        return value;
    }

    @Override
    public long longValue() {
        return value;
    }

    @Override
    public float floatValue() {
        return value;
    }

    @Override
    public double doubleValue() {
        return value;
    }

    public static int hashCode(int value) {
        return value;
    }

    @Override
    public int hashCode() {
        return hashCode(value);
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Integer other && value == other.value;
    }

    public static int compare(int x, int y) {
        return (x < y) ? -1 : ((x == y) ? 0 : 1);
    }

    @Override
    public int compareTo(Integer other) {
        return compare(value, other.value);
    }

    @Override
    public String toString() {
        return toString(value);
    }

    public static String toString(int i) {
        return Long.toString(i);
    }

    public static String toString(int i, int radix) {
        if (radix < Character.MIN_RADIX || radix > Character.MAX_RADIX) radix = 10;
        if (radix == 10) return toString(i);
        boolean neg = i < 0;
        int cur = neg ? i : -i;
        char[] out = new char[33];
        int pos = out.length;
        do {
            out[--pos] = RADIX_DIGITS.charAt(-(cur % radix));
            cur /= radix;
        } while (cur != 0);
        if (neg) out[--pos] = '-';
        return new String(out, pos, out.length - pos);
    }

    public static String toUnsignedString(int i, int radix) {
        return Long.toString(toUnsignedLong(i), radix);
    }

    public static String toUnsignedString(int i) {
        return Long.toString(toUnsignedLong(i));
    }

    public static String toHexString(int i) {
        return Long.unsigned(i & 0xffffffffL, 4);
    }

    public static String toBinaryString(int i) {
        return Long.unsigned(i & 0xffffffffL, 1);
    }

    public static String toOctalString(int i) {
        return Long.unsigned(i & 0xffffffffL, 3);
    }

    public static int sum(int a, int b) {
        return a + b;
    }

    public static int max(int a, int b) {
        return Math.max(a, b);
    }

    public static int min(int a, int b) {
        return Math.min(a, b);
    }

    public static int signum(int i) {
        return (i >> 31) | (-i >>> 31);
    }

    public static int bitCount(int i) {
        int n = 0;
        for (int k = 0; k < 32; k++) n += (i >>> k) & 1;
        return n;
    }

    public static int numberOfLeadingZeros(int i) {
        if (i == 0) return 32;
        int n = 0;
        while ((i & 0x80000000) == 0) {
            n++;
            i <<= 1;
        }
        return n;
    }

    public static int numberOfTrailingZeros(int i) {
        if (i == 0) return 32;
        int n = 0;
        while ((i & 1) == 0) {
            n++;
            i >>>= 1;
        }
        return n;
    }

    public static int highestOneBit(int i) {
        return i & (MIN_VALUE >>> numberOfLeadingZeros(i));
    }

    public static int lowestOneBit(int i) {
        return i & -i;
    }

    public static int reverse(int i) {
        int out = 0;
        for (int bit = 0; bit < 32; bit++) {
            out = (out << 1) | ((i >>> bit) & 1);
        }
        return out;
    }

    public static int reverseBytes(int i) {
        return (i >>> 24) | ((i >> 8) & 0xff00) | ((i << 8) & 0xff0000) | (i << 24);
    }

    public static int compress(int i, int mask) {
        int out = 0;
        int dstBit = 0;
        for (int srcBit = 0; srcBit < 32; srcBit++) {
            if (((mask >>> srcBit) & 1) != 0) {
                if (((i >>> srcBit) & 1) != 0) out |= (1 << dstBit);
                dstBit++;
            }
        }
        return out;
    }

    public static int expand(int i, int mask) {
        int out = 0;
        int srcBit = 0;
        for (int dstBit = 0; dstBit < 32; dstBit++) {
            if (((mask >>> dstBit) & 1) != 0) {
                if (((i >>> srcBit) & 1) != 0) out |= (1 << dstBit);
                srcBit++;
            }
        }
        return out;
    }

    public static int compareUnsigned(int x, int y) {
        return compare(x + MIN_VALUE, y + MIN_VALUE);
    }

    public static long toUnsignedLong(int x) {
        return x & 0xffffffffL;
    }

    public static int divideUnsigned(int dividend, int divisor) {
        return (int) (toUnsignedLong(dividend) / toUnsignedLong(divisor));
    }

    public static int remainderUnsigned(int dividend, int divisor) {
        return (int) (toUnsignedLong(dividend) % toUnsignedLong(divisor));
    }

    public static int rotateLeft(int i, int distance) {
        return (i << distance) | (i >>> -distance);
    }

    public static int rotateRight(int i, int distance) {
        return (i >>> distance) | (i << -distance);
    }

    /**
     * An optional sign, then digits as Character.digit reads them in the radix (other scripts' and full-width digits
     * among them), within the type's range; else a NumberFormatException with the JDK's message.
     */
    public static int parseInt(String s, int radix) throws NumberFormatException {
        if (s == null) throw new NumberFormatException("Cannot parse null string");
        NumberFormatException.checkRadix(radix);
        int end = s.length(), i = Long.signed(s, 0, end);
        if (i == end) throw NumberFormatException.forInputString(s, radix);
        boolean below = s.charAt(0) == '-';
        // How far from zero: a long holds the first digit too many.
        long far = 0, most = below ? 1L << 31 : MAX_VALUE;
        for (; i < end; i++) {
            int digit = Character.digit(s.charAt(i), radix);
            far = far * radix + digit;
            if (digit < 0 || far > most) throw NumberFormatException.forInputString(s, radix);
        }
        return (int) (below ? -far : far);
    }

    public static int parseInt(String s) throws NumberFormatException {
        return parseInt(s, 10);
    }

    public static int parseInt(CharSequence s, int beginIndex, int endIndex, int radix) throws NumberFormatException {
        Objects.requireNonNull(s);
        Objects.checkFromToIndex(beginIndex, endIndex, s.length());
        NumberFormatException.checkRadix(radix);
        if (beginIndex == endIndex) throw NumberFormatException.forInputString("", radix);
        int i = Long.signed(s, beginIndex, endIndex);
        if (i == endIndex) throw forRange(s, beginIndex, endIndex, i);
        boolean below = s.charAt(beginIndex) == '-';
        long far = 0, most = below ? 1L << 31 : MAX_VALUE;
        for (; i < endIndex; i++) {
            int digit = Character.digit(s.charAt(i), radix);
            far = far * radix + digit;
            if (digit < 0 || far > most) throw forRange(s, beginIndex, endIndex, i);
        }
        return (int) (below ? -far : far);
    }

    public static int parseUnsignedInt(String s, int radix) throws NumberFormatException {
        if (s == null) throw new NumberFormatException("Cannot parse null string");
        int len = s.length();
        if (len == 0) throw NumberFormatException.forInputString(s, radix);
        if (s.charAt(0) == '-') {
            throw new NumberFormatException("Illegal leading minus sign on unsigned string ".concat(s).concat("."));
        }
        long val = Long.parseLong(s, radix);
        if ((val & 0xffffffff00000000L) != 0L) {
            throw new NumberFormatException("String value ".concat(s).concat(" exceeds range of unsigned int."));
        }
        return (int) val;
    }

    public static int parseUnsignedInt(String s) throws NumberFormatException {
        return parseUnsignedInt(s, 10);
    }

    /** Refused in the words of Java 21's (observed), which tell the whole text where one is too large or below zero. */
    public static int parseUnsignedInt(CharSequence s, int beginIndex, int endIndex, int radix) throws NumberFormatException {
        Objects.requireNonNull(s);
        Objects.checkFromToIndex(beginIndex, endIndex, s.length());
        if (beginIndex == endIndex) throw new NumberFormatException("");
        if (s.charAt(beginIndex) == '-') throw new NumberFormatException("Illegal leading minus sign on unsigned string " + s + ".");
        long all = Long.parseLong(s, beginIndex, endIndex, radix);
        if (all >>> 32 != 0) throw new NumberFormatException("String value " + s + " exceeds range of unsigned int.");
        return (int) all;
    }

    public static Integer decode(String nm) throws NumberFormatException {
        if (nm.isEmpty()) throw new NumberFormatException("Zero length string");
        int cursor = 0;
        boolean neg = false;
        char first = nm.charAt(0);
        if (first == '-') {
            neg = true;
            cursor = 1;
        } else if (first == '+') {
            cursor = 1;
        }
        int radix = 10;
        if (nm.startsWith("0x", cursor) || nm.startsWith("0X", cursor)) {
            radix = 16;
            cursor += 2;
        } else if (nm.startsWith("#", cursor)) {
            radix = 16;
            cursor += 1;
        } else if (nm.startsWith("0", cursor) && nm.length() > cursor + 1) {
            radix = 8;
            cursor += 1;
        }
        if (nm.startsWith("-", cursor) || nm.startsWith("+", cursor)) {
            throw new NumberFormatException("Sign character in wrong position");
        }
        String digits = nm.substring(cursor);
        try {
            int parsed = parseInt(digits, radix);
            return valueOf(neg ? -parsed : parsed);
        } catch (NumberFormatException e) {
            if (neg) {
                return valueOf(parseInt("-".concat(digits), radix));
            }
            throw e;
        }
    }

    public static Integer valueOf(String s, int radix) throws NumberFormatException {
        return Integer.valueOf(parseInt(s, radix));
    }

    public static Integer valueOf(String s) throws NumberFormatException {
        return Integer.valueOf(parseInt(s, 10));
    }

    private static NumberFormatException forRange(CharSequence s, int beginIndex, int endIndex, int errPos) {
        return new NumberFormatException("Error at index ".concat(Integer.toString(errPos - beginIndex))
                .concat(" in: \"").concat(s.subSequence(beginIndex, endIndex).toString()).concat("\""));
    }

    public static Integer getInteger(String nm) {
        return getInteger(nm, null);
    }

    public static Integer getInteger(String nm, int val) {
        Integer result = getInteger(nm, null);
        return result == null ? Integer.valueOf(val) : result;
    }

    public static Integer getInteger(String nm, Integer val) {
        return val;
    }

    public java.util.Optional<Integer> describeConstable() {
        return java.util.Optional.of(this);
    }
}
