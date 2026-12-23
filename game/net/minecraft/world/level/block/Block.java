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
        createBlockStateDefinition(builder);
        this.stateDefinition = builder.horizonCreate(BlockState::new);
        registerDefaultState(stateDefinition.any());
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

    /** HorizonGameBlocks': its states, known since it was made. Not the game's API. */
    void horizonRestate(net.minecraft.world.level.block.state.StateDefinition<Block, BlockState> states) {
        horizonUnstated = false;
        stateDefinition = states;
        registerDefaultState(states.any());
    }

    private boolean horizonOther;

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
}
