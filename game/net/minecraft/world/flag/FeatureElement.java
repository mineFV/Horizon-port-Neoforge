package net.minecraft.world.flag;

/** The stand-in for the game's FeatureElement: what is there only where the features it needs are on. */
public interface FeatureElement {
    FeatureFlagSet requiredFeatures();

    default boolean isEnabled(FeatureFlagSet enabledFeatures) {
        return requiredFeatures().isSubsetOf(enabledFeatures);
    }
}
