package net.minecraft.world.ticks;

import net.minecraft.core.BlockPos;

/** The stand-in for the game's LevelTickAccess. */
public interface LevelTickAccess<T> extends TickAccess<T> {
    boolean willTickThisTick(BlockPos pos, T type);
}
