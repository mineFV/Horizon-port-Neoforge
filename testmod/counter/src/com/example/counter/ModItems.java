package com.example.counter;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Its items: the counter block's, whose own code draws its bar and its tooltip's lines (CounterItem), one that is used (TallyItem) and one with a menu (PadItem). */
public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Counter.MODID);
    public static final DeferredHolder<Item, CounterItem> COUNTER = ITEMS.register("counter", () -> new CounterItem(ModBlocks.COUNTER.get(), new Item.Properties()));

    public static final DeferredHolder<Item, TallyItem> TALLY = ITEMS.register("tally", () -> new TallyItem(new Item.Properties()));

    public static final DeferredHolder<Item, PadItem> PAD = ITEMS.register("pad", () -> new PadItem(new Item.Properties()));

    private ModItems() {}
}
