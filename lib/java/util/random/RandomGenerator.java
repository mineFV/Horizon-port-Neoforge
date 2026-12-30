package java.util.random;

import java.util.Objects;
import java.util.Random;
import java.util.Spliterator;
import java.util.SplittableRandom;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/** The model of java.util.random.RandomGenerator and its core sub-interfaces. */
public interface RandomGenerator {
    long nextLong();

    static RandomGenerator getDefault() {
        return new SplittableRandom();
    }

    static RandomGenerator of(String name) {
        Objects.requireNonNull(name, "name");
        return switch (name) {
            case "Random" -> new Random();
            case "SplittableRandom", "L32X64MixRandom", "L64X128MixRandom" -> new SplittableRandom();
            default -> throw new IllegalArgumentException("Unknown RandomGenerator algorithm: " + name);
        };
    }

    default boolean isDeprecated() { return false; }

    default boolean nextBoolean() { return nextInt() < 0; }

    default void nextBytes(byte[] bytes) {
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

    default float nextFloat() {
        return (nextInt() >>> 8) * 0x1.0p-24f;
    }

    default float nextFloat(float bound) {
        if (!(bound > 0.0f && Float.isFinite(bound))) {
            throw new IllegalArgumentException("bound must be positive and finite");
        }
        float r = nextFloat() * bound;
        if (r >= bound) r = Float.intBitsToFloat(Float.floatToRawIntBits(bound) - 1);
        return r;
    }

    default float nextFloat(float origin, float bound) {
        if (!(origin < bound && Float.isFinite(origin) && Float.isFinite(bound))) {
            throw new IllegalArgumentException("bound must be greater than origin");
        }
        float r = nextFloat();
        if (bound - origin < Float.POSITIVE_INFINITY) {
            r = r * (bound - origin) + origin;
        } else {
            r = (r * (0.5f * bound - 0.5f * origin) + 0.5f * origin) * 2.0f;
        }
        if (r >= bound) r = Float.intBitsToFloat(Float.floatToRawIntBits(bound) - (bound > 0.0f ? 1 : -1));
        return r;
    }

    default double nextDouble() {
        return (nextLong() >>> 11) * 0x1.0p-53;
    }

    default double nextDouble(double bound) {
        if (!(bound > 0.0 && Double.isFinite(bound))) {
            throw new IllegalArgumentException("bound must be positive and finite");
        }
        double r = nextDouble() * bound;
        if (r >= bound) {
            r = Double.longBitsToDouble(Double.doubleToRawLongBits(bound) - 1L);
        }
        return r;
    }

    default double nextDouble(double origin, double bound) {
        if (!(origin < bound && Double.isFinite(origin) && Double.isFinite(bound))) {
            throw new IllegalArgumentException("bound must be greater than origin");
        }
        double r = nextDouble();
        double diff = bound - origin;
        if (diff < Double.POSITIVE_INFINITY) {
            r = r * diff + origin;
        } else {
            double halfOrigin = 0.5 * origin;
            r = (r * (0.5 * bound - halfOrigin) + halfOrigin) * 2.0;
        }
        if (r >= bound) {
            r = bound == 0.0 ? -Double.MIN_VALUE
                    : Double.longBitsToDouble(Double.doubleToRawLongBits(bound) + (bound > 0.0 ? -1L : 1L));
        }
        return r;
    }

    default int nextInt() {
        return (int) (nextLong() >>> 32);
    }

    default int nextInt(int bound) {
        if (bound <= 0) throw new IllegalArgumentException("bound must be positive");
        return nextInt(0, bound);
    }

    default int nextInt(int origin, int bound) {
        if (origin >= bound) throw new IllegalArgumentException("bound must be greater than origin");
        int n = bound - origin;
        int m = n - 1;
        if ((n & m) == 0) {
            return (nextInt() & m) + origin;
        } else if (n > 0) {
            int u = nextInt() >>> 1;
            int r;
            while (u + m - (r = u % n) < 0) u = nextInt() >>> 1;
            return r + origin;
        } else {
            int r;
            do { r = nextInt(); } while (r < origin || r >= bound);
            return r;
        }
    }

    default long nextLong(long bound) {
        if (bound <= 0L) throw new IllegalArgumentException("bound must be positive");
        return nextLong(0L, bound);
    }

    default long nextLong(long origin, long bound) {
        if (origin >= bound) throw new IllegalArgumentException("bound must be greater than origin");
        long n = bound - origin;
        long m = n - 1L;
        if ((n & m) == 0L) {
            return (nextLong() & m) + origin;
        } else if (n > 0L) {
            long u = nextLong() >>> 1;
            long r;
            while (u + m - (r = u % n) < 0L) u = nextLong() >>> 1;
            return r + origin;
        } else {
            long r;
            do { r = nextLong(); } while (r < origin || r >= bound);
            return r;
        }
    }

    default double nextGaussian() {
        double v1, v2, s;
        do {
            v1 = 2.0 * nextDouble() - 1.0;
            v2 = 2.0 * nextDouble() - 1.0;
            s = v1 * v1 + v2 * v2;
        } while (s >= 1.0 || s == 0.0);
        return v1 * StrictMath.sqrt(-2.0 * StrictMath.log(s) / s);
    }

    default double nextGaussian(double mean, double stddev) {
        if (stddev < 0.0) throw new IllegalArgumentException("standard deviation must be non-negative");
        return mean + stddev * nextGaussian();
    }

    default double nextExponential() {
        double u;
        do { u = nextDouble(); } while (u == 0.0);
        return -StrictMath.log(u);
    }

    default IntStream ints() { return ints(Long.MAX_VALUE); }

    default IntStream ints(long streamSize) {
        if (streamSize < 0L) throw new IllegalArgumentException("size must be non-negative");
        return IntStream.generate(this::nextInt).limit(streamSize);
    }

    default IntStream ints(int randomNumberOrigin, int randomNumberBound) {
        if (randomNumberOrigin >= randomNumberBound) throw new IllegalArgumentException("bound must be greater than origin");
        return IntStream.generate(() -> nextInt(randomNumberOrigin, randomNumberBound));
    }

    default IntStream ints(long streamSize, int randomNumberOrigin, int randomNumberBound) {
        if (streamSize < 0L) throw new IllegalArgumentException("size must be non-negative");
        if (randomNumberOrigin >= randomNumberBound) throw new IllegalArgumentException("bound must be greater than origin");
        return IntStream.generate(() -> nextInt(randomNumberOrigin, randomNumberBound)).limit(streamSize);
    }

    default LongStream longs() { return longs(Long.MAX_VALUE); }

    default LongStream longs(long streamSize) {
        if (streamSize < 0L) throw new IllegalArgumentException("size must be non-negative");
        return LongStream.generate(this::nextLong).limit(streamSize);
    }

    default LongStream longs(long randomNumberOrigin, long randomNumberBound) {
        if (randomNumberOrigin >= randomNumberBound) throw new IllegalArgumentException("bound must be greater than origin");
        return LongStream.generate(() -> nextLong(randomNumberOrigin, randomNumberBound));
    }

    default LongStream longs(long streamSize, long randomNumberOrigin, long randomNumberBound) {
        if (streamSize < 0L) throw new IllegalArgumentException("size must be non-negative");
        if (randomNumberOrigin >= randomNumberBound) throw new IllegalArgumentException("bound must be greater than origin");
        return LongStream.generate(() -> nextLong(randomNumberOrigin, randomNumberBound)).limit(streamSize);
    }

    default DoubleStream doubles() { return doubles(Long.MAX_VALUE); }

    default DoubleStream doubles(long streamSize) {
        if (streamSize < 0L) throw new IllegalArgumentException("size must be non-negative");
        return DoubleStream.generate(this::nextDouble).limit(streamSize);
    }

    default DoubleStream doubles(double randomNumberOrigin, double randomNumberBound) {
        if (!(randomNumberOrigin < randomNumberBound && Double.isFinite(randomNumberOrigin) && Double.isFinite(randomNumberBound))) {
            throw new IllegalArgumentException("bound must be greater than origin");
        }
        return DoubleStream.generate(() -> nextDouble(randomNumberOrigin, randomNumberBound));
    }

    default DoubleStream doubles(long streamSize, double randomNumberOrigin, double randomNumberBound) {
        if (streamSize < 0L) throw new IllegalArgumentException("size must be non-negative");
        if (!(randomNumberOrigin < randomNumberBound && Double.isFinite(randomNumberOrigin) && Double.isFinite(randomNumberBound))) {
            throw new IllegalArgumentException("bound must be greater than origin");
        }
        return DoubleStream.generate(() -> nextDouble(randomNumberOrigin, randomNumberBound)).limit(streamSize);
    }

    interface StreamableGenerator extends RandomGenerator {
        Stream<RandomGenerator> rngs();

        default Stream<RandomGenerator> rngs(long streamSize) {
            if (streamSize < 0L) throw new IllegalArgumentException("size must be non-negative");
            return rngs().limit(streamSize);
        }
    }

    interface SplittableGenerator extends StreamableGenerator {
        SplittableGenerator split();

        SplittableGenerator split(SplittableGenerator source);

        default Stream<SplittableGenerator> splits() {
            return splits(this);
        }

        default Stream<SplittableGenerator> splits(long streamSize) {
            if (streamSize < 0L) throw new IllegalArgumentException("size must be non-negative");
            return splits().limit(streamSize);
        }

        default Stream<SplittableGenerator> splits(SplittableGenerator source) {
            Objects.requireNonNull(source);
            return Stream.generate(() -> split(source));
        }

        default Stream<SplittableGenerator> splits(long streamSize, SplittableGenerator source) {
            if (streamSize < 0L) throw new IllegalArgumentException("size must be non-negative");
            Objects.requireNonNull(source);
            return splits(source).limit(streamSize);
        }

        @Override
        default Stream<RandomGenerator> rngs() {
            return splits().map(g -> (RandomGenerator) g);
        }
    }

    interface JumpableGenerator extends StreamableGenerator {
        JumpableGenerator copy();
        void jump();
        double jumpDistance();

        default Stream<RandomGenerator> jumps() {
            return Stream.generate(this::copyAndJump);
        }

        default Stream<RandomGenerator> jumps(long streamSize) {
            if (streamSize < 0L) throw new IllegalArgumentException("size must be non-negative");
            return jumps().limit(streamSize);
        }

        default RandomGenerator copyAndJump() {
            JumpableGenerator c = copy();
            jump();
            return c;
        }

        @Override
        default Stream<RandomGenerator> rngs() { return jumps(); }
    }

    interface LeapableGenerator extends JumpableGenerator {
        @Override LeapableGenerator copy();
        void leap();
        double leapDistance();

        default Stream<JumpableGenerator> leaps() {
            return Stream.generate(this::copyAndLeap);
        }

        default Stream<JumpableGenerator> leaps(long streamSize) {
            if (streamSize < 0L) throw new IllegalArgumentException("size must be non-negative");
            return leaps().limit(streamSize);
        }

        default JumpableGenerator copyAndLeap() {
            LeapableGenerator c = copy();
            leap();
            return c;
        }
    }

    interface ArbitrarilyJumpableGenerator extends LeapableGenerator {
        @Override ArbitrarilyJumpableGenerator copy();
        void jumpPowerOfTwo(int logDistance);
        void jump(double distance);
        @Override default void jump() { jump(jumpDistance()); }
        @Override default void leap() { jump(leapDistance()); }
    }
}
