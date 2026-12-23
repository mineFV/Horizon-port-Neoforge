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
import net.neoforged.neoforge.registries.datamaps.HorizonDataMaps;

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
    static final HolderLookup.Provider REGISTRIES = net.minecraft.core.HorizonAccess.INSTANCE;

    private HorizonBridge() {}

    /**
     * The mod's event bus, which its constructor is given: registering on it has nothing to do here (DeferredRegister).
     * Asked first, so the mod's loading begins: no tag holds anything until it is over (HorizonTags).
     */
    public static net.neoforged.bus.api.IEventBus bus() {
        net.minecraft.tags.HorizonTags.unbound(true);
        // Horizon's stacks are Minecraft 26.3's.
        net.minecraft.core.component.HorizonComponentCodecs.later();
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
     * (HorizonSubscribers: one that can't be is said, the others are), then sends the mod's bus what NeoForge sends it
     * then, in its order (the trace of Mekanism's loading in NeoForge, essais/mekanism/trace-v98): NewRegistryEvent, a
     * RegisterEvent for each registry of the model (the mod's DeferredRegisters register without it: HorizonRegistries;
     * its own listeners run, Mekanism's attaching its items' containers), its configs' loading (ModConfigEvent.Loading),
     * FMLCommonSetupEvent and the work left on its queue, RegisterCapabilitiesEvent, RegisterDataMapTypesEvent,
     * ModifyDefaultComponentsEvent (Mekanism's items' default containers), then InterModEnqueueEvent and
     * InterModProcessEvent (its modules), each with its queue's work. From the set-up on but for the capabilities, a
     * listener that refuses (what the translation lacks: Mekanism's heat capacitors' fastutil DoubleArrayList, bundle-v26,
     * 2026-12-17) is passed by and said once for each reason, the others run (posted): what it would have done is missing,
     * the rest is there. RegisterTicketControllersEvent, after the capabilities in NeoForge, isn't sent yet.
     */
    public static void capabilities(net.neoforged.bus.api.IEventBus bus, boolean loadConfigs) {
        if (own() != null) {
            net.neoforged.fml.common.HorizonSubscribers.register(own().getModId(), bus,
                    e -> com.mojang.logging.LogUtils.getLogger().warn("@EventBusSubscriber: " + e.getMessage()));
        }
        net.neoforged.fml.ModContainer before = net.neoforged.fml.HorizonModContainer.horizonActive(own());
        try {
            bus.post(net.neoforged.neoforge.registries.HorizonRegistries.newRegistryEvent());
            for (net.neoforged.neoforge.registries.RegisterEvent event : net.neoforged.neoforge.registries.HorizonRegistries.registerEvents()) {
                bus.post(event);
                if (event.getRegistry() instanceof net.minecraft.core.HorizonRegistry<?> filled) filled.horizonFill();
            }
            if (loadConfigs && own() != null) own().horizonLoadConfigs();
            if (own() != null) {
                net.neoforged.fml.DeferredWorkQueue queue = new net.neoforged.fml.DeferredWorkQueue("Common Setup");
                work(bus, new net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent(own(), queue), queue);
            }
            bus.post(net.neoforged.neoforge.capabilities.HorizonCapabilities.event());
            posted(bus, HorizonDataMaps.event(), "RegisterDataMapTypesEvent");
            posted(bus, new net.neoforged.neoforge.event.ModifyDefaultComponentsEvent(), "ModifyDefaultComponentsEvent");
            if (own() != null) {
                net.neoforged.fml.DeferredWorkQueue queue = new net.neoforged.fml.DeferredWorkQueue("Enqueue IMC");
                work(bus, new net.neoforged.fml.event.lifecycle.InterModEnqueueEvent(own(), queue), queue);
                queue = new net.neoforged.fml.DeferredWorkQueue("Process IMC");
                work(bus, new net.neoforged.fml.event.lifecycle.InterModProcessEvent(own(), queue), queue);
            }
            posted(bus, new net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent(), "RegisterPayloadHandlersEvent");
        } finally {
            net.neoforged.fml.HorizonModContainer.horizonActive(before);
            net.minecraft.tags.HorizonTags.unbound(false);
        }
    }

    /** An event sent, then the work its listeners left run; work that throws is said (DeferredWorkQueue), the rest ran. */
    private static void work(net.neoforged.bus.api.IEventBus bus, net.neoforged.fml.event.lifecycle.ParallelDispatchEvent event, net.neoforged.fml.DeferredWorkQueue queue) {
        posted(bus, event, event.description());
        try {
            queue.runTasks();
        } catch (RuntimeException e) {
            for (Throwable failed : e.getSuppressed()) com.mojang.logging.LogUtils.getLogger().warn(event.description() + ": its work stopped, the rest ran: " + failed);
        }
    }

    /**
     * An event posted, a listener that refuses passed by (HorizonEventBus.postPassingRefusals): said once for each reason,
     * with how many. One stopping the rest would lose what they do.
     */
    private static void posted(net.neoforged.bus.api.IEventBus bus, net.neoforged.bus.api.Event event, String name) {
        if (!(bus instanceof net.neoforged.bus.api.HorizonEventBus own)) {
            bus.post(event);
            return;
        }
        java.util.Map<String, Integer> refused = new java.util.LinkedHashMap<>();
        own.postPassingRefusals(event, e -> refused.merge(String.valueOf(e.getMessage()), 1, Integer::sum));
        for (java.util.Map.Entry<String, Integer> r : refused.entrySet()) {
            String said = name + ": " + r.getValue() + (r.getValue() == 1 ? " listener" : " listeners") + " passed by, the others ran: " + r.getKey();
            if (SAID.add(said)) com.mojang.logging.LogUtils.getLogger().warn(said);
        }
    }

    /**
     * Horizon's data packs were read: its world opens, or (`reload`) /reload. What the game and NeoForge do then, in
     * their order (observed: essais' explore Reloads for a reload, trace-v98 for a server's start): AddReloadListenerEvent
     * with a new recipe manager still empty, on a loading thread; the recipes read into it (each type's asked of Horizon);
     * the listeners the mod added run, in their order (Mekanism's lets its recipe caches go), the tags still those before
     * (none the first time: a recipe whose items a listener asks then keeps none, as in the game); that manager is the
     * server's; the new tags; TagsUpdatedEvent (Mekanism's tag caches), the data maps still those before; then, for each
     * registry that has a type, its maps filled and DataMapsUpdatedEvent (Mekanism's chemicals take their fuel's burn time,
     * their radioactivity and coolants from theirs). OnDatapackSyncEvent, which follows a /reload in NeoForge, isn't sent
     * yet. What the mod's code can't do there is said, and the rest is done. Then said, once: the recipes that can't be
     * read, and those nothing here can make.
     */
    public static void dataLoaded(boolean reload) {
        newItems();
        net.minecraft.world.item.crafting.RecipeManager recipes = net.minecraft.world.item.crafting.RecipeManager.horizonMade();
        net.neoforged.neoforge.event.AddReloadListenerEvent listeners = new net.neoforged.neoforge.event.AddReloadListenerEvent(
                net.minecraft.server.ReloadableServerResources.horizonMade(recipes), net.minecraft.core.HorizonAccess.INSTANCE);
        // NeoForge asks for the listeners on one of its loading threads: the client's side, as EffectiveSide.get says there.
        int before = side(2);
        try {
            net.minecraft.tags.HorizonTags.reading();
            posted(net.neoforged.neoforge.common.NeoForge.EVENT_BUS, listeners, "AddReloadListenerEvent");
            if (reload) side(1);
            net.minecraft.world.item.crafting.HorizonCrafting.forget();
            net.minecraft.world.item.crafting.HorizonRecipes.ask();
            recipes.horizonFilled();
            HorizonDataMaps.read();
            for (net.minecraft.server.packs.resources.PreparableReloadListener listener : listeners.horizonListeners()) reload(listener);
            net.minecraft.server.HorizonServer.recipes(recipes);
            net.minecraft.tags.HorizonTags.bound();
            posted(net.neoforged.neoforge.common.NeoForge.EVENT_BUS, new net.neoforged.neoforge.event.TagsUpdatedEvent(net.minecraft.core.HorizonAccess.INSTANCE, false, false), "TagsUpdatedEvent");
            for (ResourceKey<?> registry : HorizonDataMaps.registries()) {
                HorizonDataMaps.fill(registry);
                posted(net.neoforged.neoforge.common.NeoForge.EVENT_BUS, HorizonDataMaps.updated(registry), "DataMapsUpdatedEvent");
            }
            String lacks = net.minecraft.world.item.crafting.HorizonRecipes.lacks(recipes);
            if (lacks != null && SAID.add(lacks)) com.mojang.logging.LogUtils.getLogger().warn(lacks);
        } finally {
            side(before);
        }
    }

    /** One of the mod's reload listeners run, its data read. */
    private static void reload(net.minecraft.server.packs.resources.PreparableReloadListener listener) {
        String why;
        if (listener instanceof net.minecraft.server.packs.resources.ResourceManagerReloadListener own) {
            try {
                own.onResourceManagerReload(new net.minecraft.server.packs.resources.HorizonResources());
                return;
            } catch (RuntimeException e) {
                why = "stopped: " + e;
            }
        } else {
            why = "isn't run: " + (listener == null ? "there is none" : "it reads the data packs' files itself, which isn't modelled (horizon-port-neoforge)");
        }
        String said = "the reload listener " + (listener == null ? "null" : listener.getClass().getName()) + " " + why;
        if (SAID.add(said)) com.mojang.logging.LogUtils.getLogger().warn(said);
    }

    /** The items of Horizon's game the stand-ins weren't given (a later version's, another content mod's), asked of it: HorizonRegistries.newItem. */
    private static void newItems() {
        String all = net.minecraft.world.level.HorizonWorld.items();
        if (all == null) return;
        String types = HorizonRegistries.componentTypes();
        for (String id : HorizonRegistries.newItems(all)) {
            String item = net.minecraft.world.level.HorizonWorld.item(id, types);
            if (item == null) continue;
            String[] said = item.split(" ", 4);
            HorizonRegistries.newItem(id, said[0].equals("-") ? null : said[0], Integer.parseInt(said[1]), said[2].equals("-") ? null : said[2], said[3]);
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

    /** The same, as the server gives its level (MinecraftServer.overworld). */
    public static ServerLevel serverLevel() {
        return LEVEL;
    }

    // ---- the server starts and stops ----

    /**
     * Horizon's server has opened its world: what NeoForge tells the mods of a server starting, on NeoForge.EVENT_BUS and in its
     * order (observed: essais' explore Lifecycles): it is about to start, its level is loaded, it starts, it has started. `kept` is what
     * the world keeps of the mod's saved data (savedData), by name; null for none.
     */
    public static void serverStarted(CompoundTag kept) {
        net.minecraft.server.HorizonServer server = net.minecraft.server.HorizonServer.start();
        net.minecraft.world.level.storage.DimensionDataStorage storage = new net.minecraft.world.level.storage.DimensionDataStorage(null, null, REGISTRIES);
        attached = new CompoundTag();
        names = new CompoundTag();
        players = new CompoundTag();
        if (kept != null) {
            for (String name : kept.getAllKeys()) {
                if (name.equals(ATTACHED)) attached = kept.getCompound(name);
                else if (name.equals(PLAYERS)) {
                    players = kept.getCompound(name);
                    for (String uuid : players.getAllKeys()) net.minecraft.server.level.HorizonPlayer.attachedBefore(java.util.UUID.fromString(uuid), players.getCompound(uuid));
                } else if (name.equals(NAMES)) {
                    names = kept.getCompound(name);
                    for (String uuid : names.getAllKeys()) net.minecraft.server.level.HorizonPlayer.joined(java.util.UUID.fromString(uuid), names.getString(uuid));
                }
                else storage.horizonSaved(name, kept.getCompound(name));
            }
        }
        LEVEL.horizonDataStorage(storage);
        LEVEL.horizonAttached(attached);
        net.neoforged.neoforge.server.permission.events.PermissionGatherEvent.Nodes nodes = new net.neoforged.neoforge.server.permission.events.PermissionGatherEvent.Nodes();
        ticked(nodes, "PermissionGatherEvent.Nodes");
        net.neoforged.neoforge.server.permission.PermissionAPI.horizonRegister(nodes.getNodes());
        ticked(new net.neoforged.neoforge.event.server.ServerAboutToStartEvent(server), "ServerAboutToStartEvent");
        ticked(new net.neoforged.neoforge.event.level.LevelEvent.Load(LEVEL), "LevelEvent.Load");
        ticked(new net.neoforged.neoforge.event.server.ServerStartingEvent(server), "ServerStartingEvent");
        ticked(new net.neoforged.neoforge.event.server.ServerStartedEvent(server), "ServerStartedEvent");
    }

    /** It is about to stop: its level still there, its block entities not yet saved a last time. */
    public static void serverStopping() {
        ticked(new net.neoforged.neoforge.event.server.ServerStoppingEvent(net.minecraft.server.HorizonServer.start()), "ServerStoppingEvent");
    }

    /**
     * It has stopped: its level goes, then it, and nothing of them is left here for the next one, a player who opens another world in
     * the same game: the mod lets its own go as it hears of it.
     */
    public static void serverStopped() {
        net.minecraft.server.HorizonServer server = net.minecraft.server.HorizonServer.start();
        ticked(new net.neoforged.neoforge.event.level.LevelEvent.Unload(LEVEL), "LevelEvent.Unload");
        ticked(new net.neoforged.neoforge.event.server.ServerStoppedEvent(server), "ServerStoppedEvent");
        net.minecraft.server.HorizonServer.stopped();
        KEPT.clear();
        net.minecraft.world.entity.HorizonEntities.forgetAll();
        net.minecraft.server.level.HorizonPlayer.forgetAll();
        LEVEL.horizonGone();
        told = false;
    }

    /** The names of the players it knows, kept with the world: a machine is made again before its owner joins, and asks their name. */
    private static final String NAMES = "horizon:names";
    private static CompoundTag names = new CompoundTag();

    /** What is attached to each player, kept with the world: the game saves it in their own file. */
    private static final String PLAYERS = "horizon:players";
    private static CompoundTag players = new CompoundTag();

    /** A player died (`death`) or left the End: what NeoForge keeps of what was attached to them (HorizonPlayer.cloned). */
    public static void cloned(long most, long least, boolean death) {
        net.minecraft.server.level.HorizonPlayer.cloned(new java.util.UUID(most, least), death);
    }

    /** A player joined the game. */
    public static void joined(long most, long least, String name) {
        net.minecraft.server.level.HorizonPlayer.joined(new java.util.UUID(most, least), name);
    }

    private static final String ATTACHED = net.neoforged.neoforge.attachment.AttachmentHolder.ATTACHMENTS_NBT_KEY;
    /** What the mod attached to the level, as the world has it. */
    private static CompoundTag attached = new CompoundTag();

    /**
     * The mod's saved data (SavedData) that changed since this was last asked, by name, saved as the game saves it, and what it attached
     * to the level, under NeoForge's key for it, when that isn't what it was.
     */
    public static CompoundTag savedData() {
        LEVEL.getDataStorage().save();
        CompoundTag out = new CompoundTag();
        for (java.util.Map.Entry<String, CompoundTag> e : LEVEL.getDataStorage().horizonTaken().entrySet()) out.put(e.getKey(), e.getValue());
        CompoundTag now = LEVEL.serializeAttachments(REGISTRIES);
        if (now == null) now = new CompoundTag();
        if (!now.equals(attached)) {
            attached = now;
            out.put(ATTACHED, now.copy());
        }
        CompoundTag named = new CompoundTag();
        for (java.util.Map.Entry<java.util.UUID, String> e : net.minecraft.server.level.HorizonPlayer.names().entrySet()) named.putString(e.getKey().toString(), e.getValue());
        if (!named.equals(names)) {
            names = named;
            out.put(NAMES, named.copy());
        }
        CompoundTag theirs = new CompoundTag();
        for (java.util.Map.Entry<java.util.UUID, CompoundTag> e : net.minecraft.server.level.HorizonPlayer.attached().entrySet()) theirs.put(e.getKey().toString(), e.getValue());
        if (!theirs.equals(players)) {
            players = theirs;
            out.put(PLAYERS, theirs.copy());
        }
        return out;
    }

    private static boolean told;

    /** The mod asks who to tell of something (the players a chunk map knows): there are none here, but Horizon's clients draw from the block entities' compounds. */
    public static void telling() {
        told = true;
    }

    /** Whether it did since this was last asked. */
    public static boolean told() {
        boolean was = told;
        told = false;
        return was;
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
        // What the mod's screens sent since the last tick, as a server handles its packets before its levels tick.
        if (!post) net.neoforged.neoforge.network.registration.HorizonPayloads.handleAll(failed -> com.mojang.logging.LogUtils.getLogger().warn(failed));
        java.util.function.BooleanSupplier hasTime = net.minecraft.world.level.HorizonWorld::hasTime;
        net.neoforged.neoforge.event.tick.ServerTickEvent event = post ? new net.neoforged.neoforge.event.tick.ServerTickEvent.Post(hasTime, server)
                : new net.neoforged.neoforge.event.tick.ServerTickEvent.Pre(hasTime, server);
        ticked(event, post ? "ServerTickEvent.Post" : "ServerTickEvent.Pre");
        if (post && ++ticks % 1200 == 0) net.minecraft.world.entity.HorizonEntities.purge();
    }

    private static int ticks;

    /**
     * A level of Horizon's ticks: before it does (LevelTickEvent.Pre) or after (Post), on NeoForge.EVENT_BUS, as NeoForge
     * sends them around each level's tick. The level is the one the Java has for all (LEVEL), standing for the one Horizon
     * ticks: what is asked of it is asked of that one.
     */
    public static void levelTick(boolean post) {
        java.util.function.BooleanSupplier hasTime = net.minecraft.world.level.HorizonWorld::hasTime;
        ticked(post ? new net.neoforged.neoforge.event.tick.LevelTickEvent.Post(hasTime, LEVEL) : new net.neoforged.neoforge.event.tick.LevelTickEvent.Pre(hasTime, LEVEL),
                post ? "LevelTickEvent.Post" : "LevelTickEvent.Pre");
        if (!post) LEVEL.horizonBlockEvents();
    }

    /** The mod's Java goes back to Horizon: what it changed of the stacks it was given goes there, and what it knew of entities is asked again. */
    public static void turnEnded() {
        net.minecraft.world.level.HorizonWorld.here();
        net.minecraft.world.entity.HorizonEntities.turnEnded();
    }

    /** An entity about to be in the level (NeoForge's EntityJoinLevelEvent; `loaded`: it was saved there): whether a listener keeps it out. */
    public static boolean keptOut(net.minecraft.world.entity.Entity entity, Level level, boolean loaded) {
        net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event = new net.neoforged.neoforge.event.entity.EntityJoinLevelEvent(entity, level, loaded);
        ticked(event, "EntityJoinLevelEvent");
        return event.isCanceled();
    }

    /** A tick's event posted, a listener that refuses passed by, each reason said once: this runs each tick. */
    private static void ticked(net.neoforged.bus.api.Event event, String name) {
        net.neoforged.bus.api.IEventBus bus = net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
        if (!(bus instanceof net.neoforged.bus.api.HorizonEventBus own)) {
            bus.post(event);
            return;
        }
        own.postPassingRefusals(event, e -> {
            String reason = name + ": passed by, the others ran: " + e.getMessage();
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

    /** What was said of the events sent: each once. */
    private static final java.util.Set<String> SAID = new java.util.HashSet<>();

    /**
     * The block entity the block registered under `blockId` makes at that position (EntityBlock.newBlockEntity, with
     * the block's default state), in the order a server makes one (observed: essais' explore Unloads, and
     * essais/mekanism/trace-v117 for a placed block's): one read with its chunk (`saved`, its compound) loads it before it
     * has a level; one just placed (null) has none to load; then it is given its level and told it is no longer removed
     * (clearRemoved, which invalidates the capabilities there). Mekanism's transmitters join their network at their next
     * tick once told (TileEntityTransmitter.clearRemoved). Null when no such block is registered or it makes none.
     */
    public static BlockEntity make(String blockId, int x, int y, int z, CompoundTag saved) {
        Object value = HorizonRegistries.get(ResourceKey.create(Registries.BLOCK, ResourceLocation.parse(blockId)));
        if (!(value instanceof Block block) || !(block instanceof EntityBlock entityBlock)) return null;
        BlockState state = block.defaultBlockState();
        BlockEntity made = entityBlock.newBlockEntity(new BlockPos(x, y, z), state);
        if (made == null) return null;
        if (saved != null) made.loadWithComponents(saved, REGISTRIES);
        made.setLevel(LEVEL);
        made.clearRemoved();
        return made;
    }

    /**
     * The block entities Horizon's side keeps, by position: each one made by its block and loaded from its compound
     * there (keep), until that side lets it go (removed, unloaded, forget). Only the Java's own thread reads or changes it.
     */
    /** For another of the mod's threads (LevelChunk.getBlockEntity): one kept there, if any. */
    public static BlockEntity keptAt(BlockPos pos) {
        return KEPT.get(pos.immutable());
    }

    private static final java.util.Map<BlockPos, BlockEntity> KEPT = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * Kept for its position once made (make): the level finds it there from now on, before the stack its block was placed
     * from is given to it and before its onLoad, as in a server. A neighbour's cache asks again: its clearRemoved
     * invalidated the capabilities there. One still kept there is told it is removed, as the one a level replaces is
     * (observed: essais' explore Removals).
     */
    public static void keep(BlockEntity entity) {
        BlockEntity before = KEPT.put(entity.getBlockPos().immutable(), entity);
        if (before != null && before != entity) before.setRemoved();
    }

    /** The position whose block is being removed (removed): its block entity is still found there, the block already another. */
    private static BlockPos removing;

    /**
     * The block of the block entity kept at that position was removed from Horizon's world, broken, replaced or
     * (`moved`) pushed: what the game does then, in the order observed in a server (essais' explore Removals), once
     * Horizon's side has told it, at the next tick. The state that was there is told, the new one already in the level,
     * the block entity still found (BlockState.onRemove: Mekanism empties its transporters and takes its bounding blocks
     * there); the game's own part of that lets the block entity go (removeBlockEntity: no longer found, then setRemoved,
     * which invalidates the capabilities there; a cable leaves its network). When the block there now is its block again
     * (broken, then placed anew before that tick), the state it was replaced by isn't known: air stands for it. What
     * the mod's code can't do is thrown once the block entity has gone.
     */
    public static void removed(int x, int y, int z, boolean moved) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockEntity entity = KEPT.get(pos);
        if (entity == null) return;
        BlockState was = entity.getBlockState();
        BlockState now = null;
        try {
            now = LEVEL.getBlockState(pos);
        } catch (RuntimeException e) {
            // Horizon's side can't say what is there (no level known yet).
        }
        if (now == null || now.getBlock() == was.getBlock()) now = HorizonRegistries.block("minecraft:air").defaultBlockState();
        removing = pos;
        try {
            was.onRemove(LEVEL, pos, now, moved);
        } finally {
            removing = null;
            removeBlockEntity(pos);
        }
    }

    /**
     * The chunk of the block entity kept at that position was unloaded: what NeoForge tells it then (observed: essais'
     * explore Unloads), its onChunkUnloaded, then setRemoved, the level no longer finding it.
     */
    public static void unloaded(int x, int y, int z) {
        BlockEntity entity = KEPT.remove(new BlockPos(x, y, z));
        if (entity == null) return;
        try {
            entity.onChunkUnloaded();
        } finally {
            entity.setRemoved();
        }
    }

    /**
     * Let go: Horizon's side makes a block entity anew at that position (its compound isn't the one written there last,
     * or its code threw). The one before is told so, as the one a level replaces is (observed: setRemoved).
     */
    public static void forget(int x, int y, int z) {
        removeBlockEntity(new BlockPos(x, y, z));
    }

    /** Level.removeBlockEntity: the block entity kept there no longer found, then told it is removed. */
    public static void removeBlockEntity(BlockPos pos) {
        BlockEntity entity = KEPT.remove(pos);
        if (entity != null) entity.setRemoved();
    }

    /** The positions whose block entity is being made (at), which finds none there meanwhile. */
    private static final java.util.Set<BlockPos> FINDING = new java.util.HashSet<>();

    /**
     * The block entity at a position, as a level finds it (Level.getBlockEntity): the one kept there, while the block
     * there is still its block, its state following the world's as a tick's does (tickWith); null when the block there is
     * another one (but while its own removal is told: removed; once it has let go, the one of the block there now). Where none is kept and the block is one of the mod's with a block
     * entity, Horizon's side makes the one its world has there ("find": one that hasn't ticked yet since its chunk was loaded or its
     * block was set, or that never does), and keeps it.
     */
    public static BlockEntity at(Level level, BlockPos pos) {
        BlockEntity kept = KEPT.get(pos);
        if (kept != null && pos.equals(removing)) return kept;
        BlockState state = level.getBlockState(pos);
        if (kept == null) {
            Block block = state.getBlock();
            if (!(block instanceof EntityBlock) || block.horizonOther() || !FINDING.add(pos.immutable())) return null;
            try {
                if (!"true".equals(net.minecraft.world.level.HorizonAsk.ask("find " + pos.getX() + " " + pos.getY() + " " + pos.getZ()))) return null;
            } finally {
                FINDING.remove(pos);
            }
            kept = KEPT.get(pos);
            if (kept == null) return null;
        }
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

    /**
     * The block was placed from that stack, by the player of that UUID and name when there is one (`player`): its block is
     * told, once its block entity has the stack's components, as BlockItem.place tells it (Block.setPlacedBy; observed:
     * essais' explore CounterGoings). Mekanism's keeps its owner there, looks at its redstone and sets its bounding blocks.
     */
    public static void placedBy(BlockEntity entity, CompoundTag tag, boolean player, long most, long least, String name) {
        BlockPos pos = entity.getBlockPos();
        BlockState state = LEVEL.getBlockState(pos);
        if (state.getBlock() != entity.getBlockState().getBlock()) return;
        state.getBlock().setPlacedBy(LEVEL, pos, state, player ? net.minecraft.server.level.HorizonPlayer.of(new java.util.UUID(most, least), name) : null,
                net.minecraft.world.item.ItemStack.parseOptional(REGISTRIES, tag));
    }

    // ---- a machine used, its menu and its own screen

    private static net.minecraft.server.level.HorizonPlayer player(long most, long least, String name) {
        return net.minecraft.server.level.HorizonPlayer.of(new java.util.UUID(most, least), name);
    }

    /**
     * A player uses that machine's block, nothing in their hand taking the use: what its block answers to it (BlockState.
     * useWithoutItem), the mod's own code: Mekanism's looks whether they crouch, whether its security lets them in, and opens
     * its menu (HorizonPlayer.openMenu). `flags`: 1 they crouch, 2 their game mode is creative, 4 spectator; what is in their
     * hands; where on the block (`x`, `y`, `z`, in the world) and on which face (Direction's number). What comes back: 1 when it
     * took the use, 2 when a menu is open now, which Horizon opens, 4 when the mod has a screen of its own for it.
     */
    public static int used(BlockEntity entity, long most, long least, String name, int flags, CompoundTag mainHand, CompoundTag offHand, double x, double y, double z, int face) {
        net.minecraft.server.level.HorizonPlayer player = player(most, least, name);
        player.now((flags & 1) != 0, (flags & 2) != 0, (flags & 4) != 0, net.minecraft.world.item.ItemStack.parseOptional(REGISTRIES, mainHand), net.minecraft.world.item.ItemStack.parseOptional(REGISTRIES, offHand));
        net.minecraft.world.inventory.AbstractContainerMenu before = player.containerMenu;
        BlockPos pos = entity.getBlockPos();
        net.minecraft.world.InteractionResult result = LEVEL.getBlockState(pos).useWithoutItem(LEVEL, player,
                new net.minecraft.world.phys.BlockHitResult(new net.minecraft.world.phys.Vec3(x, y, z), net.minecraft.core.Direction.from3DDataValue(face), pos, false));
        boolean opened = player.horizonMenu() != null && player.containerMenu != before;
        return (result.consumesAction() ? 1 : 0) + (opened ? 2 : 0) + (opened && screens() && net.minecraft.client.gui.screens.HorizonScreens.has(player.containerMenu) ? 4 : 0);
    }

    // ---- an item used ----

    /** Whether what runs answered as each side does (sidedSuccess): its client would swing the hand. */
    private static boolean sided;

    public static void sided() {
        sided = true;
    }

    private static int answered(net.minecraft.world.InteractionResult result) {
        return switch (result) {
            case SUCCESS, SUCCESS_NO_ITEM_USED -> 1;
            case CONSUME -> sided ? 1 : 2;
            case CONSUME_PARTIAL -> 2;
            case PASS -> 0;
            case FAIL -> 3;
        };
    }

    /**
     * A player uses what a hand of theirs holds, `how`: 0, the block there is asked first (BlockState.useItemOn); 1, before it, the item
     * (NeoForge's onItemUseFirst); 2, after it, the item on it (useOn); 3, the item in the air (use). `who` is them as they are now: `most`
     * and `least` of their UUID, `name`, `flags` as `used` has them, where they are (`x`, `y`, `z`) and look (`yaw`, `pitch`), `hand` (0 the
     * main one), `selected` and `inventory`, their slots' stacks by number. Then the block, where on it, on which face, whether from
     * inside. What comes back: `result` (0: it goes on; 1: taken, and the hand swings; 2: taken; 3: refused; 4: the block is to be used
     * without an item), `opened` as `used` has it, and `changed`, the slots that hold something else now, each its stack, empty for nothing.
     */
    public static CompoundTag usedItem(int how, CompoundTag who, int x, int y, int z, double hitX, double hitY, double hitZ, int face, boolean inside) {
        net.minecraft.server.level.HorizonPlayer player = player(who.getLong("most"), who.getLong("least"), who.getString("name"));
        int flags = who.getInt("flags");
        player.now((flags & 1) != 0, (flags & 2) != 0, (flags & 4) != 0, null, null);
        player.bare(true);
        player.at(new net.minecraft.world.phys.Vec3(who.getDouble("x"), who.getDouble("y"), who.getDouble("z")), who.getFloat("yaw"), who.getFloat("pitch"), who.getFloat("eyes"));
        net.minecraft.world.entity.player.Inventory inventory = player.getInventory();
        net.minecraft.world.item.ItemStack[] has = new net.minecraft.world.item.ItemStack[inventory.getContainerSize()], had = new net.minecraft.world.item.ItemStack[has.length];
        CompoundTag held = who.getCompound("inventory");
        for (int i = 0; i < has.length; i++) {
            has[i] = net.minecraft.world.item.ItemStack.parseOptional(REGISTRIES, held.getCompound(String.valueOf(i)));
            had[i] = has[i].copy();
        }
        net.minecraft.world.inventory.AbstractContainerMenu before = player.containerMenu;
        CompoundTag out = new CompoundTag();
        player.having(has, who.getInt("selected"));
        sided = false;
        try {
            net.minecraft.world.InteractionHand hand = who.getInt("hand") == 0 ? net.minecraft.world.InteractionHand.MAIN_HAND : net.minecraft.world.InteractionHand.OFF_HAND;
            net.minecraft.world.item.ItemStack stack = player.getItemInHand(hand);
            net.minecraft.world.phys.BlockHitResult hit = new net.minecraft.world.phys.BlockHitResult(new net.minecraft.world.phys.Vec3(hitX, hitY, hitZ), net.minecraft.core.Direction.from3DDataValue(face),
                    new BlockPos(x, y, z), inside);
            int result;
            if (how == 0) {
                net.minecraft.world.ItemInteractionResult answer = LEVEL.getBlockState(hit.getBlockPos()).useItemOn(stack, LEVEL, player, hand, hit);
                result = answer == net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION ? 4 : answered(answer.result());
            } else if (how == 1) {
                result = answered(stack.getItem().onItemUseFirst(stack, new net.minecraft.world.item.context.UseOnContext(player, hand, hit)));
            } else if (how == 2) {
                result = answered(stack.getItem().useOn(new net.minecraft.world.item.context.UseOnContext(player, hand, hit)));
            } else {
                net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> used = stack.getItem().use(LEVEL, player, hand);
                if (used.getObject() != stack) player.setItemInHand(hand, used.getObject());
                result = answered(used.getResult());
            }
            out.putInt("result", result);
            boolean opened = player.horizonMenu() != null && player.containerMenu != before;
            out.putInt("opened", (opened ? 2 : 0) + (opened && screens() && net.minecraft.client.gui.screens.HorizonScreens.has(player.containerMenu) ? 4 : 0));
            CompoundTag changed = new CompoundTag();
            for (int i = 0; i < had.length; i++) {
                net.minecraft.world.item.ItemStack now = inventory.getItem(i);
                if (!net.minecraft.world.item.ItemStack.matches(had[i], now)) changed.put(String.valueOf(i), now.saveOptional(REGISTRIES));
            }
            out.put("changed", changed);
        } finally {
            player.having(null, 0);
            player.bare(false);
        }
        return out;
    }

    /** How large the mod's own screen over the menu that player just opened is (HorizonScreens.size): its width then its height, 16 bits each; 0: it isn't known. */
    public static int screenSize(long most, long least) {
        net.minecraft.server.level.HorizonPlayer player = net.minecraft.server.level.HorizonPlayer.known(new java.util.UUID(most, least));
        return player == null || !screens() ? 0 : net.minecraft.client.gui.screens.HorizonScreens.size(player);
    }

    /** That player closed the menu they had open, or Horizon couldn't open it. */
    public static void menuClosed(long most, long least) {
        net.minecraft.server.level.HorizonPlayer player = net.minecraft.server.level.HorizonPlayer.known(new java.util.UUID(most, least));
        if (player != null) player.closeContainer();
    }

    /**
     * That player clicked a slot of the mod's menu that Horizon's has none of (HorizonScreens.click's number), a stack on their
     * cursor or none (an empty compound): the mod's own menu does it (AbstractContainerMenu.clicked). What comes back: `carried`, what is
     * on their cursor then, and `given`, what goes to their inventory: the Java's holds nothing of what they have, so all it holds after
     * the click is what the click put there. Null when it is no such number, or they have no menu of the mod's open.
     */
    public static CompoundTag menuClicked(long most, long least, int number, CompoundTag carried) {
        net.minecraft.server.level.HorizonPlayer player = net.minecraft.server.level.HorizonPlayer.known(new java.util.UUID(most, least));
        int slot = number >> 12 & (1 << 14) - 1, type = number >> 8 & 15;
        if ((number & net.minecraft.client.gui.screens.HorizonScreens.CLICK) == 0 || player == null || player.horizonMenu() == null) return null;
        net.minecraft.world.inventory.AbstractContainerMenu menu = player.containerMenu;
        net.minecraft.world.inventory.ClickType[] types = net.minecraft.world.inventory.ClickType.values();
        if (slot >= menu.slots.size() || type >= types.length) return null;
        player.bare(true);
        try {
            menu.setCarried(net.minecraft.world.item.ItemStack.parseOptional(REGISTRIES, carried));
            menu.clicked(slot, number & 255, types[type], player);
            CompoundTag out = new CompoundTag();
            out.put("carried", menu.getCarried().saveOptional(REGISTRIES));
            ListTag given = new ListTag();
            net.minecraft.world.entity.player.Inventory inventory = player.getInventory();
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                net.minecraft.world.item.ItemStack stack = inventory.removeItemNoUpdate(i);
                if (!stack.isEmpty()) given.add(stack.save(REGISTRIES));
            }
            out.put("given", given);
            return out;
        } finally {
            player.bare(false);
        }
    }

    /** Whether the mod has a screen of its own for the menu that player has open. */
    private static boolean screens() {
        net.minecraft.client.gui.screens.HorizonScreens.registered(screens -> {
            if (own() == null) return;
            String mod = own().getModId();
            net.neoforged.fml.common.HorizonSubscribers.client(mod, new net.neoforged.neoforge.client.event.RegisterMenuScreensEvent(screens));
            client(mod, new net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent());
            // The blocks' atlas, as once it is stitched.
            client(mod, new net.neoforged.neoforge.client.event.TextureAtlasStitchedEvent(new net.minecraft.client.renderer.texture.TextureAtlas(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS)));
        });
        return true;
    }

    /** An event of the client's for what the mod's screens are drawn with: what its listeners do besides (its renderers in the world) may refuse, and is said. */
    private static void client(String mod, net.neoforged.bus.api.Event event) {
        try {
            net.neoforged.fml.common.HorizonSubscribers.client(mod, event);
        } catch (UnsupportedOperationException | LinkageError e) {
            Throwable why = e;
            while (why.getCause() != null) why = why.getCause();
            com.mojang.logging.LogUtils.getLogger().warn(event.getClass().getSimpleName() + ": a listener of the mod's client stopped: " + why);
        }
    }

    /**
     * A frame of the mod's own screen over the menu that player has open: what it draws is written down (HorizonDrawing). The
     * window's size and the mouse, in the interface's pixels, the part of a tick gone, the client's ticks since the last frame,
     * the keys held (GLFW's bits), the stack on the cursor. False when the mod has no screen for it.
     */
    public static boolean screenFrame(long most, long least, int width, int height, int mouseX, int mouseY, float partialTick, int ticks, int held, CompoundTag carried) {
        net.minecraft.server.level.HorizonPlayer player = net.minecraft.server.level.HorizonPlayer.known(new java.util.UUID(most, least));
        if (player != null && player.horizonMenu() != null) player.containerMenu.setCarried(net.minecraft.world.item.ItemStack.parseOptional(REGISTRIES, carried));
        return player != null && screens() && net.minecraft.client.gui.screens.HorizonScreens.frame(player, width, height, mouseX, mouseY, partialTick, ticks, held);
    }

    /** What the player does over it (HorizonScreens.input's kinds): whether the screen took it. */
    public static boolean screenInput(int kind, double mouseX, double mouseY, int which, int scan, double x, double y, int held) {
        return net.minecraft.client.gui.screens.HorizonScreens.input(kind, mouseX, mouseY, which, scan, x, y, held);
    }

    /** Whether the screen asked to be closed since this was last asked. */
    public static boolean screenWantsClosing() {
        return net.minecraft.client.gui.screens.HorizonScreens.wantsClosing();
    }

    /** Horizon closed the screen. */
    public static void screenClosed() {
        net.minecraft.client.gui.screens.HorizonScreens.closing();
    }

    /**
     * The block at another position, beside a block entity's, changed, and tells its neighbours: the block of the state there
     * now is told, as a level tells it (BlockState.handleNeighborChanged).
     */
    public static void besideChanged(int x, int y, int z, String block, int fromX, int fromY, int fromZ, boolean moved) {
        BlockPos pos = new BlockPos(x, y, z);
        LEVEL.getBlockState(pos).handleNeighborChanged(LEVEL, pos, HorizonRegistries.block(block), new BlockPos(fromX, fromY, fromZ), moved);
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

    public static CompoundTag save(BlockEntity entity) {
        return entity.saveWithoutMetadata(REGISTRIES);
    }

    /**
     * What the item a broken block drops takes of its block entity, as the block's loot table copies it (`copies`, commas
     * between: "name", its custom name; "*", every component; else the component types): one of that item, saved as the
     * game saves a stack. Observed in a server on each of Mekanism's blocks, broken by a player, by the level and by an
     * explosion alike (essais' explore Broken): the block entity's components (collectComponents), those the table names,
     * given to the stack over its item's own (applyComponents), and its name when it has one.
     */
    public static CompoundTag packed(BlockEntity entity, String item, String copies) {
        net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse(item)));
        java.util.Set<String> types = new java.util.HashSet<>(java.util.Arrays.asList(copies.split(",")));
        if (types.contains("name") && entity instanceof net.minecraft.world.Nameable named && named.getCustomName() != null) {
            stack.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, named.getCustomName());
        }
        net.minecraft.core.component.DataComponentMap.Builder taken = net.minecraft.core.component.DataComponentMap.builder();
        for (net.minecraft.core.component.TypedDataComponent<?> held : entity.collectComponents()) {
            ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(held.type());
            if (types.contains("*") || id != null && types.contains(id.toString())) take(taken, held);
        }
        stack.applyComponents(taken.build());
        return (CompoundTag) stack.save(REGISTRIES);
    }

    private static <T> void take(net.minecraft.core.component.DataComponentMap.Builder taken, net.minecraft.core.component.TypedDataComponent<T> held) {
        taken.set(held.type(), held.value());
    }

    // ---- its item slots, which Horizon keeps (the block's container) ----

    /**
     * How many item slots the block entity has for Horizon's container: those of its own item handler with no side
     * (NeoForge's IItemHandler, which Mekanism's machines are themselves), else none.
     */
    public static int slots(BlockEntity entity) {
        return entity instanceof net.neoforged.neoforge.items.IItemHandler h ? h.getSlots() : 0;
    }

    /**
     * What its slot `slot` holds as a slot of Horizon's can hold it, saved as the game saves a stack (ItemStack.saveOptional): an
     * empty compound for nothing. One holding more than a stack of its item (a bin's) shows a stack, or an item less while it
     * takes one more: a hopper of Horizon's then finds room there as long as the mod's slot has some.
     */
    public static CompoundTag slotItem(BlockEntity entity, int slot) {
        net.neoforged.neoforge.items.IItemHandler handler = (net.neoforged.neoforge.items.IItemHandler) entity;
        net.minecraft.world.item.ItemStack stack = handler.getStackInSlot(slot);
        int most = stack.getMaxStackSize();
        if (!stack.isEmpty() && stack.getCount() >= most) {
            boolean room = most > 1 && handler.insertItem(slot, stack.copyWithCount(1), true).isEmpty();
            if (room || stack.getCount() > most) stack = stack.copyWithCount(room ? most - 1 : most);
        }
        return (CompoundTag) stack.saveOptional(REGISTRIES);
    }

    /**
     * Its slot `slot` changed in Horizon, from what the stack saved as `was` is to what `now` is (an empty compound: nothing):
     * the same change made to what it holds here, which is that stack, or more of it (slotItem), or was changed here meanwhile;
     * `now` itself where the two aren't of one item. What Horizon has is then what was seen of it, so that what differs goes
     * back there.
     */
    public static void slotChanged(BlockEntity entity, net.minecraft.world.item.ItemStack[] seen, int slot, CompoundTag was, CompoundTag now) {
        if (!(entity instanceof net.neoforged.neoforge.items.IItemHandlerModifiable handler)) return;
        net.minecraft.world.item.ItemStack held = handler.getStackInSlot(slot), before = net.minecraft.world.item.ItemStack.parseOptional(REGISTRIES, was),
                after = net.minecraft.world.item.ItemStack.parseOptional(REGISTRIES, now), kind = before.isEmpty() ? after : before;
        boolean one = held.getCount() != before.getCount() && (held.isEmpty() || net.minecraft.world.item.ItemStack.isSameItemSameComponents(held, kind))
                && (after.isEmpty() || net.minecraft.world.item.ItemStack.isSameItemSameComponents(after, kind));
        int more = after.getCount() - before.getCount(), count = held.getCount() + more;
        if (!one) handler.setStackInSlot(slot, after.copy());
        else if (held.getCount() <= kind.getMaxStackSize()) handler.setStackInSlot(slot, count <= 0 ? net.minecraft.world.item.ItemStack.EMPTY : kind.copyWithCount(count));
        else if (more > 0) handler.insertItem(slot, kind.copyWithCount(more), false);
        else if (more < 0) handler.extractItem(slot, -more, false);
        seen[slot] = after;
    }

    /** Its slots set to what they held when they were looked at (sawSlot). */
    public static void slotsBack(BlockEntity entity, net.minecraft.world.item.ItemStack[] seen) {
        if (!(entity instanceof net.neoforged.neoforge.items.IItemHandlerModifiable handler)) return;
        for (int i = 0; i < seen.length; i++) handler.setStackInSlot(i, seen[i].copy());
    }

    /** For so many slots, what each held when it was last looked at (a copy): nothing yet. */
    public static net.minecraft.world.item.ItemStack[] slotsSeen(int slots) {
        return new net.minecraft.world.item.ItemStack[slots];
    }

    /** The first slot from `from` on that no longer holds what it did, which is then what was seen of it; -1 when there is none. */
    public static int changedSlot(BlockEntity entity, net.minecraft.world.item.ItemStack[] seen, int from) {
        net.neoforged.neoforge.items.IItemHandler handler = (net.neoforged.neoforge.items.IItemHandler) entity;
        for (int i = from; i < seen.length; i++) {
            net.minecraft.world.item.ItemStack now = handler.getStackInSlot(i), before = seen[i] == null ? net.minecraft.world.item.ItemStack.EMPTY : seen[i];
            if (net.minecraft.world.item.ItemStack.matches(before, now)) continue;
            seen[i] = now.copy();
            return i;
        }
        return -1;
    }

    /** The slot looked at: what it holds now is what was seen of it. */
    public static void sawSlot(BlockEntity entity, net.minecraft.world.item.ItemStack[] seen, int slot) {
        seen[slot] = ((net.neoforged.neoforge.items.IItemHandler) entity).getStackInSlot(slot).copy();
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

    // ---- the crafting recipes of the mod's own kinds ----

    /** One of them read with the items it takes, once the world's data is (HorizonCrafting.read). */
    public static void craftingRead(String serializer, String file) {
        net.minecraft.world.item.crafting.HorizonCrafting.read(serializer, file);
    }

    /** What a crafting grid gives by one of them; null when it doesn't match (HorizonCrafting.craft). */
    public static CompoundTag craft(String serializer, String file, int width, int height, CompoundTag cells) {
        return net.minecraft.world.item.crafting.HorizonCrafting.craft(LEVEL, serializer, file, width, height, cells);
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
}
