package net.minecraft.world.level.block;

/** The stand-in for the game's GrowingPlantHeadBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public abstract class GrowingPlantHeadBlock extends net.minecraft.world.level.block.GrowingPlantBlock implements net.minecraft.world.level.block.BonemealableBlock {
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty AGE = net.minecraft.world.level.block.state.properties.BlockStateProperties.AGE_25;
    public static final int MAX_AGE = 25;

    protected GrowingPlantHeadBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0, net.minecraft.core.Direction p1, net.minecraft.world.phys.shapes.VoxelShape p2, boolean p3, double p4) {
        super(p0, p1, p2, p3);
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.AGE_25);
    }

    public boolean isValidBonemealTarget(net.minecraft.world.level.LevelReader p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.GrowingPlantHeadBlock.isValidBonemealTarget");
    }

    public boolean isBonemealSuccess(net.minecraft.world.level.Level p0, net.minecraft.util.RandomSource p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.GrowingPlantHeadBlock.isBonemealSuccess");
    }

    public void performBonemeal(net.minecraft.server.level.ServerLevel p0, net.minecraft.util.RandomSource p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.GrowingPlantHeadBlock.performBonemeal");
    }

    protected abstract com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.GrowingPlantHeadBlock> codec();

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.GrowingPlantHeadBlock.updateShape");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.level.LevelAccessor p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.GrowingPlantHeadBlock.getStateForPlacement");
    }

    public boolean isMaxAge(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.GrowingPlantHeadBlock.isMaxAge");
    }

    public net.minecraft.world.level.block.state.BlockState getMaxAgeState(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.GrowingPlantHeadBlock.getMaxAgeState");
    }

    protected boolean isRandomlyTicking(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.GrowingPlantHeadBlock.isRandomlyTicking");
    }

    protected void randomTick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.GrowingPlantHeadBlock.randomTick");
    }

    protected abstract boolean canGrowInto(net.minecraft.world.level.block.state.BlockState p0);

    protected abstract int getBlocksToGrowWhenBonemealed(net.minecraft.util.RandomSource p0);

    protected net.minecraft.world.level.block.state.BlockState getGrowIntoState(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.util.RandomSource p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.GrowingPlantHeadBlock.getGrowIntoState");
    }

    protected net.minecraft.world.level.block.state.BlockState updateBodyAfterConvertedFromHead(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.state.BlockState p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.GrowingPlantHeadBlock.updateBodyAfterConvertedFromHead");
    }

    protected net.minecraft.world.level.block.GrowingPlantHeadBlock getHeadBlock() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.GrowingPlantHeadBlock.getHeadBlock");
    }
}
