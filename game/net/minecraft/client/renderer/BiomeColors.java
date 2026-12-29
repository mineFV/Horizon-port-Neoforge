package net.minecraft.client.renderer;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.HorizonWorld;

/**
 * The stand-in for the game's BiomeColors: the colours of the biomes around a place, blended as the player's own options say, which Horizon's client gives by what it colours so: its grass, its
 * leaves, its water. A server knows none (HorizonBridge.tints).
 */
public class BiomeColors {
    public static int getAverageGrassColor(BlockAndTintGetter level, BlockPos blockPos) {
        return HorizonWorld.tint(level, blockPos, "minecraft:grass_block", 0);
    }

    public static int getAverageFoliageColor(BlockAndTintGetter level, BlockPos blockPos) {
        return HorizonWorld.tint(level, blockPos, "minecraft:oak_leaves", 0);
    }

    public static int getAverageWaterColor(BlockAndTintGetter level, BlockPos blockPos) {
        return HorizonWorld.tint(level, blockPos, "minecraft:water", 0);
    }
}
