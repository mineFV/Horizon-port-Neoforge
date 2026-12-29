package net.minecraft.world.level.block;

/** The stand-in for the game's SnowLayerBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class SnowLayerBlock extends net.minecraft.world.level.block.Block {
    public static final int MAX_HEIGHT = 8;
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty LAYERS = net.minecraft.world.level.block.state.properties.BlockStateProperties.LAYERS;
    public static final int HEIGHT_IMPASSABLE = 5;

    public SnowLayerBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.LAYERS);
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.SnowLayerBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SnowLayerBlock.codec");
    }

    protected boolean canBeReplaced(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.item.context.BlockPlaceContext p1) {
        if (horizonOther()) return super.canBeReplaced(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SnowLayerBlock.canBeReplaced");
    }

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SnowLayerBlock.updateShape");
    }

    protected boolean canSurvive(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.LevelReader p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.canSurvive(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SnowLayerBlock.canSurvive");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SnowLayerBlock.getStateForPlacement");
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, true);
    }

    protected boolean isPathfindable(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.pathfinder.PathComputationType p1) {
        if (horizonOther()) return super.isPathfindable(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SnowLayerBlock.isPathfindable");
    }

    protected boolean useShapeForLightOcclusion(net.minecraft.world.level.block.state.BlockState p0) {
        return true;
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getBlockSupportShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.getBlockSupportShape(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SnowLayerBlock.getBlockSupportShape");
    }

    protected float getShadeBrightness(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SnowLayerBlock.getShadeBrightness");
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getVisualShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        if (horizonOther()) return super.getVisualShape(p0, p1, p2, p3);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SnowLayerBlock.getVisualShape");
    }

    protected void randomTick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SnowLayerBlock.randomTick");
    }
}
