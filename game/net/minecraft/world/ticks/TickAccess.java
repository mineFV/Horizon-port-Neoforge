package net.minecraft.world.ticks;

import net.minecraft.core.BlockPos;

/** The stand-in for the game's TickAccess: what is to tick later. */
public interface TickAccess<T> {
    void schedule(ScheduledTick<T> tick);

    boolean hasScheduledTick(BlockPos pos, T type);

    int count();
}
