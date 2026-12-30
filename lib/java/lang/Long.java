package java.lang;

import java.util.Objects;

/** The model of java.lang.Long: boxes (valueOf's cache from -128 to 127 included), bit operations, and texts. */
public final class Long extends Number implements Comparable<Long> {
    @SuppressWarnings("unchecked")
    public static final Class<Long> TYPE = (Class<Long>) Class.jPrimitive('J');

    public static final long MIN_VALUE = 0x8000000000000000L;
    public static final long MAX_VALUE = 0x7fffffffffffffffL;
    public static final int SIZE = 64;
    public static final int BYTES = 8;

    private static final String RADIX_DIGITS = "0123456789abcdefghijklmnopqrstuvwxyz";

    private final long value;

    public Long(long value) {
        this.value = value;
    }

    public Long(String s) throws NumberFormatException {
        this.value = parseLong(s, 10);
    }

    /** The objects valueOf gives from -128 to 127: always the same ones, as the JDK's cache. */
    private static final Long[] CACHE = new Long[127 - (-128) + 1];

    static {
        for (int i = 0; i < CACHE.length; i++) CACHE[i] = new Long(i - 128L);
    }

    public static Long valueOf(long i) {
        if (i >= -128 && i <= 127) return CACHE[(int) i + 128];
        return new Long(i);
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
        return (int) value;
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

    public static int hashCode(long value) {
        return (int) (value ^ (value >>> 32));
    }

    @Override
    public int hashCode() {
        return hashCode(value);
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Long other && value == other.value;
    }

    public static int compare(long x, long y) {
        return (x < y) ? -1 : ((x == y) ? 0 : 1);
    }

    public static int compareUnsigned(long x, long y) {
        return compare(x + MIN_VALUE, y + MIN_VALUE);
    }

    @Override
    public int compareTo(Long other) {
        return compare(value, other.value);
    }

    @Override
    public String toString() {
        return toString(value);
    }

    public static String toString(long i) {
        if (i == 0) return "0";
        boolean negative = i < 0;
        char[] buf = new char[20];
        int at = buf.length;
        // Digits of the negative value, so that MIN_VALUE needs no special case.
        long n = negative ? i : -i;
        while (n != 0) {
            buf[--at] = (char) ('0' - (int) (n % 10));
            n /= 10;
        }
        if (negative) buf[--at] = '-';
        return new String(buf, at, buf.length - at);
    }

    public static String toString(long i, int radix) {
        if (radix < Character.MIN_RADIX || radix > Character.MAX_RADIX) radix = 10;
        if (radix == 10) return toString(i);
        boolean neg = i < 0;
        long cur = neg ? i : -i;
        char[] out = new char[65];
        int pos = out.length;
        do {
            out[--pos] = RADIX_DIGITS.charAt((int) (-(cur % radix)));
            cur /= radix;
        } while (cur != 0);
        if (neg) out[--pos] = '-';
        return new String(out, pos, out.length - pos);
    }

    public static String toUnsignedString(long i, int radix) {
        if (i >= 0) return toString(i, radix);
        if (radix < Character.MIN_RADIX || radix > Character.MAX_RADIX) radix = 10;
        char[] out = new char[64];
        int pos = out.length;
        long cur = i;
        while (cur != 0) {
            long q = divideUnsigned(cur, radix);
            long rem = cur - q * radix;
            out[--pos] = RADIX_DIGITS.charAt((int) rem);
            cur = q;
        }
        return new String(out, pos, out.length - pos);
    }

    public static String toUnsignedString(long i) {
        return toUnsignedString(i, 10);
    }

    public static String toHexString(long i) {
        return unsigned(i, 4);
    }

    public static String toBinaryString(long i) {
        return unsigned(i, 1);
    }

    public static String toOctalString(long i) {
        return unsigned(i, 3);
    }

    /** i, unsigned, in base 2 to the shift. */
    static String unsigned(long i, int shift) {
        if (i == 0) return "0";
        char[] buf = new char[64];
        int at = buf.length;
        long mask = (1L << shift) - 1;
        while (i != 0) {
            buf[--at] = "0123456789abcdef".charAt((int) (i & mask));
            i >>>= shift;
        }
        return new String(buf, at, buf.length - at);
    }

    public static long divideUnsigned(long dividend, long divisor) {
        if (divisor < 0) return compareUnsigned(dividend, divisor) < 0 ? 0L : 1L;
        if (dividend >= 0) return dividend / divisor;
        // Halve unsigned dividend so it fits in signed range, divide, then adjust by 0 or 1.
        long q = ((dividend >>> 1) / divisor) << 1;
        long r = dividend - q * divisor;
        if (compareUnsigned(r, divisor) >= 0) q++;
        return q;
    }

    public static long remainderUnsigned(long dividend, long divisor) {
        if (divisor < 0) return compareUnsigned(dividend, divisor) < 0 ? dividend : dividend - divisor;
        if (dividend >= 0) return dividend % divisor;
        long q = ((dividend >>> 1) / divisor) << 1;
        long r = dividend - q * divisor;
        return compareUnsigned(r, divisor) >= 0 ? r - divisor : r;
    }

    public static int bitCount(long i) {
        int n = 0;
        for (int k = 0; k < 64; k++) n += (int) ((i >>> k) & 1);
        return n;
    }

    public static int numberOfLeadingZeros(long i) {
        if (i == 0) return 64;
        int n = 0;
        while ((i & 0x8000000000000000L) == 0) {
            n++;
            i <<= 1;
        }
        return n;
    }

    public static int numberOfTrailingZeros(long i) {
        if (i == 0) return 64;
        int n = 0;
        while ((i & 1) == 0) {
            n++;
            i >>>= 1;
        }
        return n;
    }

    public static long highestOneBit(long i) {
        return i & (MIN_VALUE >>> numberOfLeadingZeros(i));
    }

    public static long lowestOneBit(long i) {
        return i & -i;
    }

    public static long rotateLeft(long i, int distance) {
        return (i << distance) | (i >>> -distance);
    }

    public static long rotateRight(long i, int distance) {
        return (i >>> distance) | (i << -distance);
    }

    public static long reverse(long i) {
        long out = 0;
        for (int bit = 0; bit < 64; bit++) {
            out = (out << 1) | ((i >>> bit) & 1L);
        }
        return out;
    }

    public static long reverseBytes(long i) {
        long out = 0;
        for (int b = 0; b < 8; b++) {
            out = (out << 8) | ((i >>> (b * 8)) & 0xffL);
        }
        return out;
    }

    public static long compress(long i, long mask) {
        long out = 0;
        int dstBit = 0;
        for (int srcBit = 0; srcBit < 64; srcBit++) {
            if (((mask >>> srcBit) & 1L) != 0) {
                if (((i >>> srcBit) & 1L) != 0) out |= (1L << dstBit);
                dstBit++;
            }
        }
        return out;
    }

    public static long expand(long i, long mask) {
        long out = 0;
        int srcBit = 0;
        for (int dstBit = 0; dstBit < 64; dstBit++) {
            if (((mask >>> dstBit) & 1L) != 0) {
                if (((i >>> srcBit) & 1L) != 0) out |= (1L << dstBit);
                srcBit++;
            }
        }
        return out;
    }

    public static long sum(long a, long b) {
        return a + b;
    }

    public static long max(long a, long b) {
        return Math.max(a, b);
    }

    public static long min(long a, long b) {
        return Math.min(a, b);
    }

    public static int signum(long i) {
        return (int) ((i >> 63) | (-i >>> 63));
    }

    /**
     * An optional sign, then digits as Character.digit reads them in the radix (other scripts' and full-width digits
     * among them), within the type's range; else a NumberFormatException with the JDK's message.
     */
    /** Where a number's digits begin: after a sign, when it has one. */
    static int signed(CharSequence s, int from, int end) {
        return from < end && (s.charAt(from) == '-' || s.charAt(from) == '+') ? from + 1 : from;
    }

    /** Whether one more digit takes a number past `most`, how far from zero it may be (without a sign: a negative one's is 2 to the 63rd). */
    private static boolean past(long far, int radix, int digit, long most) {
        // Below 2 to the 57th, no digit of any radix does.
        return far >>> 57 != 0 && compareUnsigned(far, divideUnsigned(most - digit, radix)) > 0;
    }

    public static long parseLong(String s, int radix) throws NumberFormatException {
        if (s == null) throw new NumberFormatException("Cannot parse null string");
        NumberFormatException.checkRadix(radix);
        int end = s.length(), i = signed(s, 0, end);
        if (i == end) throw NumberFormatException.forInputString(s, radix);
        boolean below = s.charAt(0) == '-';
        long far = 0, most = below ? MIN_VALUE : MAX_VALUE;
        for (; i < end; i++) {
            int digit = Character.digit(s.charAt(i), radix);
            if (digit < 0 || past(far, radix, digit, most)) throw NumberFormatException.forInputString(s, radix);
            far = far * radix + digit;
        }
        return below ? -far : far;
    }

    public static long parseLong(String s) throws NumberFormatException {
        return parseLong(s, 10);
    }

    public static Long valueOf(String s, int radix) throws NumberFormatException {
        return Long.valueOf(parseLong(s, radix));
    }

    public static Long valueOf(String s) throws NumberFormatException {
        return Long.valueOf(parseLong(s, 10));
    }

    /** The characters from beginIndex to endIndex, with the JDK's messages (the index of the bad one in the part). */
    public static long parseLong(CharSequence s, int beginIndex, int endIndex, int radix) throws NumberFormatException {
        java.util.Objects.requireNonNull(s);
        java.util.Objects.checkFromToIndex(beginIndex, endIndex, s.length());
        NumberFormatException.checkRadix(radix);
        if (beginIndex == endIndex) throw new NumberFormatException("");
        int i = signed(s, beginIndex, endIndex);
        if (i == endIndex) throw forCharSequence(s, beginIndex, endIndex, i);
        boolean below = s.charAt(beginIndex) == '-';
        long far = 0, most = below ? MIN_VALUE : MAX_VALUE;
        for (; i < endIndex; i++) {
            int digit = Character.digit(s.charAt(i), radix);
            if (digit < 0 || past(far, radix, digit, most)) throw forCharSequence(s, beginIndex, endIndex, i);
            far = far * radix + digit;
        }
        return below ? -far : far;
    }

    public static Long decode(String nm) throws NumberFormatException {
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
            long parsed = parseLong(digits, radix);
            return valueOf(neg ? -parsed : parsed);
        } catch (NumberFormatException e) {
            if (neg) {
                return valueOf(parseLong("-".concat(digits), radix));
            }
            throw e;
        }
    }

    private static NumberFormatException forCharSequence(CharSequence s, int beginIndex, int endIndex, int errorIndex) {
        return new NumberFormatException("Error at index ".concat(Integer.toString(errorIndex - beginIndex)).concat(" in: \"")
                .concat(s.subSequence(beginIndex, endIndex).toString()).concat("\""));
    }

    /** Up to 2 to the 64th less one: refused in the JDK's words (observed on Java 21, which the mods run on). */
    public static long parseUnsignedLong(String s, int radix) throws NumberFormatException {
        if (s == null) throw new NumberFormatException("Cannot parse null string");
        if (s.isEmpty()) throw NumberFormatException.forInputString(s, radix);
        if (s.charAt(0) == '-') throw new NumberFormatException("Illegal leading minus sign on unsigned string " + s + ".");
        return s.length() <= least(radix) ? parseLong(s, radix) : lastApart(s, 0, s.length(), radix);
    }

    /** As many digits as are always in a signed long's reach. */
    private static int least(int radix) {
        return radix == 10 ? 18 : 12;
    }

    /** A longer number: all but its last digit first, which what is said of a fault is about. */
    private static long lastApart(CharSequence s, int from, int end, int radix) {
        long first = parseLong(s, from, end - 1, radix);
        int digit = Character.digit(s.charAt(end - 1), radix);
        if (digit < 0) throw new NumberFormatException("Bad digit at end of " + s.subSequence(from, end));
        if (past(first, radix, digit, -1L)) throw new NumberFormatException("String value " + s.subSequence(from, end) + " exceeds range of unsigned long.");
        return first * radix + digit;
    }

    public static long parseUnsignedLong(String s) {
        return parseUnsignedLong(s, 10);
    }

    public static long parseUnsignedLong(CharSequence s, int beginIndex, int endIndex, int radix) throws NumberFormatException {
        java.util.Objects.requireNonNull(s);
        java.util.Objects.checkFromToIndex(beginIndex, endIndex, s.length());
        if (beginIndex == endIndex) throw NumberFormatException.forInputString("", radix);
        if (s.charAt(beginIndex) == '-') throw new NumberFormatException("Illegal leading minus sign on unsigned string " + s.subSequence(beginIndex, endIndex) + ".");
        return endIndex - beginIndex <= least(radix) ? parseLong(s, beginIndex, endIndex, radix) : lastApart(s, beginIndex, endIndex, radix);
    }

    public static Long getLong(String nm) {
        return getLong(nm, null);
    }

    public static Long getLong(String nm, long val) {
        Long result = getLong(nm, null);
        return result == null ? Long.valueOf(val) : result;
    }

    public static Long getLong(String nm, Long val) {
        return val;
    }

    public java.util.Optional<Long> describeConstable() {
        return java.util.Optional.of(this);
    }
}
