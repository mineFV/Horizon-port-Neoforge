package net.minecraft.world.level.block;

/** The stand-in for the game's BuddingAmethystBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class BuddingAmethystBlock extends net.minecraft.world.level.block.AmethystBlock {
    public static final int GROWTH_CHANCE = 5;

    public BuddingAmethystBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.BuddingAmethystBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BuddingAmethystBlock.codec");
    }

    protected void randomTick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BuddingAmethystBlock.randomTick");
    }

    public static boolean canClusterGrowAtState(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BuddingAmethystBlock.canClusterGrowAtState");
    }
}
