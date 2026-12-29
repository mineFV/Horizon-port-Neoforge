package net.minecraft.world.level.block;

/** The stand-in for the game's KelpPlantBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class KelpPlantBlock extends net.minecraft.world.level.block.GrowingPlantBodyBlock implements net.minecraft.world.level.block.LiquidBlockContainer {

    public KelpPlantBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0, (net.minecraft.core.Direction) null, (net.minecraft.world.phys.shapes.VoxelShape) null, false);
    }

    public boolean canPlaceLiquid(net.minecraft.world.entity.player.Player p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3, net.minecraft.world.level.material.Fluid p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.KelpPlantBlock.canPlaceLiquid");
    }

    public boolean placeLiquid(net.minecraft.world.level.LevelAccessor p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.material.FluidState p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.KelpPlantBlock.placeLiquid");
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.KelpPlantBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.KelpPlantBlock.codec");
    }

    protected net.minecraft.world.level.material.FluidState getFluidState(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.KelpPlantBlock.getFluidState");
    }

    protected boolean canAttachTo(net.minecraft.world.level.block.state.BlockState p0) {
        return true;
    }

    protected net.minecraft.world.level.block.GrowingPlantHeadBlock getHeadBlock() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.KelpPlantBlock.getHeadBlock");
    }
}
