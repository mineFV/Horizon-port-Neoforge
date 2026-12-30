package net.minecraft.world.level.block;

import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.extensions.IBlockExtension;

/** The stand-in for the game's Block: its default state (one, as a block without properties has). */
public class Block extends BlockBehaviour implements ItemLike, IBlockExtension {
    /** The states' numbers: there, not modelled (each question refuses: IdMapper). */
    public static final net.minecraft.core.IdMapper<BlockState> BLOCK_STATE_REGISTRY = new net.minecraft.core.IdMapper<>();
    /** Its states: those of the properties it adds (createBlockStateDefinition), one when it adds none. */
    protected net.minecraft.world.level.block.state.StateDefinition<Block, BlockState> stateDefinition;
    private BlockState defaultState;
    private net.minecraft.resources.ResourceLocation horizonId;

    public Block(BlockBehaviour.Properties properties) {
        super(properties);
        net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> builder = new net.minecraft.world.level.block.state.StateDefinition.Builder<>(this);
        // One of the game's own (HorizonBlockKinds) has the states Horizon says, not those its class would give a mod's.
        if (horizonOther) HorizonGameBlocks.add(builder);
        else createBlockStateDefinition(builder);
        this.stateDefinition = builder.horizonCreate(BlockState::new);
        registerDefaultState(stateDefinition.any());
    }

    // ---- what is on it, falls on it or goes over it: nothing, unless its class says; what one of the game's does is Horizon's own, of the entities it knows

    public void stepOn(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, BlockState state, net.minecraft.world.entity.Entity entity) {}

    /** Hurt by its fall, as far as its kind is (Entity.causeFallDamage). */
    public void fallOn(net.minecraft.world.level.Level level, BlockState state, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.Entity entity, float fallDistance) {
        entity.causeFallDamage(fallDistance, 1.0F, entity.damageSources().fall());
    }

    /** What stands where a block grows goes up with it (Horizon's game/piston_push.rs, MIT; compared: probe/BeingMoreProbe). */
    public static BlockState pushEntitiesUp(BlockState oldState, BlockState newState, net.minecraft.world.level.LevelAccessor level, net.minecraft.core.BlockPos pos) {
        net.minecraft.world.phys.shapes.VoxelShape more = net.minecraft.world.phys.shapes.Shapes.joinUnoptimized(oldState.getCollisionShape(level, pos), newState.getCollisionShape(level, pos),
                net.minecraft.world.phys.shapes.BooleanOp.ONLY_SECOND).move(pos.getX(), pos.getY(), pos.getZ());
        if (more.isEmpty()) return newState;
        for (net.minecraft.world.entity.Entity entity : level.getEntities(null, more.bounds())) {
            double up = net.minecraft.world.phys.shapes.Shapes.collide(net.minecraft.core.Direction.Axis.Y, entity.getBoundingBox().move(0.0, 1.0, 0.0), java.util.List.of(more), -1.0);
            entity.teleportRelative(0.0, 1.0 + up, 0.0);
        }
        return newState;
    }

    public void updateEntityAfterFallOn(net.minecraft.world.level.BlockGetter level, net.minecraft.world.entity.Entity entity) {
        entity.setDeltaMovement(entity.getDeltaMovement().multiply(1.0, 0.0, 1.0));
    }

    public float getFriction() {
        return horizonOther ? HorizonGameBlocks.walked(this)[0] : properties.horizonFriction();
    }

    public float getSpeedFactor() {
        return horizonOther ? HorizonGameBlocks.walked(this)[1] : properties.horizonSpeedFactor();
    }

    public float getJumpFactor() {
        return horizonOther ? HorizonGameBlocks.walked(this)[2] : properties.horizonJumpFactor();
    }

    @Override
    protected com.mojang.serialization.MapCodec<? extends Block> codec() {
        return simpleCodec(Block::new);
    }

    /** The properties its states have: none here, a mod's block adds its own. */
    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> builder) {}

    /** Its item (Item.byBlock), else air. */
    @Override
    public net.minecraft.world.item.Item asItem() {
        return net.minecraft.world.item.Item.byBlock(this);
    }

    /** Observed (probe/ShapeProbe.java): Shapes.box in sixteenths of a block. */
    public static net.minecraft.world.phys.shapes.VoxelShape box(double x1, double y1, double z1, double x2, double y2, double z2) {
        return net.minecraft.world.phys.shapes.Shapes.box(x1 / 16.0, y1 / 16.0, z1 / 16.0, x2 / 16.0, y2 / 16.0, z2 / 16.0);
    }

    /** Observed (probe/BlockItemProbe.java, clones): a new stack of its item, one of it (empty for air). */
    public net.minecraft.world.item.ItemStack getCloneItemStack(net.minecraft.world.level.LevelReader level, net.minecraft.core.BlockPos pos, BlockState state) {
        return new net.minecraft.world.item.ItemStack(this);
    }

    /** Observed: a BlockItem's block, else air. */
    public static Block byItem(net.minecraft.world.item.Item item) {
        return item instanceof net.minecraft.world.item.BlockItem blockItem ? blockItem.getBlock() : net.neoforged.neoforge.registries.HorizonRegistries.block("minecraft:air");
    }

    /** Observed (essais' explore CounterGoings, probe/RemovalProbe.java): once its block entity has the stack's components; the game's own does nothing one can see. */
    public void setPlacedBy(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, BlockState state, net.minecraft.world.entity.LivingEntity placer, net.minecraft.world.item.ItemStack stack) {}

    protected final void registerDefaultState(BlockState state) {
        this.defaultState = state;
    }

    public final BlockState defaultBlockState() {
        if (horizonUnstated) HorizonGameBlocks.restate(this);
        return defaultState;
    }

    public net.minecraft.world.level.block.state.StateDefinition<Block, BlockState> getStateDefinition() {
        if (horizonUnstated) HorizonGameBlocks.restate(this);
        return stateDefinition;
    }

    /** HorizonWorld's: the id this block was registered under. Not the game's API. */
    private net.minecraft.core.Holder.Reference<Block> holder;

    /** Its holder: one for each block, its key the block registry's and its id. */
    public net.minecraft.core.Holder.Reference<Block> builtInRegistryHolder() {
        if (holder == null) holder = new net.minecraft.core.Holder.Reference<>(horizonKey(), this);
        return holder;
    }

    private String descriptionId;

    /** Those a fence, a wall or a pane doesn't join though a face of theirs is full (observed on each of the game's, essais' explore Exceptions, and on some of the probe's: BlockItemProbe). */
    public static boolean isExceptionForConnection(BlockState state) {
        return state.getBlock() instanceof LeavesBlock || state.getBlock().horizonOther() && state.is(net.minecraft.tags.BlockTags.LEAVES) || state.is(Blocks.BARRIER) || state.is(Blocks.CARVED_PUMPKIN)
                || state.is(Blocks.JACK_O_LANTERN) || state.is(Blocks.MELON) || state.is(Blocks.PUMPKIN) || state.is(net.minecraft.tags.BlockTags.SHULKER_BOXES);
    }

    /** Whether a shape fills that side of its place. */
    public static boolean isFaceFull(net.minecraft.world.phys.shapes.VoxelShape shape, net.minecraft.core.Direction face) {
        return isShapeFullBlock(shape.getFaceShape(face));
    }

    /** Whether a shape is a whole block's (observed: VirtualsProbe). */
    public static boolean isShapeFullBlock(net.minecraft.world.phys.shapes.VoxelShape shape) {
        return !net.minecraft.world.phys.shapes.Shapes.joinIsNotEmpty(net.minecraft.world.phys.shapes.Shapes.block(), shape, net.minecraft.world.phys.shapes.BooleanOp.NOT_SAME);
    }

    /** Its own lines in its item's tooltip: a plain one adds none (observed: VirtualsProbe); one of the game's that does is Horizon's, so asking it refuses. */
    public void appendHoverText(net.minecraft.world.item.ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, java.util.List<net.minecraft.network.chat.Component> tooltip,
            net.minecraft.world.item.TooltipFlag flag) {
        net.minecraft.world.item.HorizonOwnItems.blockTooltip(horizonId());
    }

    /** Observed: "block." then its id, its path's slashes as dots. */
    public String getDescriptionId() {
        if (descriptionId == null) descriptionId = "block." + horizonId.getNamespace() + "." + horizonId.getPath().replace('/', '.');
        return descriptionId;
    }

    public net.minecraft.network.chat.MutableComponent getName() {
        return net.minecraft.network.chat.Component.translatable(getDescriptionId());
    }

    public net.minecraft.resources.ResourceLocation horizonId() {
        return horizonId;
    }

    /**
     * Observed in a NeoForge server (`dump`'s exporter, `texts`): "Block{" and its id "}". Its id is the one it was
     * registered under, which HorizonRegistries gives it when it is made.
     */
    @Override
    public String toString() {
        return "Block{" + horizonId + "}";
    }

    /** HorizonGameBlocks': whether it was made while no world answered, its states not known yet. Not the game's API. */
    boolean horizonUnstated;
    /** What its states were made of, as Horizon says them (HorizonGameBlocks.settle). */
    String horizonStated;

    /** HorizonGameBlocks': its states, known since it was made. Not the game's API. */
    void horizonRestate(net.minecraft.world.level.block.state.StateDefinition<Block, BlockState> states) {
        horizonUnstated = false;
        stateDefinition = states;
        registerDefaultState(states.any());
    }

    private boolean horizonOther = net.neoforged.neoforge.registries.HorizonRegistries.horizonMaking();

    /** HorizonRegistries': this block only stands for one of the game's or another mod's, whose properties aren't known. Not the game's API. */
    public void horizonOther(boolean other) {
        this.horizonOther = other;
    }

    public boolean horizonOther() {
        return horizonOther;
    }

    private Boolean horizonBlockEntity;

    /**
     * Whether this block, one of the game's or another mod's (horizonOther), has a block entity, as Horizon's world says
     * (HorizonWorld.hasBlockEntity: Horizon's has_block_entity, for its first state; the block entity type is the one
     * "a block of this state carries", in Horizon's documentation). Asked once: the game's blocks don't change while
     * it runs. Not the game's API.
     */
    public synchronized boolean horizonHasBlockEntity() {
        if (horizonBlockEntity == null) horizonBlockEntity = net.minecraft.world.level.HorizonWorld.hasBlockEntity(horizonId);
        return horizonBlockEntity;
    }

    /** HorizonRegistries': the id this block was registered under. Not the game's API. */
    public void horizonRegistered(net.minecraft.resources.ResourceLocation id) {
        this.horizonId = id;
        // One asked for its holder before it is registered (a mod's, as it is made) has it bound now, as the game binds it.
        if (holder != null) holder.horizonBind(horizonKey());
    }

    private net.minecraft.resources.ResourceKey<Block> horizonKey() {
        return horizonId == null ? null : net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, horizonId);
    }

    // ---- its states' numbers, and what it drops ----

    /** The states given numbers here, in the order they were asked: the game's own number them all, by the registry's order, which only the game sees. */
    private static final java.util.List<net.minecraft.world.level.block.state.BlockState> NUMBERED = new java.util.ArrayList<>();
    private static final java.util.Map<net.minecraft.world.level.block.state.BlockState, Integer> NUMBERS = new java.util.HashMap<>();

    /** A state's number, for a level's event about it and back (stateById): 0 is air's, and no state's (observed); another's isn't the game's own. */
    public static int getId(net.minecraft.world.level.block.state.BlockState state) {
        if (state == null || net.minecraft.world.level.block.HorizonGameBlocks.text(state).equals("minecraft:air")) return 0;
        synchronized (NUMBERED) {
            Integer number = NUMBERS.get(state);
            if (number == null) {
                NUMBERED.add(state);
                NUMBERS.put(state, number = NUMBERED.size());
            }
            return number;
        }
    }

    /** Observed: air for a number no state has. */
    public static net.minecraft.world.level.block.state.BlockState stateById(int id) {
        synchronized (NUMBERED) {
            return id > 0 && id <= NUMBERED.size() ? NUMBERED.get(id - 1) : net.neoforged.neoforge.registries.HorizonRegistries.block("minecraft:air").defaultBlockState();
        }
    }

    public static java.util.List<net.minecraft.world.item.ItemStack> getDrops(net.minecraft.world.level.block.state.BlockState state, net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos,
            net.minecraft.world.level.block.entity.BlockEntity blockEntity) {
        return getDrops(state, level, pos, blockEntity, null, net.minecraft.world.item.ItemStack.EMPTY);
    }

    /**
     * What that block there drops, broken with `tool` by `entity`: Horizon's roll of its loot table (HorizonWorld.drops), for the state that
     * is there: another's isn't modelled. One of the mod's with a block entity takes of it what its table copies.
     */
    public static java.util.List<net.minecraft.world.item.ItemStack> getDrops(net.minecraft.world.level.block.state.BlockState state, net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos,
            net.minecraft.world.level.block.entity.BlockEntity blockEntity, net.minecraft.world.entity.Entity entity, net.minecraft.world.item.ItemStack tool) {
        if (level.getBlockState(pos) != state) throw new UnsupportedOperationException("the drops of " + state + ", which isn't at " + pos + ", aren't modelled (horizon-port-neoforge)");
        java.util.List<net.minecraft.world.item.ItemStack> drops = net.minecraft.world.level.HorizonWorld.drops(level, pos, tool, entity);
        if (blockEntity != null && !state.getBlock().horizonOther()) net.minecraft.world.level.block.entity.HorizonBridge.takes(level, pos, state, blockEntity, drops);
        return drops;
    }

    /** Observed (essais' explore Pops): a stack out of a block's middle, or out of a face, where the rule lets blocks drop. */
    public static void popResource(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.item.ItemStack stack) {
        double half = net.minecraft.world.entity.EntityType.ITEM.getHeight() / 2.0;
        double x = pos.getX() + 0.5 + aside(level, 0.25), y = pos.getY() + 0.5 + aside(level, 0.25) - half, z = pos.getZ() + 0.5 + aside(level, 0.25);
        popped(level, stack, () -> new net.minecraft.world.entity.item.ItemEntity(level, x, y, z, stack));
    }

    public static void popResourceFromFace(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction direction, net.minecraft.world.item.ItemStack stack) {
        int i = direction.getStepX(), j = direction.getStepY(), k = direction.getStepZ();
        double wide = net.minecraft.world.entity.EntityType.ITEM.getWidth() / 2.0, high = net.minecraft.world.entity.EntityType.ITEM.getHeight() / 2.0;
        double x = pos.getX() + 0.5 + (i == 0 ? aside(level, 0.25) : i * (0.5 + wide)), y = pos.getY() + 0.5 + (j == 0 ? aside(level, 0.25) : j * (0.5 + high)) - high,
                z = pos.getZ() + 0.5 + (k == 0 ? aside(level, 0.25) : k * (0.5 + wide));
        double dx = i == 0 ? aside(level, 0.1) : i * 0.1, dy = j == 0 ? level.random.nextDouble() * 0.1 : j * 0.1 + 0.1, dz = k == 0 ? aside(level, 0.1) : k * 0.1;
        popped(level, stack, () -> new net.minecraft.world.entity.item.ItemEntity(level, x, y, z, stack, dx, dy, dz));
    }

    private static double aside(net.minecraft.world.level.Level level, double most) {
        return level.random.nextDouble() * 2 * most - most;
    }

    private static void popped(net.minecraft.world.level.Level level, net.minecraft.world.item.ItemStack stack, java.util.function.Supplier<net.minecraft.world.entity.item.ItemEntity> item) {
        if (stack.isEmpty() || !level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOBLOCKDROPS)) return;
        net.minecraft.world.entity.item.ItemEntity popped = item.get();
        popped.setDefaultPickUpDelay();
        level.addFreshEntity(popped);
    }

    // ---- placed, broken, blown up: what a block does when it says nothing of its own (observed: probe/PlacingProbe) ----

    /** Its default state. */
    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context) {
        return defaultBlockState();
    }

    /** What a client draws beside it: nothing. */
    public void animateTick(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.util.RandomSource random) {}

    /** Its properties'. */
    public float getExplosionResistance() {
        if (horizonOther() || horizonCopies()) {
            String[] said = HorizonGameBlocks.said(defaultBlockState());
            if (said == null) throw new UnsupportedOperationException("the explosion resistance of " + this + " isn't known where no world answers (horizon-port-neoforge)");
            return Float.intBitsToFloat(Integer.parseInt(said[3]));
        }
        return horizonResistance();
    }

    /** A player is about to break it: what that shows and tells is Horizon's, as it breaks (IBlockExtension.onDestroyedByPlayer). */
    public net.minecraft.world.level.block.state.BlockState playerWillDestroy(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.entity.player.Player player) {
        return state;
    }

    /** A player broke it: its drops, their statistics and their hunger were Horizon's, as it broke. */
    public void playerDestroy(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.block.entity.BlockEntity blockEntity, net.minecraft.world.item.ItemStack tool) {}

    /** It is gone, whoever broke it: nothing more. */
    public void destroy(net.minecraft.world.level.LevelAccessor level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {}

    /** The state once each of the six beside it was looked at, in their order west, east, north, south, down, up (observed). */
    public static net.minecraft.world.level.block.state.BlockState updateFromNeighbourShapes(net.minecraft.world.level.block.state.BlockState currentState, net.minecraft.world.level.LevelAccessor level, net.minecraft.core.BlockPos pos) {
        net.minecraft.world.level.block.state.BlockState state = currentState;
        net.minecraft.core.BlockPos.MutableBlockPos at = new net.minecraft.core.BlockPos.MutableBlockPos();
        for (net.minecraft.core.Direction side : new net.minecraft.core.Direction[] {net.minecraft.core.Direction.WEST, net.minecraft.core.Direction.EAST, net.minecraft.core.Direction.NORTH, net.minecraft.core.Direction.SOUTH, net.minecraft.core.Direction.DOWN, net.minecraft.core.Direction.UP}) {
            at.setWithOffset(pos, side);
            state = state.updateShape(side, level.getBlockState(at), level, pos, at);
        }
        return state;
    }
}
