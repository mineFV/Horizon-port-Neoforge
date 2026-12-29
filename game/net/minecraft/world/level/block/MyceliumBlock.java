package net.minecraft.world.level.block;

/** The stand-in for the game's MyceliumBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class MyceliumBlock extends net.minecraft.world.level.block.SpreadingSnowyDirtBlock {

    public MyceliumBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.SNOWY, false));
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.MyceliumBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MyceliumBlock.codec");
    }

    public void animateTick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        if (horizonOther()) {
            super.animateTick(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MyceliumBlock.animateTick");
    }
}
