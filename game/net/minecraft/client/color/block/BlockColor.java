package net.minecraft.client.color.block;

/** The stand-in for the game's BlockColor: how a block of the mod's is tinted where it stands. Made, never asked: Horizon tints the blocks. */
@FunctionalInterface
public interface BlockColor {
    int getColor(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.BlockAndTintGetter level, net.minecraft.core.BlockPos pos, int tintIndex);
}
