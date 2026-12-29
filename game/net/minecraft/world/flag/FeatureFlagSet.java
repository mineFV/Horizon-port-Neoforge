package net.minecraft.world.flag;

/** The stand-in for the game's FeatureFlagSet: which of the game's features are on (observed: MenuProbe); its hash isn't modelled. */
public final class FeatureFlagSet {
    private static final FeatureFlagSet EMPTY = new FeatureFlagSet(0);
    private final long mask;

    private FeatureFlagSet(long mask) {
        this.mask = mask;
    }

    FeatureFlagSet horizonWith(FeatureFlag flag) {
        return new FeatureFlagSet(mask | flag.mask);
    }

    public static FeatureFlagSet of() {
        return EMPTY;
    }

    public static FeatureFlagSet of(FeatureFlag flag) {
        return new FeatureFlagSet(flag.mask);
    }

    public static FeatureFlagSet of(FeatureFlag flag, FeatureFlag... others) {
        long mask = flag.mask;
        for (FeatureFlag f : others) mask |= f.mask;
        return new FeatureFlagSet(mask);
    }

    public boolean contains(FeatureFlag flag) {
        return (mask & flag.mask) != 0;
    }

    public boolean isEmpty() {
        return mask == 0;
    }

    public boolean isSubsetOf(FeatureFlagSet set) {
        return (mask & ~set.mask) == 0;
    }

    public boolean intersects(FeatureFlagSet set) {
        return (mask & set.mask) != 0;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof FeatureFlagSet s && s.mask == mask;
    }

    @Override
    public int hashCode() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.flag.FeatureFlagSet.hashCode");
    }
}
