package net.minecraft.world.level;

/** The stand-in for the game's BlockAndTintGetter: its supertypes, its light (observed: essais' explore Lights), and whether a position sees the sky (its colours aren't here). */
public interface BlockAndTintGetter extends net.minecraft.world.level.BlockGetter, net.neoforged.neoforge.common.extensions.IBlockAndTintGetterExtension {
    net.minecraft.world.level.lighting.LevelLightEngine getLightEngine();

    default int getBrightness(LightLayer lightType, net.minecraft.core.BlockPos blockPos) {
        return HorizonWorld.light(this, blockPos, lightType == LightLayer.SKY);
    }

    /** The larger of the sky's light, less so much, and the blocks'. */
    default int getRawBrightness(net.minecraft.core.BlockPos blockPos, int amount) {
        return Math.max(getBrightness(LightLayer.SKY, blockPos) - amount, getBrightness(LightLayer.BLOCK, blockPos));
    }

    /** Whether the sky light there is full, as Horizon's world answers it (HorizonWorld: "cansee"). */
    default boolean canSeeSky(net.minecraft.core.BlockPos pos) {
        return HorizonWorld.canSeeSky(this, pos);
    }
}
