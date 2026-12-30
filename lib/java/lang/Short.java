package java.lang;

/** The model of java.lang.Short: boxes (valueOf's cache from -128 to 127 included). */
public final class Short extends Number implements Comparable<Short> {
    public static final short MIN_VALUE = -32768, MAX_VALUE = 32767;
    public static final int SIZE = 16;
    public static final int BYTES = 2;

    @SuppressWarnings("unchecked")
    public static final Class<Short> TYPE = (Class<Short>) Class.jPrimitive('S');

    private final short value;

    public Short(short value) {
        this.value = value;
    }

    public Short(String s) throws NumberFormatException {
        this.value = parseShort(s, 10);
    }

    /** The objects valueOf gives from -128 to 127: always the same ones, as the JDK's cache. */
    private static final Short[] CACHE = new Short[127 - (-128) + 1];

    static {
        for (int i = 0; i < CACHE.length; i++) CACHE[i] = new Short((short) (i + (-128)));
    }

    public static Short valueOf(short i) {
        if (i >= -128 && i <= 127) return CACHE[(int) i - (-128)];
        return new Short(i);
    }

    /** An int read as Integer.parseInt does, within the type's range. */
    public static short parseShort(String s, int radix) {
        int i = Integer.parseInt(s, radix);
        if (i < -32768 || i > 32767) {
            throw new NumberFormatException("Value out of range. Value:\"".concat(s).concat("\" Radix:").concat(Integer.toString(radix)));
        }
        return (short) i;
    }

    public static short parseShort(String s) {
        return parseShort(s, 10);
    }

    public static Short valueOf(String s, int radix) throws NumberFormatException {
        return valueOf(parseShort(s, radix));
    }

    public static Short valueOf(String s) throws NumberFormatException {
        return valueOf(parseShort(s, 10));
    }

    public static Short decode(String nm) throws NumberFormatException {
        int i = Integer.decode(nm).intValue();
        if (i < MIN_VALUE || i > MAX_VALUE) {
            throw new NumberFormatException("Value ".concat(Integer.toString(i)).concat(" out of range from input ").concat(nm));
        }
        return valueOf((short) i);
    }

    @Override
    public byte byteValue() {
        return (byte) value;
    }

    @Override
    public short shortValue() {
        return value;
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

    public static int hashCode(short value) {
        return (int) value;
    }

    public int hashCode() {
        return hashCode(value);
    }

    public boolean equals(Object obj) {
        return obj instanceof Short other && value == other.value;
    }

    /** As the JDK specifies it for Short: the difference. */
    public static int compare(short x, short y) {
        return x - y;
    }

    public static int compareUnsigned(short x, short y) {
        return toUnsignedInt(x) - toUnsignedInt(y);
    }

    public static short reverseBytes(short i) {
        return (short) (((i & 0xff00) >>> 8) | (i << 8));
    }

    public static int toUnsignedInt(short x) {
        return x & 0xffff;
    }

    public static long toUnsignedLong(short x) {
        return x & 0xffffL;
    }

    public int compareTo(Short other) {
        return compare(value, other.value);
    }

    public String toString() {
        return Long.toString(value);
    }

    public static String toString(short s) {
        return Long.toString(s);
    }

    public java.util.Optional<java.lang.constant.DynamicConstantDesc<Short>> describeConstable() {
        return java.util.Optional.of(java.lang.constant.DynamicConstantDesc.jBox(this));
    }
}
