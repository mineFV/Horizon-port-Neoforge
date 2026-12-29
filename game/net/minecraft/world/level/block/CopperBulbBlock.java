package net.minecraft.world.level.block;

/** The stand-in for the game's CopperBulbBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class CopperBulbBlock extends net.minecraft.world.level.block.Block {
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty POWERED = net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty LIT = net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;

    public CopperBulbBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED, false));
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED, net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT);
    }

    protected com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.CopperBulbBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CopperBulbBlock.codec");
    }

    protected void onPlace(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3, boolean p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CopperBulbBlock.onPlace");
    }

    protected void neighborChanged(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.Block p3, net.minecraft.core.BlockPos p4, boolean p5) {
        if (horizonOther()) {
            super.neighborChanged(p0, p1, p2, p3, p4, p5);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CopperBulbBlock.neighborChanged");
    }

    protected boolean hasAnalogOutputSignal(net.minecraft.world.level.block.state.BlockState p0) {
        return true;
    }

    protected int getAnalogOutputSignal(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.getAnalogOutputSignal(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CopperBulbBlock.getAnalogOutputSignal");
    }

    public void checkAndFlip(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CopperBulbBlock.checkAndFlip");
    }
}
