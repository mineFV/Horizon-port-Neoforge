package java.util.concurrent;

import java.util.Random;

/**
 * The model of java.util.concurrent.ThreadLocalRandom: a Random of each thread's, seeded as new Random() is (the
 * JDK's own generator is another; both are random). setSeed is an UnsupportedOperationException, as the JDK's.
 */
public class ThreadLocalRandom extends Random {
    private static final ThreadLocal<ThreadLocalRandom> LOCAL = ThreadLocal.withInitial(ThreadLocalRandom::new);

    private final boolean initialized;

    private ThreadLocalRandom() {
        initialized = true;
    }

    public static ThreadLocalRandom current() {
        return LOCAL.get();
    }

    public void setSeed(long seed) {
        if (initialized) throw new UnsupportedOperationException();
        super.setSeed(seed);
    }

    public int nextInt(int origin, int bound) {
        if (origin >= bound) throw new IllegalArgumentException("bound must be greater than origin");
        int n = bound - origin;
        if (n > 0) return nextInt(n) + origin;
        int r;
        do {
            r = nextInt();
        } while (r < origin || r >= bound);
        return r;
    }

    public long nextLong(long bound) {
        if (bound <= 0L) throw new IllegalArgumentException("bound must be positive");
        long r = nextLong();
        long m = bound - 1L;
        if ((bound & m) == 0L) return r & m;
        for (long u = r >>> 1; u + m - (r = u % bound) < 0L; u = nextLong() >>> 1) {}
        return r;
    }

    public long nextLong(long origin, long bound) {
        if (origin >= bound) throw new IllegalArgumentException("bound must be greater than origin");
        long n = bound - origin;
        if (n > 0L) return nextLong(n) + origin;
        long r;
        do {
            r = nextLong();
        } while (r < origin || r >= bound);
        return r;
    }

    public float nextFloat(float bound) {
        if (!(bound > 0.0f) || Float.isInfinite(bound)) throw new IllegalArgumentException("bound must be finite and positive");
        float r = nextFloat() * bound;
        return (r >= bound) ? Float.intBitsToFloat(Float.floatToIntBits(bound) - 1) : r;
    }

    public float nextFloat(float origin, float bound) {
        if (!(origin < bound) || Float.isInfinite(origin) || Float.isInfinite(bound)) {
            throw new IllegalArgumentException("bound must be greater than origin");
        }
        float r = nextFloat();
        r = r * (bound - origin) + origin;
        if (r >= bound) r = Float.intBitsToFloat(Float.floatToIntBits(bound) - 1);
        return r;
    }

    public double nextDouble(double bound) {
        if (!(bound > 0.0d) || Double.isInfinite(bound)) throw new IllegalArgumentException("bound must be finite and positive");
        double r = nextDouble() * bound;
        return (r >= bound) ? Double.longBitsToDouble(Double.doubleToLongBits(bound) - 1L) : r;
    }

    public double nextDouble(double origin, double bound) {
        if (!(origin < bound) || Double.isInfinite(origin) || Double.isInfinite(bound)) {
            throw new IllegalArgumentException("bound must be greater than origin");
        }
        double r = nextDouble();
        double diff = bound - origin;
        if (diff < Double.POSITIVE_INFINITY) {
            r = r * diff + origin;
        } else {
            double half = 0.5d * origin;
            r = (r * (0.5d * bound - half) + half) * 2.0d;
        }
        if (r >= bound) r = Double.longBitsToDouble(Double.doubleToLongBits(bound) - 1L);
        return r;
    }
}
