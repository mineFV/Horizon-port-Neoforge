package net.minecraft.world.level.block;

/** The stand-in for the game's SculkBehaviour, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py). */
public interface SculkBehaviour {
    default boolean canChangeBlockStateOnSpread() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SculkBehaviour.canChangeBlockStateOnSpread");
    }

    default byte getSculkSpreadDelay() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SculkBehaviour.getSculkSpreadDelay");
    }

    default void onDischarged(net.minecraft.world.level.LevelAccessor p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SculkBehaviour.onDischarged");
    }

    default boolean depositCharge(net.minecraft.world.level.LevelAccessor p0, net.minecraft.core.BlockPos p1, net.minecraft.util.RandomSource p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SculkBehaviour.depositCharge");
    }

    default boolean attemptSpreadVein(net.minecraft.world.level.LevelAccessor p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2, java.util.Collection<net.minecraft.core.Direction> p3, boolean p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SculkBehaviour.attemptSpreadVein");
    }

    default int updateDecayDelay(int p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SculkBehaviour.updateDecayDelay");
    }
}
