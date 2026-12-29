package net.minecraft.world.level.block;

/** The stand-in for the game's FarmBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class FarmBlock extends net.minecraft.world.level.block.Block {
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty MOISTURE = net.minecraft.world.level.block.state.properties.BlockStateProperties.MOISTURE;
    public static final int MAX_MOISTURE = 7;

    public FarmBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.MOISTURE);
    }

    protected void tick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        if (horizonOther()) {
            super.tick(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FarmBlock.tick");
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.FarmBlock> codec() {
        return com.mojang.serialization.HorizonCodecs.gameMap("FarmBlock.codec");
    }

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FarmBlock.updateShape");
    }

    protected boolean canSurvive(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.LevelReader p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.canSurvive(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FarmBlock.canSurvive");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FarmBlock.getStateForPlacement");
    }

    public void fallOn(net.minecraft.world.level.Level p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.Entity p3, float p4) {
        if (HorizonTouch.theirs(this, p3)) {
            super.fallOn(p0, p1, p2, p3, p4);
            return;
        }
        if (HorizonTouch.treads(p0, p3, p4)) turnToDirt(p3, p1, p0, p2);
        super.fallOn(p0, p1, p2, p3, p4);
    }

    protected boolean isPathfindable(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.pathfinder.PathComputationType p1) {
        return false;
    }

    protected boolean useShapeForLightOcclusion(net.minecraft.world.level.block.state.BlockState p0) {
        return true;
    }

    protected void randomTick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FarmBlock.randomTick");
    }

    public static void turnToDirt(net.minecraft.world.entity.Entity p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.world.level.Level p2, net.minecraft.core.BlockPos p3) {
        net.minecraft.world.level.block.state.BlockState earth = pushEntitiesUp(p1, net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState(), p2, p3);
        p2.setBlock(p3, earth, 3);
        p2.gameEvent(net.minecraft.world.level.gameevent.GameEvent.BLOCK_CHANGE, p3, net.minecraft.world.level.gameevent.GameEvent.Context.of(p0, earth));
    }
}
