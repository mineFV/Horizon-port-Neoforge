package net.minecraft.world.level.block;

/** The stand-in for the game's CrossCollisionBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public abstract class CrossCollisionBlock extends net.minecraft.world.level.block.Block implements net.minecraft.world.level.block.SimpleWaterloggedBlock {
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty NORTH = net.minecraft.world.level.block.state.properties.BlockStateProperties.NORTH;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty EAST = net.minecraft.world.level.block.state.properties.BlockStateProperties.EAST;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty SOUTH = net.minecraft.world.level.block.state.properties.BlockStateProperties.SOUTH;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty WEST = net.minecraft.world.level.block.state.properties.BlockStateProperties.WEST;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty WATERLOGGED = net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED;
    protected net.minecraft.world.phys.shapes.VoxelShape[] collisionShapeByIndex;
    protected net.minecraft.world.phys.shapes.VoxelShape[] shapeByIndex;

    protected CrossCollisionBlock(float p0, float p1, float p2, float p3, float p4, net.minecraft.world.level.block.state.BlockBehaviour.Properties p5) {
        super(p5);
    }

    protected net.minecraft.world.level.block.state.BlockState rotate(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Rotation p1) {
        return net.minecraft.world.level.block.HorizonTurns.around(p0, p1);
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    protected net.minecraft.world.level.block.state.BlockState mirror(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Mirror p1) {
        return net.minecraft.world.level.block.HorizonTurns.around(p0, p1);
    }

    protected int getAABBIndex(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CrossCollisionBlock.getAABBIndex");
    }

    protected net.minecraft.world.phys.shapes.VoxelShape[] makeShapes(float p0, float p1, float p2, float p3, float p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CrossCollisionBlock.makeShapes");
    }

    protected abstract com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.CrossCollisionBlock> codec();

    protected net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, true);
    }

    protected net.minecraft.world.level.material.FluidState getFluidState(net.minecraft.world.level.block.state.BlockState p0) {
        if (horizonOther()) return super.getFluidState(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CrossCollisionBlock.getFluidState");
    }

    protected boolean isPathfindable(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.pathfinder.PathComputationType p1) {
        return false;
    }

    protected boolean propagatesSkylightDown(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2) {
        return !p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED);
    }
}
