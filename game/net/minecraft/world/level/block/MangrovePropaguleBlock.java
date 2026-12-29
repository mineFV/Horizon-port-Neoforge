package net.minecraft.world.level.block;

/** The stand-in for the game's MangrovePropaguleBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class MangrovePropaguleBlock extends net.minecraft.world.level.block.SaplingBlock implements net.minecraft.world.level.block.SimpleWaterloggedBlock {
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty AGE = net.minecraft.world.level.block.state.properties.BlockStateProperties.AGE_4;
    public static final int MAX_AGE = 4;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty HANGING = net.minecraft.world.level.block.state.properties.BlockStateProperties.HANGING;

    public MangrovePropaguleBlock(net.minecraft.world.level.block.grower.TreeGrower p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1) {
        super(p0, p1);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HANGING, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, false));
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        super.createBlockStateDefinition(p0);
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, net.minecraft.world.level.block.state.properties.BlockStateProperties.HANGING, net.minecraft.world.level.block.state.properties.BlockStateProperties.AGE_4);
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    public boolean isValidBonemealTarget(net.minecraft.world.level.LevelReader p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MangrovePropaguleBlock.isValidBonemealTarget");
    }

    public boolean isBonemealSuccess(net.minecraft.world.level.Level p0, net.minecraft.util.RandomSource p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MangrovePropaguleBlock.isBonemealSuccess");
    }

    public void performBonemeal(net.minecraft.server.level.ServerLevel p0, net.minecraft.util.RandomSource p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MangrovePropaguleBlock.performBonemeal");
    }

    protected boolean mayPlaceOn(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2) {
        return false;
    }

    public static net.minecraft.world.level.block.state.BlockState createNewHangingPropagule() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MangrovePropaguleBlock.createNewHangingPropagule");
    }

    public static net.minecraft.world.level.block.state.BlockState createNewHangingPropagule(int p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MangrovePropaguleBlock.createNewHangingPropagule");
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.MangrovePropaguleBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MangrovePropaguleBlock.codec");
    }

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MangrovePropaguleBlock.updateShape");
    }

    protected boolean canSurvive(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.LevelReader p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.canSurvive(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MangrovePropaguleBlock.canSurvive");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MangrovePropaguleBlock.getStateForPlacement");
    }

    protected net.minecraft.world.level.material.FluidState getFluidState(net.minecraft.world.level.block.state.BlockState p0) {
        return p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED) ? net.minecraft.world.level.material.Fluids.WATER.getSource(false) : super.getFluidState(p0);
    }

    protected void randomTick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MangrovePropaguleBlock.randomTick");
    }
}
