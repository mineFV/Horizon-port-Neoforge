package net.minecraft.world.level.block;

/** The stand-in for the game's KelpBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class KelpBlock extends net.minecraft.world.level.block.GrowingPlantHeadBlock implements net.minecraft.world.level.block.LiquidBlockContainer {

    public KelpBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0, (net.minecraft.core.Direction) null, (net.minecraft.world.phys.shapes.VoxelShape) null, false, 0.0);
    }

    public boolean canPlaceLiquid(net.minecraft.world.entity.player.Player p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3, net.minecraft.world.level.material.Fluid p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.KelpBlock.canPlaceLiquid");
    }

    public boolean placeLiquid(net.minecraft.world.level.LevelAccessor p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.material.FluidState p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.KelpBlock.placeLiquid");
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.KelpBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.KelpBlock.codec");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.KelpBlock.getStateForPlacement");
    }

    protected net.minecraft.world.level.material.FluidState getFluidState(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.KelpBlock.getFluidState");
    }

    protected boolean canAttachTo(net.minecraft.world.level.block.state.BlockState p0) {
        return true;
    }

    protected boolean canGrowInto(net.minecraft.world.level.block.state.BlockState p0) {
        return false;
    }

    protected net.minecraft.world.level.block.Block getBodyBlock() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.KelpBlock.getBodyBlock");
    }

    protected int getBlocksToGrowWhenBonemealed(net.minecraft.util.RandomSource p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.KelpBlock.getBlocksToGrowWhenBonemealed");
    }
}
