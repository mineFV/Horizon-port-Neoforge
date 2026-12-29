package java.util;

/**
 * The model of java.util.UUID: 128-bit universally unique identifier with native randomness for randomUUID(),
 * RFC 1321 MD5 for nameUUIDFromBytes(), and JDK-compatible parsing and formatting.
 */
public final class UUID implements java.io.Serializable, Comparable<UUID> {
    private static final char[] HEX = "0123456789abcdef".toCharArray();

    private final long hiBits;
    private final long loBits;

    public UUID(long mostSigBits, long leastSigBits) {
        this.hiBits = mostSigBits;
        this.loBits = leastSigBits;
    }

    /** 64 random bits supplied by the translator runtime. */
    private static native long jRandom();

    public static UUID randomUUID() {
        long hi = (jRandom() & 0xffffffffffff0fffL) | 0x0000000000004000L;
        long lo = (jRandom() & 0x3fffffffffffffffL) | 0x8000000000000000L;
        return new UUID(hi, lo);
    }

    public static UUID nameUUIDFromBytes(byte[] name) {
        byte[] digest = md5Digest(name);
        digest[6] = (byte) ((digest[6] & 0x0f) | 0x30);
        digest[8] = (byte) ((digest[8] & 0x3f) | 0x80);
        long hi = 0;
        long lo = 0;
        for (int i = 0; i < 8; i++) hi = (hi << 8) | (digest[i] & 0xffL);
        for (int i = 8; i < 16; i++) lo = (lo << 8) | (digest[i] & 0xffL);
        return new UUID(hi, lo);
    }

    public static UUID fromString(String name) {
        int len = name.length();
        if (len > 36) throw new IllegalArgumentException("UUID string too large");
        int d1 = name.indexOf('-');
        int d2 = d1 < 0 ? -1 : name.indexOf('-', d1 + 1);
        int d3 = d2 < 0 ? -1 : name.indexOf('-', d2 + 1);
        int d4 = d3 < 0 ? -1 : name.indexOf('-', d3 + 1);
        int d5 = d4 < 0 ? -1 : name.indexOf('-', d4 + 1);
        if (d4 < 0 || d5 >= 0) {
            throw new IllegalArgumentException("Invalid UUID string: ".concat(name));
        }
        long g1 = Long.parseLong(name, 0, d1, 16);
        long g2 = Long.parseLong(name, d1 + 1, d2, 16);
        long g3 = Long.parseLong(name, d2 + 1, d3, 16);
        long g4 = Long.parseLong(name, d3 + 1, d4, 16);
        long g5 = Long.parseLong(name, d4 + 1, len, 16);
        long hi = ((g1 & 0xffffffffL) << 32) | ((g2 & 0xffffL) << 16) | (g3 & 0xffffL);
        long lo = ((g4 & 0xffffL) << 48) | (g5 & 0xffffffffffffL);
        return new UUID(hi, lo);
    }

    public long getLeastSignificantBits() {
        return loBits;
    }

    public long getMostSignificantBits() {
        return hiBits;
    }

    public int version() {
        return (int) ((hiBits >>> 12) & 0x0fL);
    }

    public int variant() {
        if ((loBits & 0x8000000000000000L) == 0L) return 0;
        if ((loBits & 0x4000000000000000L) == 0L) return 2;
        if ((loBits & 0x2000000000000000L) == 0L) return 6;
        return 7;
    }

    public long timestamp() {
        if (version() != 1) throw new UnsupportedOperationException("Not a time-based UUID");
        return ((hiBits & 0x0fffL) << 48)
                | (((hiBits >>> 16) & 0xffffL) << 32)
                | (hiBits >>> 32);
    }

    public int clockSequence() {
        if (version() != 1) throw new UnsupportedOperationException("Not a time-based UUID");
        return (int) ((loBits >>> 48) & 0x3fffL);
    }

    public long node() {
        if (version() != 1) throw new UnsupportedOperationException("Not a time-based UUID");
        return loBits & 0xffffffffffffL;
    }

    @Override
    public String toString() {
        char[] out = new char[36];
        writeHex(out, 0, hiBits >>> 32, 8);
        out[8] = '-';
        writeHex(out, 9, hiBits >>> 16, 4);
        out[13] = '-';
        writeHex(out, 14, hiBits, 4);
        out[18] = '-';
        writeHex(out, 19, loBits >>> 48, 4);
        out[23] = '-';
        writeHex(out, 24, loBits, 12);
        return new String(out);
    }

    private static void writeHex(char[] dst, int offset, long value, int digits) {
        for (int i = digits - 1; i >= 0; i--) {
            dst[offset + i] = HEX[(int) (value & 0xfL)];
            value >>>= 4;
        }
    }

    @Override
    public int hashCode() {
        long folded = hiBits ^ loBits;
        return (int) (folded >>> 32) ^ (int) folded;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof UUID other && hiBits == other.hiBits && loBits == other.loBits;
    }

    @Override
    public int compareTo(UUID val) {
        int c = Long.compare(hiBits, val.hiBits);
        return c != 0 ? c : Long.compare(loBits, val.loBits);
    }

    /** MD5 message digest per RFC 1321. */
    private static byte[] md5Digest(byte[] input) {
        int origLen = input.length;
        int padMod = origLen & 63;
        int padBytes = (padMod < 56) ? (56 - padMod) : (120 - padMod);
        byte[] msg = new byte[origLen + padBytes + 8];
        System.arraycopy(input, 0, msg, 0, origLen);
        msg[origLen] = (byte) 0x80;
        long bitLen = (long) origLen << 3;
        int lenPos = origLen + padBytes;
        for (int i = 0; i < 8; i++) {
            msg[lenPos + i] = (byte) (bitLen >>> (i * 8));
        }

        int[] shifts = {
            7, 12, 17, 22,  7, 12, 17, 22,  7, 12, 17, 22,  7, 12, 17, 22,
            5,  9, 14, 20,  5,  9, 14, 20,  5,  9, 14, 20,  5,  9, 14, 20,
            4, 11, 16, 23,  4, 11, 16, 23,  4, 11, 16, 23,  4, 11, 16, 23,
            6, 10, 15, 21,  6, 10, 15, 21,  6, 10, 15, 21,  6, 10, 15, 21
        };
        int[] table = {
            0xd76aa478, 0xe8c7b756, 0x242070db, 0xc1bdceee, 0xf57c0faf, 0x4787c62a, 0xa8304613, 0xfd469501,
            0x698098d8, 0x8b44f7af, 0xffff5bb1, 0x895cd7be, 0x6b901122, 0xfd987193, 0xa679438e, 0x49b40821,
            0xf61e2562, 0xc040b340, 0x265e5a51, 0xe9b6c7aa, 0xd62f105d, 0x02441453, 0xd8a1e681, 0xe7d3fbc8,
            0x21e1cde6, 0xc33707d6, 0xf4d50d87, 0x455a14ed, 0xa9e3e905, 0xfcefa3f8, 0x676f02d9, 0x8d2a4c8a,
            0xfffa3942, 0x8771f681, 0x6d9d6122, 0xfde5380c, 0xa4beea44, 0x4bdecfa9, 0xf6bb4b60, 0xbebfbc70,
            0x289b7ec6, 0xeaa127fa, 0xd4ef3085, 0x04881d05, 0xd9d4d039, 0xe6db99e5, 0x1fa27cf8, 0xc4ac5665,
            0xf4292244, 0x432aff97, 0xab9423a7, 0xfc93a039, 0x655b59c3, 0x8f0ccc92, 0xffeff47d, 0x85845dd1,
            0x6fa87e4f, 0xfe2ce6e0, 0xa3014314, 0x4e0811a1, 0xf7537e82, 0xbd3af235, 0x2ad7d2bb, 0xeb86d391
        };

        int stateA = 0x67452301;
        int stateB = 0xefcdab89;
        int stateC = 0x98badcfe;
        int stateD = 0x10325476;
        int[] block = new int[16];

        for (int offset = 0; offset < msg.length; offset += 64) {
            for (int w = 0; w < 16; w++) {
                int p = offset + (w << 2);
                block[w] = (msg[p] & 0xff)
                        | ((msg[p + 1] & 0xff) << 8)
                        | ((msg[p + 2] & 0xff) << 16)
                        | ((msg[p + 3] & 0xff) << 24);
            }
            int a = stateA, b = stateB, c = stateC, d = stateD;
            for (int round = 0; round < 64; round++) {
                int f, g;
                if (round < 16) {
                    f = (b & c) | (~b & d);
                    g = round;
                } else if (round < 32) {
                    f = (d & b) | (~d & c);
                    g = (5 * round + 1) & 15;
                } else if (round < 48) {
                    f = b ^ c ^ d;
                    g = (3 * round + 5) & 15;
                } else {
                    f = c ^ (b | ~d);
                    g = (7 * round) & 15;
                }
                int temp = d;
                d = c;
                c = b;
                b = b + Integer.rotateLeft(a + f + table[round] + block[g], shifts[round]);
                a = temp;
            }
            stateA += a;
            stateB += b;
            stateC += c;
            stateD += d;
        }

        byte[] out = new byte[16];
        int[] states = {stateA, stateB, stateC, stateD};
        for (int s = 0; s < 4; s++) {
            int val = states[s];
            int p = s << 2;
            out[p] = (byte) val;
            out[p + 1] = (byte) (val >>> 8);
            out[p + 2] = (byte) (val >>> 16);
            out[p + 3] = (byte) (val >>> 24);
        }
        return out;
    }
}
