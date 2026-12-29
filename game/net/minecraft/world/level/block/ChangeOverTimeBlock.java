package net.minecraft.world.level.block;

/** The stand-in for the game's ChangeOverTimeBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py). */
public interface ChangeOverTimeBlock {
    java.util.Optional<net.minecraft.world.level.block.state.BlockState> getNext(net.minecraft.world.level.block.state.BlockState p0);

    java.lang.Enum getAge();

    default void changeOverTime(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ChangeOverTimeBlock.changeOverTime");
    }

    float getChanceModifier();

    default java.util.Optional<net.minecraft.world.level.block.state.BlockState> getNextState(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ChangeOverTimeBlock.getNextState");
    }
}
