package net.minecraft.world.level.block;

/** The stand-in for the game's RedstoneWallTorchBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class RedstoneWallTorchBlock extends net.minecraft.world.level.block.RedstoneTorchBlock {
    public static final net.minecraft.world.level.block.state.properties.DirectionProperty FACING = net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty LIT = net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;

    public RedstoneWallTorchBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        super.createBlockStateDefinition(p0);
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
    }

    protected net.minecraft.world.level.block.state.BlockState rotate(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Rotation p1) {
        return p0.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING, p1.rotate(p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)));
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    protected net.minecraft.world.level.block.state.BlockState mirror(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Mirror p1) {
        return p0.rotate(p1.getRotation(p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)));
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.RedstoneWallTorchBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.RedstoneWallTorchBlock.codec");
    }

    public java.lang.String getDescriptionId() {
        return asItem().getDescriptionId();
    }

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.RedstoneWallTorchBlock.updateShape");
    }

    protected boolean canSurvive(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.LevelReader p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.canSurvive(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.RedstoneWallTorchBlock.canSurvive");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.RedstoneWallTorchBlock.getStateForPlacement");
    }

    public void animateTick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        if (horizonOther()) {
            super.animateTick(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.RedstoneWallTorchBlock.animateTick");
    }

    protected int getSignal(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.core.Direction p3) {
        if (horizonOther()) return super.getSignal(p0, p1, p2, p3);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.RedstoneWallTorchBlock.getSignal");
    }

    protected boolean hasNeighborSignal(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.RedstoneWallTorchBlock.hasNeighborSignal");
    }
}
