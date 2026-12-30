package java.nio;

/** The model of java.nio.ByteOrder. */
public final class ByteOrder {
    public static final ByteOrder BIG_ENDIAN = new ByteOrder("BIG_ENDIAN");
    public static final ByteOrder LITTLE_ENDIAN = new ByteOrder("LITTLE_ENDIAN");

    private static final ByteOrder NATIVE = jIsLittleEndian() ? LITTLE_ENDIAN : BIG_ENDIAN;

    private final String label;

    private ByteOrder(String label) {
        this.label = label;
    }

    public static ByteOrder nativeOrder() {
        return NATIVE;
    }

    @Override
    public String toString() {
        return label;
    }

    private static native boolean jIsLittleEndian();
}
