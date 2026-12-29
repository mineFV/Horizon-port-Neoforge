package net.minecraft.world.level.block;

/** The stand-in for the game's SnifferEggBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class SnifferEggBlock extends net.minecraft.world.level.block.Block {
    public static final int MAX_HATCH_LEVEL = 2;
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty HATCH = net.minecraft.world.level.block.state.properties.BlockStateProperties.HATCH;

    public SnifferEggBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.HATCH);
    }

    public void tick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        if (horizonOther()) {
            super.tick(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SnifferEggBlock.tick");
    }

    public net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.SnifferEggBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SnifferEggBlock.codec");
    }

    public void onPlace(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3, boolean p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SnifferEggBlock.onPlace");
    }

    public boolean isPathfindable(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.pathfinder.PathComputationType p1) {
        return false;
    }

    public int getHatchLevel(net.minecraft.world.level.block.state.BlockState p0) {
        return p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HATCH);
    }

    public static boolean hatchBoost(net.minecraft.world.level.BlockGetter p0, net.minecraft.core.BlockPos p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SnifferEggBlock.hatchBoost");
    }
}
