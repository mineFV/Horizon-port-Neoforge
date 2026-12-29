package net.minecraft.world.level.block;

/** The stand-in for the game's StainedGlassPaneBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class StainedGlassPaneBlock extends net.minecraft.world.level.block.IronBarsBlock implements net.minecraft.world.level.block.BeaconBeamBlock {
    /** What it was made with (observed: KindProbe). */
    private final net.minecraft.world.item.DyeColor getColor;

    public StainedGlassPaneBlock(net.minecraft.world.item.DyeColor p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1) {
        super(p1);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.EAST, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.NORTH, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.SOUTH, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WEST, false));
        getColor = p0;
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.StainedGlassPaneBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.StainedGlassPaneBlock.codec");
    }

    public net.minecraft.world.item.DyeColor getColor() {
        return getColor;
    }
}
