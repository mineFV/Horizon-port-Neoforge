package net.minecraft.world.level.block;

/** The stand-in for the game's CherryLeavesBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class CherryLeavesBlock extends net.minecraft.world.level.block.LeavesBlock {

    public CherryLeavesBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.DISTANCE, 7).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.PERSISTENT, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, false));
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.CherryLeavesBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CherryLeavesBlock.codec");
    }

    public void animateTick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        if (horizonOther()) {
            super.animateTick(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CherryLeavesBlock.animateTick");
    }
}
