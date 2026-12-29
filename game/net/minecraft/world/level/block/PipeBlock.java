package net.minecraft.world.level.block;

/** The stand-in for the game's PipeBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public abstract class PipeBlock extends net.minecraft.world.level.block.Block {
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty NORTH = net.minecraft.world.level.block.state.properties.BlockStateProperties.NORTH;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty EAST = net.minecraft.world.level.block.state.properties.BlockStateProperties.EAST;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty SOUTH = net.minecraft.world.level.block.state.properties.BlockStateProperties.SOUTH;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty WEST = net.minecraft.world.level.block.state.properties.BlockStateProperties.WEST;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty UP = net.minecraft.world.level.block.state.properties.BlockStateProperties.UP;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty DOWN = net.minecraft.world.level.block.state.properties.BlockStateProperties.DOWN;
    protected net.minecraft.world.phys.shapes.VoxelShape[] shapeByIndex;

    public PipeBlock(float p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1) {
        super(p1);
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    protected int getAABBIndex(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.PipeBlock.getAABBIndex");
    }

    protected abstract com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.PipeBlock> codec();

    protected boolean propagatesSkylightDown(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2) {
        return false;
    }
}
