package net.minecraft.world.level.block;

/** The stand-in for the game's GlazedTerracottaBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class GlazedTerracottaBlock extends net.minecraft.world.level.block.HorizontalDirectionalBlock {

    public GlazedTerracottaBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.GlazedTerracottaBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.GlazedTerracottaBlock.codec");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.GlazedTerracottaBlock.getStateForPlacement");
    }
}
