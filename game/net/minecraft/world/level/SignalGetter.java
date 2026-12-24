package net.minecraft.world.level;

/** The stand-in for the game's SignalGetter: the redstone that reaches a block, Horizon's own answers for the level the block entity ticks in (HorizonWorld: "powered", "signal"). */
public interface SignalGetter extends net.minecraft.world.level.BlockGetter {
    /** The power the block there gives the one on that side of it, what it conducts included, 0 to 15. */
    default int getSignal(net.minecraft.core.BlockPos pos, net.minecraft.core.Direction direction) {
        return HorizonWorld.signal(this, "signalto", pos, direction);
    }

    default boolean hasSignal(net.minecraft.core.BlockPos pos, net.minecraft.core.Direction direction) {
        return getSignal(pos, direction) > 0;
    }

    /** The strong power alone the block there gives that way. */
    default int getDirectSignal(net.minecraft.core.BlockPos pos, net.minecraft.core.Direction direction) {
        return HorizonWorld.signal(this, "directsignal", pos, direction);
    }

    /** Whether any of the blocks around powers the one there. */
    default boolean hasNeighborSignal(net.minecraft.core.BlockPos pos) {
        return HorizonWorld.powered(this, pos);
    }

    /** The strongest power that reaches the block there from those around, 0 to 15. */
    default int getBestNeighborSignal(net.minecraft.core.BlockPos pos) {
        return HorizonWorld.signal(this, pos);
    }
}
