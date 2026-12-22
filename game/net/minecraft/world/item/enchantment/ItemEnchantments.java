package net.minecraft.world.item.enchantment;

import net.minecraft.world.item.component.TooltipProvider;

/**
 * The stand-in for the game's ItemEnchantments: EMPTY, which every item's components have, and a stack's own as they were
 * saved, kept unread (HorizonCarried): an enchantment is a data pack's, not modelled, so what they hold isn't answered.
 */
public class ItemEnchantments implements TooltipProvider {
    public static final ItemEnchantments EMPTY = new ItemEnchantments();
    /** Made, not run: an enchantment's codec isn't modelled (HorizonCodecs.game refuses when it encodes or decodes). */
    public static final com.mojang.serialization.Codec<ItemEnchantments> CODEC = com.mojang.serialization.HorizonCodecs.game("ItemEnchantments.CODEC");
    public static final net.minecraft.network.codec.StreamCodec<Object, ItemEnchantments> STREAM_CODEC = new net.minecraft.network.codec.HorizonStreamCodecs.Opaque<>("ItemEnchantments.STREAM_CODEC");

    private final net.minecraft.nbt.Tag carried;

    private ItemEnchantments() {
        carried = null;
    }

    private ItemEnchantments(net.minecraft.nbt.Tag carried) {
        this.carried = carried;
    }

    /** A stack's, from the data saved: EMPTY for none. Not the game's API. */
    public static ItemEnchantments horizonCarried(net.minecraft.nbt.Tag data) {
        if (data instanceof net.minecraft.nbt.CompoundTag c && (c.isEmpty() || c.size() == 1 && c.get("levels") instanceof net.minecraft.nbt.CompoundTag levels && levels.isEmpty())) return EMPTY;
        return new ItemEnchantments(data);
    }

    /** The data they were read from, an empty compound for EMPTY. Not the game's API. */
    public net.minecraft.core.component.HorizonCarried horizonData() {
        return new net.minecraft.core.component.HorizonCarried(carried == null ? new net.minecraft.nbt.CompoundTag() : carried);
    }

    private void unread() {
        if (carried != null) throw new UnsupportedOperationException("a stack's enchantments aren't modelled (horizon-port-neoforge)");
    }

    /** Observed: 0, EMPTY having none (asked with null, which the game's map takes). */
    public int getLevel(net.minecraft.core.Holder<?> enchantment) {
        unread();
        return 0;
    }

    public int size() {
        unread();
        return 0;
    }

    /** Those of a stack saved with some aren't. */
    public boolean isEmpty() {
        return carried == null;
    }

    /** EMPTY is equal to itself alone, others by the data they were read from. */
    @Override
    public boolean equals(Object other) {
        return this == other || carried != null && other instanceof ItemEnchantments e && carried.equals(e.carried);
    }

    /** Observed (EMPTY's). */
    @Override
    public int hashCode() {
        return carried == null ? 1 : carried.hashCode();
    }

    /** Observed (EMPTY's). */
    @Override
    public String toString() {
        return carried == null ? "ItemEnchantments{enchantments={}, showInTooltip=true}" : "ItemEnchantments" + carried;
    }
}
