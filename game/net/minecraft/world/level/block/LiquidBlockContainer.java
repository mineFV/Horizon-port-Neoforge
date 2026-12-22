package net.minecraft.world.level.block;

/** The stand-in for the game's LiquidBlockContainer: a block that takes a fluid in (the game's own: HorizonGameBlocks). */
public interface LiquidBlockContainer {
    boolean canPlaceLiquid(net.minecraft.world.entity.player.Player player, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state,
            net.minecraft.world.level.material.Fluid fluid);

    boolean placeLiquid(net.minecraft.world.level.LevelAccessor level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.material.FluidState fluidState);
}
