package net.minecraft.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.ByteArrayTag;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CollectionTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.HorizonRegistries;

/**
 * Not the game's: what Horizon's hook points call, translated with the mod (horizon-port-neoforge's bridge, CLAUDE.md
 * "Step (d)", decision 4). A block entity is made, given its level and ticked as the game does it: the block's own
 * newBlockEntity, its getTicker once, then that ticker each tick (Level.tickBlockEntities). Its saved compound goes
 * between Horizon's NBT and the mod's CompoundTag through the tag functions below, which Rust calls one value at a
 * time (no method here is overloaded: each has one name in the translation).
 */
public final class HorizonBridge {
    /** The level a server's block entities tick in: one, a server's (isClientSide false). */
    private static final ServerLevel LEVEL = new ServerLevel();
    /** What a block entity's load and save are given: nothing of it is read by the stand-ins. */
    static final HolderLookup.Provider REGISTRIES = new HorizonLookup();

    private HorizonBridge() {}

    /** The mod's event bus, which its constructor is given: registering on it has nothing to do here (DeferredRegister). */
    public static net.neoforged.bus.api.IEventBus bus() {
        return new net.neoforged.bus.api.HorizonEventBus();
    }

    /** The mod's container, from its neoforge.mods.toml, which its constructor may be given with its bus. */
    public static net.neoforged.fml.ModContainer container(String modId, String version, String displayName, net.neoforged.bus.api.IEventBus bus) {
        return new net.neoforged.fml.HorizonModContainer(modId, version, displayName, bus);
    }

    /** The game's ids of a registry ("item", "fluid"), comma-separated, given before the mod loads (HorizonRegistries.known). */
    public static void known(String registry, String ids) {
        HorizonRegistries.known(registry, ids);
    }

    /**
     * Registers the mod's @EventBusSubscriber classes, as FML does once the mod's constructor has run
     * (HorizonSubscribers: one that can't be is said, the others are), then fires on the mod's bus what NeoForge fires
     * then, in its order (the trace of Mekanism's loading in NeoForge, essais/mekanism/trace-v98): NewRegistryEvent, a RegisterEvent for each registry of the model (the
     * mod's DeferredRegisters register without it: HorizonRegistries; its own listeners run, Mekanism's attaching its
     * items' containers), its configs' loading (ModConfigEvent.Loading), RegisterCapabilitiesEvent, then
     * ModifyDefaultComponentsEvent (Mekanism's items' default containers). There, a listener that refuses (what the
     * translation lacks: Mekanism's heat capacitors' fastutil DoubleArrayList, bundle-v26, 2026-12-17) is passed by and
     * said once for each reason, the others run (HorizonEventBus.postPassingRefusals): the items it would have given
     * their defaults go without them, as all did before this event was fired.
     */
    public static void capabilities(net.neoforged.bus.api.IEventBus bus, boolean loadConfigs) {
        if (own() != null) {
            net.neoforged.fml.common.HorizonSubscribers.register(own().getModId(), bus,
                    e -> com.mojang.logging.LogUtils.getLogger().warn("@EventBusSubscriber: " + e.getMessage()));
        }
        bus.post(net.neoforged.neoforge.registries.HorizonRegistries.newRegistryEvent());
        for (net.neoforged.neoforge.registries.RegisterEvent event : net.neoforged.neoforge.registries.HorizonRegistries.registerEvents()) bus.post(event);
        if (loadConfigs && own() != null) own().horizonLoadConfigs();
        bus.post(net.neoforged.neoforge.capabilities.HorizonCapabilities.event());
        net.neoforged.neoforge.event.ModifyDefaultComponentsEvent defaults = new net.neoforged.neoforge.event.ModifyDefaultComponentsEvent();
        if (!(bus instanceof net.neoforged.bus.api.HorizonEventBus own)) {
            bus.post(defaults);
            return;
        }
        java.util.Map<String, Integer> refused = new java.util.LinkedHashMap<>();
        own.postPassingRefusals(defaults, e -> refused.merge(String.valueOf(e.getMessage()), 1, Integer::sum));
        for (java.util.Map.Entry<String, Integer> r : refused.entrySet()) {
            com.mojang.logging.LogUtils.getLogger().warn("ModifyDefaultComponentsEvent: " + r.getValue() + (r.getValue() == 1 ? " listener" : " listeners")
                    + " passed by, the others ran: " + r.getKey());
        }
    }

    private static net.neoforged.fml.HorizonModContainer own() {
        return net.neoforged.fml.ModList.get().horizonOwn() instanceof net.neoforged.fml.HorizonModContainer c ? c : null;
    }

    // ---- the mod's config files (Horizon's native_register_configs and native_config_loading) ----

    public static int configCount() {
        return own() == null ? 0 : own().horizonConfigs().size();
    }

    /** A config's kind, as its file's name has it: "common", "client", "server" or "startup". */
    public static String configKind(int i) {
        return own().horizonConfigs().get(i).getType().extension();
    }

    public static String configFile(int i) {
        return own().horizonConfigs().get(i).getFileName();
    }

    /** The text NeoForge writes for a new file of that config. */
    public static String configText(int i) {
        return own().horizonDefaultText(configFile(i));
    }

    /** A config's file read (again, when reloading): false when the mod has no config of that file. */
    public static boolean configLoad(String file, String text, boolean reloading) {
        return own() != null && own().horizonLoadConfig(file, text, reloading);
    }

    public static Level level() {
        return LEVEL;
    }

    /**
     * Horizon's server tick, its start (NeoForge's ServerTickEvent.Pre, before any level ticks) or its end (Post, after
     * the last), on NeoForge.EVENT_BUS, the server's tick rate manager told first whether the world runs this tick
     * (Horizon's `world_running`, its own TickRateManager.runsNormally). The server is made at the first (HorizonServer):
     * NeoForge's ServerLifecycleHooks.getCurrentServer gives it from then on. A listener that refuses (what the
     * translation lacks) is passed by, said once for each reason, and the others run (HorizonEventBus.postPassingRefusals),
     * as at the mod's loading: one stopping the rest would stop Mekanism's cable networks for a radiation listener.
     */
    public static void serverTick(boolean post, boolean running) {
        net.minecraft.server.HorizonServer server = net.minecraft.server.HorizonServer.start();
        server.tickRateManager().horizonRuns(running);
        java.util.function.BooleanSupplier hasTime = net.minecraft.world.level.HorizonWorld::hasTime;
        net.neoforged.neoforge.event.tick.ServerTickEvent event = post ? new net.neoforged.neoforge.event.tick.ServerTickEvent.Post(hasTime, server)
                : new net.neoforged.neoforge.event.tick.ServerTickEvent.Pre(hasTime, server);
        net.neoforged.bus.api.IEventBus bus = net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
        if (!(bus instanceof net.neoforged.bus.api.HorizonEventBus own)) {
            bus.post(event);
            return;
        }
        own.postPassingRefusals(event, e -> {
            String reason = (post ? "ServerTickEvent.Post" : "ServerTickEvent.Pre") + ": passed by, the others ran: " + e.getMessage();
            if (SAID.add(reason)) com.mojang.logging.LogUtils.getLogger().warn(reason);
        });
    }

    /**
     * The side the bridge's calls on this thread stand for from here, as NeoForge's EffectiveSide.get gives it on the
     * thread NeoForge runs them on (observed: essais/mekanism/trace-v118): 1 the server's (its ticks, its block
     * entities'), 2 the client's (the mod's loading, on NeoForge's loading threads), 0 not known (EffectiveSide.get
     * refuses). The one they stood for before.
     */
    public static int side(int which) {
        net.neoforged.fml.LogicalSide was = net.neoforged.fml.util.thread.HorizonSide.set(
                which == 1 ? net.neoforged.fml.LogicalSide.SERVER : which == 2 ? net.neoforged.fml.LogicalSide.CLIENT : null);
        return was == net.neoforged.fml.LogicalSide.SERVER ? 1 : was == net.neoforged.fml.LogicalSide.CLIENT ? 2 : 0;
    }

    /** What the server's ticks have said: each once. */
    private static final java.util.Set<String> SAID = new java.util.HashSet<>();

    /**
     * The block entity the block registered under `blockId` makes at that position (EntityBlock.newBlockEntity, with
     * the block's default state), in the level, and told it is no longer removed (clearRemoved), as the level does once it
     * holds one: observed when a block is placed (essais/mekanism/trace-v117: the constructor, setLevel, clearRemoved,
     * then the placed stack's components); one loaded with its chunk isn't observed. Mekanism's transmitters join their
     * network at their next tick once told (TileEntityTransmitter.clearRemoved). Null when no such block is registered or
     * it makes none.
     */
    public static BlockEntity make(String blockId, int x, int y, int z) {
        Object value = HorizonRegistries.get(ResourceKey.create(Registries.BLOCK, ResourceLocation.parse(blockId)));
        if (!(value instanceof Block block) || !(block instanceof EntityBlock entityBlock)) return null;
        BlockState state = block.defaultBlockState();
        BlockEntity made = entityBlock.newBlockEntity(new BlockPos(x, y, z), state);
        if (made == null) return null;
        made.setLevel(LEVEL);
        made.clearRemoved();
        return made;
    }

    /**
     * The block entities Horizon's side keeps, by position: each one made by its block and loaded from its compound
     * there (keep), until that side lets it go (forget). Only the Java's own thread reads or changes it.
     */
    private static final java.util.Map<BlockPos, BlockEntity> KEPT = new java.util.HashMap<>();

    /**
     * Kept for its position once Horizon's side has made it, loaded it and asked its ticker: the level finds it there.
     * The capabilities at that position are invalidated, as NeoForge invalidates them when a block entity is created
     * there (its documentation, "Block capability invalidation"): a neighbour's cache asks again.
     */
    public static void keep(BlockEntity entity) {
        BlockPos pos = entity.getBlockPos().immutable();
        KEPT.put(pos, entity);
        LEVEL.invalidateCapabilities(pos);
    }

    /**
     * Let go: Horizon's side no longer keeps a block entity at that position (its block removed, its chunk unloaded, or
     * one to be made again). The capabilities there are invalidated, as NeoForge does when a block entity is removed.
     */
    public static void forget(int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        if (KEPT.remove(pos) != null) LEVEL.invalidateCapabilities(pos);
    }

    /**
     * The block entity at a position, as a level finds it (Level.getBlockEntity): the one kept there, while the block
     * there is still its block, its state following the world's as a tick's does (tickWith); null when none is kept
     * there, or the block there is another one. One made by Horizon's side is kept from its first tick: before that,
     * none is found; one whose block was put back is found again (Horizon's side makes a new one at its next tick when
     * it is another block entity).
     */
    public static BlockEntity at(Level level, BlockPos pos) {
        BlockEntity kept = KEPT.get(pos);
        if (kept == null) return null;
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() != kept.getBlockState().getBlock()) return null;
        kept.setBlockState(state);
        return kept;
    }

    /**
     * What NeoForge does once a block entity is in a loaded chunk, at the level's next tick, before it ticks: its
     * onLoad (Mekanism's machines set up their sides there).
     */
    public static void onLoad(BlockEntity entity) {
        entity.onLoad();
    }

    /**
     * The stack its block was just placed from (Horizon's own form of a saved stack, read as ItemStack.parseOptional
     * reads one), given to the block entity as BlockItem.place gives it once the block is set: its components
     * (applyComponentsFromItemStack: the mod's applyImplicitComponents takes its own), then setChanged.
     */
    public static void applyStack(BlockEntity entity, CompoundTag tag) {
        entity.applyComponentsFromItemStack(net.minecraft.world.item.ItemStack.parseOptional(REGISTRIES, tag));
        entity.setChanged();
    }

    /** The block's ticker for its block entity on the server (EntityBlock.getTicker), asked once; null when none. */
    public static BlockEntityTicker<?> ticker(BlockEntity entity) {
        BlockState state = entity.getBlockState();
        if (!(state.getBlock() instanceof EntityBlock entityBlock)) return null;
        return entityBlock.getTicker(LEVEL, state, entity.getType());
    }

    /** One tick of a block entity with its ticker, as the level runs it. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void tickWith(BlockEntityTicker ticker, BlockEntity entity) {
        // The state in the world now (its properties may have changed since the last tick); the block entity's
        // follows it when it is still its block's, as the level keeps them together.
        BlockState state = LEVEL.getBlockState(entity.getBlockPos());
        if (state.getBlock() == entity.getBlockState().getBlock()) entity.setBlockState(state);
        else state = entity.getBlockState();
        ticker.tick(LEVEL, entity.getBlockPos(), state, entity);
    }

    public static void load(BlockEntity entity, CompoundTag tag) {
        entity.loadWithComponents(tag, REGISTRIES);
    }

    public static CompoundTag save(BlockEntity entity) {
        return entity.saveWithoutMetadata(REGISTRIES);
    }

    // ---- its item slots, which Horizon keeps (the block's container) ----

    /**
     * How many item slots the block entity has for Horizon's container: those of its own item handler with no side
     * (NeoForge's IItemHandler, which Mekanism's machines are themselves), else none.
     */
    public static int slots(BlockEntity entity) {
        return entity instanceof net.neoforged.neoforge.items.IItemHandler h ? h.getSlots() : 0;
    }

    /** What its slot `slot` holds, saved as the game saves a stack (ItemStack.saveOptional): an empty compound for nothing. */
    public static CompoundTag slotItem(BlockEntity entity, int slot) {
        net.minecraft.world.item.ItemStack stack = ((net.neoforged.neoforge.items.IItemHandler) entity).getStackInSlot(slot);
        return (CompoundTag) stack.saveOptional(REGISTRIES);
    }

    /**
     * The bar an item draws under it, as the mod's item gives it for the stack saved as `tag` (Item.isBarVisible,
     * getBarWidth, getBarColor, which the item overrides): -1 when it draws none, else its width (0 to 13, as the game
     * clamps it) in the high 32 bits and its colour (RGB) in the low 32.
     */
    public static long itemBar(CompoundTag tag) {
        net.minecraft.world.item.ItemStack stack = net.minecraft.world.item.ItemStack.parseOptional(REGISTRIES, tag);
        net.minecraft.world.item.Item item = stack.getItem();
        if (!item.isBarVisible(stack)) return -1;
        int width = Math.max(0, Math.min(13, item.getBarWidth(stack)));
        return ((long) width << 32) | (item.getBarColor(stack) & 0xFFFFFFL);
    }

    /**
     * The item's own lines in its tooltip, as the mod's item adds them for the stack saved as `tag`
     * (Item.appendHoverText, with no context and the normal flag), each in the game's JSON form (HorizonText.json), one
     * a line. When the item's code throws before it is done (it may ask what isn't modelled: the client's keys, a
     * context), the lines it added before are kept, and a first line, "!" and what it threw, says so.
     */
    public static String itemTooltip(CompoundTag tag) {
        net.minecraft.world.item.ItemStack stack = net.minecraft.world.item.ItemStack.parseOptional(REGISTRIES, tag);
        java.util.List<net.minecraft.network.chat.Component> lines = new java.util.ArrayList<>();
        String stopped = null;
        try {
            stack.getItem().appendHoverText(stack, net.minecraft.world.item.Item.TooltipContext.EMPTY, lines, net.minecraft.world.item.TooltipFlag.NORMAL);
        } catch (RuntimeException | Error e) {
            stopped = "!" + e;
        }
        StringBuilder out = new StringBuilder();
        if (stopped != null) out.append(stopped.replace('\n', ' '));
        for (net.minecraft.network.chat.Component line : lines) {
            if (out.length() > 0) out.append('\n');
            out.append(net.minecraft.network.chat.HorizonText.json(line));
        }
        return out.toString();
    }

    /**
     * Its slot `slot` set to the stack saved as `tag` (an empty compound: nothing), as its handler sets a slot
     * (IItemHandlerModifiable.setStackInSlot, on the block entity itself: through its capability with no side,
     * Mekanism's proxy is read-only); false when its handler sets none.
     */
    public static boolean setSlotItem(BlockEntity entity, int slot, CompoundTag tag) {
        if (!(entity instanceof net.neoforged.neoforge.items.IItemHandlerModifiable h)) return false;
        h.setStackInSlot(slot, net.minecraft.world.item.ItemStack.parseOptional(REGISTRIES, tag));
        return true;
    }

    // ---- tags, one value at a time ----

    public static CompoundTag compound() {
        return new CompoundTag();
    }

    public static void put(CompoundTag compound, String key, Tag tag) {
        compound.put(key, tag);
    }

    public static Tag byteTag(int value) {
        return ByteTag.valueOf((byte) value);
    }

    public static Tag shortTag(int value) {
        return ShortTag.valueOf((short) value);
    }

    public static Tag intTag(int value) {
        return IntTag.valueOf(value);
    }

    public static Tag longTag(long value) {
        return LongTag.valueOf(value);
    }

    public static Tag floatTag(float value) {
        return FloatTag.valueOf(value);
    }

    public static Tag doubleTag(double value) {
        return DoubleTag.valueOf(value);
    }

    public static Tag stringTag(String value) {
        return StringTag.valueOf(value);
    }

    public static ListTag list() {
        return new ListTag();
    }

    /** Adds to a list; false when its elements are of another kind (a list of one kind, as the game's). */
    public static boolean add(ListTag list, Tag tag) {
        return list.addTag(list.size(), tag);
    }

    public static byte[] bytes(int n) {
        return new byte[n];
    }

    public static void setByte(byte[] array, int i, int value) {
        array[i] = (byte) value;
    }

    public static Tag byteArray(byte[] array) {
        return new ByteArrayTag(array);
    }

    public static int[] ints(int n) {
        return new int[n];
    }

    public static void setInt(int[] array, int i, int value) {
        array[i] = value;
    }

    public static Tag intArray(int[] array) {
        return new IntArrayTag(array);
    }

    public static long[] longs(int n) {
        return new long[n];
    }

    public static void setLong(long[] array, int i, long value) {
        array[i] = value;
    }

    public static Tag longArray(long[] array) {
        return new LongArrayTag(array);
    }

    /** A tag's kind, as NBT numbers them (1 byte ... 12 long array). */
    public static int kind(Tag tag) {
        return tag.getId();
    }

    public static int asInt(Tag tag) {
        return ((NumericTag) tag).getAsInt();
    }

    public static long asLong(Tag tag) {
        return ((NumericTag) tag).getAsLong();
    }

    public static float asFloat(Tag tag) {
        return ((NumericTag) tag).getAsFloat();
    }

    public static double asDouble(Tag tag) {
        return ((NumericTag) tag).getAsDouble();
    }

    public static String text(Tag tag) {
        return tag.getAsString();
    }

    /** A compound's number of keys, a list's or an array's of elements. */
    public static int size(Tag tag) {
        if (tag instanceof CompoundTag compound) return compound.size();
        return ((CollectionTag<?>) tag).size();
    }

    /** A compound's key at i, in its keys' order. */
    public static String keyAt(CompoundTag compound, int i) {
        int n = 0;
        for (String key : compound.getAllKeys()) if (n++ == i) return key;
        return null;
    }

    public static Tag get(CompoundTag compound, String key) {
        return compound.get(key);
    }

    /** A list's or an array's element at i (an array's as a tag of its kind). */
    public static Tag at(Tag listOrArray, int i) {
        return ((CollectionTag<?>) listOrArray).get(i);
    }

    /** What the bridge gives a block entity's load and save: the game's registries aren't read. */
    static final class HorizonLookup implements HolderLookup.Provider {
    }
}
