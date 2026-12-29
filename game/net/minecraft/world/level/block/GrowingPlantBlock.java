package net.minecraft.world.level.block;

/** The stand-in for the game's GrowingPlantBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public abstract class GrowingPlantBlock extends net.minecraft.world.level.block.Block {
    protected net.minecraft.core.Direction growthDirection;
    protected boolean scheduleFluidTicks;
    protected net.minecraft.world.phys.shapes.VoxelShape shape;

    protected GrowingPlantBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0, net.minecraft.core.Direction p1, net.minecraft.world.phys.shapes.VoxelShape p2, boolean p3) {
        super(p0);
        growthDirection = p1;
        scheduleFluidTicks = p3;
        shape = p2;
    }

    protected void tick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        if (horizonOther()) {
            super.tick(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.GrowingPlantBlock.tick");
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    protected abstract com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.GrowingPlantBlock> codec();

    protected boolean canSurvive(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.LevelReader p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.canSurvive(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.GrowingPlantBlock.canSurvive");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.level.LevelAccessor p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.GrowingPlantBlock.getStateForPlacement");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.GrowingPlantBlock.getStateForPlacement");
    }

    protected boolean canAttachTo(net.minecraft.world.level.block.state.BlockState p0) {
        return true;
    }

    protected abstract net.minecraft.world.level.block.Block getBodyBlock();

    protected abstract net.minecraft.world.level.block.GrowingPlantHeadBlock getHeadBlock();
}
