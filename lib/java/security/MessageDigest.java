package java.security;

import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;

/**
 * The model of java.security.MessageDigest: clean-room implementations of MD5 (RFC 1321),
 * SHA-1, SHA-224, SHA-256, SHA-384, and SHA-512 (FIPS 180-4).
 */
public abstract class MessageDigest extends MessageDigestSpi {
    private final String algorithm;

    protected MessageDigest(String algorithm) {
        this.algorithm = algorithm;
    }

    public static MessageDigest getInstance(String algorithm) throws NoSuchAlgorithmException {
        Objects.requireNonNull(algorithm, "null algorithm name");
        String norm = algorithm.toUpperCase(Locale.ROOT);
        return switch (norm) {
            case "MD5" -> new Md5Digest(algorithm);
            case "SHA-1", "SHA1", "SHA" -> new Sha1Digest(algorithm);
            case "SHA-224", "SHA224" -> new Sha256Family(algorithm, true);
            case "SHA-256", "SHA256" -> new Sha256Family(algorithm, false);
            case "SHA-384", "SHA384" -> new Sha512Family(algorithm, true);
            case "SHA-512", "SHA512" -> new Sha512Family(algorithm, false);
            default -> throw new NoSuchAlgorithmException(algorithm + " MessageDigest not available");
        };
    }

    public void update(byte input) { engineUpdate(input); }

    public void update(byte[] input, int offset, int len) {
        if (input == null) throw new IllegalArgumentException("No input buffer given");
        if (offset < 0 || len < 0 || offset > input.length - len) {
            throw new IllegalArgumentException("Input buffer too short");
        }
        engineUpdate(input, offset, len);
    }

    public void update(byte[] input) {
        engineUpdate(input, 0, input.length);
    }

    public final void update(ByteBuffer input) {
        Objects.requireNonNull(input);
        engineUpdate(input);
    }

    public byte[] digest() {
        return engineDigest();
    }

    public int digest(byte[] buf, int offset, int len) throws DigestException {
        if (buf == null) throw new IllegalArgumentException("No output buffer given");
        if (buf.length - offset < len) throw new IllegalArgumentException("Output buffer too small for specified offset and length");
        return engineDigest(buf, offset, len);
    }

    public byte[] digest(byte[] input) {
        update(input);
        return digest();
    }

    public void reset() { engineReset(); }

    public final String getAlgorithm() { return algorithm; }

    public final int getDigestLength() { return engineGetDigestLength(); }

    public static boolean isEqual(byte[] digesta, byte[] digestb) {
        if (digesta == digestb) return true;
        if (digesta == null || digestb == null) return false;
        if (digesta.length != digestb.length) return false;
        int diff = 0;
        for (int i = 0; i < digesta.length; i++) {
            diff |= digesta[i] ^ digestb[i];
        }
        return diff == 0;
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    @Override
    public String toString() {
        return algorithm + " Message Digest";
    }

    // ---- Base block-oriented Merkle-Damgard sponge ----

    private abstract static class BlockDigest extends MessageDigest implements Cloneable {
        final byte[] block;
        int buffered;
        long bytesFed;

        BlockDigest(String algo, int blockSize) {
            super(algo);
            this.block = new byte[blockSize];
        }

        abstract void compress(byte[] blk, int off);
        abstract byte[] finalizeDigest();
        abstract void resetState();

        @Override
        protected void engineUpdate(byte input) {
            block[buffered++] = input;
            bytesFed++;
            if (buffered == block.length) {
                compress(block, 0);
                buffered = 0;
            }
        }

        @Override
        protected void engineUpdate(byte[] input, int off, int len) {
            if (len == 0) return;
            bytesFed += len;
            int bs = block.length;
            if (buffered > 0) {
                int take = Math.min(len, bs - buffered);
                System.arraycopy(input, off, block, buffered, take);
                buffered += take;
                off += take;
                len -= take;
                if (buffered == bs) {
                    compress(block, 0);
                    buffered = 0;
                }
            }
            while (len >= bs) {
                compress(input, off);
                off += bs;
                len -= bs;
            }
            if (len > 0) {
                System.arraycopy(input, off, block, 0, len);
                buffered = len;
            }
        }

        @Override
        protected byte[] engineDigest() {
            byte[] out = finalizeDigest();
            engineReset();
            return out;
        }

        @Override
        protected void engineReset() {
            Arrays.fill(block, (byte) 0);
            buffered = 0;
            bytesFed = 0L;
            resetState();
        }
    }

    // ---- MD5 (RFC 1321) ----

    private static final class Md5Digest extends BlockDigest {
        private static final int[] SHIFT = {
                7, 12, 17, 22, 7, 12, 17, 22, 7, 12, 17, 22, 7, 12, 17, 22,
                5, 9, 14, 20, 5, 9, 14, 20, 5, 9, 14, 20, 5, 9, 14, 20,
                4, 11, 16, 23, 4, 11, 16, 23, 4, 11, 16, 23, 4, 11, 16, 23,
                6, 10, 15, 21, 6, 10, 15, 21, 6, 10, 15, 21, 6, 10, 15, 21
        };
        private static final int[] T = {
                0xd76aa478, 0xe8c7b756, 0x242070db, 0xc1bdceee, 0xf57c0faf, 0x4787c62a, 0xa8304613, 0xfd469501,
                0x698098d8, 0x8b44f7af, 0xffff5bb1, 0x895cd7be, 0x6b901122, 0xfd987193, 0xa679438e, 0x49b40821,
                0xf61e2562, 0xc040b340, 0x265e5a51, 0xe9b6c7aa, 0xd62f105d, 0x02441453, 0xd8a1e681, 0xe7d3fbc8,
                0x21e1cde6, 0xc33707d6, 0xf4d50d87, 0x455a14ed, 0xa9e3e905, 0xfcefa3f8, 0x676f02d9, 0x8d2a4c8a,
                0xfffa3942, 0x8771f681, 0x6d9d6122, 0xfde5380c, 0xa4beea44, 0x4bdecfa9, 0xf6bb4b60, 0xbebfbc70,
                0x289b7ec6, 0xeaa127fa, 0xd4ef3085, 0x04881d05, 0xd9d4d039, 0xe6db99e5, 0x1fa27cf8, 0xc4ac5665,
                0xf4292244, 0x432aff97, 0xab9423a7, 0xfc93a039, 0x655b59c3, 0x8f0ccc92, 0xffeff47d, 0x85845dd1,
                0x6fa87e4f, 0xfe2ce6e0, 0xa3014314, 0x4e0811a1, 0xf7537e82, 0xbd3af235, 0x2ad7d2bb, 0xeb86d391
        };

        private int h0, h1, h2, h3;

        Md5Digest(String algo) {
            super(algo, 64);
            resetState();
        }

        @Override protected int engineGetDigestLength() { return 16; }

        @Override
        void resetState() {
            h0 = 0x67452301;
            h1 = 0xefcdab89;
            h2 = 0x98badcfe;
            h3 = 0x10325476;
        }

        @Override
        void compress(byte[] blk, int off) {
            int[] m = new int[16];
            for (int i = 0; i < 16; i++) {
                int p = off + (i << 2);
                m[i] = (blk[p] & 0xFF) | ((blk[p + 1] & 0xFF) << 8)
                        | ((blk[p + 2] & 0xFF) << 16) | ((blk[p + 3] & 0xFF) << 24);
            }
            int a = h0, b = h1, c = h2, d = h3;
            for (int i = 0; i < 64; i++) {
                int f, g;
                if (i < 16) {
                    f = (b & c) | ((~b) & d);
                    g = i;
                } else if (i < 32) {
                    f = (d & b) | ((~d) & c);
                    g = (5 * i + 1) & 15;
                } else if (i < 48) {
                    f = b ^ c ^ d;
                    g = (3 * i + 5) & 15;
                } else {
                    f = c ^ (b | (~d));
                    g = (7 * i) & 15;
                }
                int temp = d;
                d = c;
                c = b;
                b = b + Integer.rotateLeft(a + f + T[i] + m[g], SHIFT[i]);
                a = temp;
            }
            h0 += a; h1 += b; h2 += c; h3 += d;
        }

        @Override
        byte[] finalizeDigest() {
            long bitLen = bytesFed << 3;
            block[buffered++] = (byte) 0x80;
            if (buffered > 56) {
                Arrays.fill(block, buffered, 64, (byte) 0);
                compress(block, 0);
                buffered = 0;
            }
            Arrays.fill(block, buffered, 56, (byte) 0);
            for (int i = 0; i < 8; i++) block[56 + i] = (byte) (bitLen >>> (i * 8));
            compress(block, 0);
            byte[] out = new byte[16];
            putLe32(out, 0, h0);
            putLe32(out, 4, h1);
            putLe32(out, 8, h2);
            putLe32(out, 12, h3);
            return out;
        }

        @Override
        public Object clone() {
            Md5Digest c = new Md5Digest(getAlgorithm());
            c.h0 = h0; c.h1 = h1; c.h2 = h2; c.h3 = h3;
            c.buffered = buffered; c.bytesFed = bytesFed;
            System.arraycopy(block, 0, c.block, 0, buffered);
            return c;
        }
    }

    // ---- SHA-1 (FIPS 180-4) ----

    private static final class Sha1Digest extends BlockDigest {
        private int h0, h1, h2, h3, h4;

        Sha1Digest(String algo) {
            super(algo, 64);
            resetState();
        }

        @Override protected int engineGetDigestLength() { return 20; }

        @Override
        void resetState() {
            h0 = 0x67452301;
            h1 = 0xefcdab89;
            h2 = 0x98badcfe;
            h3 = 0x10325476;
            h4 = 0xc3d2e1f0;
        }

        @Override
        void compress(byte[] blk, int off) {
            int[] w = new int[80];
            for (int i = 0; i < 16; i++) w[i] = getBe32(blk, off + (i << 2));
            for (int i = 16; i < 80; i++) {
                w[i] = Integer.rotateLeft(w[i - 3] ^ w[i - 8] ^ w[i - 14] ^ w[i - 16], 1);
            }
            int a = h0, b = h1, c = h2, d = h3, e = h4;
            for (int i = 0; i < 80; i++) {
                int f, k;
                if (i < 20) {
                    f = (b & c) | ((~b) & d);
                    k = 0x5a827999;
                } else if (i < 40) {
                    f = b ^ c ^ d;
                    k = 0x6ed9eba1;
                } else if (i < 60) {
                    f = (b & c) | (b & d) | (c & d);
                    k = 0x8f1bbcdc;
                } else {
                    f = b ^ c ^ d;
                    k = 0xca62c1d6;
                }
                int temp = Integer.rotateLeft(a, 5) + f + e + k + w[i];
                e = d;
                d = c;
                c = Integer.rotateLeft(b, 30);
                b = a;
                a = temp;
            }
            h0 += a; h1 += b; h2 += c; h3 += d; h4 += e;
        }

        @Override
        byte[] finalizeDigest() {
            long bitLen = bytesFed << 3;
            block[buffered++] = (byte) 0x80;
            if (buffered > 56) {
                Arrays.fill(block, buffered, 64, (byte) 0);
                compress(block, 0);
                buffered = 0;
            }
            Arrays.fill(block, buffered, 56, (byte) 0);
            putBe64(block, 56, bitLen);
            compress(block, 0);
            byte[] out = new byte[20];
            putBe32(out, 0, h0);
            putBe32(out, 4, h1);
            putBe32(out, 8, h2);
            putBe32(out, 12, h3);
            putBe32(out, 16, h4);
            return out;
        }

        @Override
        public Object clone() {
            Sha1Digest c = new Sha1Digest(getAlgorithm());
            c.h0 = h0; c.h1 = h1; c.h2 = h2; c.h3 = h3; c.h4 = h4;
            c.buffered = buffered; c.bytesFed = bytesFed;
            System.arraycopy(block, 0, c.block, 0, buffered);
            return c;
        }
    }

    // ---- SHA-256 / SHA-224 (FIPS 180-4) ----

    private static final class Sha256Family extends BlockDigest {
        private static final int[] K = {
                0x428a2f98, 0x71374491, 0xb5c0fbcf, 0xe9b5dba5, 0x3956c25b, 0x59f111f1, 0x923f82a4, 0xab1c5ed5,
                0xd807aa98, 0x12835b01, 0x243185be, 0x550c7dc3, 0x72be5d74, 0x80deb1fe, 0x9bdc06a7, 0xc19bf174,
                0xe49b69c1, 0xefbe4786, 0x0fc19dc6, 0x240ca1cc, 0x2de92c6f, 0x4a7484aa, 0x5cb0a9dc, 0x76f988da,
                0x983e5152, 0xa831c66d, 0xb00327c8, 0xbf597fc7, 0xc6e00bf3, 0xd5a79147, 0x06ca6351, 0x14292967,
                0x27b70a85, 0x2e1b2138, 0x4d2c6dfc, 0x53380d13, 0x650a7354, 0x766a0abb, 0x81c2c92e, 0x92722c85,
                0xa2bfe8a1, 0xa81a664b, 0xc24b8b70, 0xc76c51a3, 0xd192e819, 0xd6990624, 0xf40e3585, 0x106aa070,
                0x19a4c116, 0x1e376c08, 0x2748774c, 0x34b0bcb5, 0x391c0cb3, 0x4ed8aa4a, 0x5b9cca4f, 0x682e6ff3,
                0x748f82ee, 0x78a5636f, 0x84c87814, 0x8cc70208, 0x90befffa, 0xa4506ceb, 0xbef9a3f7, 0xc67178f2
        };

        private final boolean sha224;
        private final int[] state = new int[8];

        Sha256Family(String algo, boolean sha224) {
            super(algo, 64);
            this.sha224 = sha224;
            resetState();
        }

        @Override protected int engineGetDigestLength() { return sha224 ? 28 : 32; }

        @Override
        void resetState() {
            if (sha224) {
                state[0] = 0xc1059ed8; state[1] = 0x367cd507; state[2] = 0x3070dd17; state[3] = 0xf70e5939;
                state[4] = 0xffc00b31; state[5] = 0x68581511; state[6] = 0x64f98fa7; state[7] = 0xbefa4fa4;
            } else {
                state[0] = 0x6a09e667; state[1] = 0xbb67ae85; state[2] = 0x3c6ef372; state[3] = 0xa54ff53a;
                state[4] = 0x510e527f; state[5] = 0x9b05688c; state[6] = 0x1f83d9ab; state[7] = 0x5be0cd19;
            }
        }

        @Override
        void compress(byte[] blk, int off) {
            int[] w = new int[64];
            for (int i = 0; i < 16; i++) w[i] = getBe32(blk, off + (i << 2));
            for (int i = 16; i < 64; i++) {
                int s0 = Integer.rotateRight(w[i - 15], 7) ^ Integer.rotateRight(w[i - 15], 18) ^ (w[i - 15] >>> 3);
                int s1 = Integer.rotateRight(w[i - 2], 17) ^ Integer.rotateRight(w[i - 2], 19) ^ (w[i - 2] >>> 10);
                w[i] = w[i - 16] + s0 + w[i - 7] + s1;
            }
            int a = state[0], b = state[1], c = state[2], d = state[3];
            int e = state[4], f = state[5], g = state[6], h = state[7];
            for (int i = 0; i < 64; i++) {
                int S1 = Integer.rotateRight(e, 6) ^ Integer.rotateRight(e, 11) ^ Integer.rotateRight(e, 25);
                int ch = (e & f) ^ ((~e) & g);
                int t1 = h + S1 + ch + K[i] + w[i];
                int S0 = Integer.rotateRight(a, 2) ^ Integer.rotateRight(a, 13) ^ Integer.rotateRight(a, 22);
                int maj = (a & b) ^ (a & c) ^ (b & c);
                int t2 = S0 + maj;
                h = g; g = f; f = e; e = d + t1;
                d = c; c = b; b = a; a = t1 + t2;
            }
            state[0] += a; state[1] += b; state[2] += c; state[3] += d;
            state[4] += e; state[5] += f; state[6] += g; state[7] += h;
        }

        @Override
        byte[] finalizeDigest() {
            long bitLen = bytesFed << 3;
            block[buffered++] = (byte) 0x80;
            if (buffered > 56) {
                Arrays.fill(block, buffered, 64, (byte) 0);
                compress(block, 0);
                buffered = 0;
            }
            Arrays.fill(block, buffered, 56, (byte) 0);
            putBe64(block, 56, bitLen);
            compress(block, 0);
            int words = sha224 ? 7 : 8;
            byte[] out = new byte[words * 4];
            for (int i = 0; i < words; i++) putBe32(out, i * 4, state[i]);
            return out;
        }

        @Override
        public Object clone() {
            Sha256Family c = new Sha256Family(getAlgorithm(), sha224);
            System.arraycopy(state, 0, c.state, 0, 8);
            c.buffered = buffered; c.bytesFed = bytesFed;
            System.arraycopy(block, 0, c.block, 0, buffered);
            return c;
        }
    }

    // ---- SHA-512 / SHA-384 (FIPS 180-4) ----

    private static final class Sha512Family extends BlockDigest {
        private static final long[] K = {
                0x428a2f98d728ae22L, 0x7137449123ef65cdL, 0xb5c0fbcfec4d3b2fL, 0xe9b5dba58189dbbcL,
                0x3956c25bf348b538L, 0x59f111f1b605d019L, 0x923f82a4af194f9bL, 0xab1c5ed5da6d8118L,
                0xd807aa98a3030242L, 0x12835b0145706fbeL, 0x243185be4ee4b28cL, 0x550c7dc3d5ffb4e2L,
                0x72be5d74f27b896fL, 0x80deb1fe3b1696b1L, 0x9bdc06a725c71235L, 0xc19bf174cf692694L,
                0xe49b69c19ef14ad2L, 0xefbe4786384f25e3L, 0x0fc19dc68b8cd5b5L, 0x240ca1cc77ac9c65L,
                0x2de92c6f592b0275L, 0x4a7484aa6ea6e483L, 0x5cb0a9dcbd41fbd4L, 0x76f988da831153b5L,
                0x983e5152ee66dfabL, 0xa831c66d2db43210L, 0xb00327c898fb213fL, 0xbf597fc7beef0ee4L,
                0xc6e00bf33da88fc2L, 0xd5a79147930aa725L, 0x06ca6351e003826fL, 0x142929670a0e6e70L,
                0x27b70a8546d22ffcL, 0x2e1b21385c26c926L, 0x4d2c6dfc5ac42aedL, 0x53380d139d95b3dfL,
                0x650a73548baf63deL, 0x766a0abb3c77b2a8L, 0x81c2c92e47edaee6L, 0x92722c851482353bL,
                0xa2bfe8a14cf10364L, 0xa81a664bbc423001L, 0xc24b8b70d0f89791L, 0xc76c51a30654be30L,
                0xd192e819d6ef5218L, 0xd69906245565a910L, 0xf40e35855771202aL, 0x106aa07032bbd1b8L,
                0x19a4c116b8d2d0c8L, 0x1e376c085141ab53L, 0x2748774cdf8eeb99L, 0x34b0bcb5e19b48a8L,
                0x391c0cb3c5c95a63L, 0x4ed8aa4ae3418acbL, 0x5b9cca4f7763e373L, 0x682e6ff3d6b2b8a3L,
                0x748f82ee5defb2fcL, 0x78a5636f43172f60L, 0x84c87814a1f0ab72L, 0x8cc702081a6439ecL,
                0x90befffa23631e28L, 0xa4506cebde82bde9L, 0xbef9a3f7b2c67915L, 0xc67178f2e372532bL,
                0xca273eceea26619cL, 0xd186b8c721c0c207L, 0xeada7dd6cde0eb1eL, 0xf57d4f7fee6ed178L,
                0x06f067aa72176fbaL, 0x0a637dc5a2c898a6L, 0x113f9804bef90daeL, 0x1b710b35131c471bL,
                0x28db77f523047d84L, 0x32caab7b40c72493L, 0x3c9ebe0a15c9bebcL, 0x431d67c49c100d4cL,
                0x4cc5d4becb3e42b6L, 0x597f299cfc657e2aL, 0x5fcb6fab3ad6faecL, 0x6c44198c4a475817L
        };

        private final boolean sha384;
        private final long[] state = new long[8];

        Sha512Family(String algo, boolean sha384) {
            super(algo, 128);
            this.sha384 = sha384;
            resetState();
        }

        @Override protected int engineGetDigestLength() { return sha384 ? 48 : 64; }

        @Override
        void resetState() {
            if (sha384) {
                state[0] = 0xcbbb9d5dc1059ed8L; state[1] = 0x629a292a367cd507L;
                state[2] = 0x9159015a3070dd17L; state[3] = 0x152fecd8f70e5939L;
                state[4] = 0x67332667ffc00b31L; state[5] = 0x8eb44a8768581511L;
                state[6] = 0xdb0c2e0d64f98fa7L; state[7] = 0x47b5481dbefa4fa4L;
            } else {
                state[0] = 0x6a09e667f3bcc908L; state[1] = 0xbb67ae8584caa73bL;
                state[2] = 0x3c6ef372fe94f82bL; state[3] = 0xa54ff53a5f1d36f1L;
                state[4] = 0x510e527fade682d1L; state[5] = 0x9b05688c2b3e6c1fL;
                state[6] = 0x1f83d9abfb41bd6bL; state[7] = 0x5be0cd19137e2179L;
            }
        }

        @Override
        void compress(byte[] blk, int off) {
            long[] w = new long[80];
            for (int i = 0; i < 16; i++) w[i] = getBe64(blk, off + (i << 3));
            for (int i = 16; i < 80; i++) {
                long s0 = Long.rotateRight(w[i - 15], 1) ^ Long.rotateRight(w[i - 15], 8) ^ (w[i - 15] >>> 7);
                long s1 = Long.rotateRight(w[i - 2], 19) ^ Long.rotateRight(w[i - 2], 61) ^ (w[i - 2] >>> 6);
                w[i] = w[i - 16] + s0 + w[i - 7] + s1;
            }
            long a = state[0], b = state[1], c = state[2], d = state[3];
            long e = state[4], f = state[5], g = state[6], h = state[7];
            for (int i = 0; i < 80; i++) {
                long S1 = Long.rotateRight(e, 14) ^ Long.rotateRight(e, 18) ^ Long.rotateRight(e, 41);
                long ch = (e & f) ^ ((~e) & g);
                long t1 = h + S1 + ch + K[i] + w[i];
                long S0 = Long.rotateRight(a, 28) ^ Long.rotateRight(a, 34) ^ Long.rotateRight(a, 39);
                long maj = (a & b) ^ (a & c) ^ (b & c);
                long t2 = S0 + maj;
                h = g; g = f; f = e; e = d + t1;
                d = c; c = b; b = a; a = t1 + t2;
            }
            state[0] += a; state[1] += b; state[2] += c; state[3] += d;
            state[4] += e; state[5] += f; state[6] += g; state[7] += h;
        }

        @Override
        byte[] finalizeDigest() {
            long bitLenLo = bytesFed << 3;
            long bitLenHi = bytesFed >>> 61;
            block[buffered++] = (byte) 0x80;
            if (buffered > 112) {
                Arrays.fill(block, buffered, 128, (byte) 0);
                compress(block, 0);
                buffered = 0;
            }
            Arrays.fill(block, buffered, 112, (byte) 0);
            putBe64(block, 112, bitLenHi);
            putBe64(block, 120, bitLenLo);
            compress(block, 0);
            int words = sha384 ? 6 : 8;
            byte[] out = new byte[words * 8];
            for (int i = 0; i < words; i++) putBe64(out, i * 8, state[i]);
            return out;
        }

        @Override
        public Object clone() {
            Sha512Family c = new Sha512Family(getAlgorithm(), sha384);
            System.arraycopy(state, 0, c.state, 0, 8);
            c.buffered = buffered; c.bytesFed = bytesFed;
            System.arraycopy(block, 0, c.block, 0, buffered);
            return c;
        }
    }

    private static int getBe32(byte[] b, int o) {
        return ((b[o] & 0xFF) << 24) | ((b[o + 1] & 0xFF) << 16)
                | ((b[o + 2] & 0xFF) << 8) | (b[o + 3] & 0xFF);
    }

    private static long getBe64(byte[] b, int o) {
        return ((long) getBe32(b, o) << 32) | (getBe32(b, o + 4) & 0xFFFFFFFFL);
    }

    private static void putLe32(byte[] b, int o, int v) {
        b[o] = (byte) v; b[o + 1] = (byte) (v >>> 8);
        b[o + 2] = (byte) (v >>> 16); b[o + 3] = (byte) (v >>> 24);
    }

    private static void putBe32(byte[] b, int o, int v) {
        b[o] = (byte) (v >>> 24); b[o + 1] = (byte) (v >>> 16);
        b[o + 2] = (byte) (v >>> 8); b[o + 3] = (byte) v;
    }

    private static void putBe64(byte[] b, int o, long v) {
        putBe32(b, o, (int) (v >>> 32));
        putBe32(b, o + 4, (int) v);
    }
}
