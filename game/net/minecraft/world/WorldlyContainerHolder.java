package net.minecraft.world;

/** The stand-in for the game's WorldlyContainerHolder, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py). */
public interface WorldlyContainerHolder {
    net.minecraft.world.WorldlyContainer getContainer(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.LevelAccessor p1, net.minecraft.core.BlockPos p2);
}
