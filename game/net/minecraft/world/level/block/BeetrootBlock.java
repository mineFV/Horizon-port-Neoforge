package net.minecraft.world.level.block;

/** The stand-in for the game's BeetrootBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class BeetrootBlock extends net.minecraft.world.level.block.CropBlock {
    public static final int MAX_AGE = 3;
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty AGE = net.minecraft.world.level.block.state.properties.BlockStateProperties.AGE_3;

    public BeetrootBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.AGE_3);
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    public int getMaxAge() {
        return 3;
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.BeetrootBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BeetrootBlock.codec");
    }

    protected void randomTick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BeetrootBlock.randomTick");
    }

    protected net.minecraft.world.level.block.state.properties.IntegerProperty getAgeProperty() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BeetrootBlock.getAgeProperty");
    }

    protected int getBonemealAgeIncrease(net.minecraft.world.level.Level p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BeetrootBlock.getBonemealAgeIncrease");
    }

    protected net.minecraft.world.level.ItemLike getBaseSeedId() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BeetrootBlock.getBaseSeedId");
    }
}
