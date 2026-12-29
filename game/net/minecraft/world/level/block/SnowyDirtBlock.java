package net.minecraft.world.level.block;

/** The stand-in for the game's SnowyDirtBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class SnowyDirtBlock extends net.minecraft.world.level.block.Block {
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty SNOWY = net.minecraft.world.level.block.state.properties.BlockStateProperties.SNOWY;

    public SnowyDirtBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.SNOWY, false));
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.SNOWY);
    }

    protected com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.SnowyDirtBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SnowyDirtBlock.codec");
    }

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SnowyDirtBlock.updateShape");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SnowyDirtBlock.getStateForPlacement");
    }
}
