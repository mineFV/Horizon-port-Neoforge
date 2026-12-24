package net.minecraft.util.valueproviders;

import net.minecraft.util.RandomSource;

/** The stand-in for the game's IntProvider: a number drawn some way. How the game's own are written isn't modelled. */
public abstract class IntProvider {
    public static final com.mojang.serialization.Codec<IntProvider> CODEC = com.mojang.serialization.HorizonCodecs.game("IntProvider.CODEC");

    public abstract int sample(RandomSource random);

    public abstract int getMinValue();

    public abstract int getMaxValue();

    public abstract IntProviderType<?> getType();
}
