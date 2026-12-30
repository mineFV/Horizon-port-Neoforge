package java.security;

import java.util.Objects;
import java.util.Random;

/**
 * The model of java.security.SecureRandom: reads cryptographic randomness from the host OS
 * via a native (/dev/urandom).
 */
public class SecureRandom extends Random {
    private final String algorithm;

    public SecureRandom() {
        this("NativePRNG");
    }

    public SecureRandom(byte[] seed) {
        this("NativePRNG");
        if (seed != null) setSeed(seed);
    }

    private SecureRandom(String algorithm) {
        super(0L);
        this.algorithm = algorithm;
    }

    public static SecureRandom getInstance(String algorithm) throws NoSuchAlgorithmException {
        Objects.requireNonNull(algorithm, "null algorithm name");
        return switch (algorithm) {
            case "NativePRNG", "NativePRNGBlocking", "NativePRNGNonBlocking", "SHA1PRNG", "DRBG" -> new SecureRandom(algorithm);
            default -> throw new NoSuchAlgorithmException(algorithm + " SecureRandom not available");
        };
    }

    public static SecureRandom getInstanceStrong() throws NoSuchAlgorithmException {
        return new SecureRandom("NativePRNGBlocking");
    }

    public String getAlgorithm() {
        return algorithm;
    }

    @Override
    public synchronized void setSeed(long seed) {
        // OS entropy source mixes any caller-supplied seed without reducing entropy
    }

    public synchronized void setSeed(byte[] seed) {
        Objects.requireNonNull(seed, "seed");
    }

    public void reseed() {}

    @Override
    public void nextBytes(byte[] bytes) {
        Objects.requireNonNull(bytes, "bytes");
        jFillEntropy(bytes);
    }

    @Override
    protected final int next(int numBits) {
        int byteCount = (numBits + 7) >>> 3;
        byte[] tmp = new byte[byteCount];
        jFillEntropy(tmp);
        int val = 0;
        for (int i = 0; i < byteCount; i++) {
            val = (val << 8) | (tmp[i] & 0xFF);
        }
        return val >>> (byteCount * 8 - numBits);
    }

    public static byte[] getSeed(int numBytes) {
        if (numBytes < 0) throw new IllegalArgumentException("numBytes must be non-negative");
        byte[] out = new byte[numBytes];
        jFillEntropy(out);
        return out;
    }

    public byte[] generateSeed(int numBytes) {
        return getSeed(numBytes);
    }

    private static native void jFillEntropy(byte[] buf);
}
