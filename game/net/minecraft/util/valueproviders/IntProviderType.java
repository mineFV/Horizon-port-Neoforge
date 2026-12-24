package net.minecraft.util.valueproviders;

/** The stand-in for the game's IntProviderType: a way of drawing a number, by how it is written. */
public interface IntProviderType<P extends IntProvider> {
    com.mojang.serialization.MapCodec<P> codec();
}
