package net.minecraft.world.level.block;

/** The stand-in for the game's TrapDoorBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class TrapDoorBlock extends net.minecraft.world.level.block.HorizontalDirectionalBlock implements net.minecraft.world.level.block.SimpleWaterloggedBlock {
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty OPEN = net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN;
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.world.level.block.state.properties.Half> HALF = net.minecraft.world.level.block.state.properties.BlockStateProperties.HALF;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty POWERED = net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty WATERLOGGED = net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED;
    protected static final int AABB_THICKNESS = 3;
    /** What it was made with (observed: KindProbe). */
    private final net.minecraft.world.level.block.state.properties.BlockSetType getType;

    public TrapDoorBlock(net.minecraft.world.level.block.state.properties.BlockSetType p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1) {
        super(p1);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HALF, net.minecraft.world.level.block.state.properties.Half.BOTTOM).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, false));
        getType = p0;
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.HALF, net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED, net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING, net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN);
    }

    protected net.minecraft.world.level.block.state.properties.BlockSetType getType() {
        return getType;
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.TrapDoorBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.TrapDoorBlock.codec");
    }

    protected void playSound(net.minecraft.world.entity.player.Player p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, boolean p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.TrapDoorBlock.playSound");
    }

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.TrapDoorBlock.updateShape");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.TrapDoorBlock.getStateForPlacement");
    }

    protected net.minecraft.world.level.material.FluidState getFluidState(net.minecraft.world.level.block.state.BlockState p0) {
        return p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED) ? net.minecraft.world.level.material.Fluids.WATER.getSource(false) : super.getFluidState(p0);
    }

    public boolean isLadder(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.LevelReader p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.LivingEntity p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.TrapDoorBlock.isLadder");
    }

    protected boolean isPathfindable(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.pathfinder.PathComputationType p1) {
        return p1 == net.minecraft.world.level.pathfinder.PathComputationType.LAND ? p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN) : p1 == net.minecraft.world.level.pathfinder.PathComputationType.WATER ? p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED) : p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN);
    }

    protected void neighborChanged(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.Block p3, net.minecraft.core.BlockPos p4, boolean p5) {
        if (horizonOther()) {
            super.neighborChanged(p0, p1, p2, p3, p4, p5);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.TrapDoorBlock.neighborChanged");
    }

    protected void onExplosionHit(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.Explosion p3, java.util.function.BiConsumer<net.minecraft.world.item.ItemStack, net.minecraft.core.BlockPos> p4) {
        if (horizonOther()) {
            super.onExplosionHit(p0, p1, p2, p3, p4);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.TrapDoorBlock.onExplosionHit");
    }

    protected net.minecraft.world.InteractionResult useWithoutItem(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.player.Player p3, net.minecraft.world.phys.BlockHitResult p4) {
        if (horizonOther()) return super.useWithoutItem(p0, p1, p2, p3, p4);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.TrapDoorBlock.useWithoutItem");
    }
}
