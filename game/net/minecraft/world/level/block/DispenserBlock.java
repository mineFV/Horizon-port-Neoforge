package net.minecraft.world.level.block;

/**
 * Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run, but its
 * states and how they turn (observed) and the behaviours registered here (an armour piece or an elytra registers
 * ArmorItem's when it is made, observed: GearProbe). The game's own items' behaviours (its bootstrap's) aren't here, so
 * its registry isn't declared: reading it refuses.
 */
public class DispenserBlock extends net.minecraft.world.level.block.BaseEntityBlock {
    public static final net.minecraft.world.level.block.state.properties.DirectionProperty FACING = net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;
    private static final java.util.Map<net.minecraft.world.item.Item, net.minecraft.core.dispenser.DispenseItemBehavior> REGISTERED = new java.util.HashMap<>();
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty TRIGGERED = net.minecraft.world.level.block.state.properties.BlockStateProperties.TRIGGERED;

    public DispenserBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(FACING, net.minecraft.core.Direction.NORTH).setValue(TRIGGERED, false));
    }

    @Override
    public com.mojang.serialization.MapCodec<? extends DispenserBlock> codec() {
        return simpleCodec(DispenserBlock::new);
    }

    // Its states, how it turns, and that a comparator reads it (observed: KindProbe).
    @Override
    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(FACING, TRIGGERED);
    }

    @Override
    protected net.minecraft.world.level.block.state.BlockState rotate(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Rotation p1) {
        return p0.setValue(FACING, p1.rotate(p0.getValue(FACING)));
    }

    @Override
    protected net.minecraft.world.level.block.state.BlockState mirror(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Mirror p1) {
        return p0.rotate(p1.getRotation(p0.getValue(FACING)));
    }

    @Override
    protected net.minecraft.world.level.block.RenderShape getRenderShape(net.minecraft.world.level.block.state.BlockState p0) {
        return net.minecraft.world.level.block.RenderShape.MODEL;
    }

    @Override
    protected boolean hasAnalogOutputSignal(net.minecraft.world.level.block.state.BlockState p0) {
        return true;
    }

    protected void neighborChanged(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.Block p3, net.minecraft.core.BlockPos p4, boolean p5) {
        if (horizonOther()) {
            super.neighborChanged(p0, p1, p2, p3, p4, p5);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DispenserBlock.neighborChanged");
    }
    protected void onRemove(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3, boolean p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DispenserBlock.onRemove");
    }
    public static void registerBehavior(net.minecraft.world.level.ItemLike p0, net.minecraft.core.dispenser.DispenseItemBehavior p1) {
        synchronized (REGISTERED) {
            REGISTERED.put(p0.asItem(), p1);
        }
    }

    public static void registerProjectileBehavior(net.minecraft.world.level.ItemLike item) {
        registerBehavior(item, new net.minecraft.core.dispenser.ProjectileDispenseBehavior(item.asItem()));
    }

    /** Before its mouth (Horizon's dispenser.rs, `dispense_position`; observed: LoadingProbe). */
    public static net.minecraft.core.Position getDispensePosition(net.minecraft.core.dispenser.BlockSource source) {
        return getDispensePosition(source, 0.7, net.minecraft.world.phys.Vec3.ZERO);
    }

    public static net.minecraft.core.Position getDispensePosition(net.minecraft.core.dispenser.BlockSource source, double multiplier, net.minecraft.world.phys.Vec3 offset) {
        net.minecraft.core.Direction facing = source.state().getValue(FACING);
        return source.center().add(multiplier * facing.getStepX() + offset.x(), multiplier * facing.getStepY() + offset.y(), multiplier * facing.getStepZ() + offset.z());
    }

    /** Not the game's API: the items one was registered for, by their ids' order. */
    public static java.util.List<net.minecraft.world.item.Item> horizonRegistered() {
        synchronized (REGISTERED) {
            java.util.List<net.minecraft.world.item.Item> all = new java.util.ArrayList<>(REGISTERED.keySet());
            all.sort(java.util.Comparator.comparing(i -> String.valueOf(i.horizonId())));
            return all;
        }
    }

    /** Not the game's API: the behaviour registered here for an item, null when none was (the game's own aren't here). */
    public static net.minecraft.core.dispenser.DispenseItemBehavior horizonRegistered(net.minecraft.world.item.Item item) {
        synchronized (REGISTERED) {
            return REGISTERED.get(item);
        }
    }
    protected net.minecraft.world.InteractionResult useWithoutItem(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.player.Player p3, net.minecraft.world.phys.BlockHitResult p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DispenserBlock.useWithoutItem");
    }
    public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(net.minecraft.core.BlockPos p0, net.minecraft.world.level.block.state.BlockState p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DispenserBlock.newBlockEntity");
    }

    @Override
    protected void tick(net.minecraft.world.level.block.state.BlockState state, net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos, net.minecraft.util.RandomSource random) {
        throw new UnsupportedOperationException("the tick of a block of the game is the game's own, Horizon's to do (horizon-port-neoforge)");
    }

    /** How one of the game's is placed is the game's own, and Horizon's to do. */
    @Override
    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context) {
        throw new UnsupportedOperationException("how a block of the game is placed is the game's own, Horizon's to do (horizon-port-neoforge)");
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    /** Its own say in the game: Horizon's, for its game's blocks. */
    @Override
    protected int getAnalogOutputSignal(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos) {
        throw new UnsupportedOperationException("what a comparator reads of a block of its kind isn't modelled (horizon-port-neoforge)");
    }
}
