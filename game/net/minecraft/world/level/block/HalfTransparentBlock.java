package net.minecraft.world.level.block;

/** The stand-in for the game's HalfTransparentBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class HalfTransparentBlock extends net.minecraft.world.level.block.Block {

    public HalfTransparentBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    protected com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.HalfTransparentBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.HalfTransparentBlock.codec");
    }

    protected boolean skipRendering(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.core.Direction p2) {
        if (horizonOther()) return super.skipRendering(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.HalfTransparentBlock.skipRendering");
    }
}
