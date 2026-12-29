package net.minecraft.world.level.block;

/** The stand-in for the game's TripWireBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class TripWireBlock extends net.minecraft.world.level.block.Block {
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty POWERED = net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty ATTACHED = net.minecraft.world.level.block.state.properties.BlockStateProperties.ATTACHED;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty DISARMED = net.minecraft.world.level.block.state.properties.BlockStateProperties.DISARMED;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty NORTH = net.minecraft.world.level.block.state.properties.BlockStateProperties.NORTH;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty EAST = net.minecraft.world.level.block.state.properties.BlockStateProperties.EAST;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty SOUTH = net.minecraft.world.level.block.state.properties.BlockStateProperties.SOUTH;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty WEST = net.minecraft.world.level.block.state.properties.BlockStateProperties.WEST;

    public TripWireBlock(net.minecraft.world.level.block.Block p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1) {
        super(p1);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.ATTACHED, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.DISARMED, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.EAST, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.NORTH, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.SOUTH, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WEST, false));
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.DISARMED, net.minecraft.world.level.block.state.properties.BlockStateProperties.EAST, net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED, net.minecraft.world.level.block.state.properties.BlockStateProperties.SOUTH, net.minecraft.world.level.block.state.properties.BlockStateProperties.NORTH, net.minecraft.world.level.block.state.properties.BlockStateProperties.ATTACHED, net.minecraft.world.level.block.state.properties.BlockStateProperties.WEST);
    }

    protected net.minecraft.world.level.block.state.BlockState rotate(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Rotation p1) {
        return net.minecraft.world.level.block.HorizonTurns.around(p0, p1);
    }

    protected void tick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        if (horizonOther()) {
            super.tick(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.TripWireBlock.tick");
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    protected net.minecraft.world.level.block.state.BlockState mirror(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Mirror p1) {
        return net.minecraft.world.level.block.HorizonTurns.around(p0, p1);
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.TripWireBlock> codec() {
        return com.mojang.serialization.HorizonCodecs.gameMap("TripWireBlock.codec");
    }

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.TripWireBlock.updateShape");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.TripWireBlock.getStateForPlacement");
    }

    protected void onPlace(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3, boolean p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.TripWireBlock.onPlace");
    }

    protected void entityInside(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.Entity p3) {
        if (horizonOther()) {
            super.entityInside(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.TripWireBlock.entityInside");
    }

    public net.minecraft.world.level.block.state.BlockState playerWillDestroy(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.entity.player.Player p3) {
        if (horizonOther()) return super.playerWillDestroy(p0, p1, p2, p3);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.TripWireBlock.playerWillDestroy");
    }

    protected void onRemove(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3, boolean p4) {
        if (horizonOther()) {
            super.onRemove(p0, p1, p2, p3, p4);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.TripWireBlock.onRemove");
    }

    public boolean shouldConnectTo(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.TripWireBlock.shouldConnectTo");
    }
}
