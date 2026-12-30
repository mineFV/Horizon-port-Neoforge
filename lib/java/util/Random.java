package java.util;

import java.util.random.RandomGenerator;

/**
 * The model of java.util.Random: the linear congruential generator its specification gives (the 48-bit seed, next,
 * nextInt with a bound, nextLong, nextDouble...), so that a seeded Random gives the JDK's numbers. new Random()'s
 * seed comes from nanoTime (the JDK's too, mixed with a counter of its own). Its methods hold the object's monitor:
 * the JDK's are safe from several threads.
 */
public class Random implements RandomGenerator, java.io.Serializable {
    private static final long MULTIPLIER = 0x5DEECE66DL;
    private static final long ADDEND = 0xBL;
    private static final long MASK = (1L << 48) - 1;

    private static long seedUniquifier = 8682522807148012L;

    private long seed;
    private double cachedGaussian;
    private boolean hasCachedGaussian;

    public Random() {
        this(nextUniquifier() ^ System.nanoTime());
    }

    private static synchronized long nextUniquifier() {
        seedUniquifier *= 1181783497276652981L;
        return seedUniquifier;
    }

    public Random(long seed) {
        this.seed = initialScramble(seed);
    }

    public static Random from(RandomGenerator generator) {
        Objects.requireNonNull(generator);
        if (generator instanceof Random r) return r;
        return new WrappedGenerator(generator);
    }

    private static final class WrappedGenerator extends Random {
        private final RandomGenerator gen;

        WrappedGenerator(RandomGenerator gen) {
            super(0L);
            this.gen = gen;
        }

        @Override public void setSeed(long seed) { throw new UnsupportedOperationException(); }
        @Override protected int next(int bits) { return gen.nextInt() >>> (32 - bits); }
        @Override public boolean nextBoolean() { return gen.nextBoolean(); }
        @Override public void nextBytes(byte[] bytes) { gen.nextBytes(bytes); }
        @Override public int nextInt() { return gen.nextInt(); }
        @Override public int nextInt(int bound) { return gen.nextInt(bound); }
        @Override public int nextInt(int origin, int bound) { return gen.nextInt(origin, bound); }
        @Override public long nextLong() { return gen.nextLong(); }
        @Override public long nextLong(long bound) { return gen.nextLong(bound); }
        @Override public long nextLong(long origin, long bound) { return gen.nextLong(origin, bound); }
        @Override public float nextFloat() { return gen.nextFloat(); }
        @Override public double nextDouble() { return gen.nextDouble(); }
        @Override public double nextGaussian() { return gen.nextGaussian(); }
    }

    private static long initialScramble(long seed) {
        return (seed ^ MULTIPLIER) & MASK;
    }

    public synchronized void setSeed(long seed) {
        this.seed = initialScramble(seed);
        this.hasCachedGaussian = false;
    }

    protected synchronized int next(int bits) {
        seed = (seed * MULTIPLIER + ADDEND) & MASK;
        return (int) (seed >>> (48 - bits));
    }

    public void nextBytes(byte[] bytes) {
        for (int i = 0, len = bytes.length; i < len; ) {
            for (int rnd = nextInt(), n = Math.min(len - i, 4); n-- > 0; rnd >>= 8) bytes[i++] = (byte) rnd;
        }
    }

    public int nextInt() {
        return next(32);
    }

    public int nextInt(int bound) {
        if (bound <= 0) throw new IllegalArgumentException("bound must be positive");
        int r = next(31);
        int m = bound - 1;
        if ((bound & m) == 0) {
            r = (int) ((bound * (long) r) >> 31);
        } else {
            for (int u = r; u - (r = u % bound) + m < 0; u = next(31)) {
            }
        }
        return r;
    }

    public long nextLong() {
        return ((long) (next(32)) << 32) + next(32);
    }

    public boolean nextBoolean() {
        return next(1) != 0;
    }

    public float nextFloat() {
        return next(24) / ((float) (1 << 24));
    }

    public double nextDouble() {
        return (((long) (next(26)) << 27) + next(27)) * 0x1.0p-53;
    }

    /** Polar method specified in the Java SE API documentation for Random.nextGaussian(). */
    public synchronized double nextGaussian() {
        if (hasCachedGaussian) {
            hasCachedGaussian = false;
            return cachedGaussian;
        }
        double v1, v2, s;
        do {
            v1 = 2.0 * nextDouble() - 1.0;
            v2 = 2.0 * nextDouble() - 1.0;
            s = v1 * v1 + v2 * v2;
        } while (s >= 1.0 || s == 0.0);
        double multiplier = StrictMath.sqrt(-2.0 * StrictMath.log(s) / s);
        cachedGaussian = v2 * multiplier;
        hasCachedGaussian = true;
        return v1 * multiplier;
    }

    // ---- streams ----

    private static final int STREAM_FLAGS = Spliterator.NONNULL | Spliterator.IMMUTABLE | Spliterator.SIZED | Spliterator.SUBSIZED;

    private int boundedInt(int origin, int bound) {
        int r = nextInt();
        if (origin < bound) {
            int n = bound - origin;
            int m = n - 1;
            if ((n & m) == 0) {
                r = (r & m) + origin;
            } else if (n > 0) {
                for (int u = r >>> 1; u + m - (r = u % n) < 0; u = nextInt() >>> 1) {
                }
                r += origin;
            } else {
                while (r < origin || r >= bound) r = nextInt();
            }
        }
        return r;
    }

    private long boundedLong(long origin, long bound) {
        long r = nextLong();
        if (origin < bound) {
            long n = bound - origin;
            long m = n - 1L;
            if ((n & m) == 0L) {
                r = (r & m) + origin;
            } else if (n > 0L) {
                for (long u = r >>> 1; u + m - (r = u % n) < 0L; u = nextLong() >>> 1) {
                }
                r += origin;
            } else {
                while (r < origin || r >= bound) r = nextLong();
            }
        }
        return r;
    }

    private double boundedDouble(double origin, double bound) {
        double r = nextDouble();
        if (origin < bound) {
            double diff = bound - origin;
            if (diff < Double.POSITIVE_INFINITY) {
                r = r * diff + origin;
            } else {
                double halfOrigin = 0.5d * origin;
                r = (r * (0.5d * bound - halfOrigin) + halfOrigin) * 2.0d;
            }
            if (r >= bound) {
                r = bound == 0.0d ? -Double.MIN_VALUE
                        : Double.longBitsToDouble(Double.doubleToRawLongBits(bound) + (bound > 0.0d ? -1L : 1L));
            }
        }
        return r;
    }

    public java.util.stream.IntStream ints(long streamSize) {
        if (streamSize < 0L) throw new IllegalArgumentException("size must be non-negative");
        return java.util.stream.StreamSupport.intStream(new IntSource(this, 0L, streamSize, 0, 0), false);
    }

    public java.util.stream.IntStream ints() {
        return java.util.stream.StreamSupport.intStream(new IntSource(this, 0L, Long.MAX_VALUE, 0, 0), false);
    }

    public java.util.stream.IntStream ints(long streamSize, int randomNumberOrigin, int randomNumberBound) {
        if (streamSize < 0L) throw new IllegalArgumentException("size must be non-negative");
        if (randomNumberOrigin >= randomNumberBound) throw new IllegalArgumentException("bound must be greater than origin");
        return java.util.stream.StreamSupport.intStream(new IntSource(this, 0L, streamSize, randomNumberOrigin, randomNumberBound), false);
    }

    public java.util.stream.IntStream ints(int randomNumberOrigin, int randomNumberBound) {
        if (randomNumberOrigin >= randomNumberBound) throw new IllegalArgumentException("bound must be greater than origin");
        return java.util.stream.StreamSupport.intStream(new IntSource(this, 0L, Long.MAX_VALUE, randomNumberOrigin, randomNumberBound), false);
    }

    public java.util.stream.LongStream longs(long streamSize) {
        if (streamSize < 0L) throw new IllegalArgumentException("size must be non-negative");
        return java.util.stream.StreamSupport.longStream(new LongSource(this, 0L, streamSize, 0L, 0L), false);
    }

    public java.util.stream.LongStream longs() {
        return java.util.stream.StreamSupport.longStream(new LongSource(this, 0L, Long.MAX_VALUE, 0L, 0L), false);
    }

    public java.util.stream.LongStream longs(long streamSize, long randomNumberOrigin, long randomNumberBound) {
        if (streamSize < 0L) throw new IllegalArgumentException("size must be non-negative");
        if (randomNumberOrigin >= randomNumberBound) throw new IllegalArgumentException("bound must be greater than origin");
        return java.util.stream.StreamSupport.longStream(new LongSource(this, 0L, streamSize, randomNumberOrigin, randomNumberBound), false);
    }

    public java.util.stream.LongStream longs(long randomNumberOrigin, long randomNumberBound) {
        if (randomNumberOrigin >= randomNumberBound) throw new IllegalArgumentException("bound must be greater than origin");
        return java.util.stream.StreamSupport.longStream(new LongSource(this, 0L, Long.MAX_VALUE, randomNumberOrigin, randomNumberBound), false);
    }

    public java.util.stream.DoubleStream doubles(long streamSize) {
        if (streamSize < 0L) throw new IllegalArgumentException("size must be non-negative");
        return java.util.stream.StreamSupport.doubleStream(new DoubleSource(this, 0L, streamSize, 0.0d, 0.0d), false);
    }

    public java.util.stream.DoubleStream doubles() {
        return java.util.stream.StreamSupport.doubleStream(new DoubleSource(this, 0L, Long.MAX_VALUE, 0.0d, 0.0d), false);
    }

    public java.util.stream.DoubleStream doubles(long streamSize, double randomNumberOrigin, double randomNumberBound) {
        if (streamSize < 0L) throw new IllegalArgumentException("size must be non-negative");
        if (!(randomNumberOrigin < randomNumberBound) || Double.isInfinite(randomNumberOrigin) || Double.isInfinite(randomNumberBound)) {
            throw new IllegalArgumentException("bound must be greater than origin");
        }
        return java.util.stream.StreamSupport.doubleStream(new DoubleSource(this, 0L, streamSize, randomNumberOrigin, randomNumberBound), false);
    }

    public java.util.stream.DoubleStream doubles(double randomNumberOrigin, double randomNumberBound) {
        if (!(randomNumberOrigin < randomNumberBound) || Double.isInfinite(randomNumberOrigin) || Double.isInfinite(randomNumberBound)) {
            throw new IllegalArgumentException("bound must be greater than origin");
        }
        return java.util.stream.StreamSupport.doubleStream(new DoubleSource(this, 0L, Long.MAX_VALUE, randomNumberOrigin, randomNumberBound), false);
    }

    private static final class IntSource implements Spliterator.OfInt {
        private final Random rng;
        private long pos;
        private final long end;
        private final int origin;
        private final int bound;

        IntSource(Random rng, long pos, long end, int origin, int bound) {
            this.rng = rng;
            this.pos = pos;
            this.end = end;
            this.origin = origin;
            this.bound = bound;
        }

        @Override
        public Spliterator.OfInt trySplit() {
            long lo = pos, mid = (lo + end) >>> 1;
            return mid <= lo ? null : new IntSource(rng, lo, pos = mid, origin, bound);
        }

        @Override
        public long estimateSize() {
            return end - pos;
        }

        @Override
        public int characteristics() {
            return STREAM_FLAGS;
        }

        @Override
        public boolean tryAdvance(java.util.function.IntConsumer consumer) {
            Objects.requireNonNull(consumer);
            if (pos < end) {
                pos++;
                consumer.accept(rng.boundedInt(origin, bound));
                return true;
            }
            return false;
        }

        @Override
        public void forEachRemaining(java.util.function.IntConsumer consumer) {
            Objects.requireNonNull(consumer);
            long i = pos, hi = end;
            if (i < hi) {
                pos = hi;
                do {
                    consumer.accept(rng.boundedInt(origin, bound));
                } while (++i < hi);
            }
        }
    }

    private static final class LongSource implements Spliterator.OfLong {
        private final Random rng;
        private long pos;
        private final long end;
        private final long origin;
        private final long bound;

        LongSource(Random rng, long pos, long end, long origin, long bound) {
            this.rng = rng;
            this.pos = pos;
            this.end = end;
            this.origin = origin;
            this.bound = bound;
        }

        @Override
        public Spliterator.OfLong trySplit() {
            long lo = pos, mid = (lo + end) >>> 1;
            return mid <= lo ? null : new LongSource(rng, lo, pos = mid, origin, bound);
        }

        @Override
        public long estimateSize() {
            return end - pos;
        }

        @Override
        public int characteristics() {
            return STREAM_FLAGS;
        }

        @Override
        public boolean tryAdvance(java.util.function.LongConsumer consumer) {
            Objects.requireNonNull(consumer);
            if (pos < end) {
                pos++;
                consumer.accept(rng.boundedLong(origin, bound));
                return true;
            }
            return false;
        }

        @Override
        public void forEachRemaining(java.util.function.LongConsumer consumer) {
            Objects.requireNonNull(consumer);
            long i = pos, hi = end;
            if (i < hi) {
                pos = hi;
                do {
                    consumer.accept(rng.boundedLong(origin, bound));
                } while (++i < hi);
            }
        }
    }

    private static final class DoubleSource implements Spliterator.OfDouble {
        private final Random rng;
        private long pos;
        private final long end;
        private final double origin;
        private final double bound;

        DoubleSource(Random rng, long pos, long end, double origin, double bound) {
            this.rng = rng;
            this.pos = pos;
            this.end = end;
            this.origin = origin;
            this.bound = bound;
        }

        @Override
        public Spliterator.OfDouble trySplit() {
            long lo = pos, mid = (lo + end) >>> 1;
            return mid <= lo ? null : new DoubleSource(rng, lo, pos = mid, origin, bound);
        }

        @Override
        public long estimateSize() {
            return end - pos;
        }

        @Override
        public int characteristics() {
            return STREAM_FLAGS;
        }

        @Override
        public boolean tryAdvance(java.util.function.DoubleConsumer consumer) {
            Objects.requireNonNull(consumer);
            if (pos < end) {
                pos++;
                consumer.accept(rng.boundedDouble(origin, bound));
                return true;
            }
            return false;
        }

        @Override
        public void forEachRemaining(java.util.function.DoubleConsumer consumer) {
            Objects.requireNonNull(consumer);
            long i = pos, hi = end;
            if (i < hi) {
                pos = hi;
                do {
                    consumer.accept(rng.boundedDouble(origin, bound));
                } while (++i < hi);
            }
        }
    }
}
