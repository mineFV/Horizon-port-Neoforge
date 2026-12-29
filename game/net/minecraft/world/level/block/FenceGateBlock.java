package net.minecraft.world.level.block;

/** The stand-in for the game's FenceGateBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class FenceGateBlock extends net.minecraft.world.level.block.HorizontalDirectionalBlock {
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty OPEN = net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty POWERED = net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty IN_WALL = net.minecraft.world.level.block.state.properties.BlockStateProperties.IN_WALL;
    public net.minecraft.sounds.SoundEvent openSound;
    public net.minecraft.sounds.SoundEvent closeSound;

    public FenceGateBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0, net.minecraft.sounds.SoundEvent p1, net.minecraft.sounds.SoundEvent p2) {
        super(p0);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.IN_WALL, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED, false));
    }

    public FenceGateBlock(net.minecraft.world.level.block.state.properties.WoodType p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1) {
        super(p1);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.IN_WALL, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED, false));
    }

    public FenceGateBlock(java.util.Optional<net.minecraft.world.level.block.state.properties.WoodType> p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1, java.util.Optional<net.minecraft.sounds.SoundEvent> p2, java.util.Optional<net.minecraft.sounds.SoundEvent> p3) {
        super(p1);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.IN_WALL, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED, false));
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.IN_WALL, net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED, net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING, net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN);
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.FenceGateBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FenceGateBlock.codec");
    }

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FenceGateBlock.updateShape");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FenceGateBlock.getStateForPlacement");
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, true);
    }

    protected boolean isPathfindable(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.pathfinder.PathComputationType p1) {
        return p1 == net.minecraft.world.level.pathfinder.PathComputationType.LAND ? p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN) : p1 == net.minecraft.world.level.pathfinder.PathComputationType.WATER ? false : p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN);
    }

    protected void neighborChanged(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.Block p3, net.minecraft.core.BlockPos p4, boolean p5) {
        if (horizonOther()) {
            super.neighborChanged(p0, p1, p2, p3, p4, p5);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FenceGateBlock.neighborChanged");
    }

    protected void onExplosionHit(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.Explosion p3, java.util.function.BiConsumer<net.minecraft.world.item.ItemStack, net.minecraft.core.BlockPos> p4) {
        if (horizonOther()) {
            super.onExplosionHit(p0, p1, p2, p3, p4);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FenceGateBlock.onExplosionHit");
    }

    protected net.minecraft.world.InteractionResult useWithoutItem(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.player.Player p3, net.minecraft.world.phys.BlockHitResult p4) {
        if (horizonOther()) return super.useWithoutItem(p0, p1, p2, p3, p4);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FenceGateBlock.useWithoutItem");
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getOcclusionShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.getOcclusionShape(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FenceGateBlock.getOcclusionShape");
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getBlockSupportShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.getBlockSupportShape(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FenceGateBlock.getBlockSupportShape");
    }

    public static boolean connectsToDirection(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FenceGateBlock.connectsToDirection");
    }
}
