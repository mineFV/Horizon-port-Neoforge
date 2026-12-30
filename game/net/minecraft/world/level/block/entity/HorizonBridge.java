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
    /** The levels of Horizon's server the mod's Java knows, by their dimension: one object for each, made the first time it is met. */
    private static volatile java.util.TreeMap<String, ServerLevel> LEVELS = new java.util.TreeMap<>();

    /** One more, in another map: whoever goes through the last one (the mod's own threads) doesn't see it change. */
    private static synchronized void levelAdded(String dimension, ServerLevel level) {
        java.util.TreeMap<String, ServerLevel> next = new java.util.TreeMap<>(LEVELS);
        next.put(dimension, level);
        LEVELS = next;
    }

    /** That one alone, in another map too. */
    private static synchronized void levelKept(String dimension) {
        java.util.TreeMap<String, ServerLevel> next = new java.util.TreeMap<>();
        if (LEVELS.containsKey(dimension)) next.put(dimension, LEVELS.get(dimension));
        LEVELS = next;
    }

    private static final String OVERWORLD = "minecraft:overworld";
    /** The one what runs now runs in: the one this turn's world answers of (here), or that of what Horizon's side tells of next (to). */
    static ServerLevel LEVEL = of(OVERWORLD);

    static ServerLevel of(String dimension) {
        ServerLevel known = LEVELS.get(dimension);
        if (known == null) {
            known = new ServerLevel(dimension);
            levelAdded(dimension, known);
            // One that appears once the server runs is loaded then.
            if (runs) ticked(new net.neoforged.neoforge.event.level.LevelEvent.Load(known), "LevelEvent.Load");
        }
        return known;
    }

    /** Whether a server runs, whose levels were told loaded. */
    private static boolean runs;

    /** Before the mod loads: whether this is a player's game (its server is in it), else a dedicated server's. */
    public static void dist(boolean client) {
        net.neoforged.fml.loading.HorizonDist.is(client);
    }

    /** A turn of the mod's Java begins, whose world answers of that dimension's level. */
    public static void here(String dimension) {
        LEVEL = of(dimension);
        net.minecraft.world.level.HorizonWorld.answers(LEVEL);
    }

    /** What Horizon's side tells of from now on is in that dimension; the world still answers of the turn's. */
    public static void to(String dimension) {
        LEVEL = of(dimension);
    }

    /** Horizon's server's levels, the overworld first; those known already when no world says which there are. */
    public static java.util.List<ServerLevel> levels() {
        java.util.List<ServerLevel> all = new java.util.ArrayList<>();
        all.add(of(OVERWORLD));
        String said = net.minecraft.world.level.HorizonAsk.ask("levels");
        java.util.Collection<String> ids = said == null || said.isEmpty() ? new java.util.ArrayList<>(LEVELS.keySet()) : java.util.List.of(said.split(","));
        for (String id : ids) if (!id.equals(OVERWORLD)) all.add(of(id));
        return all;
    }

    /** That of a dimension; null when Horizon's server has none. */
    public static ServerLevel level(String dimension) {
        ServerLevel known = LEVELS.get(dimension);
        if (known != null) return known;
        return "true".equals(net.minecraft.world.level.HorizonAsk.ask("haslevel " + dimension)) ? of(dimension) : null;
    }
    /** What a block entity's load and save are given: nothing of it is read by the stand-ins. */
    static final HolderLookup.Provider REGISTRIES = net.minecraft.core.HorizonAccess.INSTANCE;

    private HorizonBridge() {}

    /**
     * A mod's event bus, which its constructor is given: registering on it has nothing to do here (DeferredRegister).
     * Asked first, so the loading of the first begins: no tag holds anything until it is over (HorizonTags).
     */
    public static net.neoforged.bus.api.IEventBus bus() {
        if (own() != null) return new net.neoforged.bus.api.HorizonEventBus();
        net.minecraft.tags.HorizonTags.unbound(true);
        net.minecraft.core.HorizonRegistry.horizonLists(new net.minecraft.core.HorizonGameWhole());
        // Horizon's stacks are Minecraft 26.3's.
        net.minecraft.core.component.HorizonComponentCodecs.later();
        return new net.neoforged.bus.api.HorizonEventBus();
    }

    /** A mod's container, from its neoforge.mods.toml, which its constructor may be given with its bus: that mod is the active one until the next (capabilities, once all are made). */
    public static net.neoforged.fml.ModContainer container(String modId, String version, String displayName, net.neoforged.bus.api.IEventBus bus) {
        net.neoforged.fml.ModContainer made = new net.neoforged.fml.HorizonModContainer(modId, version, displayName, bus);
        net.neoforged.fml.HorizonModContainer.horizonActive(made);
        return made;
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
     * the rest is there. RegisterTicketControllersEvent comes after the capabilities.
     */
    public static void capabilities(boolean loadConfigs) {
        net.neoforged.fml.HorizonModContainer.horizonActive(null);
        for (net.neoforged.fml.HorizonModContainer mod : mods()) {
            net.neoforged.fml.common.HorizonSubscribers.register(mod.getModId(), mod.getEventBus(),
                    e -> com.mojang.logging.LogUtils.getLogger().warn("@EventBusSubscriber: " + e.getMessage()));
        }
        try {
            told(net.neoforged.neoforge.registries.HorizonRegistries.newRegistryEvent());
            for (net.neoforged.neoforge.registries.RegisterEvent event : net.neoforged.neoforge.registries.HorizonRegistries.registerEvents()) {
                told(event);
                if (event.getRegistry() instanceof net.minecraft.core.HorizonRegistry<?> filled) filled.horizonFill();
            }
            sent(new net.neoforged.neoforge.registries.DataPackRegistryEvent.NewRegistry(), "DataPackRegistryEvent.NewRegistry");
            // Observed, with those that follow (essais' explore ModEvents): before the configs are read.
            java.util.Map<net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.LivingEntity>, net.minecraft.world.entity.ai.attributes.AttributeSupplier> living = new java.util.HashMap<>();
            sent(new net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent(living), "EntityAttributeCreationEvent");
            net.minecraft.world.entity.ai.attributes.DefaultAttributes.horizonCreated(living);
            for (net.neoforged.fml.HorizonModContainer mod : mods()) if (loadConfigs) mod.horizonLoadConfigs();
            work("Common Setup", (mod, queue) -> new net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent(mod, queue));
            told(net.neoforged.neoforge.capabilities.HorizonCapabilities.event());
            sent(net.neoforged.neoforge.common.world.chunk.HorizonTickets.event(), "RegisterTicketControllersEvent");
            sent(HorizonDataMaps.event(), "RegisterDataMapTypesEvent");
            sent(new net.neoforged.neoforge.event.ModifyDefaultComponentsEvent(), "ModifyDefaultComponentsEvent");
            work("Enqueue IMC", (mod, queue) -> new net.neoforged.fml.event.lifecycle.InterModEnqueueEvent(mod, queue));
            work("Process IMC", (mod, queue) -> new net.neoforged.fml.event.lifecycle.InterModProcessEvent(mod, queue));
            sent(new net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent(), "RegisterPayloadHandlersEvent");
        } finally {
            net.minecraft.tags.HorizonTags.unbound(false);
        }
    }

    /** Each of the package's mods, in the order NeoForge loads them. */
    private static java.util.List<net.neoforged.fml.HorizonModContainer> mods() {
        return net.neoforged.fml.ModList.get().horizonMods();
    }

    /** An event given to each mod's bus in turn, that mod the active one; what a listener refuses stops it. */
    private static void told(net.neoforged.bus.api.Event event) {
        for (net.neoforged.fml.HorizonModContainer mod : mods()) {
            net.neoforged.fml.ModContainer before = net.neoforged.fml.HorizonModContainer.horizonActive(mod);
            try {
                mod.getEventBus().post(event);
            } finally {
                net.neoforged.fml.HorizonModContainer.horizonActive(before);
            }
        }
    }

    /** The same, a listener that refuses passed by (posted). */
    private static void sent(net.neoforged.bus.api.Event event, String name) {
        for (net.neoforged.fml.HorizonModContainer mod : mods()) {
            net.neoforged.fml.ModContainer before = net.neoforged.fml.HorizonModContainer.horizonActive(mod);
            try {
                posted(mod.getEventBus(), event, name);
            } finally {
                net.neoforged.fml.HorizonModContainer.horizonActive(before);
            }
        }
    }

    /** An event of the loading's, each mod's own, then the work their listeners left run; work that throws is said (DeferredWorkQueue), the rest ran. */
    private static void work(String name,
            java.util.function.BiFunction<net.neoforged.fml.ModContainer, net.neoforged.fml.DeferredWorkQueue, net.neoforged.fml.event.lifecycle.ParallelDispatchEvent> each) {
        net.neoforged.fml.DeferredWorkQueue queue = new net.neoforged.fml.DeferredWorkQueue(name);
        for (net.neoforged.fml.HorizonModContainer mod : mods()) {
            net.neoforged.fml.ModContainer before = net.neoforged.fml.HorizonModContainer.horizonActive(mod);
            try {
                net.neoforged.fml.event.lifecycle.ParallelDispatchEvent event = each.apply(mod, queue);
                name = event.description();
                posted(mod.getEventBus(), event, name);
            } finally {
                net.neoforged.fml.HorizonModContainer.horizonActive(before);
            }
        }
        try {
            queue.runTasks();
        } catch (RuntimeException e) {
            for (Throwable failed : e.getSuppressed()) com.mojang.logging.LogUtils.getLogger().warn(name + ": its work stopped, the rest ran: " + net.minecraft.HorizonRefused.why(failed));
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
        if (!reload) net.neoforged.neoforge.registries.HorizonDataRegistries.read();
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
                if (HorizonDataMaps.waits(registry)) continue;
                HorizonDataMaps.fill(registry);
                posted(net.neoforged.neoforge.common.NeoForge.EVENT_BUS, HorizonDataMaps.updated(registry), "DataMapsUpdatedEvent");
            }
            String lacks = net.minecraft.world.item.crafting.HorizonRecipes.lacks(recipes);
            if (lacks != null && SAID.add(lacks)) com.mojang.logging.LogUtils.getLogger().warn(lacks);
        } finally {
            side(before);
        }
    }

    /**
     * In the game of one who plays on another's server: that server's data is there. What a client has of it: its recipes, its tags, its data maps (this package's own files here, not those of a data pack of
     * the server's world), and its mods told of each on the game's bus: Mekanism lets its caches of them go. No listener of a server's own reading runs here.
     */
    public static void dataReceived() {
        newItems();
        net.minecraft.tags.HorizonTags.reading();
        net.minecraft.tags.HorizonTags.bound();
        net.minecraft.world.item.crafting.RecipeManager recipes = net.minecraft.world.item.crafting.RecipeManager.horizonMade();
        net.minecraft.world.item.crafting.HorizonCrafting.forget();
        net.minecraft.world.item.crafting.HorizonRecipes.ask();
        recipes.horizonFilled();
        HorizonDataMaps.read();
        net.minecraft.server.HorizonServer.recipes(recipes);
        for (ResourceKey<?> registry : HorizonDataMaps.registries()) {
            if (!HorizonDataMaps.sent(registry)) continue;
            HorizonDataMaps.fill(registry, true);
            posted(net.neoforged.neoforge.common.NeoForge.EVENT_BUS, HorizonDataMaps.synced(registry), "DataMapsUpdatedEvent");
        }
        posted(net.neoforged.neoforge.common.NeoForge.EVENT_BUS, new net.neoforged.neoforge.client.event.RecipesUpdatedEvent(recipes), "RecipesUpdatedEvent");
        posted(net.neoforged.neoforge.common.NeoForge.EVENT_BUS, new net.neoforged.neoforge.event.TagsUpdatedEvent(net.minecraft.core.HorizonAccess.INSTANCE, true, false), "TagsUpdatedEvent");
    }

    /** One of the mod's reload listeners run, its data read. */
    private static void reload(net.minecraft.server.packs.resources.PreparableReloadListener listener) {
        String why;
        if (listener instanceof net.minecraft.server.packs.resources.ResourceManagerReloadListener own) {
            try {
                own.onResourceManagerReload(new net.minecraft.server.packs.resources.HorizonResources());
                return;
            } catch (RuntimeException e) {
                why = "stopped: " + net.minecraft.HorizonRefused.why(e);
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

    /** The mods' configs, each mod's in their order. */
    private static java.util.List<net.neoforged.fml.config.ModConfig> configs() {
        java.util.List<net.neoforged.fml.config.ModConfig> all = new java.util.ArrayList<>();
        for (net.neoforged.fml.HorizonModContainer mod : mods()) all.addAll(mod.horizonConfigs());
        return all;
    }

    public static int configCount() {
        return configs().size();
    }

    /** A config's kind, as its file's name has it: "common", "client", "server" or "startup". */
    public static String configKind(int i) {
        return configs().get(i).getType().extension();
    }

    public static String configFile(int i) {
        return configs().get(i).getFileName();
    }

    /** The text NeoForge writes for a new file of that config. */
    public static String configText(int i) {
        String file = configFile(i);
        for (net.neoforged.fml.HorizonModContainer mod : mods()) {
            String text = mod.horizonDefaultText(file);
            if (text != null) return text;
        }
        return null;
    }

    /** A config's file read (again, when reloading): false when the mod has no config of that file. */
    public static boolean configLoad(String file, String text, boolean reloading) {
        for (net.neoforged.fml.HorizonModContainer mod : mods()) if (mod.horizonLoadConfig(file, text, reloading)) return true;
        return false;
    }

    public static Level level() {
        return LEVEL;
    }

    /** The server's first (MinecraftServer.overworld): what a mod keeps for the whole server is kept there. */
    public static ServerLevel serverLevel() {
        return of(OVERWORLD);
    }

    // ---- the server starts and stops ----

    /**
     * Horizon's server has opened its world: what NeoForge tells the mods of a server starting, on NeoForge.EVENT_BUS and in its
     * order (observed: essais' explore Lifecycles): it is about to start, its level is loaded, it starts, it has started. `kept` is what
     * the world keeps of the mod's saved data (savedData), by name; null for none.
     */
    public static void serverStarted(CompoundTag kept) {
        net.minecraft.server.HorizonServer server = net.minecraft.server.HorizonServer.start();
        java.util.List<ServerLevel> levels = levels();
        for (ServerLevel level : levels) level.horizonDataStorage(new net.minecraft.world.level.storage.DimensionDataStorage(null, null, REGISTRIES));
        attached = new CompoundTag();
        names = new CompoundTag();
        players = new CompoundTag();
        if (kept != null) {
            for (String name : kept.getAllKeys()) {
                // Another level's than the overworld's: its dimension before the name.
                int bar = name.indexOf(OF_LEVEL);
                ServerLevel whose = bar < 0 ? null : of(name.substring(0, bar));
                String own = name.substring(bar + 1);
                if (whose != null && own.equals(ATTACHED)) {
                    attached.put(name, kept.getCompound(name));
                    whose.horizonAttached(kept.getCompound(name));
                } else if (whose != null) whose.getDataStorage().horizonSaved(own, kept.getCompound(name));
                else if (name.equals(ATTACHED)) {
                    attached.put(name, kept.getCompound(name));
                    of(OVERWORLD).horizonAttached(kept.getCompound(name));
                } else if (name.equals(PLAYERS)) {
                    players = kept.getCompound(name);
                    for (String uuid : players.getAllKeys()) net.minecraft.server.level.HorizonPlayer.attachedBefore(java.util.UUID.fromString(uuid), players.getCompound(uuid));
                } else if (name.equals(NAMES)) {
                    names = kept.getCompound(name);
                    for (String uuid : names.getAllKeys()) net.minecraft.server.level.HorizonPlayer.joined(java.util.UUID.fromString(uuid), names.getString(uuid));
                }
                else of(OVERWORLD).getDataStorage().horizonSaved(name, kept.getCompound(name));
            }
        }
        permissions();
        ticked(new net.neoforged.neoforge.event.server.ServerAboutToStartEvent(server), "ServerAboutToStartEvent");
        for (ServerLevel level : levels) ticked(new net.neoforged.neoforge.event.level.LevelEvent.Load(level), "LevelEvent.Load");
        runs = true;
        ticked(new net.neoforged.neoforge.event.server.ServerStartingEvent(server), "ServerStartingEvent");
        ticked(new net.neoforged.neoforge.event.server.ServerStartedEvent(server), "ServerStartedEvent");
    }

    /** The permissions there are, asked of the mods once: as a server starts, or before, when Horizon asks who may use the mod's commands (commands). */
    private static void permissions() {
        if (!net.neoforged.neoforge.server.permission.PermissionAPI.getRegisteredNodes().isEmpty()) return;
        net.neoforged.neoforge.server.permission.events.PermissionGatherEvent.Nodes nodes = new net.neoforged.neoforge.server.permission.events.PermissionGatherEvent.Nodes();
        ticked(nodes, "PermissionGatherEvent.Nodes");
        net.neoforged.neoforge.server.permission.PermissionAPI.horizonRegister(nodes.getNodes());
    }

    /**
     * It is about to stop: its level still there, its block entities not yet saved a last time. Then all leave it, and one who leaves closes the menu they have open, which Horizon
     * tells of but as its server stops (its Hooks::player_container_close's documentation).
     */
    public static void serverStopping() {
        ticked(new net.neoforged.neoforge.event.server.ServerStoppingEvent(net.minecraft.server.HorizonServer.start()), "ServerStoppingEvent");
        for (net.minecraft.server.level.HorizonPlayer player : net.minecraft.server.level.HorizonPlayer.all()) {
            try {
                player.closeContainer();
            } catch (UnsupportedOperationException | LinkageError e) {
                com.mojang.logging.LogUtils.getLogger().warn("a menu open as the server stops isn't closed: " + net.minecraft.HorizonRefused.why(e));
            }
        }
    }

    /**
     * It has stopped: its level goes, then it, and nothing of them is left here for the next one, a player who opens another world in
     * the same game: the mod lets its own go as it hears of it.
     */
    public static void serverStopped() {
        net.minecraft.server.HorizonServer server = net.minecraft.server.HorizonServer.start();
        for (ServerLevel level : LEVELS.values()) ticked(new net.neoforged.neoforge.event.level.LevelEvent.Unload(level), "LevelEvent.Unload");
        runs = false;
        ticked(new net.neoforged.neoforge.event.server.ServerStoppedEvent(server), "ServerStoppedEvent");
        net.minecraft.server.HorizonServer.stopped();
        net.minecraft.world.entity.HorizonEntities.forgetAll();
        net.minecraft.server.level.HorizonPlayer.forgetAll();
        net.neoforged.neoforge.common.world.chunk.HorizonTickets.gone();
        for (ServerLevel level : LEVELS.values()) level.horizonGone();
        // Another world's levels are others, but the first, which there always is.
        levelKept(OVERWORLD);
        here(OVERWORLD);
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
    /** Between a dimension and the name of what its level keeps, for any but the overworld. */
    private static final char OF_LEVEL = '|';
    /** What the mod attached to each level, as the world has it, by the name it is kept under. */
    private static CompoundTag attached = new CompoundTag();

    /**
     * The mod's saved data (SavedData) that changed since this was last asked, by name, saved as the game saves it, and what it attached
     * to the level, under NeoForge's key for it, when that isn't what it was.
     */
    public static CompoundTag savedData() {
        CompoundTag out = new CompoundTag();
        for (ServerLevel level : LEVELS.values()) {
            String whose = level.horizonName().equals(OVERWORLD) ? "" : level.horizonName() + OF_LEVEL;
            level.getDataStorage().save();
            for (java.util.Map.Entry<String, CompoundTag> e : level.getDataStorage().horizonTaken().entrySet()) out.put(whose + e.getKey(), e.getValue());
            CompoundTag now = level.serializeAttachments(REGISTRIES);
            if (now == null) now = new CompoundTag();
            if (!now.equals(attached.getCompound(whose + ATTACHED))) {
                attached.put(whose + ATTACHED, now);
                out.put(whose + ATTACHED, now.copy());
            }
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
        if (!post) net.minecraft.tags.HorizonTags.ahead();
        if (!post) net.minecraft.world.item.enchantment.HorizonEnchantments.ahead();
        if (!post) net.neoforged.neoforge.common.world.chunk.HorizonTickets.tick();
        // What the mod's screens sent since the last tick, as a server handles its packets before its levels tick.
        if (!post) net.neoforged.neoforge.network.registration.HorizonPayloads.handleAll(failed -> com.mojang.logging.LogUtils.getLogger().warn(failed));
        if (!post) {
            for (ResourceKey<?> registry : HorizonDataMaps.due()) {
                HorizonDataMaps.fill(registry);
                posted(net.neoforged.neoforge.common.NeoForge.EVENT_BUS, HorizonDataMaps.updated(registry), "DataMapsUpdatedEvent");
            }
        }
        java.util.function.BooleanSupplier hasTime = net.minecraft.world.level.HorizonWorld::hasTime;
        net.neoforged.neoforge.event.tick.ServerTickEvent event = post ? new net.neoforged.neoforge.event.tick.ServerTickEvent.Post(hasTime, server)
                : new net.neoforged.neoforge.event.tick.ServerTickEvent.Pre(hasTime, server);
        if (post) menusTell();
        if (post) HorizonAfar.changesTold(failed -> {
            if (SAID.add(failed)) com.mojang.logging.LogUtils.getLogger().warn(failed);
        });
        if (post && HorizonAfar.guests > 0) HorizonAfar.entitiesChanged();
        ticked(event, post ? "ServerTickEvent.Post" : "ServerTickEvent.Pre");
        if (post && ++ticks % 1200 == 0) net.minecraft.world.entity.HorizonEntities.purge();
    }

    /** The menu each player has open looks for what changed, to tell their client, as the game has it do each tick of theirs (its slots' stacks are Horizon's to send). */
    private static void menusTell() {
        for (net.minecraft.server.level.HorizonPlayer player : net.minecraft.server.level.HorizonPlayer.all()) {
            // One just opened is laid out first (menusOpened, menuLayout): its client may have a menu of its own to tell.
            if (player.horizonMenu() == null || player.horizonOpened) continue;
            try {
                player.containerMenu.broadcastChanges();
            } catch (UnsupportedOperationException | LinkageError e) {
                String reason = player.containerMenu.getClass().getSimpleName() + ": what changed in it isn't told its client: " + net.minecraft.HorizonRefused.why(e);
                if (SAID.add(reason)) com.mojang.logging.LogUtils.getLogger().warn(reason);
            }
        }
    }

    private static int ticks;

    /**
     * A level of Horizon's ticks: before it does (LevelTickEvent.Pre) or after (Post), on NeoForge.EVENT_BUS, as NeoForge
     * sends them around each level's tick: the one this turn is in.
     */
    public static void levelTick(boolean post) {
        java.util.function.BooleanSupplier hasTime = net.minecraft.world.level.HorizonWorld::hasTime;
        ticked(post ? new net.neoforged.neoforge.event.tick.LevelTickEvent.Post(hasTime, LEVEL) : new net.neoforged.neoforge.event.tick.LevelTickEvent.Pre(hasTime, LEVEL),
                post ? "LevelTickEvent.Post" : "LevelTickEvent.Pre");
        if (!post) LEVEL.horizonBlockEvents();
        if (!post) LEVEL.horizonFlows();
        if (!post) net.minecraft.world.entity.HorizonEntities.tickAlone(LEVEL);
    }

    /** A tick of one of the mod's own entities, by Horizon's number (HorizonEntities.tick): what it saves of itself, now and then and when that changed. */
    public static CompoundTag entityTick(int number) {
        return net.minecraft.world.entity.HorizonEntities.tick(number);
    }

    /** Horizon's level has one of the mod's own no more. */
    public static void entityLeft(int number) {
        net.minecraft.world.entity.HorizonEntities.left(number);
    }

    /** As the server stops: what each of the mod's own there saves of itself, by Horizon's number, when that changed since it was last written. */
    public static CompoundTag entitySaves() {
        return net.minecraft.world.entity.HorizonEntities.saves();
    }

    /** The mod's Java goes back to Horizon: what it changed of the stacks it was given goes there, and what it knew of entities is asked again. */
    /** The events of the game's one of the mod's listeners hears (HorizonEvents), by their names there. */
    public static String heard() {
        return HorizonEvents.heard();
    }

    /** What is on the cursor of each player whose menu a message of its screen's changed it in, since this was last asked (HorizonPayloads), by their UUID; null when it is so of none. */
    private static CompoundTag cursors() {
        CompoundTag out = null;
        for (net.minecraft.server.level.HorizonPlayer player : net.minecraft.server.level.HorizonPlayer.all()) {
            if (!player.horizonCarries) continue;
            player.horizonCarries = false;
            if (player.horizonMenu() == null) continue;
            if (out == null) out = new CompoundTag();
            out.put(player.getUUID().toString(), player.containerMenu.getCarried().saveOptional(REGISTRIES));
        }
        return out;
    }

    /** One of them happens: what its listeners made of it. */
    public static CompoundTag event(String name, CompoundTag about) {
        sided = false;
        if (name.equals("cursors")) return cursors();
        if (name.startsWith("item_") || name.startsWith("block_") || name.startsWith("entity_") || name.startsWith("icon_") || name.equals("cauldrons") || name.equals("creative_tab")) return HorizonSays.answer(name, about);
        return HorizonEvents.post(name, about);
    }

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
    static void ticked(net.neoforged.bus.api.Event event, String name) {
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
        if (net.neoforged.neoforge.network.registration.HorizonPayloads.away) return HorizonAfar.made(made);
        if (saved != null) made.loadWithComponents(saved, REGISTRIES);
        made.setLevel(LEVEL);
        made.clearRemoved();
        return made;
    }

    /** The one kept there goes, on a client whose server is another game's: told so, and Horizon's side lets it go too. */
    static void letGo(BlockPos pos) {
        removeBlockEntity(LEVEL, pos);
        net.minecraft.world.level.HorizonWorld.ask(LEVEL, "gone " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
    }

    static java.util.List<BlockPos> keptPlaces() {
        return java.util.List.copyOf(LEVEL.horizonKept.keySet());
    }

    /** This game's client is in a world: of its own server's, or of another game's (`away`); then its player is made here, whom its server's Java has there. In none: the name is null. */
    public static void clientOf(long most, long least, String name, boolean away) {
        if (net.neoforged.neoforge.network.registration.HorizonPayloads.away) HorizonAfar.left();
        HorizonAfar.on(away && name != null);
        if (net.neoforged.neoforge.network.registration.HorizonPayloads.away) net.minecraft.client.HorizonClient.player(player(most, least, name));
    }

    /** A block of the mod's with a block entity is in sight of a client whose server is another game's (HorizonAfar.seen). */
    public static boolean clientSees(int x, int y, int z) {
        return HorizonAfar.seen(new BlockPos(x, y, z));
    }

    /** What Horizon's menu holds, on a client whose server is another game's (HorizonAfar.slots). */
    public static void clientSlots(CompoundTag held) {
        HorizonAfar.slots(held);
    }

    /** So many play on this server from another game. */
    public static void guests(int n) {
        HorizonAfar.guests = n;
    }

    /** One of them is shown an entity of the mod's own, or no more (HorizonAfar.entity). */
    public static void entityShown(long most, long least, String name, int number, boolean shown) {
        HorizonAfar.entity(player(most, least, name), number, shown);
    }

    /** One of them was sent a chunk with those block entities of the mod's (HorizonAfar.chunk). */
    public static void chunkSent(long most, long least, String name, String places) {
        HorizonAfar.chunk(player(most, least, name), LEVEL, places);
    }

    /** For another of the mod's threads (LevelChunk.getBlockEntity): one kept there, if any. */
    public static BlockEntity keptAt(Level level, BlockPos pos) {
        return server(level).horizonKept.get(pos.immutable());
    }

    /** The server's level that is that one, or that a client shows: in a client's turn, the turn's. */
    private static ServerLevel server(Level level) {
        return level instanceof ServerLevel own ? own : LEVEL;
    }

    /**
     * Kept for its position once made (make): the level finds it there from now on, before the stack its block was placed
     * from is given to it and before its onLoad, as in a server. A neighbour's cache asks again: its clearRemoved
     * invalidated the capabilities there. One still kept there is told it is removed, as the one a level replaces is
     * (observed: essais' explore Removals).
     */
    public static void keep(BlockEntity entity) {
        BlockEntity before = server(entity.getLevel()).horizonKept.put(entity.getBlockPos().immutable(), entity);
        if (before != null && before != entity) before.setRemoved();
    }

    /** The position whose block is being removed (removed), and its level: its block entity is still found there, the block already another. */
    private static BlockPos removing;
    private static ServerLevel removingIn;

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
        removed(LEVEL, new BlockPos(x, y, z), moved);
    }

    public static void removed(ServerLevel level, BlockPos pos, boolean moved) {
        BlockEntity entity = level.horizonKept.get(pos);
        if (entity == null) return;
        BlockState was = entity.getBlockState();
        BlockState now = null;
        try {
            now = level.getBlockState(pos);
        } catch (RuntimeException e) {
            // Horizon's side can't say what is there (no level known yet).
        }
        if (now == null || now.getBlock() == was.getBlock()) now = HorizonRegistries.block("minecraft:air").defaultBlockState();
        removing = pos;
        removingIn = level;
        try {
            was.onRemove(level, pos, now, moved);
        } finally {
            removing = null;
            removeBlockEntity(level, pos);
            HorizonAfar.gone(level, pos);
        }
    }

    /**
     * The chunk of the block entity kept at that position was unloaded: what NeoForge tells it then (observed: essais'
     * explore Unloads), its onChunkUnloaded, then setRemoved, the level no longer finding it.
     */
    public static void unloaded(int x, int y, int z) {
        BlockEntity entity = LEVEL.horizonKept.remove(new BlockPos(x, y, z));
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
        removeBlockEntity(LEVEL, new BlockPos(x, y, z));
    }

    /** Level.removeBlockEntity: the block entity kept there no longer found, then told it is removed. */
    public static void removeBlockEntity(ServerLevel level, BlockPos pos) {
        BlockEntity entity = level.horizonKept.remove(pos);
        if (entity != null) entity.setRemoved();
    }

    /**
     * The block entity at a position, as a level finds it (Level.getBlockEntity): the one kept there, while the block
     * there is still its block, its state following the world's as a tick's does (tickWith); null when the block there is
     * another one (but while its own removal is told: removed; once it has let go, the one of the block there now). Where none is kept and the block is one of the mod's with a block
     * entity, Horizon's side makes the one its world has there ("find": one that hasn't ticked yet since its chunk was loaded or its
     * block was set, or that never does), and keeps it.
     */
    public static BlockEntity at(Level level, BlockPos pos) {
        ServerLevel own = server(level);
        BlockEntity kept = own.horizonKept.get(pos);
        if (kept != null && pos.equals(removing) && own == removingIn) return kept;
        BlockState state = level.getBlockState(pos);
        if (kept == null) {
            Block block = state.getBlock();
            if (block.horizonOther()) return HorizonGameBlockEntity.at(level, pos, state);
            if (!(block instanceof EntityBlock) || !own.horizonFinding.add(pos.immutable())) return null;
            try {
                if (!"true".equals(net.minecraft.world.level.HorizonWorld.ask(own, "find " + pos.getX() + " " + pos.getY() + " " + pos.getZ()))) return null;
            } finally {
                own.horizonFinding.remove(pos);
            }
            kept = own.horizonKept.get(pos);
            if (kept == null) return null;
        }
        if (state.getBlock() != kept.getBlockState().getBlock()) return null;
        if (state != kept.getBlockState()) kept.setBlockState(state);
        return kept;
    }

    /**
     * What NeoForge does once a block entity is in a loaded chunk, at the level's next tick, before it ticks: its
     * onLoad (Mekanism's machines set up their sides there).
     */
    public static void onLoad(BlockEntity entity) {
        entity.onLoad();
        if (entity.getLevel() instanceof ServerLevel level) HorizonAfar.updated(level, entity.getBlockPos());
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
        player.horizonOpened = false;
        return (result.consumesAction() ? 1 : 0) + (opened ? 2 : 0) + (opened && screens() && net.minecraft.client.gui.screens.HorizonScreens.has(player.containerMenu) ? 4 : 0);
    }

    // ---- an item used ----

    /** Whether what runs answered as each side does (sidedSuccess): its client would swing the hand. */
    private static boolean sided;

    public static void sided() {
        sided = true;
    }

    static int answered(net.minecraft.world.InteractionResult result) {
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
    /** Whether what runs has had a block item's block put somewhere (BlockItem.place): Horizon's to do, which it does when it is told to go on. */
    private static boolean places;
    /** Where, and in which state. */
    private static BlockPos placedAt;
    private static BlockState placedState;

    public static void places(BlockPos pos, BlockState state) {
        places = true;
        placedAt = pos;
        placedState = state;
    }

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
        places = false;
        try {
            net.minecraft.world.InteractionHand hand = who.getInt("hand") == 0 ? net.minecraft.world.InteractionHand.MAIN_HAND : net.minecraft.world.InteractionHand.OFF_HAND;
            net.minecraft.world.item.ItemStack stack = player.getItemInHand(hand);
            net.minecraft.world.phys.BlockHitResult hit = new net.minecraft.world.phys.BlockHitResult(new net.minecraft.world.phys.Vec3(hitX, hitY, hitZ), net.minecraft.core.Direction.from3DDataValue(face),
                    new BlockPos(x, y, z), inside);
            int result;
            if (how == 0) {
                net.minecraft.world.ItemInteractionResult answer = net.minecraft.core.cauldron.HorizonCauldrons.use(LEVEL.getBlockState(hit.getBlockPos()), LEVEL, hit.getBlockPos(), player, hand, stack);
                if (answer == null) answer = LEVEL.getBlockState(hit.getBlockPos()).useItemOn(stack, LEVEL, player, hand, hit);
                result = answer == net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION ? 4 : answered(answer.result());
            } else if (how == 4) {
                // With an empty hand, or what it holds left aside.
                result = answered(LEVEL.getBlockState(hit.getBlockPos()).useWithoutItem(LEVEL, player, hit));
            } else if (how == 1) {
                result = answered(stack.getItem().onItemUseFirst(stack, new net.minecraft.world.item.context.UseOnContext(player, hand, hit)));
            } else if (how == 2) {
                net.minecraft.world.InteractionResult answer = stack.getItem().useOn(new net.minecraft.world.item.context.UseOnContext(player, hand, hit));
                // Its block goes there: Horizon's own way of using it puts it there.
                result = places && answer.consumesAction() ? 5 : answered(answer);
            } else {
                net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> used = stack.getItem().use(LEVEL, player, hand);
                if (used.getObject() != stack) player.setItemInHand(hand, used.getObject());
                result = answered(used.getResult());
            }
            out.putInt("result", result);
            if (result == 5) {
                out.putString("state", net.minecraft.world.level.block.HorizonGameBlocks.text(placedState));
                out.putInt("px", placedAt.getX());
                out.putInt("py", placedAt.getY());
                out.putInt("pz", placedAt.getZ());
            }
            boolean opened = player.horizonMenu() != null && player.containerMenu != before;
            player.horizonOpened = false;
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
        if (player == null) return;
        // Horizon gives back what is on its own cursor.
        player.containerMenu.setCarried(net.minecraft.world.item.ItemStack.EMPTY);
        player.closeContainer();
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

    /** Which side's process this is, for a mod's constructor that asks. */
    public static net.neoforged.api.distmarker.Dist side() {
        return net.neoforged.fml.loading.FMLEnvironment.dist;
    }

    private static boolean clientMade;

    /** The mod's @Mod classes for a client alone, made once, before the first of the client's events: NeoForge makes them with the mod's own object, whose registering is done by then. */
    private static void clientMods() {
        if (clientMade) return;
        clientMade = true;
        for (int i = 0; i < net.neoforged.fml.common.HorizonSubscribers.clientMods(); i++) {
            try {
                String of = net.neoforged.fml.common.HorizonSubscribers.clientModId(i);
                for (net.neoforged.fml.HorizonModContainer mod : mods()) if (mod.getModId().equals(of)) net.neoforged.fml.common.HorizonSubscribers.clientMod(i, mod.getEventBus(), mod);
            } catch (UnsupportedOperationException | LinkageError e) {
                com.mojang.logging.LogUtils.getLogger().warn("the mod's object of the client's side couldn't be made: " + net.minecraft.HorizonRefused.why(e));
            }
        }
    }

    /** Whether the mod has a screen of its own for the menu that player has open. */
    private static boolean screens() {
        net.minecraft.client.gui.screens.HorizonScreens.registered(screens -> {
            if (own() == null) return;
            clientMods();
            net.neoforged.neoforge.client.event.RegisterMenuScreensEvent all = new net.neoforged.neoforge.client.event.RegisterMenuScreensEvent(screens);
            for (net.neoforged.fml.HorizonModContainer mod : mods()) net.neoforged.fml.common.HorizonSubscribers.client(mod.getModId(), mod.getEventBus(), all);
            net.minecraft.client.HorizonClient.looks(event -> client(event));
        });
        return true;
    }

    /** An event of the client's for what the mod's screens are drawn with: what its listeners do besides (its renderers in the world) may refuse, and is said. */
    private static void client(net.neoforged.bus.api.Event event) {
        for (net.neoforged.fml.HorizonModContainer mod : mods()) client(mod, event);
    }

    private static void client(net.neoforged.fml.HorizonModContainer mod, net.neoforged.bus.api.Event event) {
        net.neoforged.fml.ModContainer before = net.neoforged.fml.HorizonModContainer.horizonActive(mod);
        try {
            net.neoforged.fml.common.HorizonSubscribers.client(mod.getModId(), mod.getEventBus(), event);
        } catch (UnsupportedOperationException | LinkageError e) {
            com.mojang.logging.LogUtils.getLogger().warn(event.getClass().getSimpleName() + ": a listener of the mod's client stopped: " + net.minecraft.HorizonRefused.why(e));
        } finally {
            net.neoforged.fml.HorizonModContainer.horizonActive(before);
        }
    }

    /**
     * A frame of the mod's own screen over the menu that player has open: what it draws is written down (HorizonDrawing). The
     * window's size and the mouse, in the interface's pixels, the part of a tick gone, the client's ticks since the last frame,
     * the keys held (GLFW's bits), the stack on the cursor. False when the mod has no screen for it.
     */
    public static boolean screenFrame(long most, long least, int width, int height, int mouseX, int mouseY, float partialTick, int ticks, int held, CompoundTag carried) {
        net.minecraft.server.level.HorizonPlayer player = net.minecraft.server.level.HorizonPlayer.known(new java.util.UUID(most, least));
        net.minecraft.client.HorizonClient.player(player);
        if (player != null && player.horizonMenu() != null) {
            // On the client's own menu when it has one: the server's keeps what it has there.
            net.minecraft.world.inventory.AbstractContainerMenu own = net.minecraft.client.gui.screens.HorizonScreens.clients(player.containerMenu);
            (own != null ? own : player.containerMenu).setCarried(net.minecraft.world.item.ItemStack.parseOptional(REGISTRIES, carried));
            // Its slots of theirs are drawn from here too, where Horizon shows none of it.
            if (player.horizonAlone == player.containerMenu) player.getInventory();
            // A client's menu tells its listeners, screens, as its slots are sent: this one is the server's own.
            if (player.containerMenu.horizonHeard()) player.containerMenu.horizonTell();
        }
        return player != null && screens() && net.minecraft.client.gui.screens.HorizonScreens.frame(player, width, height, mouseX, mouseY, partialTick, ticks, held);
    }

    private static boolean clientLoaded;

    /**
     * The mod's client side made ready to draw the world, once (HorizonClient): the block entity types it draws, a line each: the id
     * and how many blocks away it is still drawn.
     */
    public static String clientLoad() {
        if (own() == null) return "";
        if (clientLoaded) return net.minecraft.client.HorizonClient.drawn();
        // Asked for by whichever comes first, an icon drawn or the world: its setup, which gives its listeners, happens once.
        clientLoaded = true;
        clientMods();
        net.neoforged.fml.DeferredWorkQueue queue = new net.neoforged.fml.DeferredWorkQueue("Client setup");
        for (net.neoforged.fml.HorizonModContainer mod : mods()) client(mod, new net.neoforged.fml.event.lifecycle.FMLClientSetupEvent(mod, queue));
        try {
            queue.runTasks();
        } catch (RuntimeException e) {
            for (Throwable failed : e.getSuppressed()) com.mojang.logging.LogUtils.getLogger().warn("Client setup: its work stopped, the rest ran: " + net.minecraft.HorizonRefused.why(failed));
        }
        net.minecraft.client.HorizonClient.load(event -> client(event));
        return net.minecraft.client.HorizonClient.drawn();
    }

    /** What the mod's listeners add to a tab of the creative inventory, the game's or a mod's, in their order: "stacks", each as it is saved. */
    static CompoundTag tabContents(String tab, boolean permissions) {
        net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent event = net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent.horizonOf(tab, permissions);
        sent(event, "BuildCreativeModeTabContentsEvent");
        net.minecraft.nbt.ListTag stacks = new net.minecraft.nbt.ListTag();
        for (net.minecraft.world.item.ItemStack stack : event.horizonAdded()) if (!stack.isEmpty()) stacks.add(stack.save(REGISTRIES));
        CompoundTag out = new CompoundTag();
        out.put("stacks", stacks);
        return out;
    }

    /** The mod's keys, a line each (HorizonClient.keys). */
    public static String clientKeys() {
        if (own() == null) return "";
        return net.minecraft.client.HorizonClient.keys(event -> client(event));
    }

    /** What the mod draws over that player's body, whose client it is, the arms of their skin `slim` or not (HorizonWorn.worn). */
    public static String clientWorn(long most, long least, boolean slim, float partialTick) {
        net.minecraft.client.HorizonClient.player(net.minecraft.server.level.HorizonPlayer.known(new java.util.UUID(most, least)));
        return net.minecraft.client.HorizonWorn.worn(net.minecraft.client.Minecraft.getInstance().player, slim, partialTick, event -> ticked(event, event.getClass().getSimpleName()));
    }

    /** The same over another, by its number on the client: another player, or a mob that wears armour. */
    public static String clientWornBy(long most, long least, int id, boolean slim, float partialTick) {
        net.minecraft.client.HorizonClient.player(net.minecraft.server.level.HorizonPlayer.known(new java.util.UUID(most, least)));
        return net.minecraft.world.entity.HorizonEntities.seen(id) instanceof net.minecraft.world.entity.LivingEntity other
                ? net.minecraft.client.HorizonWorn.worn(other, slim, partialTick, event -> ticked(event, event.getClass().getSimpleName())) : null;
    }

    /** What the mod draws over the world, a line each (HorizonClient.layers). */
    public static String clientLayers() {
        if (own() == null) return "";
        return net.minecraft.client.HorizonClient.layers(event -> client(event));
    }

    /** All of it drawn now on that player's client (HorizonClient.hud). */
    public static void clientHud(long most, long least, int width, int height, float partialTick, int left, int right, int message) {
        net.minecraft.client.HorizonClient.player(net.minecraft.server.level.HorizonPlayer.known(new java.util.UUID(most, least)));
        net.minecraft.client.HorizonClient.hud(width, height, partialTick, left, right, message);
    }

    /** What became of them, of that player's client (HorizonClient.keysNow). */
    public static void clientKeysNow(long most, long least, String text) {
        net.minecraft.client.HorizonClient.player(net.minecraft.server.level.HorizonPlayer.known(new java.util.UUID(most, least)));
        net.minecraft.client.HorizonClient.keysNow(text);
    }

    /** A message of the mod's that another game sent (HorizonPayloads.receive): that player's, whose server this is, or that of the server this game's client is on. */
    public static void payload(long most, long least, String name, String text, boolean toServer) {
        net.neoforged.neoforge.network.registration.HorizonPayloads.receive(text, toServer ? player(most, least, name) : HorizonAfar.me(), toServer,
                failed -> com.mojang.logging.LogUtils.getLogger().warn(failed));
    }

    /** A frame of the world begins, seen from there by that player; so many of the client's ticks went by since the last. */
    public static void clientFrame(long most, long least, double x, double y, double z, float yRot, float xRot, float partialTick, int ticks) {
        net.minecraft.client.HorizonClient.player(net.minecraft.server.level.HorizonPlayer.known(new java.util.UUID(most, least)));
        net.neoforged.neoforge.network.registration.HorizonPayloads.handleTold(failed -> com.mojang.logging.LogUtils.getLogger().warn(failed));
        net.minecraft.client.HorizonClient.tick(ticks);
        net.minecraft.client.Minecraft.getInstance().horizonPartial(partialTick);
        net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher.HORIZON.camera.horizonFrame(x, y, z, yRot, xRot, partialTick);
    }

    /** A tick of the client's for a block entity of the mod's near its player: what its block does there by chance (HorizonClient.animate). */
    public static void clientAnimate(BlockEntity blockEntity) {
        net.minecraft.client.HorizonClient.animate(blockEntity);
    }

    /** A block entity of the mod's drawn by its own renderer, in that light: what it draws is written down (HorizonDrawing). */
    public static boolean clientBlock(BlockEntity blockEntity, float partialTick, int light) {
        if (own() != null && (net.neoforged.neoforge.network.registration.HorizonPayloads.away || CLIENTS.contains(blockEntity.getBlockState().getBlock()))) {
            net.minecraft.client.HorizonClient.colours(event -> client(event));
            int[] tints = net.minecraft.client.HorizonClient.tints(blockEntity);
            net.minecraft.client.gui.HorizonDrawing.world(net.minecraft.client.gui.HorizonDrawing.WORLD_TINT, null, null, null, null, tints == null ? new int[0] : tints);
        }
        return net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher.HORIZON.horizonRender(blockEntity, partialTick, light);
    }

    /** An entity of the mod's own, by Horizon's number, drawn by its own renderer. */
    public static boolean clientEntity(int id, float yRot, float partialTick, int light) {
        net.minecraft.world.entity.Entity entity = net.minecraft.world.entity.HorizonCopies.of(id);
        return entity != null && net.minecraft.client.renderer.entity.EntityRenderDispatcher.HORIZON.horizonRender(entity, yRot, partialTick, light);
    }

    /** What the mod draws by itself in the world, from the eye: its own particles, and what it draws once each part of the world is (NeoForge's RenderLevelStageEvent). */
    public static boolean clientStages(float partialTick) {
        net.minecraft.client.HorizonClient.stages(partialTick, event -> ticked(event, event.getClass().getSimpleName()));
        return true;
    }

    /** What the player does over it (HorizonScreens.input's kinds): whether the screen took it. */
    public static boolean screenInput(int kind, double mouseX, double mouseY, int which, int scan, double x, double y, int held) {
        if (net.minecraft.client.gui.screens.HorizonScreens.player() instanceof net.minecraft.server.level.HorizonPlayer player && player.horizonAlone == player.containerMenu) player.getInventory();
        return net.minecraft.client.gui.screens.HorizonScreens.input(kind, mouseX, mouseY, which, scan, x, y, held);
    }

    /** Whether the screen asked to be closed since this was last asked. */
    public static boolean screenWantsClosing() {
        return net.minecraft.client.gui.screens.HorizonScreens.wantsClosing();
    }

    /** Horizon closed the screen. */
    public static void screenClosed() {
        net.minecraft.world.inventory.AbstractContainerMenu shown = net.minecraft.client.gui.screens.HorizonScreens.over();
        net.minecraft.client.gui.screens.HorizonScreens.closing();
        if (net.neoforged.neoforge.network.registration.HorizonPayloads.away) HorizonAfar.closed(shown);
    }

    /**
     * The block at another position, beside a block entity's, changed, and tells its neighbours: the block of the state there
     * now is told, as a level tells it (BlockState.handleNeighborChanged).
     */
    public static void besideChanged(int x, int y, int z, String block, int fromX, int fromY, int fromZ, boolean moved) {
        BlockPos pos = new BlockPos(x, y, z), from = new BlockPos(fromX, fromY, fromZ);
        LEVEL.horizonChanged(from);
        LEVEL.getBlockState(pos).handleNeighborChanged(LEVEL, pos, HorizonRegistries.block(block), from, moved);
        // What it makes of its neighbour's new state (updateShape), as the game asks of it: another state of its own, or nothing left of it (an alarm on a wall that is gone).
        net.minecraft.core.Direction side = null;
        for (net.minecraft.core.Direction one : net.minecraft.core.Direction.values()) if (pos.relative(one).equals(from)) side = one;
        BlockState state = LEVEL.getBlockState(pos);
        if (side == null || state.getBlock().horizonOther()) return;
        BlockState shaped = state.updateShape(side, LEVEL.getBlockState(from), LEVEL, pos, from);
        if (shaped == state || LEVEL.getBlockState(pos) != state) return;
        if (shaped.isAir()) LEVEL.destroyBlock(pos, true);
        else LEVEL.setBlock(pos, shaped, 3);
    }

    /** The block's ticker for its block entity on the server (EntityBlock.getTicker), asked once; null when none. */
    public static BlockEntityTicker<?> ticker(BlockEntity entity) {
        BlockState state = entity.getBlockState();
        if (!(state.getBlock() instanceof EntityBlock entityBlock)) return null;
        return entityBlock.getTicker(LEVEL, state, entity.getType());
    }

    /** The one whose turn it is, which Horizon has out of its chunk meanwhile (LevelChunk.getBlockEntities); null between two. */
    private static BlockEntity turn;

    public static BlockEntity ticking() {
        return turn;
    }

    /** One tick of a block entity with its ticker, as the level runs it. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void tickWith(BlockEntityTicker ticker, BlockEntity entity) {
        // The state in the world now (its properties may have changed since the last tick); the block entity's
        // follows it when it is still its block's, as the level keeps them together.
        BlockState state = LEVEL.getBlockState(entity.getBlockPos());
        BlockState own = entity.getBlockState();
        // Told when it is another alone, as a chunk tells it: what the mod does then isn't little (Mekanism's looks at all its sides).
        if (state.getBlock() != own.getBlock()) state = own;
        else if (state != own) entity.setBlockState(state);
        BlockEntity before = turn;
        turn = entity;
        try {
            ticker.tick(LEVEL, entity.getBlockPos(), state, entity);
        } finally {
            turn = before;
        }
    }

    public static CompoundTag save(BlockEntity entity) {
        CompoundTag tag = entity.saveWithoutMetadata(REGISTRIES);
        // What its model is drawn by, for the clients (lib.rs, block_entity_update_tag).
        String look = net.neoforged.neoforge.client.model.data.HorizonModelData.text(entity.getModelData());
        if (!look.isEmpty()) tag.putString("horizon:look", look);
        int[] tints = tints(entity);
        if (tints != null) tag.putIntArray("horizon:tint", tints);
        return tag;
    }

    /** The colours the mod gives the faces of that one's block (HorizonClient.tints), where a player's game runs: its client's code is there to say them. */
    private static int[] tints(BlockEntity entity) {
        if (own() == null || !net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) return null;
        net.minecraft.client.HorizonClient.colours(event -> client(event));
        if (CLIENTS.contains(entity.getBlockState().getBlock())) return null;
        try {
            return net.minecraft.client.HorizonClient.tints(entity);
        } catch (UnsupportedOperationException ex) {
            // By the biome, or by what the game colours: the client asks for them as it draws it (clientBlock).
            CLIENTS.add(entity.getBlockState().getBlock());
            return null;
        }
    }

    /** The mod's blocks whose colours a server can't tell. */
    private static final java.util.Set<net.minecraft.world.level.block.Block> CLIENTS = new java.util.HashSet<>();

    /**
     * What the item a broken block drops takes of its block entity, as the block's loot table copies it (`copies`, commas
     * between: "name", its custom name; "*", every component; else the component types): one of that item, saved as the
     * game saves a stack. Observed in a server on each of Mekanism's blocks, broken by a player, by the level and by an
     * explosion alike (essais' explore Broken): the block entity's components (collectComponents), those the table names,
     * given to the stack over its item's own (applyComponents), and its name when it has one. Then the loot functions of the mod's own (`copies`, each on a
     * line after the others), which Horizon's table hasn't, done to it (HorizonLoot).
     */
    public static CompoundTag packed(BlockEntity entity, String item, String copies) {
        net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse(item)));
        int own = copies.indexOf('\n');
        java.util.Set<String> types = new java.util.HashSet<>(java.util.Arrays.asList((own < 0 ? copies : copies.substring(0, own)).split(",")));
        if (types.contains("name") && entity instanceof net.minecraft.world.Nameable named && named.getCustomName() != null) {
            stack.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, named.getCustomName());
        }
        net.minecraft.core.component.DataComponentMap.Builder taken = net.minecraft.core.component.DataComponentMap.builder();
        for (net.minecraft.core.component.TypedDataComponent<?> held : entity.collectComponents()) {
            ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(held.type());
            if (types.contains("*") || id != null && types.contains(id.toString())) take(taken, held);
        }
        stack.applyComponents(taken.build());
        while (own >= 0) {
            int next = copies.indexOf('\n', own + 1);
            stack = net.minecraft.world.level.storage.loot.HorizonLoot.done(copies.substring(own + 1, next < 0 ? copies.length() : next), stack, entity, REGISTRIES);
            own = next;
        }
        return (CompoundTag) stack.save(REGISTRIES);
    }

    /** The last block whose drops the mod's own code asked for, when, and the slots whose stacks are in its item. */
    private static BlockPos takenAt;
    private static int takenIn = -1;
    private static String takenSlots;

    /**
     * What the mod's own code has a block of its own drop, its block entity there (Block.getDrops: a wrench takes a machine down): its item takes of it what the block's loot table copies ("copied":
     * types.rs, DROPS), as when a player breaks it (packed).
     */
    public static void takes(Level level, BlockPos pos, BlockState state, BlockEntity entity, java.util.List<net.minecraft.world.item.ItemStack> drops) {
        String said = net.minecraft.world.level.HorizonAsk.ask("copied " + net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock()));
        if (said == null || said.equals("-")) return;
        String item = said.substring(0, said.indexOf(' ')), copies = said.substring(said.indexOf(' ') + 1);
        CompoundTag whole = packed(entity, item, copies);
        boolean any = false;
        for (net.minecraft.world.item.ItemStack stack : drops) {
            if (!net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(item)) continue;
            stack.applyComponents(net.minecraft.world.item.ItemStack.parseOptional(REGISTRIES, whole).getComponentsPatch());
            any = true;
        }
        net.neoforged.neoforge.items.IItemHandlerModifiable handler = any ? own(entity) : null;
        if (handler == null) return;
        // A stack is in the item when the item is another without it; one a loot function of the mod's own took may be anywhere, and no slot spills in NeoForge.
        boolean own = copies.indexOf('\n') >= 0;
        StringBuilder slots = new StringBuilder();
        net.minecraft.world.item.ItemStack[] held = slotsSeen(slots(entity));
        for (int i = 0; i < held.length; i++) sawSlot(entity, held, i);
        for (int i = 0; i < held.length; i++) {
            if (held[i].isEmpty()) continue;
            if (!own) {
                handler.setStackInSlot(i, net.minecraft.world.item.ItemStack.EMPTY);
                CompoundTag without = packed(entity, item, copies);
                if (without.equals(whole)) continue;
                whole = without;
            }
            slots.append(slots.length() == 0 ? "" : ",").append(i);
        }
        slotsBack(entity, held);
        takenAt = pos.immutable();
        takenIn = net.minecraft.world.entity.HorizonEntities.era();
        takenSlots = slots.toString();
    }

    /** That block goes, by the mod's own code: what is in its item isn't left for Horizon to spill. */
    public static void taken(net.minecraft.world.level.BlockGetter level, BlockPos pos) {
        if (takenIn != net.minecraft.world.entity.HorizonEntities.era() || !pos.equals(takenAt)) return;
        takenIn = -1;
        if (!takenSlots.isEmpty()) net.minecraft.world.level.HorizonWorld.emptied(level, pos, takenSlots);
    }

    private static <T> void take(net.minecraft.core.component.DataComponentMap.Builder taken, net.minecraft.core.component.TypedDataComponent<T> held) {
        taken.set(held.type(), held.value());
    }

    // ---- its item slots, which Horizon keeps (the block's container) ----

    /**
     * The block entity's own slots, which Horizon's container keeps: its own as an item handler, which Mekanism's machines are themselves; else those of the game's container it is, as most furnaces and
     * chests; else those of the handler it gives with no side, most often a field of its. Null where none of these lets a slot be set.
     */
    private static net.neoforged.neoforge.items.IItemHandlerModifiable own(BlockEntity entity) {
        if (entity instanceof net.neoforged.neoforge.items.IItemHandlerModifiable handler) return handler;
        if (entity instanceof net.minecraft.world.Container container) return new net.neoforged.neoforge.items.wrapper.InvWrapper(container);
        return sided(entity, -1) instanceof net.neoforged.neoforge.items.IItemHandlerModifiable handler ? handler : null;
    }

    /** As own, one whose slots can only be looked at too. */
    private static net.neoforged.neoforge.items.IItemHandler looked(BlockEntity entity) {
        return entity instanceof net.neoforged.neoforge.items.IItemHandler handler ? handler : own(entity);
    }

    /** How many item slots the block entity has for Horizon's container (own), none else. */
    public static int slots(BlockEntity entity) {
        net.neoforged.neoforge.items.IItemHandler handler = looked(entity);
        return handler == null ? 0 : handler.getSlots();
    }

    /**
     * What its slot `slot` holds as a slot of Horizon's can hold it, saved as the game saves a stack (ItemStack.saveOptional): an
     * empty compound for nothing. One holding more than a stack of its item (a bin's) shows a stack, or an item less while it
     * takes one more: a hopper of Horizon's then finds room there as long as the mod's slot has some.
     */
    public static CompoundTag slotItem(BlockEntity entity, int slot) {
        net.neoforged.neoforge.items.IItemHandler handler = looked(entity);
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
        net.neoforged.neoforge.items.IItemHandlerModifiable handler = own(entity);
        if (handler == null) return;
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
        net.neoforged.neoforge.items.IItemHandlerModifiable handler = own(entity);
        if (handler == null) return;
        for (int i = 0; i < seen.length; i++) handler.setStackInSlot(i, seen[i].copy());
    }

    /** For so many slots, what each held when it was last looked at (a copy): nothing yet. */
    public static net.minecraft.world.item.ItemStack[] slotsSeen(int slots) {
        return new net.minecraft.world.item.ItemStack[slots];
    }

    /** The first slot from `from` on that no longer holds what it did, which is then what was seen of it; -1 when there is none. */
    public static int changedSlot(BlockEntity entity, net.minecraft.world.item.ItemStack[] seen, int from) {
        net.neoforged.neoforge.items.IItemHandler handler = looked(entity);
        for (int i = from; i < seen.length; i++) {
            net.minecraft.world.item.ItemStack now = handler.getStackInSlot(i), before = seen[i] == null ? net.minecraft.world.item.ItemStack.EMPTY : seen[i];
            if (net.minecraft.world.item.ItemStack.matches(before, now)) continue;
            seen[i] = now.copy();
            return i;
        }
        return -1;
    }

    /** What the game's hoppers reach through a side: its item handler there, else the container it is, by its sides where it tells them apart. */
    private static net.neoforged.neoforge.items.IItemHandler reached(BlockEntity entity, int side) {
        net.neoforged.neoforge.items.IItemHandler handler = sided(entity, side);
        if (handler != null || side < 0) return handler;
        if (entity instanceof net.minecraft.world.WorldlyContainer container) return new net.neoforged.neoforge.items.wrapper.SidedInvWrapper(container, net.minecraft.core.Direction.values()[side]);
        return entity instanceof net.minecraft.world.Container container ? new net.neoforged.neoforge.items.wrapper.InvWrapper(container) : null;
    }

    /** Its item handler through a side (Direction's number; -1: none in particular); null where it has none. */
    private static net.neoforged.neoforge.items.IItemHandler sided(BlockEntity entity, int side) {
        return LEVEL.getCapability(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK, entity.getBlockPos(), entity.getBlockState(), entity, side < 0 ? null : net.minecraft.core.Direction.values()[side]);
    }

    /**
     * What Horizon's hoppers and other mods ask of that handler: `what` 0, how many slots it has (-1: there is none); 1, whether that stack may be in `slot`; 2, how many of it `slot` holds at most; 3,
     * that stack put there, how many of it went in; 4, `amount` taken out of it, how many came; 5, as 3, only tried; 6, as 3.
     */
    public static int sideItems(BlockEntity entity, int side, int what, int slot, CompoundTag tag, int amount) {
        net.neoforged.neoforge.items.IItemHandler handler = reached(entity, side);
        if (handler == null) return -1;
        if (what == 0) return handler.getSlots();
        if (slot >= handler.getSlots()) return 0;
        if (what == 4 || what == 7 || what == 8) return handler.extractItem(slot, amount, what == 7).getCount();
        net.minecraft.world.item.ItemStack stack = net.minecraft.world.item.ItemStack.parseOptional(REGISTRIES, tag);
        return switch (what) {
            case 1 -> handler.isItemValid(slot, stack) ? 1 : 0;
            case 2 -> Math.min(handler.getSlotLimit(slot), stack.getMaxStackSize());
            default -> stack.getCount() - handler.insertItem(slot, stack, what == 5).getCount();
        };
    }

    /**
     * What a stack put through that handler (`what` 3) or some taken (4) would change of the block entity's own slots, nothing changed: how many would move ("number"), and of the first slot it would
     * change which one it is ("slot"), how many more it would hold ("by") and one of them ("one"). Horizon's own slot changes instead, in its transaction, and the Java is given it.
     */
    public static CompoundTag sideMoves(BlockEntity entity, int side, int what, int slot, CompoundTag tag, int amount) {
        net.neoforged.neoforge.items.IItemHandlerModifiable own = own(entity);
        net.minecraft.world.item.ItemStack[] before = new net.minecraft.world.item.ItemStack[own.getSlots()];
        for (int i = 0; i < before.length; i++) before[i] = own.getStackInSlot(i).copy();
        CompoundTag moves = new CompoundTag();
        moves.putInt("number", Math.max(0, sideItems(entity, side, what, slot, tag, amount)));
        for (int i = 0; i < before.length; i++) {
            net.minecraft.world.item.ItemStack now = own.getStackInSlot(i);
            if (net.minecraft.world.item.ItemStack.matches(before[i], now)) continue;
            if (!moves.contains("slot")) {
                moves.putInt("slot", i);
                moves.putInt("by", now.getCount() - before[i].getCount());
                moves.put("one", (now.isEmpty() ? before[i] : now).copyWithCount(1).save(REGISTRIES));
            }
            own.setStackInSlot(i, before[i]);
        }
        return moves;
    }

    /** What each of that handler's slots holds, by its number: one of it saved, and how many ("n" before the number). */
    public static CompoundTag sideHolds(BlockEntity entity, int side) {
        CompoundTag holds = new CompoundTag();
        net.neoforged.neoforge.items.IItemHandler handler = reached(entity, side);
        for (int i = 0; handler != null && i < handler.getSlots(); i++) {
            net.minecraft.world.item.ItemStack stack = handler.getStackInSlot(i);
            if (stack.isEmpty()) continue;
            holds.put(String.valueOf(i), stack.copyWithCount(1).save(REGISTRIES));
            holds.putInt("n" + i, stack.getCount());
        }
        return holds;
    }

    /** What any block of the mod's gives through a side of it (Direction's number; -1: none in particular), as NeoForge's own callers ask it: by its place. */
    private static <T> T given(net.neoforged.neoforge.capabilities.BlockCapability<T, net.minecraft.core.Direction> capability, int x, int y, int z, int side) {
        return LEVEL.getCapability(capability, new BlockPos(x, y, z), side < 0 ? null : net.minecraft.core.Direction.values()[side]);
    }

    /**
     * What another mod asks of its energy there: `what` 0, whether there is any (-1: none); 1, how much it holds; 2, the most; 3, so much given, how much of it would go in; 4, so much taken, how much
     * would come out; 5 and 6, as 3 and 4, done.
     */
    public static int sideEnergy(int x, int y, int z, int side, int what, int amount) {
        net.neoforged.neoforge.energy.IEnergyStorage energy = given(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK, x, y, z, side);
        if (energy == null) return -1;
        return switch (what) {
            case 0 -> 0;
            case 1 -> energy.getEnergyStored();
            case 2 -> energy.getMaxEnergyStored();
            case 3, 5 -> energy.canReceive() ? energy.receiveEnergy(amount, what == 3) : 0;
            default -> energy.canExtract() ? energy.extractEnergy(amount, what == 4) : 0;
        };
    }

    /** Its tanks there, a line for each: its fluid ("-" for none, "?" for one with components, which Horizon's handlers aren't told of), how much, the most it holds. Null: it has none. */
    public static String sideTanks(int x, int y, int z, int side) {
        net.neoforged.neoforge.fluids.capability.IFluidHandler handler = given(net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK, x, y, z, side);
        if (handler == null) return null;
        StringBuilder tanks = new StringBuilder();
        for (int i = 0, n = handler.getTanks(); i < n; i++) {
            net.neoforged.neoforge.fluids.FluidStack held = handler.getFluidInTank(i);
            String name = held.isEmpty() ? "-" : held.isComponentsPatchEmpty() ? net.minecraft.core.registries.BuiltInRegistries.FLUID.getKey(held.getFluid()).toString() : "?";
            tanks.append(name).append(' ').append(held.getAmount()).append(' ').append(handler.getTankCapacity(i)).append('\n');
        }
        return tanks.toString();
    }

    /** What another mod asks of them: `what` 0, whether that fluid may be in `tank`; 1, so much of it given, how much would go in; 2, taken, how much would come out; 3 and 4, as 1 and 2, done. */
    public static int sideFluids(int x, int y, int z, int side, int what, int tank, String fluid, int amount) {
        net.neoforged.neoforge.fluids.capability.IFluidHandler handler = given(net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK, x, y, z, side);
        net.minecraft.world.level.material.Fluid kind = net.minecraft.core.registries.BuiltInRegistries.FLUID.get(net.minecraft.resources.ResourceLocation.parse(fluid));
        if (handler == null || kind == net.minecraft.world.level.material.Fluids.EMPTY || amount <= 0) return 0;
        net.neoforged.neoforge.fluids.FluidStack stack = new net.neoforged.neoforge.fluids.FluidStack(kind, amount);
        if (what == 0) return tank < handler.getTanks() && handler.isFluidValid(tank, stack) ? 1 : 0;
        net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction action = what > 2 ? net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE
                : net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE;
        return what % 2 == 1 ? handler.fill(stack, action) : handler.drain(stack, action).getAmount();
    }

    /** The slot looked at: what it holds now is what was seen of it. */
    public static void sawSlot(BlockEntity entity, net.minecraft.world.item.ItemStack[] seen, int slot) {
        seen[slot] = looked(entity).getStackInSlot(slot).copy();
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
        return itemTooltipOver(tag, false);
    }

    /** As itemTooltip, over a screen of Horizon's, the advanced tooltips on or not. */
    public static String itemTooltipOver(CompoundTag tag, boolean advanced) {
        net.minecraft.client.HorizonClient.over = true;
        try {
            return tooltip(tag, advanced ? net.minecraft.world.item.TooltipFlag.ADVANCED : net.minecraft.world.item.TooltipFlag.NORMAL);
        } finally {
            net.minecraft.client.HorizonClient.over = false;
        }
    }

    private static String tooltip(CompoundTag tag, net.minecraft.world.item.TooltipFlag flag) {
        net.minecraft.world.item.ItemStack stack = net.minecraft.world.item.ItemStack.parseOptional(REGISTRIES, tag);
        java.util.List<net.minecraft.network.chat.Component> lines = new java.util.ArrayList<>();
        String stopped = null;
        try {
            stack.getItem().appendHoverText(stack, net.minecraft.world.item.Item.TooltipContext.EMPTY, lines, flag);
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
     * (IItemHandlerModifiable.setStackInSlot, on its own slots: through its capability with no side,
     * Mekanism's proxy is read-only); false when none of them can be set.
     */
    public static boolean setSlotItem(BlockEntity entity, int slot, CompoundTag tag) {
        net.neoforged.neoforge.items.IItemHandlerModifiable h = own(entity);
        if (h == null) return false;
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

    // ---- the mod's items, carried, used, hit and dug with ----

    /** The mod's glue: which stacks of a block's item let a click on a block through to their use in the air, the block not put down (HorizonMekanism.client): its client doesn't put it there then. */
    static final java.util.List<java.util.function.Predicate<net.minecraft.world.item.ItemStack>> THROUGH = new java.util.ArrayList<>();

    /** What is asked of a stack of the mod's alone, by its saved form: 0, for how many ticks it is used (Item.getUseDuration); 1, how it is held meanwhile (getUseAnimation, its place among them); 2, whether it can do that (canPerformAction: 1). */
    public static int stackSays(int what, CompoundTag tag, String about) {
        net.minecraft.world.item.ItemStack stack = net.minecraft.world.item.ItemStack.parseOptional(REGISTRIES, tag);
        return switch (what) {
            case 0 -> stack.getItem().getUseDuration(stack, null);
            case 1 -> stack.getUseAnimation().ordinal();
            case 3 -> THROUGH.stream().anyMatch(lets -> lets.test(stack)) ? 1 : 0;
            // Whether one who crouches with it uses that block all the same: where it is, and who they are.
            case 5 -> {
                String[] w = about.split(" ");
                java.util.UUID who = new java.util.UUID(Long.parseUnsignedLong(w[3].substring(0, 16), 16), Long.parseUnsignedLong(w[3].substring(16), 16));
                yield stack.getItem().doesSneakBypassUse(stack, LEVEL, new BlockPos(Integer.parseInt(w[0]), Integer.parseInt(w[1]), Integer.parseInt(w[2])), net.minecraft.server.level.HorizonPlayer.known(who)) ? 1 : 0;
            }
            // Whether an enchanting table may offer it that enchantment.
            case 4 -> REGISTRIES.lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
                    .get(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENCHANTMENT, net.minecraft.resources.ResourceLocation.parse(about))).map(one -> stack.isPrimaryItemFor(one) ? 1 : 0).orElse(-1);
            default -> stack.canPerformAction(net.neoforged.neoforge.common.ItemAbility.get(about)) ? 1 : 0;
        };
    }

    /** What an anvil makes of a thing of the mod's and another, given that name: "result", none when nothing; the levels it costs, "cost", and how many of the other, "material". */
    public static CompoundTag anvil(CompoundTag left, CompoundTag right, String name, boolean creative) {
        net.minecraft.world.inventory.HorizonAnvil.Made made = net.minecraft.world.inventory.HorizonAnvil.of(net.minecraft.world.item.ItemStack.parseOptional(REGISTRIES, left),
                net.minecraft.world.item.ItemStack.parseOptional(REGISTRIES, right), name, creative);
        CompoundTag told = new CompoundTag();
        if (!made.result().isEmpty()) told.put("result", made.result().save(REGISTRIES));
        told.putInt("cost", made.cost());
        told.putInt("material", made.material());
        return told;
    }

    /**
     * What a player does with a stack of the mod's, in their slot `slot` (the inventory's number: 0 to 35, 36 to 39 worn, from the feet, 40 the off hand), then its own
     * code: 0, it goes on being used, `number` ticks left (onUseTick); 1, let go (releaseUsing); 2, used to its end (finishUsingItem); 3, a tick of theirs (inventoryTick),
     * `number` 1 when it is the one held; 4, `entity` was hit with it (hurtEnemy, postHurtEnemy); 5, a block is about to go, broken with it, of that state at x y z (mineBlock);
     * 6, used on `entity` (interactLivingEntity), what came of it told as an item's use is (answered). What it changes of theirs goes back by itself (HorizonStack).
     */
    public static int itemDoes(int what, long most, long least, String name, int slot, int number, int entity, String state, int x, int y, int z) {
        net.minecraft.server.level.HorizonPlayer player = player(most, least, name);
        net.minecraft.world.item.ItemStack stack = player.getInventory().getItem(slot);
        net.minecraft.world.item.Item item = stack.getItem();
        if (stack.isEmpty()) return 0;
        switch (what) {
            case 0 -> item.onUseTick(LEVEL, player, stack, number);
            case 1 -> item.releaseUsing(stack, LEVEL, player, number);
            case 2 -> {
                net.minecraft.world.item.ItemStack left = item.finishUsingItem(stack, LEVEL, player);
                if (left != stack) player.getInventory().setItem(slot, left);
            }
            case 3 -> item.inventoryTick(stack, LEVEL, player, slot, number == 1);
            case 4 -> {
                if (net.minecraft.world.entity.HorizonEntities.byNumber(entity) instanceof net.minecraft.world.entity.LivingEntity target) {
                    boolean used = item.hurtEnemy(stack, target, player);
                    if (used) player.awardStat(net.minecraft.stats.Stats.ITEM_USED.get(item));
                    item.postHurtEnemy(stack, target, player);
                }
            }
            case 5 -> {
                if (item.mineBlock(stack, LEVEL, net.minecraft.world.level.block.HorizonGameBlocks.state(state), new BlockPos(x, y, z), player)) player.awardStat(net.minecraft.stats.Stats.ITEM_USED.get(item));
            }
            default -> {
                if (net.minecraft.world.entity.HorizonEntities.byNumber(entity) instanceof net.minecraft.world.entity.LivingEntity target) {
                    return answered(item.interactLivingEntity(stack, player, target, slot == 40 ? net.minecraft.world.InteractionHand.OFF_HAND : net.minecraft.world.InteractionHand.MAIN_HAND));
                }
            }
        }
        return 0;
    }

    /** The stack in a slot of theirs, saved, as the mod's Java has it in this turn (after itemDoes). */
    public static CompoundTag slotNow(long most, long least, String name, int slot) {
        return (CompoundTag) player(most, least, name).getInventory().getItem(slot).saveOptional(REGISTRIES);
    }

    /**
     * What a stack changes of whoever has it, as those who listen leave it (NeoForge's ItemAttributeModifierEvent): `given`, what it has, a line each: the attribute by Minecraft
     * 26.3's name, the modifier's id, its amount's bits, its operation's number, the slots. The same comes back; null when nothing changed. One of an attribute 1.21.1 hasn't stays.
     */
    public static String attributes(CompoundTag tag, String given) {
        net.minecraft.world.item.ItemStack stack = net.minecraft.world.item.ItemStack.parseOptional(REGISTRIES, tag);
        StringBuilder out = new StringBuilder();
        java.util.List<net.minecraft.world.item.component.ItemAttributeModifiers.Entry> had = net.minecraft.world.item.component.ItemAttributeModifiers.horizonRead(given, out);
        net.neoforged.neoforge.event.ItemAttributeModifierEvent event = new net.neoforged.neoforge.event.ItemAttributeModifierEvent(stack, new net.minecraft.world.item.component.ItemAttributeModifiers(had, true));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event);
        if (event.getModifiers().equals(had)) return null;
        for (net.minecraft.world.item.component.ItemAttributeModifiers.Entry e : event.getModifiers()) {
            out.append(net.minecraft.world.entity.ai.attributes.HorizonAttributes.name(e.attribute())).append(' ').append(e.modifier().id()).append(' ').append(Double.doubleToRawLongBits(e.modifier().amount())).append(' ')
                    .append(e.modifier().operation().id()).append(' ').append(e.slot().getSerializedName()).append('\n');
        }
        return out.toString();
    }

    /** The enchantments a stack has, those its item gives it by itself too (NeoForge's getAllEnchantments: a tool's modules), a line each: its id, its level. */
    public static String enchantments(CompoundTag tag) {
        StringBuilder out = new StringBuilder();
        for (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry<net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment>> one
                : net.minecraft.world.item.ItemStack.parseOptional(REGISTRIES, tag).getAllEnchantments(REGISTRIES.lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)).entrySet()) {
            out.append(one.getKey().unwrapKey().orElseThrow().location()).append(' ').append(one.getIntValue()).append('\n');
        }
        return out.toString();
    }

    /** The mod's items a dispenser does something of the mod's with (DispenserBlock.registerBehavior), a line each; those that are worn are Horizon's own to put on, and a bucket of one of its fluids to empty (its dispenser.rs). */
    public static String dispensed() {
        StringBuilder out = new StringBuilder();
        for (net.minecraft.world.item.Item item : net.minecraft.world.level.block.DispenserBlock.horizonRegistered()) {
            if (!(item instanceof net.minecraft.world.item.BucketItem) && net.minecraft.world.level.block.DispenserBlock.horizonRegistered(item) != net.minecraft.world.item.ArmorItem.DISPENSE_ITEM_BEHAVIOR) out.append(item.horizonId()).append('\n');
        }
        return out.toString();
    }

    /** A dispenser at x y z is about to give a stack: what the mod's behaviour for it does. Null: Horizon's own goes on; else `left`, what is left in its slot, saved, and `event`, the sound it makes (a level event). */
    public static CompoundTag dispense(CompoundTag tag, int x, int y, int z) {
        net.minecraft.world.item.ItemStack stack = net.minecraft.world.item.ItemStack.parseOptional(REGISTRIES, tag);
        net.minecraft.core.dispenser.DispenseItemBehavior behavior = net.minecraft.world.level.block.DispenserBlock.horizonRegistered(stack.getItem());
        if (stack.isEmpty() || behavior == null) return null;
        BlockPos pos = new BlockPos(x, y, z);
        boolean own = true;
        net.minecraft.world.item.ItemStack left = stack;
        net.minecraft.world.item.HorizonItems.ask();
        try {
            left = behavior.dispense(new net.minecraft.core.dispenser.BlockSource(LEVEL, pos, LEVEL.getBlockState(pos), null), stack);
        } finally {
            own = net.minecraft.world.item.HorizonItems.answered();
        }
        if (own) return null;
        CompoundTag out = new CompoundTag();
        out.put("left", left.saveOptional(REGISTRIES));
        out.putInt("event", net.minecraft.world.item.HorizonItems.event());
        return out;
    }

    /** How fast that player breaks a block of the mod's there beside what Horizon has of it (BlockBehaviour.getDestroyProgress, the game's own being 1): 0 when its code lets them not at all. */
    public static float breaking(long most, long least, String name, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        net.minecraft.world.level.block.state.BlockState state = LEVEL.getBlockState(pos);
        net.minecraft.world.item.HorizonItems.ask();
        try {
            return state.getDestroyProgress(player(most, least, name), LEVEL, pos);
        } finally {
            net.minecraft.world.item.HorizonItems.answered();
        }
    }

    // ---- the mod's commands (HorizonCommands)

    public static String commands() {
        permissions();
        return net.minecraft.commands.HorizonCommands.usages(event -> posted(net.neoforged.neoforge.common.NeoForge.EVENT_BUS, event, "RegisterCommandsEvent"), LEVEL);
    }

    /** One of them run, from there, by one who may do so much: a player, by their UUID and name (none: the console, a block). */
    public static String command(long most, long least, String name, int allowed, double x, double y, double z, String words, String given) {
        net.minecraft.server.level.HorizonPlayer player = name.isEmpty() ? null : player(most, least, name);
        return net.minecraft.commands.HorizonCommands.run(new net.minecraft.commands.CommandSourceStack(new net.minecraft.world.phys.Vec3(x, y, z), LEVEL, allowed, player), words, given);
    }

    // ---- the chunks the mod keeps loaded (HorizonTickets)

    /** The mod's ticket controllers, a line each: its id, whether it validates its tickets. */
    public static String ticketControllers() {
        return net.neoforged.neoforge.common.world.chunk.HorizonTickets.controllers();
    }

    /** The tickets of one of them a level has loaded: it validates them. */
    public static void validateTickets(String controller, String tickets) {
        net.neoforged.neoforge.common.world.chunk.HorizonTickets.validate(LEVEL, controller, tickets);
    }

    // ---- how the mod's items look where its code says it (HorizonItemLooks)

    /**
     * What the mod's own renderer of items draws of a stack, left to be taken (HorizonDrawing); false when it has none. `item`, not empty: of that item's own stack instead, with
     * so much of the water it holds.
     */
    public static boolean itemDrawn(CompoundTag tag, String item, int height) {
        net.minecraft.world.item.ItemStack stack = item.isEmpty() ? net.minecraft.world.item.ItemStack.parseOptional(REGISTRIES, tag)
                : net.minecraft.client.HorizonItemLooks.filled(new net.minecraft.world.item.ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(item))), height);
        return !stack.isEmpty() && net.minecraft.client.HorizonItemLooks.draw(stack, event -> client(event));
    }

    /** The faces of the model the mod's own code gives a stack, left to be taken (HorizonDrawing); false: its model is its file's. */
    public static boolean itemMade(CompoundTag tag, String display, boolean local, boolean using, int remaining, int seed) {
        net.minecraft.world.item.ItemStack stack = net.minecraft.world.item.ItemStack.parseOptional(REGISTRIES, tag);
        if (stack.isEmpty()) return false;
        clientLoad();
        return net.minecraft.client.HorizonItemLooks.made(stack, display, local, using, remaining, seed);
    }

    /** The numbers the model of a stack changes by. */
    public static String itemNumbers(CompoundTag tag, boolean local, boolean using, int remaining, int seed) {
        net.minecraft.world.item.ItemStack stack = net.minecraft.world.item.ItemStack.parseOptional(REGISTRIES, tag);
        return stack.isEmpty() ? "" : net.minecraft.client.HorizonItemLooks.numbers(stack, local, using, remaining, seed);
    }

    // ---- a menu with no block of Horizon's: an item's, an entity's, a second one of a machine's (lib.rs, open_here)

    /** The players whose menu was opened since this was last asked but by a use Horizon was answered (a button of a screen's), a line each: the two halves of their UUID. */
    public static String menusOpened() {
        StringBuilder out = new StringBuilder();
        for (net.minecraft.server.level.HorizonPlayer player : net.minecraft.server.level.HorizonPlayer.all()) {
            if (!player.horizonOpened) continue;
            player.horizonOpened = false;
            if (player.horizonMenu() != null) out.append(player.getUUID().getMostSignificantBits()).append(' ').append(player.getUUID().getLeastSignificantBits()).append('\n');
        }
        return out.toString();
    }

    private static net.minecraft.server.level.HorizonPlayer opener(long most, long least) {
        net.minecraft.server.level.HorizonPlayer player = net.minecraft.server.level.HorizonPlayer.known(new java.util.UUID(most, least));
        return player == null || player.horizonMenu() == null ? null : player;
    }

    /** Whether that slot of a menu is one of its player's own. */
    static boolean theirs(net.minecraft.world.inventory.Slot slot) {
        return slot.container instanceof net.minecraft.world.entity.player.Inventory;
    }

    /**
     * The menu that player has open: its title, in the game's JSON; then a line of where its own slots are ("x,y", a space between); then one of where the first of the player's own
     * three rows is, empty when it shows none of theirs; then the menu's type; then how large the mod's own screen over it is, "width height". Null when they have none.
     */
    public static String menuLayout(long most, long least) {
        net.minecraft.server.level.HorizonPlayer player = opener(most, least);
        if (player == null) return null;
        player.horizonAlone = player.containerMenu;
        HorizonAfar.alone(player);
        StringBuilder own = new StringBuilder(), rows = new StringBuilder();
        for (net.minecraft.world.inventory.Slot slot : player.containerMenu.slots) {
            if (!theirs(slot)) own.append(own.isEmpty() ? "" : " ").append(slot.x).append(',').append(slot.y);
            else if (slot.getContainerSlot() == 9) rows.append(slot.x).append(',').append(slot.y);
        }
        String type;
        try {
            type = String.valueOf(net.minecraft.core.registries.BuiltInRegistries.MENU.getKey(player.containerMenu.getType()));
        } catch (UnsupportedOperationException e) {
            type = "";
        }
        int size = screens() && net.minecraft.client.gui.screens.HorizonScreens.has(player.containerMenu) ? net.minecraft.client.gui.screens.HorizonScreens.size(player) : 0;
        return net.minecraft.network.chat.HorizonText.json(player.horizonProvider.getDisplayName()) + "\n" + own + "\n" + rows + "\n" + type + "\n" + (size >> 16) + " " + (size & 0xFFFF);
    }

    /**
     * That player clicked in it, as the menu itself answers a click (AbstractContainerMenu.clicked): `slot`, one of its own by its place among them, one of theirs by its number in
     * their inventory from 1000 on, any by its place in the menu from 100000 on, or -999 outside; the button and the kind of click (ClickType's number); what is on their cursor. What is on it then: `carried`; their
     * inventory goes back to Horizon as what runs ends (HorizonPlayer.horizonGivesBack). Null when they have none open, or no such slot is in it.
     */
    public static CompoundTag menuClick(long most, long least, int slot, int button, int type, CompoundTag carried) {
        net.minecraft.server.level.HorizonPlayer player = opener(most, least);
        net.minecraft.world.inventory.ClickType[] types = net.minecraft.world.inventory.ClickType.values();
        if (player == null || type < 0 || type >= types.length) return null;
        net.minecraft.world.inventory.AbstractContainerMenu menu = player.containerMenu;
        player.getInventory();
        int at = -1, own = 0;
        for (int i = 0; i < menu.slots.size() && at < 0; i++) {
            net.minecraft.world.inventory.Slot s = menu.slots.get(i);
            if (slot == 100_000 + i || (theirs(s) ? slot == 1000 + s.getContainerSlot() : slot == own++)) at = i;
        }
        if (at < 0 && slot != -999) return null;
        menu.setCarried(net.minecraft.world.item.ItemStack.parseOptional(REGISTRIES, carried));
        menu.clicked(slot == -999 ? -999 : at, button, types[type], player);
        CompoundTag out = new CompoundTag();
        out.put("carried", menu.getCarried().saveOptional(REGISTRIES));
        return out;
    }

    /** What its own slots hold, in their order (`own`); `closes` when it is no longer to be open, looked at when `check`. Null when they have none open. */
    public static CompoundTag menuShown(long most, long least, boolean check) {
        net.minecraft.server.level.HorizonPlayer player = opener(most, least);
        if (player == null) return null;
        CompoundTag out = new CompoundTag();
        if (check) {
            player.getInventory();
            if (!player.containerMenu.stillValid(player)) out.putBoolean("closes", true);
        }
        ListTag own = new ListTag();
        for (net.minecraft.world.inventory.Slot slot : player.containerMenu.slots) if (!theirs(slot)) own.add(slot.getItem().saveOptional(REGISTRIES));
        out.put("own", own);
        return out;
    }

    /**
     * A player right-clicks one of the mod's own entities, by its number: at a point of it first, from its feet (interactAt), then the whole of it (interact). As `usedItem` has it: who they are,
     * what comes back.
     */
    public static CompoundTag entityInteracts(int number, CompoundTag who, double x, double y, double z) {
        net.minecraft.world.entity.Entity entity = net.minecraft.world.entity.HorizonEntities.byNumber(number);
        if (entity == null) return null;
        net.minecraft.server.level.HorizonPlayer player = player(who.getLong("most"), who.getLong("least"), who.getString("name"));
        int flags = who.getInt("flags");
        player.now((flags & 1) != 0, (flags & 2) != 0, (flags & 4) != 0, null, null);
        player.at(new net.minecraft.world.phys.Vec3(who.getDouble("x"), who.getDouble("y"), who.getDouble("z")), who.getFloat("yaw"), who.getFloat("pitch"), who.getFloat("eyes"));
        net.minecraft.world.InteractionHand hand = who.getInt("hand") == 0 ? net.minecraft.world.InteractionHand.MAIN_HAND : net.minecraft.world.InteractionHand.OFF_HAND;
        net.minecraft.world.inventory.AbstractContainerMenu before = player.containerMenu;
        player.getInventory();
        sided = false;
        net.minecraft.world.InteractionResult result = entity.interactAt(player, new net.minecraft.world.phys.Vec3(x, y, z), hand);
        if (result == net.minecraft.world.InteractionResult.PASS) result = entity.interact(player, hand);
        CompoundTag out = new CompoundTag();
        out.putInt("result", answered(result));
        boolean opened = player.horizonMenu() != null && player.containerMenu != before;
        player.horizonOpened = false;
        out.putInt("opened", (opened ? 2 : 0) + (opened && screens() && net.minecraft.client.gui.screens.HorizonScreens.has(player.containerMenu) ? 4 : 0));
        return out;
    }
}
