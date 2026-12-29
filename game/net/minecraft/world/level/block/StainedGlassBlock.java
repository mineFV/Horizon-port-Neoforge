package net.minecraft.world.level.block;

/** The stand-in for the game's StainedGlassBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class StainedGlassBlock extends net.minecraft.world.level.block.TransparentBlock implements net.minecraft.world.level.block.BeaconBeamBlock {
    /** What it was made with (observed: KindProbe). */
    private final net.minecraft.world.item.DyeColor getColor;

    public StainedGlassBlock(net.minecraft.world.item.DyeColor p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1) {
        super(p1);
        getColor = p0;
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.StainedGlassBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.StainedGlassBlock.codec");
    }

    public net.minecraft.world.item.DyeColor getColor() {
        return getColor;
    }
}
