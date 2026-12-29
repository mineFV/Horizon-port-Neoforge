package net.minecraft.world.level.storage;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;

/** Not the game's: a level's data, each asked of the level, which asks Horizon. TODO: where one spawns, whether its difficulty may change, and the weather set from here. */
public record HorizonLevelData(Level level) implements WritableLevelData {
    private static RuntimeException no(String what) {
        return net.minecraft.HorizonRefused.of("net.minecraft.world.level.storage.LevelData." + what);
    }

    @Override
    public BlockPos getSpawnPos() {
        throw no("getSpawnPos");
    }

    @Override
    public float getSpawnAngle() {
        throw no("getSpawnAngle");
    }

    @Override
    public void setSpawn(BlockPos spawnPoint, float spawnAngle) {
        throw no("setSpawn");
    }

    @Override
    public long getGameTime() {
        return level.getGameTime();
    }

    @Override
    public long getDayTime() {
        return level.getDayTime();
    }

    @Override
    public boolean isThundering() {
        return level.isThundering();
    }

    @Override
    public boolean isRaining() {
        return level.isRaining();
    }

    @Override
    public void setRaining(boolean raining) {
        throw no("setRaining");
    }

    @Override
    public boolean isHardcore() {
        return level.getServer().isHardcore();
    }

    @Override
    public GameRules getGameRules() {
        return level.getGameRules();
    }

    @Override
    public Difficulty getDifficulty() {
        return level.getDifficulty();
    }

    @Override
    public boolean isDifficultyLocked() {
        throw no("isDifficultyLocked");
    }
}
