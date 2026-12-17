package com.example.counter;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * The mod: its blocks, its counter's item, block entity types and data component type, registered on the mod's bus, and a capability provider registered when
 * NeoForge fires its event (a listener given as a method reference, without its event's class, as Mekanism's are): the
 * counter is its own item handler, from any side. As Mekanism does, it listens to the items' RegisterEvent last
 * (LOWEST, its item there by then), and patches its item's default components (ModifyDefaultComponentsEvent).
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

    public Counter(IEventBus bus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, SPEC);
        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        ModBlockEntities.TYPES.register(bus);
        ModComponents.TYPES.register(bus);
        bus.addListener(Counter::capabilities);
        bus.addListener(EventPriority.LOWEST, RegisterEvent.class, Counter::registered);
        bus.addListener(Counter::chance);
        bus.addListener(Counter::defaults);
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
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.COUNTER.get(), (counter, side) -> counter);
        if (itemsRegistered == 1 && event.isBlockRegistered(Capabilities.ItemHandler.BLOCK, ModBlocks.COUNTER.get())) capabilities++;
    }

    /**
     * A listener the translation can't run (Math.random isn't modelled: its seed is the clock's), before the next one:
     * the bridge passes it by and the next still runs.
     */
    private static void chance(ModifyDefaultComponentsEvent event) {
        if (Math.random() < 0) throw new IllegalStateException("never");
    }

    /** The counter's item uncommon by default, once the capabilities were registered: its bar's colour says so (CounterItem). */
    private static void defaults(ModifyDefaultComponentsEvent event) {
        if (capabilities == 1) event.modify(ModItems.COUNTER.get(), patch -> patch.set(DataComponents.RARITY, Rarity.UNCOMMON));
    }
}
