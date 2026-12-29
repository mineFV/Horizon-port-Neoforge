package net.minecraft.world.level.block;

/** The stand-in for the game's PoweredBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class PoweredBlock extends net.minecraft.world.level.block.Block {

    public PoweredBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.PoweredBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.PoweredBlock.codec");
    }

    protected boolean isSignalSource(net.minecraft.world.level.block.state.BlockState p0) {
        return true;
    }

    protected int getSignal(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.core.Direction p3) {
        return 15;
    }
}
