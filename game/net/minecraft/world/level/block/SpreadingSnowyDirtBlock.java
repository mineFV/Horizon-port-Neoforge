package net.minecraft.world.level.block;

/** The stand-in for the game's SpreadingSnowyDirtBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public abstract class SpreadingSnowyDirtBlock extends net.minecraft.world.level.block.SnowyDirtBlock {

    protected SpreadingSnowyDirtBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    protected abstract com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.SpreadingSnowyDirtBlock> codec();

    protected void randomTick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SpreadingSnowyDirtBlock.randomTick");
    }
}
