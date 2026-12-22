package net.minecraft.world.flag;

/** The stand-in for the game's FeatureFlags: 1.21.1's three features and what is on by default (observed: MenuProbe). */
public class FeatureFlags {
    public static final FeatureFlag VANILLA = new FeatureFlag(0);
    public static final FeatureFlag BUNDLE = new FeatureFlag(1);
    public static final FeatureFlag TRADE_REBALANCE = new FeatureFlag(2);
    public static final FeatureFlagSet VANILLA_SET = FeatureFlagSet.of(VANILLA);
    public static final FeatureFlagSet DEFAULT_FLAGS = VANILLA_SET;
}
