package net.minecraft.world.level.block;

/** The stand-in for the game's CoralBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class CoralBlock extends net.minecraft.world.level.block.Block {

    public CoralBlock(net.minecraft.world.level.block.Block p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1) {
        super(p1);
    }

    protected void tick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        if (horizonOther()) {
            super.tick(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CoralBlock.tick");
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.CoralBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CoralBlock.codec");
    }

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CoralBlock.updateShape");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CoralBlock.getStateForPlacement");
    }

    protected boolean scanForWater(net.minecraft.world.level.BlockGetter p0, net.minecraft.core.BlockPos p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CoralBlock.scanForWater");
    }
}
