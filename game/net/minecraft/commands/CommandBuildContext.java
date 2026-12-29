package net.minecraft.commands;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.flag.FeatureFlagSet;

/** The stand-in for the game's CommandBuildContext: the registries a command's arguments read names of (observed: probe/SmallProbe). */
public interface CommandBuildContext extends HolderLookup.Provider {
    /** What a world's features leave out isn't told apart: Horizon's worlds have them all. */
    static CommandBuildContext simple(HolderLookup.Provider provider, FeatureFlagSet enabledFeatures) {
        return new HorizonBuildContext(provider);
    }
}
