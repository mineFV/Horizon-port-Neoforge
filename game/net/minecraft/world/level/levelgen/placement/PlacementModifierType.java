package net.minecraft.world.level.levelgen.placement;

/** The stand-in for the game's PlacementModifierType: a way of placing features, by how it is written. */
public interface PlacementModifierType<P extends PlacementModifier> {
    com.mojang.serialization.MapCodec<P> codec();
}
