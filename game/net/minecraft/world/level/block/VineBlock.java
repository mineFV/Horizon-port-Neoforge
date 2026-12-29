package net.minecraft.world.level.block;

/** The stand-in for the game's VineBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class VineBlock extends net.minecraft.world.level.block.Block implements net.neoforged.neoforge.common.IShearable {
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty UP = net.minecraft.world.level.block.state.properties.BlockStateProperties.UP;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty NORTH = net.minecraft.world.level.block.state.properties.BlockStateProperties.NORTH;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty EAST = net.minecraft.world.level.block.state.properties.BlockStateProperties.EAST;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty SOUTH = net.minecraft.world.level.block.state.properties.BlockStateProperties.SOUTH;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty WEST = net.minecraft.world.level.block.state.properties.BlockStateProperties.WEST;
    protected static final float AABB_OFFSET = 1.0F;

    public VineBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.EAST, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.NORTH, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.SOUTH, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.UP, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WEST, false));
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.EAST, net.minecraft.world.level.block.state.properties.BlockStateProperties.SOUTH, net.minecraft.world.level.block.state.properties.BlockStateProperties.NORTH, net.minecraft.world.level.block.state.properties.BlockStateProperties.WEST, net.minecraft.world.level.block.state.properties.BlockStateProperties.UP);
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

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.VineBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.VineBlock.codec");
    }

    protected boolean canBeReplaced(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.item.context.BlockPlaceContext p1) {
        if (horizonOther()) return super.canBeReplaced(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.VineBlock.canBeReplaced");
    }

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.VineBlock.updateShape");
    }

    protected boolean canSurvive(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.LevelReader p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.canSurvive(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.VineBlock.canSurvive");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.VineBlock.getStateForPlacement");
    }

    protected boolean propagatesSkylightDown(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2) {
        return true;
    }

    protected void randomTick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.VineBlock.randomTick");
    }

    public static boolean isAcceptableNeighbour(net.minecraft.world.level.BlockGetter p0, net.minecraft.core.BlockPos p1, net.minecraft.core.Direction p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.VineBlock.isAcceptableNeighbour");
    }

    public static net.minecraft.world.level.block.state.properties.BooleanProperty getPropertyForFace(net.minecraft.core.Direction p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.VineBlock.getPropertyForFace");
    }
}
