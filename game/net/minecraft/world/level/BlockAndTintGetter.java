package net.minecraft.world.level;

/** The stand-in for the game's BlockAndTintGetter: its supertypes, its light engine, and whether a position sees the sky (its colours aren't here). */
public interface BlockAndTintGetter extends net.minecraft.world.level.BlockGetter, net.neoforged.neoforge.common.extensions.IBlockAndTintGetterExtension {
    net.minecraft.world.level.lighting.LevelLightEngine getLightEngine();

    /** Whether the sky light there is full, as Horizon's world answers it (HorizonWorld: "cansee"). */
    default boolean canSeeSky(net.minecraft.core.BlockPos pos) {
        return HorizonWorld.canSeeSky(this, pos);
    }
}
