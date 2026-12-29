package net.minecraft.world.level.block;

/** The stand-in for the game's ColoredFallingBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class ColoredFallingBlock extends net.minecraft.world.level.block.FallingBlock {

    public ColoredFallingBlock(net.minecraft.util.ColorRGBA p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1) {
        super(p1);
    }

    public int getDustColor(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ColoredFallingBlock.getDustColor");
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.ColoredFallingBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ColoredFallingBlock.codec");
    }
}
