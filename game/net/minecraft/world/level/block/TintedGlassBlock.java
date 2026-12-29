package net.minecraft.world.level.block;

/** The stand-in for the game's TintedGlassBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class TintedGlassBlock extends net.minecraft.world.level.block.TransparentBlock {

    public TintedGlassBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.TintedGlassBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.TintedGlassBlock.codec");
    }

    protected int getLightBlock(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2) {
        return 15;
    }

    protected boolean propagatesSkylightDown(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2) {
        return false;
    }
}
