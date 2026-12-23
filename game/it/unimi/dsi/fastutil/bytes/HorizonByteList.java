package it.unimi.dsi.fastutil.bytes;

/** Not fastutil's: a growing list of bytes, the keys a removal behind a set's iterator moves before it (ByteOpenHashSet). */
final class HorizonByteList {
    private byte[] items = new byte[2];
    private int size;

    void add(byte c) {
        if (size == items.length) items = java.util.Arrays.copyOf(items, size * 2);
        items[size++] = c;
    }

    byte get(int i) {
        return items[i];
    }
}
