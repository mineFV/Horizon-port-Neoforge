package net.minecraft.world.flag;

import java.util.Map;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;

/** The stand-in for the game's FeatureFlagRegistry: the features there are, by their names, in the order they were made (observed: LoadProbe). A mod's own aren't modelled. */
public class FeatureFlagRegistry {
    private final Map<ResourceLocation, FeatureFlag> names;
    private final FeatureFlagSet all;

    FeatureFlagRegistry(Map<ResourceLocation, FeatureFlag> names) {
        this.names = names;
        FeatureFlagSet of = FeatureFlagSet.of();
        for (FeatureFlag flag : names.values()) of = of.horizonWith(flag);
        all = of;
    }

    public boolean isSubset(FeatureFlagSet set) {
        return set.isSubsetOf(all);
    }

    public FeatureFlagSet allFlags() {
        return all;
    }

    /** Observed: one it hasn't isn't put in. */
    public FeatureFlagSet subset(FeatureFlag... flags) {
        FeatureFlagSet of = FeatureFlagSet.of();
        for (FeatureFlag flag : flags) of = of.horizonWith(flag);
        return of;
    }

    /** Observed: a name it hasn't is refused. */
    public FeatureFlag getFlag(ResourceLocation name) {
        return java.util.Objects.requireNonNull(names.get(name));
    }

    public Map<ResourceLocation, FeatureFlag> getAllFlags() {
        return names;
    }

    public Set<ResourceLocation> toNames(FeatureFlagSet set) {
        Set<ResourceLocation> out = new java.util.HashSet<>();
        names.forEach((name, flag) -> {
            if (set.contains(flag)) out.add(name);
        });
        return out;
    }

    public boolean hasAnyModdedFlags() {
        return false;
    }
}
