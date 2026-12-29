package net.minecraft.world.level.storage;

import net.minecraft.core.BlockPos;

/** The stand-in for the game's WritableLevelData. */
public interface WritableLevelData extends LevelData {
    void setSpawn(BlockPos spawnPoint, float spawnAngle);
}
