package net.minecraft.world.level.block;

/** The stand-in for the game's TorchBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class TorchBlock extends net.minecraft.world.level.block.BaseTorchBlock {
    protected net.minecraft.core.particles.SimpleParticleType flameParticle;

    public TorchBlock(net.minecraft.core.particles.SimpleParticleType p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1) {
        super(p1);
        flameParticle = p0;
    }

    public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.TorchBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.TorchBlock.codec");
    }

    public void animateTick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        if (horizonOther()) {
            super.animateTick(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.TorchBlock.animateTick");
    }
}
