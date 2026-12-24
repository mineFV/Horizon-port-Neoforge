package net.minecraft.world.level.levelgen.heightproviders;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.WorldGenerationContext;

/** The stand-in for the game's HeightProvider: a height drawn some way as the world is made, which is Horizon's to do. */
public abstract class HeightProvider {
    public abstract int sample(RandomSource random, WorldGenerationContext context);

    public abstract HeightProviderType<?> getType();
}
