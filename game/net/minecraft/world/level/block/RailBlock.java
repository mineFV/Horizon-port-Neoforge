package net.minecraft.world.level.block;

/** The stand-in for the game's RailBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class RailBlock extends net.minecraft.world.level.block.BaseRailBlock {
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.world.level.block.state.properties.RailShape> SHAPE = net.minecraft.world.level.block.state.properties.BlockStateProperties.RAIL_SHAPE;

    public RailBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(false, p0);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, false));
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, net.minecraft.world.level.block.state.properties.BlockStateProperties.RAIL_SHAPE);
    }

    protected net.minecraft.world.level.block.state.BlockState rotate(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Rotation p1) {
        if (horizonOther()) return super.rotate(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.RailBlock.rotate");
    }

    protected net.minecraft.world.level.block.state.BlockState mirror(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Mirror p1) {
        if (horizonOther()) return super.mirror(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.RailBlock.mirror");
    }

    protected void updateState(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.Block p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.RailBlock.updateState");
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.RailBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.RailBlock.codec");
    }

    public net.minecraft.world.level.block.state.properties.Property<net.minecraft.world.level.block.state.properties.RailShape> getShapeProperty() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.RailBlock.getShapeProperty");
    }
}
