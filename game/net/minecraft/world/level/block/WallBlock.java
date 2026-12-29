package net.minecraft.world.level.block;

/** The stand-in for the game's WallBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class WallBlock extends net.minecraft.world.level.block.Block implements net.minecraft.world.level.block.SimpleWaterloggedBlock {
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty UP = net.minecraft.world.level.block.state.properties.BlockStateProperties.UP;
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.world.level.block.state.properties.WallSide> EAST_WALL = net.minecraft.world.level.block.state.properties.BlockStateProperties.EAST_WALL;
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.world.level.block.state.properties.WallSide> NORTH_WALL = net.minecraft.world.level.block.state.properties.BlockStateProperties.NORTH_WALL;
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.world.level.block.state.properties.WallSide> SOUTH_WALL = net.minecraft.world.level.block.state.properties.BlockStateProperties.SOUTH_WALL;
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.world.level.block.state.properties.WallSide> WEST_WALL = net.minecraft.world.level.block.state.properties.BlockStateProperties.WEST_WALL;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty WATERLOGGED = net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED;

    public WallBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, false));
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.EAST_WALL, net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, net.minecraft.world.level.block.state.properties.BlockStateProperties.SOUTH_WALL, net.minecraft.world.level.block.state.properties.BlockStateProperties.NORTH_WALL, net.minecraft.world.level.block.state.properties.BlockStateProperties.WEST_WALL, net.minecraft.world.level.block.state.properties.BlockStateProperties.UP);
    }

    protected net.minecraft.world.level.block.state.BlockState rotate(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Rotation p1) {
        return net.minecraft.world.level.block.HorizonTurns.around(p0, p1);
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    protected net.minecraft.world.level.block.state.BlockState mirror(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Mirror p1) {
        return net.minecraft.world.level.block.HorizonTurns.around(p0, p1);
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.WallBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WallBlock.codec");
    }

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WallBlock.updateShape");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WallBlock.getStateForPlacement");
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, true);
    }

    protected net.minecraft.world.level.material.FluidState getFluidState(net.minecraft.world.level.block.state.BlockState p0) {
        return p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED) ? net.minecraft.world.level.material.Fluids.WATER.getSource(false) : super.getFluidState(p0);
    }

    protected boolean isPathfindable(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.pathfinder.PathComputationType p1) {
        return false;
    }

    protected boolean propagatesSkylightDown(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2) {
        return !p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED);
    }
}
