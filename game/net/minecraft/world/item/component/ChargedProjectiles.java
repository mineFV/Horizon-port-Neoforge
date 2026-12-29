package net.minecraft.world.item.component;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** The stand-in for the game's ChargedProjectiles: what a crossbow is loaded with, never changed in place (observed: ValueKindsProbe). */
public final class ChargedProjectiles {
    public static final ChargedProjectiles EMPTY = new ChargedProjectiles(List.of());
    public static final Codec<ChargedProjectiles> CODEC = ItemStack.CODEC.listOf().xmap(ChargedProjectiles::new, charged -> charged.items);
    public static final StreamCodec<Object, ChargedProjectiles> STREAM_CODEC = ItemStack.STREAM_CODEC.apply(net.minecraft.network.codec.ByteBufCodecs.list()).map(ChargedProjectiles::new, charged -> charged.items);

    private final List<ItemStack> items;

    private ChargedProjectiles(List<ItemStack> items) {
        this.items = items;
    }

    public static ChargedProjectiles of(ItemStack stack) {
        return new ChargedProjectiles(List.of(stack.copy()));
    }

    public static ChargedProjectiles of(List<ItemStack> stacks) {
        return new ChargedProjectiles(copies(stacks));
    }

    private static List<ItemStack> copies(List<ItemStack> stacks) {
        List<ItemStack> all = new ArrayList<>();
        for (ItemStack stack : stacks) all.add(stack.copy());
        return List.copyOf(all);
    }

    public boolean contains(Item item) {
        for (ItemStack stack : items) if (stack.is(item)) return true;
        return false;
    }

    public List<ItemStack> getItems() {
        List<ItemStack> all = new ArrayList<>();
        for (ItemStack stack : items) all.add(stack.copy());
        return all;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof ChargedProjectiles other && ItemStack.listMatches(items, other.items);
    }

    @Override
    public int hashCode() {
        return ItemStack.hashStackList(items);
    }

    @Override
    public String toString() {
        return "ChargedProjectiles[items=" + items + "]";
    }
}
