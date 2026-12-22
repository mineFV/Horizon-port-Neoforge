package net.minecraft.world.level;

/** The stand-in for the game's SignalGetter: the redstone that reaches a block, Horizon's own answers for the level the block entity ticks in (HorizonWorld: "powered", "signal"). */
public interface SignalGetter extends net.minecraft.world.level.BlockGetter {
    /** Whether any of the blocks around powers the one there. */
    default boolean hasNeighborSignal(net.minecraft.core.BlockPos pos) {
        return HorizonWorld.powered(pos);
    }

    /** The strongest power that reaches the block there from those around, 0 to 15. */
    default int getBestNeighborSignal(net.minecraft.core.BlockPos pos) {
        return HorizonWorld.signal(pos);
    }
}
