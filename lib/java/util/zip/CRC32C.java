package java.util.zip;

import java.nio.ByteBuffer;
import java.util.Objects;

/**
 * The model of java.util.zip.CRC32C: Castagnoli CRC-32C (reflected polynomial 0x82F63B78) via a
 * 256-entry lookup table.
 */
public final class CRC32C implements Checksum {
    private static final int[] TABLE = buildTable();

    private static int[] buildTable() {
        int[] t = new int[256];
        for (int n = 0; n < 256; n++) {
            int c = n;
            for (int k = 0; k < 8; k++) {
                c = (c & 1) != 0 ? (0x82F63B78 ^ (c >>> 1)) : (c >>> 1);
            }
            t[n] = c;
        }
        return t;
    }

    private int state;

    public CRC32C() {}

    @Override
    public void update(int b) {
        int c = ~state;
        c = TABLE[(c ^ b) & 0xFF] ^ (c >>> 8);
        state = ~c;
    }

    @Override
    public void update(byte[] b, int off, int len) {
        Objects.checkFromIndexSize(off, len, b.length);
        int c = ~state;
        int end = off + len;
        for (int i = off; i < end; i++) {
            c = TABLE[(c ^ b[i]) & 0xFF] ^ (c >>> 8);
        }
        state = ~c;
    }

    @Override
    public void update(ByteBuffer buffer) {
        Checksum.super.update(buffer);
    }

    @Override
    public void reset() {
        state = 0;
    }

    @Override
    public long getValue() {
        return state & 0xFFFFFFFFL;
    }
}
