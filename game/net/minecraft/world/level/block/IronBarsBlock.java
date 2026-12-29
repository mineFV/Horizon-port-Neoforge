package net.minecraft.world.level.block;

/** The stand-in for the game's IronBarsBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class IronBarsBlock extends net.minecraft.world.level.block.CrossCollisionBlock {

    public IronBarsBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, p0);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.EAST, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.NORTH, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.SOUTH, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WEST, false));
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.EAST, net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, net.minecraft.world.level.block.state.properties.BlockStateProperties.SOUTH, net.minecraft.world.level.block.state.properties.BlockStateProperties.NORTH, net.minecraft.world.level.block.state.properties.BlockStateProperties.WEST);
    }

    public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.IronBarsBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.IronBarsBlock.codec");
    }

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.IronBarsBlock.updateShape");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.IronBarsBlock.getStateForPlacement");
    }

    protected boolean skipRendering(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.core.Direction p2) {
        if (horizonOther()) return super.skipRendering(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.IronBarsBlock.skipRendering");
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getVisualShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        if (horizonOther()) return super.getVisualShape(p0, p1, p2, p3);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.IronBarsBlock.getVisualShape");
    }

    public boolean attachsTo(net.minecraft.world.level.block.state.BlockState p0, boolean p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.IronBarsBlock.attachsTo");
    }
}
