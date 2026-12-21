package net.minecraft.world.level;

/** The stand-in for the game's BlockAndTintGetter: its supertypes and its light engine (its colours aren't here). */
public interface BlockAndTintGetter extends net.minecraft.world.level.BlockGetter, net.neoforged.neoforge.common.extensions.IBlockAndTintGetterExtension {
    net.minecraft.world.level.lighting.LevelLightEngine getLightEngine();
}
