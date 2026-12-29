package net.minecraft.world.ticks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;

/** Not the game's: where nothing is to tick later, a client's level. */
public final class HorizonNoTicks implements LevelTickAccess<Block> {
    public static final HorizonNoTicks NONE = new HorizonNoTicks();

    private HorizonNoTicks() {}

    @Override
    public void schedule(ScheduledTick<Block> tick) {}

    @Override
    public boolean hasScheduledTick(BlockPos pos, Block type) {
        return false;
    }

    @Override
    public boolean willTickThisTick(BlockPos pos, Block type) {
        return false;
    }

    @Override
    public int count() {
        return 0;
    }
}
