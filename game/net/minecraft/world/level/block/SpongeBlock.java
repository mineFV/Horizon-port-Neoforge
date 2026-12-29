package net.minecraft.world.level.block;

/** The stand-in for the game's SpongeBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class SpongeBlock extends net.minecraft.world.level.block.Block {
    public static final int MAX_DEPTH = 6;
    public static final int MAX_COUNT = 64;

    public SpongeBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    protected void tryAbsorbWater(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SpongeBlock.tryAbsorbWater");
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.SpongeBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SpongeBlock.codec");
    }

    protected void onPlace(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3, boolean p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SpongeBlock.onPlace");
    }

    protected void neighborChanged(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.Block p3, net.minecraft.core.BlockPos p4, boolean p5) {
        if (horizonOther()) {
            super.neighborChanged(p0, p1, p2, p3, p4, p5);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SpongeBlock.neighborChanged");
    }
}
