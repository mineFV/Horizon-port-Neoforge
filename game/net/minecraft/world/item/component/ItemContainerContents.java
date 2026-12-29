package net.minecraft.world.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

/** The stand-in for the game's ItemContainerContents: the stacks in an item (a chest's that kept them), by slot, up to the last one filled; none of them can be changed (observed: ContainerProbe). */
public final class ItemContainerContents {
    public static final ItemContainerContents EMPTY = new ItemContainerContents(List.of());
    public static final Codec<ItemContainerContents> CODEC = HorizonContainerSlot.CODEC.sizeLimitedListOf(256).xmap(ItemContainerContents::read, ItemContainerContents::filled);
    public static final net.minecraft.network.codec.StreamCodec<Object, ItemContainerContents> STREAM_CODEC = new net.minecraft.network.codec.HorizonStreamCodecs.Opaque<>("ItemContainerContents.STREAM_CODEC");

    private final NonNullList<ItemStack> items;
    private final int hash;

    private ItemContainerContents(List<ItemStack> stacks) {
        if (stacks.size() > 256) throw new IllegalArgumentException("Got " + stacks.size() + " items, but maximum is 256");
        items = NonNullList.withSize(stacks.size(), ItemStack.EMPTY);
        for (int i = 0; i < stacks.size(); i++) items.set(i, stacks.get(i));
        hash = ItemStack.hashStackList(items);
    }

    private static ItemContainerContents read(List<HorizonContainerSlot> slots) {
        int last = -1;
        for (HorizonContainerSlot slot : slots) last = Math.max(last, slot.index());
        if (last < 0) return EMPTY;
        NonNullList<ItemStack> all = NonNullList.withSize(last + 1, ItemStack.EMPTY);
        for (HorizonContainerSlot slot : slots) all.set(slot.index(), slot.item());
        return new ItemContainerContents(all);
    }

    private List<HorizonContainerSlot> filled() {
        List<HorizonContainerSlot> slots = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) if (!items.get(i).isEmpty()) slots.add(new HorizonContainerSlot(i, items.get(i)));
        return slots;
    }

    public static ItemContainerContents fromItems(List<ItemStack> stacks) {
        int size = stacks.size();
        while (size > 0 && stacks.get(size - 1).isEmpty()) size--;
        if (size == 0) return EMPTY;
        List<ItemStack> kept = new ArrayList<>();
        for (int i = 0; i < size; i++) kept.add(stacks.get(i).copy());
        return new ItemContainerContents(kept);
    }

    public void copyInto(NonNullList<ItemStack> list) {
        for (int i = 0; i < list.size(); i++) list.set(i, i < items.size() ? items.get(i).copy() : ItemStack.EMPTY);
    }

    public ItemStack copyOne() {
        return items.isEmpty() ? ItemStack.EMPTY : items.get(0).copy();
    }

    public Stream<ItemStack> stream() {
        return items.stream().map(ItemStack::copy);
    }

    public Stream<ItemStack> nonEmptyStream() {
        return items.stream().filter(stack -> !stack.isEmpty()).map(ItemStack::copy);
    }

    public Iterable<ItemStack> nonEmptyItems() {
        List<ItemStack> all = new ArrayList<>();
        for (ItemStack stack : items) if (!stack.isEmpty()) all.add(stack);
        return all;
    }

    public Iterable<ItemStack> nonEmptyItemsCopy() {
        List<ItemStack> all = new ArrayList<>();
        for (ItemStack stack : items) if (!stack.isEmpty()) all.add(stack.copy());
        return all;
    }

    /** NeoForge's. */
    public int getSlots() {
        return items.size();
    }

    /** NeoForge's: a copy. */
    public ItemStack getStackInSlot(int slot) {
        if (slot < 0 || slot >= items.size()) throw new UnsupportedOperationException("Slot " + slot + " not in valid range - [0," + items.size() + ")");
        return items.get(slot).copy();
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof ItemContainerContents other && ItemStack.listMatches(items, other.items);
    }

    @Override
    public int hashCode() {
        return hash;
    }
}
