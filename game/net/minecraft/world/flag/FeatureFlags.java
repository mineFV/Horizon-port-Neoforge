package net.minecraft.world.flag;

/** The stand-in for the game's FeatureFlags: 1.21.1's three features and what is on by default (observed: MenuProbe). */
public class FeatureFlags {
    public static final FeatureFlag VANILLA = new FeatureFlag(0);
    public static final FeatureFlag BUNDLE = new FeatureFlag(1);
    public static final FeatureFlag TRADE_REBALANCE = new FeatureFlag(2);
    public static final FeatureFlagSet VANILLA_SET = FeatureFlagSet.of(VANILLA);
    public static final FeatureFlagSet DEFAULT_FLAGS = VANILLA_SET;
    public static final FeatureFlagRegistry REGISTRY = registry();

    private static FeatureFlagRegistry registry() {
        java.util.Map<net.minecraft.resources.ResourceLocation, FeatureFlag> names = new java.util.LinkedHashMap<>();
        names.put(net.minecraft.resources.ResourceLocation.withDefaultNamespace("vanilla"), VANILLA);
        names.put(net.minecraft.resources.ResourceLocation.withDefaultNamespace("bundle"), BUNDLE);
        names.put(net.minecraft.resources.ResourceLocation.withDefaultNamespace("trade_rebalance"), TRADE_REBALANCE);
        return new FeatureFlagRegistry(names);
    }
}
