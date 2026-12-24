package net.minecraft.world.level.levelgen;

import net.minecraft.util.RandomSource;

/**
 * The stand-in for the game's LegacyRandomSource, after Horizon's `LegacyRandom` (`horizon_core::random`): Java's
 * 48-bit linear congruential generator, seeded as java.util.Random is, and forked from its next long. Observed
 * (`standins`, probe/RandomProbe.java). Not here: forkPositional (see RandomSource); draws from several threads at
 * once.
 */
public class LegacyRandomSource implements BitRandomSource {
    private static final long MULTIPLIER = 0x5DEECE66DL;
    private static final long INCREMENT = 11L;
    private static final long MASK = (1L << 48) - 1;

    private long seed;

    public LegacyRandomSource(long seed) {
        setSeed(seed);
    }

    @Override
    public RandomSource fork() {
        return new LegacyRandomSource(nextLong());
    }

    @Override
    public void setSeed(long seed) {
        this.seed = (seed ^ MULTIPLIER) & MASK;
        nextNextGaussian = Double.NaN;
    }

    /** The second of the last two drawn, kept for the next draw; none: NaN. */
    private double nextNextGaussian = Double.NaN;

    /** Marsaglia's polar method, two at a time (`horizon_core::random`, `marsaglia_polar`), over Math.log. */
    @Override
    public double nextGaussian() {
        if (!Double.isNaN(nextNextGaussian)) {
            double kept = nextNextGaussian;
            nextNextGaussian = Double.NaN;
            return kept;
        }
        while (true) {
            double x = 2.0 * nextDouble() - 1.0, y = 2.0 * nextDouble() - 1.0, radius = x * x + y * y;
            if (radius >= 1.0 || radius == 0.0) continue;
            double multiplier = Math.sqrt(-2.0 * Math.log(radius) / radius);
            nextNextGaussian = y * multiplier;
            return x * multiplier;
        }
    }

    @Override
    public int next(int bits) {
        seed = seed * MULTIPLIER + INCREMENT & MASK;
        return (int) (seed >> 48 - bits);
    }
}
