package net.minecraft.world.level.block;

/** The stand-in for the game's StairBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class StairBlock extends net.minecraft.world.level.block.Block implements net.minecraft.world.level.block.SimpleWaterloggedBlock {
    public static final net.minecraft.world.level.block.state.properties.DirectionProperty FACING = net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.world.level.block.state.properties.Half> HALF = net.minecraft.world.level.block.state.properties.BlockStateProperties.HALF;
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.world.level.block.state.properties.StairsShape> SHAPE = net.minecraft.world.level.block.state.properties.BlockStateProperties.STAIRS_SHAPE;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty WATERLOGGED = net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED;
    protected net.minecraft.world.level.block.state.BlockState baseState;

    public StairBlock(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1) {
        super(p1);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HALF, net.minecraft.world.level.block.state.properties.Half.BOTTOM).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, false));
        baseState = p0;
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.HALF, net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, net.minecraft.world.level.block.state.properties.BlockStateProperties.STAIRS_SHAPE, net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
    }

    protected net.minecraft.world.level.block.state.BlockState rotate(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Rotation p1) {
        return p0.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING, p1.rotate(p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)));
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    protected net.minecraft.world.level.block.state.BlockState mirror(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Mirror p1) {
        if (horizonOther()) return super.mirror(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.StairBlock.mirror");
    }

    public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.StairBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.StairBlock.codec");
    }

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.StairBlock.updateShape");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.StairBlock.getStateForPlacement");
    }

    public float getExplosionResistance() {
        if (horizonOther()) return super.getExplosionResistance();
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.StairBlock.getExplosionResistance");
    }

    protected net.minecraft.world.level.material.FluidState getFluidState(net.minecraft.world.level.block.state.BlockState p0) {
        return p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED) ? net.minecraft.world.level.material.Fluids.WATER.getSource(false) : super.getFluidState(p0);
    }

    protected boolean isPathfindable(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.pathfinder.PathComputationType p1) {
        return false;
    }

    protected boolean useShapeForLightOcclusion(net.minecraft.world.level.block.state.BlockState p0) {
        return true;
    }

    public static boolean isStairs(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.StairBlock.isStairs");
    }
}
