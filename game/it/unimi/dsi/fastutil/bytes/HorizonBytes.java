package it.unimi.dsi.fastutil.bytes;

/** Not fastutil's: what its SafeMath does for bytes (observed, `standins`). */
final class HorizonBytes {
    private HorizonBytes() {}

    static byte safeIntToByte(int value) {
        if (value < -128 || value > 127) throw new IllegalArgumentException(value + " can't be represented as byte (out of range)");
        return (byte) value;
    }
}
