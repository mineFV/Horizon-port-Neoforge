package com.example.counter;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.util.thread.EffectiveSide;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * The mod: its blocks, its counter's item, block entity types, data component type, what it attaches to a player and its recipe type, registered on the mod's bus, and a capability provider registered when
 * NeoForge fires its event (a listener given as a method reference, without its event's class, as Mekanism's are): the
 * counter is its own item handler, from any side. As Mekanism does, it listens to the items' RegisterEvent last
 * (LOWEST, its item there by then), and patches its item's default components (ModifyDefaultComponentsEvent). Objects
 * of its own listen to the server's ticks on the game's bus (ServerTicks.Watcher), beside its @EventBusSubscriber classes.
 * It notes NeoForge's effective side where it runs (SIDES).
 */
@Mod(Counter.MODID)
public final class Counter {
    public static final String MODID = "counter";

    /** Its config: how many ticks a second counts (read each tick, once NeoForge has loaded the config). */
    static final ModConfigSpec.IntValue TICKS_PER_SECOND;
    static final ModConfigSpec SPEC;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        TICKS_PER_SECOND = b.comment("Ticks in a second").defineInRange("ticks_per_second", 20, 1, 1000);
        SPEC = b.build();
    }

    /** The mod's own object, as NeoForge makes it: DataWatch asks it its id, as Mekanism's code asks its own for its managers. */
    static Counter instance;
    private final String id;

    public Counter(IEventBus bus, ModContainer container) {
        side("made");
        instance = this;
        id = container.getModId();
        container.registerConfig(ModConfig.Type.COMMON, SPEC);
        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        ModBlockEntities.TYPES.register(bus);
        ModComponents.TYPES.register(bus);
        Tallied.TYPES.register(bus);
        DialMenu.TYPES.register(bus);
        Beings.TYPES.register(bus);
        Stamp.TYPES.register(bus);
        bus.addListener(Beings::attributes);
        Counting.TYPES.register(bus);
        Counting.SERIALIZERS.register(bus);
        bus.addListener(Counter::capabilities);
        bus.addListener(EventPriority.LOWEST, RegisterEvent.class, Counter::registered);
        bus.addListener(Counter::chance);
        bus.addListener(Counter::defaults);
        bus.addListener(Counter::tabs);
        // Objects listening on the game's bus: one registered twice and one equal to it count once; one taken away again
        // never listens.
        ServerTicks.Watcher watcher = new ServerTicks.Watcher("watcher");
        NeoForge.EVENT_BUS.register(watcher);
        NeoForge.EVENT_BUS.register(watcher);
        NeoForge.EVENT_BUS.register(new ServerTicks.Watcher("watcher"));
        ServerTicks.Watcher gone = new ServerTicks.Watcher("gone");
        NeoForge.EVENT_BUS.register(gone);
        NeoForge.EVENT_BUS.unregister(gone);
    }

    String id() {
        return id;
    }

    /**
     * NeoForge's effective side where the mod first asked it at each place, in order (EffectiveSide.get; "refused" where
     * it threw): at its construction, its capabilities' registration, its counter's tick and on a thread made there. The
     * server's tick listeners say it (ServerTicks).
     */
    static final java.util.Map<String, String> SIDES = new java.util.LinkedHashMap<>();

    static void side(String where) {
        if (SIDES.containsKey(where)) return;
        String side;
        try {
            side = String.valueOf(EffectiveSide.get());
        } catch (RuntimeException e) {
            side = "refused";
        }
        SIDES.put(where, side);
    }

    /** How many RegisterEvents of the items' registry came, its counter's item made by then (NeoForge fires one for each registry). */
    static int itemsRegistered;

    private static void registered(RegisterEvent event) {
        if (event.getRegistryKey().equals(Registries.ITEM) && ModItems.COUNTER.get() != null) itemsRegistered++;
    }

    /**
     * How many times the capabilities were registered with the counter's block, after the items' RegisterEvent came
     * once, as NeoForge fires them: the block entity saves it.
     */
    static int capabilities;

    private static void capabilities(RegisterCapabilitiesEvent event) {
        side("capabilities");
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.COUNTER.get(), (counter, side) -> counter);
        // A pile takes and gives through its top and its bottom alone.
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.PILE.get(), (pile, side) -> side != null && side.getAxis().isVertical() ? pile : null);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.PILE.get(), (pile, side) -> side == net.minecraft.core.Direction.UP ? pile.energy
                : side == net.minecraft.core.Direction.DOWN ? pile.getLevel().getCapability(Capabilities.EnergyStorage.BLOCK, pile.getBlockPos().below(), net.minecraft.core.Direction.UP) : null);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.PILE.get(), (pile, side) -> side == net.minecraft.core.Direction.UP ? pile.tank
                : side == net.minecraft.core.Direction.DOWN ? pile.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, pile.getBlockPos().below(), net.minecraft.core.Direction.UP) : null);
        if (itemsRegistered == 1 && event.isBlockRegistered(Capabilities.ItemHandler.BLOCK, ModBlocks.COUNTER.get())) capabilities++;
    }

    /**
     * A listener the translation can't run (a process of the system's isn't modelled), before the next one:
     * the bridge passes it by and the next still runs.
     */
    private static void chance(ModifyDefaultComponentsEvent event) {
        if (ProcessHandle.current().pid() < 0) throw new IllegalStateException("never");
    }

    /** The counter in the game's ingredients, plain, then started: Horizon lists them there (HorizonBridge.tabContents). */
    private static void tabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() != CreativeModeTabs.INGREDIENTS) return;
        event.accept(ModItems.COUNTER.get());
        ItemStack started = new ItemStack(ModItems.COUNTER.get());
        started.set(ModComponents.START.get(), new ModComponents.Start(event.hasPermissions() ? 7L : 5L, "in a tab"));
        event.accept(started, CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
    }

    /** The counter's item uncommon by default, once the capabilities were registered: its bar's colour says so (CounterItem). */
    private static void defaults(ModifyDefaultComponentsEvent event) {
        if (capabilities == 1) event.modify(ModItems.COUNTER.get(), patch -> patch.set(DataComponents.RARITY, Rarity.UNCOMMON));
    }
}
