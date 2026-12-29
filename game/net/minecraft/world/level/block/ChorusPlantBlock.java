package net.minecraft.world.level.block;

/** The stand-in for the game's ChorusPlantBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class ChorusPlantBlock extends net.minecraft.world.level.block.PipeBlock {

    public ChorusPlantBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(0.0F, p0);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.DOWN, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.EAST, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.NORTH, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.SOUTH, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.UP, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WEST, false));
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.EAST, net.minecraft.world.level.block.state.properties.BlockStateProperties.SOUTH, net.minecraft.world.level.block.state.properties.BlockStateProperties.NORTH, net.minecraft.world.level.block.state.properties.BlockStateProperties.WEST, net.minecraft.world.level.block.state.properties.BlockStateProperties.UP, net.minecraft.world.level.block.state.properties.BlockStateProperties.DOWN);
    }

    protected void tick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        if (horizonOther()) {
            super.tick(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ChorusPlantBlock.tick");
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.ChorusPlantBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ChorusPlantBlock.codec");
    }

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ChorusPlantBlock.updateShape");
    }

    protected boolean canSurvive(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.LevelReader p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.canSurvive(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ChorusPlantBlock.canSurvive");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ChorusPlantBlock.getStateForPlacement");
    }

    protected boolean isPathfindable(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.pathfinder.PathComputationType p1) {
        return false;
    }

    public static net.minecraft.world.level.block.state.BlockState getStateWithConnections(net.minecraft.world.level.BlockGetter p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ChorusPlantBlock.getStateWithConnections");
    }
}
