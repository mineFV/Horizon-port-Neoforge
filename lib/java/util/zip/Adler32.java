package java.util.zip;

import java.nio.ByteBuffer;
import java.util.Objects;

/** The model of java.util.zip.Adler32 (RFC 1950), deferring modulo across 5552-byte chunks. */
public class Adler32 implements Checksum {
    private static final int MOD = 65521;
    private static final int NMAX = 5552;

    private int adler = 1;

    public Adler32() {}

    @Override
    public void update(int b) {
        int s1 = (adler & 0xFFFF) + (b & 0xFF);
        int s2 = (adler >>> 16) + s1;
        adler = ((s2 % MOD) << 16) | (s1 % MOD);
    }

    @Override
    public void update(byte[] b, int off, int len) {
        Objects.checkFromIndexSize(off, len, b.length);
        int s1 = adler & 0xFFFF;
        int s2 = adler >>> 16;
        int pos = off;
        int rem = len;
        while (rem > 0) {
            int chunk = Math.min(rem, NMAX);
            int end = pos + chunk;
            for (; pos < end; pos++) {
                s1 += b[pos] & 0xFF;
                s2 += s1;
            }
            s1 %= MOD;
            s2 %= MOD;
            rem -= chunk;
        }
        adler = (s2 << 16) | s1;
    }

    @Override
    public void update(ByteBuffer buffer) {
        Checksum.super.update(buffer);
    }

    @Override
    public void reset() {
        adler = 1;
    }

    @Override
    public long getValue() {
        return adler & 0xFFFFFFFFL;
    }
}
