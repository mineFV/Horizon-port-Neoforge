package net.minecraft.world.level.levelgen.heightproviders;

/** The stand-in for the game's HeightProviderType: a way of drawing a height, by how it is written. */
public interface HeightProviderType<P extends HeightProvider> {
    com.mojang.serialization.MapCodec<P> codec();
}
