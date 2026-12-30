package java.util;

import java.util.concurrent.atomic.AtomicLong;
import java.util.random.RandomGenerator;

/**
 * The model of java.util.SplittableRandom: SplitMix64 (Steele, Lea, Flood 2014) implementing
 * RandomGenerator.SplittableGenerator.
 */
public final class SplittableRandom implements RandomGenerator.SplittableGenerator {
    private static final long GOLDEN_GAMMA = 0x9e3779b97f4a7c15L;
    private static final AtomicLong defaultSeedGen = new AtomicLong(stafford64(System.currentTimeMillis()) ^ stafford64(System.nanoTime()));

    private long state;
    private final long step;

    private SplittableRandom(long state, long step) {
        this.state = state;
        this.step = step;
    }

    public SplittableRandom(long seed) {
        this(seed, GOLDEN_GAMMA);
    }

    public SplittableRandom() {
        long s = defaultSeedGen.getAndAdd(2L * GOLDEN_GAMMA);
        this.state = stafford64(s);
        this.step = deriveStep(s + GOLDEN_GAMMA);
    }

    private static long stafford64(long z) {
        z = (z ^ (z >>> 30)) * 0xbf58476d1ce4e5b9L;
        z = (z ^ (z >>> 27)) * 0x94d049bb133111ebL;
        return z ^ (z >>> 31);
    }

    private static int stafford32(long z) {
        z = (z ^ (z >>> 33)) * 0x62a9d9ed799705f5L;
        return (int) (((z ^ (z >>> 28)) * 0xcb24d0a5c88c35b3L) >>> 32);
    }

    private static long deriveStep(long z) {
        z = (z ^ (z >>> 33)) * 0xff51afd7ed558ccdL;
        z = (z ^ (z >>> 33)) * 0xc4ceb9fe1a85ec53L;
        z = (z ^ (z >>> 33)) | 1L;
        int transitions = Long.bitCount(z ^ (z >>> 1));
        return transitions < 24 ? z ^ 0xaaaaaaaaaaaaaaaaL : z;
    }

    private long advance() {
        state += step;
        return state;
    }

    @Override
    public SplittableRandom split() {
        return new SplittableRandom(nextLong(), deriveStep(advance()));
    }

    @Override
    public SplittableRandom split(RandomGenerator.SplittableGenerator source) {
        Objects.requireNonNull(source);
        return new SplittableRandom(source.nextLong(), deriveStep(source.nextLong()));
    }

    @Override
    public int nextInt() {
        return stafford32(advance());
    }

    @Override
    public long nextLong() {
        return stafford64(advance());
    }

    @Override
    public void nextBytes(byte[] bytes) {
        Objects.requireNonNull(bytes);
        int i = 0;
        int len = bytes.length;
        while (i < len) {
            long r = nextLong();
            int n = Math.min(len - i, 8);
            while (n-- > 0) {
                bytes[i++] = (byte) r;
                r >>>= 8;
            }
        }
    }
}
