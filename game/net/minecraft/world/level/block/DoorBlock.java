package net.minecraft.world.level.block;

/**
 * The stand-in for the game's DoorBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py); how one opens after Horizon's level/interact.rs and mobs/doors.rs (MIT;
 * compared: probe/BeingMoreProbe): what it does besides refuses.
 */
public class DoorBlock extends net.minecraft.world.level.block.Block {
    public static final net.minecraft.world.level.block.state.properties.DirectionProperty FACING = net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty OPEN = net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN;
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.world.level.block.state.properties.DoorHingeSide> HINGE = net.minecraft.world.level.block.state.properties.BlockStateProperties.DOOR_HINGE;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty POWERED = net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED;
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.world.level.block.state.properties.DoubleBlockHalf> HALF = net.minecraft.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF;
    protected static final float AABB_DOOR_THICKNESS = 3.0F;
    /** What it was made with (observed: KindProbe). */
    private final net.minecraft.world.level.block.state.properties.BlockSetType type;

    public DoorBlock(net.minecraft.world.level.block.state.properties.BlockSetType p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1) {
        super(p1);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED, false));
        type = p0;
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.DOOR_HINGE, net.minecraft.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF, net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED, net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING, net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN);
    }

    public net.minecraft.world.level.block.state.properties.BlockSetType type() {
        return type;
    }

    public boolean isOpen(net.minecraft.world.level.block.state.BlockState p0) {
        return p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN);
    }

    protected net.minecraft.world.level.block.state.BlockState rotate(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Rotation p1) {
        return p0.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING, p1.rotate(p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)));
    }

    protected long getSeed(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.BlockPos p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DoorBlock.getSeed");
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    protected net.minecraft.world.level.block.state.BlockState mirror(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Mirror p1) {
        if (horizonOther()) return super.mirror(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DoorBlock.mirror");
    }

    public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.DoorBlock> codec() {
        return com.mojang.serialization.HorizonCodecs.gameMap("DoorBlock.codec");
    }

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DoorBlock.updateShape");
    }

    protected boolean canSurvive(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.LevelReader p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.canSurvive(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DoorBlock.canSurvive");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DoorBlock.getStateForPlacement");
    }

    public net.minecraft.world.level.block.state.BlockState playerWillDestroy(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.entity.player.Player p3) {
        if (horizonOther()) return super.playerWillDestroy(p0, p1, p2, p3);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DoorBlock.playerWillDestroy");
    }

    public void setPlacedBy(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.entity.LivingEntity p3, net.minecraft.world.item.ItemStack p4) {
        if (horizonOther()) {
            super.setPlacedBy(p0, p1, p2, p3, p4);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DoorBlock.setPlacedBy");
    }

    protected boolean isPathfindable(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.pathfinder.PathComputationType p1) {
        return p1 == net.minecraft.world.level.pathfinder.PathComputationType.LAND ? p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN) : p1 == net.minecraft.world.level.pathfinder.PathComputationType.WATER ? false : p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN);
    }

    protected void neighborChanged(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.Block p3, net.minecraft.core.BlockPos p4, boolean p5) {
        if (horizonOther()) {
            super.neighborChanged(p0, p1, p2, p3, p4, p5);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DoorBlock.neighborChanged");
    }

    protected void onExplosionHit(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.Explosion p3, java.util.function.BiConsumer<net.minecraft.world.item.ItemStack, net.minecraft.core.BlockPos> p4) {
        if (horizonOther()) {
            super.onExplosionHit(p0, p1, p2, p3, p4);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DoorBlock.onExplosionHit");
    }

    protected net.minecraft.world.InteractionResult useWithoutItem(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.player.Player p3, net.minecraft.world.phys.BlockHitResult p4) {
        if (horizonOther()) return super.useWithoutItem(p0, p1, p2, p3, p4);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DoorBlock.useWithoutItem");
    }

    /** Its other half follows as its neighbour does (Horizon's world). */
    public void setOpen(net.minecraft.world.entity.Entity p0, net.minecraft.world.level.Level p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.core.BlockPos p3, boolean p4) {
        if (!p2.is(this) || isOpen(p2) == p4) return;
        p1.setBlock(p3, p2.setValue(OPEN, p4), 10);
        net.minecraft.sounds.SoundEvent sound = p4 ? type.doorOpen() : type.doorClose();
        p1.playSound(p0 instanceof net.minecraft.world.entity.player.Player player ? player : null, p3, sound, net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, p1.getRandom().nextFloat() * 0.1F + 0.9F);
        p1.gameEvent(p0, p4 ? net.minecraft.world.level.gameevent.GameEvent.BLOCK_OPEN : net.minecraft.world.level.gameevent.GameEvent.BLOCK_CLOSE, p3);
    }

    public static boolean isWoodenDoor(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1) {
        return isWoodenDoor(p0.getBlockState(p1));
    }

    /** One a hand opens. */
    public static boolean isWoodenDoor(net.minecraft.world.level.block.state.BlockState p0) {
        return p0.getBlock() instanceof DoorBlock door && door.type().canOpenByHand();
    }
}
