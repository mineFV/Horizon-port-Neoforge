package net.minecraft.world.level.block;

/** The stand-in for the game's HopperBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class HopperBlock extends net.minecraft.world.level.block.BaseEntityBlock {
    public static final net.minecraft.world.level.block.state.properties.DirectionProperty FACING = net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING_HOPPER;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty ENABLED = net.minecraft.world.level.block.state.properties.BlockStateProperties.ENABLED;

    public HopperBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING_HOPPER, net.minecraft.world.level.block.state.properties.BlockStateProperties.ENABLED);
    }

    protected net.minecraft.world.level.block.state.BlockState rotate(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Rotation p1) {
        return p0.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING_HOPPER, p1.rotate(p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING_HOPPER)));
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    protected net.minecraft.world.level.block.state.BlockState mirror(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Mirror p1) {
        return p0.rotate(p1.getRotation(p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING_HOPPER)));
    }

    public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(net.minecraft.core.BlockPos p0, net.minecraft.world.level.block.state.BlockState p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.HopperBlock.newBlockEntity");
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.HopperBlock> codec() {
        return com.mojang.serialization.HorizonCodecs.gameMap("HopperBlock.codec");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.HopperBlock.getStateForPlacement");
    }

    protected void onPlace(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3, boolean p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.HopperBlock.onPlace");
    }

    protected void entityInside(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.Entity p3) {
        if (horizonOther()) {
            super.entityInside(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.HopperBlock.entityInside");
    }

    public net.minecraft.world.level.block.entity.BlockEntityTicker getTicker(net.minecraft.world.level.Level p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.world.level.block.entity.BlockEntityType p2) {
        if (horizonOther()) return super.getTicker(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.HopperBlock.getTicker");
    }

    protected boolean isPathfindable(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.pathfinder.PathComputationType p1) {
        return false;
    }

    protected void neighborChanged(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.Block p3, net.minecraft.core.BlockPos p4, boolean p5) {
        if (horizonOther()) {
            super.neighborChanged(p0, p1, p2, p3, p4, p5);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.HopperBlock.neighborChanged");
    }

    protected void onRemove(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3, boolean p4) {
        if (horizonOther()) {
            super.onRemove(p0, p1, p2, p3, p4);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.HopperBlock.onRemove");
    }

    protected net.minecraft.world.InteractionResult useWithoutItem(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.player.Player p3, net.minecraft.world.phys.BlockHitResult p4) {
        if (horizonOther()) return super.useWithoutItem(p0, p1, p2, p3, p4);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.HopperBlock.useWithoutItem");
    }

    protected net.minecraft.world.level.block.RenderShape getRenderShape(net.minecraft.world.level.block.state.BlockState p0) {
        return net.minecraft.world.level.block.RenderShape.MODEL;
    }

    protected boolean hasAnalogOutputSignal(net.minecraft.world.level.block.state.BlockState p0) {
        return true;
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getInteractionShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.getInteractionShape(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.HopperBlock.getInteractionShape");
    }

    protected int getAnalogOutputSignal(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.getAnalogOutputSignal(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.HopperBlock.getAnalogOutputSignal");
    }
}
