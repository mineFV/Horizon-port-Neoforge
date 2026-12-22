package net.minecraft.world.flag;

/** The stand-in for the game's FeatureFlag: one of the game's features (FeatureFlags), its place in a set. */
public class FeatureFlag {
    final long mask;

    FeatureFlag(int bit) {
        this.mask = 1L << bit;
    }
}
