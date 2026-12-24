package net.minecraft.util.valueproviders;

import net.minecraft.util.RandomSource;

/** The stand-in for the game's UniformInt: any of the numbers between two, as likely as another (observed: probe/ShownProbe). */
public class UniformInt extends IntProvider {
    private final int minInclusive;
    private final int maxInclusive;

    private UniformInt(int minInclusive, int maxInclusive) {
        this.minInclusive = minInclusive;
        this.maxInclusive = maxInclusive;
    }

    public static UniformInt of(int minInclusive, int maxInclusive) {
        return new UniformInt(minInclusive, maxInclusive);
    }

    @Override
    public int sample(RandomSource random) {
        return net.minecraft.util.Mth.randomBetweenInclusive(random, minInclusive, maxInclusive);
    }

    @Override
    public int getMinValue() {
        return minInclusive;
    }

    @Override
    public int getMaxValue() {
        return maxInclusive;
    }

    @Override
    public IntProviderType<?> getType() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.util.valueproviders.UniformInt.getType");
    }

    @Override
    public String toString() {
        return "[" + minInclusive + "-" + maxInclusive + "]";
    }
}
