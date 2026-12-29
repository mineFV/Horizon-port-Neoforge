package net.minecraft.world.item.enchantment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.component.TooltipProvider;

/**
 * The stand-in for the game's ItemEnchantments: what enchants a stack, and how far (observed: probe/EnchantProbe). A stack's of
 * Horizon's is kept as it was saved until something asks what it is.
 */
public class ItemEnchantments implements TooltipProvider {
    private static final Codec<Integer> LEVEL = Codec.intRange(0, 255);
    private static final Codec<Object2IntOpenHashMap<Holder<Enchantment>>> LEVELS = Codec.unboundedMap(net.minecraft.resources.RegistryFixedCodec.create(Registries.ENCHANTMENT), LEVEL)
            .xmap(Object2IntOpenHashMap::new, map -> map);
    private static final Codec<ItemEnchantments> FULL = RecordCodecBuilder.create(instance -> instance.group(LEVELS.fieldOf("levels").forGetter(ItemEnchantments::levels),
            Codec.BOOL.optionalFieldOf("show_in_tooltip", true).forGetter(ItemEnchantments::shown)).apply(instance, ItemEnchantments::new));

    public static final ItemEnchantments EMPTY = new ItemEnchantments(new Object2IntOpenHashMap<>(), true);
    /** Whole, or the levels alone. */
    public static final Codec<ItemEnchantments> CODEC = Codec.withAlternative(FULL, LEVELS, levels -> new ItemEnchantments(levels, true));
    public static final net.minecraft.network.codec.StreamCodec<Object, ItemEnchantments> STREAM_CODEC = new net.minecraft.network.codec.HorizonStreamCodecs.Opaque<>("ItemEnchantments.STREAM_CODEC");

    /** Null until it is read. */
    private Object2IntOpenHashMap<Holder<Enchantment>> enchantments;
    private boolean showInTooltip;
    /** A stack's of Horizon's, as it was saved: written back as it came. */
    private final Tag carried;

    private ItemEnchantments(Object2IntOpenHashMap<Holder<Enchantment>> enchantments, boolean showInTooltip) {
        this.enchantments = enchantments;
        this.showInTooltip = showInTooltip;
        this.carried = null;
        for (Object2IntMap.Entry<Holder<Enchantment>> e : enchantments.object2IntEntrySet()) {
            if (e.getIntValue() < 0 || e.getIntValue() > 255) throw new IllegalArgumentException("Enchantment " + e.getKey() + " has invalid level " + e.getIntValue());
        }
    }

    private ItemEnchantments(Tag carried) {
        this.carried = carried;
    }

    /** A stack's, from the data saved: EMPTY for none. Not the game's API. */
    public static ItemEnchantments horizonCarried(Tag data) {
        if (data instanceof CompoundTag c && (c.isEmpty() || c.size() == 1 && c.get("levels") instanceof CompoundTag levels && levels.isEmpty())) return EMPTY;
        return new ItemEnchantments(data);
    }

    /** What Horizon's stack has of them: Minecraft 26.3's, the levels alone. Not the game's API. */
    public Tag horizonData(boolean later) {
        if (carried != null) return carried;
        com.mojang.serialization.DynamicOps<Tag> ops = net.minecraft.core.HorizonAccess.INSTANCE.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE);
        return later ? LEVELS.encodeStart(ops, enchantments).getOrThrow() : CODEC.encodeStart(ops, this).getOrThrow();
    }

    private Object2IntOpenHashMap<Holder<Enchantment>> levels() {
        if (enchantments == null) {
            ItemEnchantments read = CODEC.parse(net.minecraft.core.HorizonAccess.INSTANCE.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), carried).getOrThrow();
            showInTooltip = read.showInTooltip;
            enchantments = read.enchantments;
        }
        return enchantments;
    }

    private boolean shown() {
        levels();
        return showInTooltip;
    }

    /** None: 0. */
    public int getLevel(Holder<Enchantment> enchantment) {
        return carried == null && enchantments.isEmpty() ? 0 : levels().getInt(enchantment);
    }

    public ItemEnchantments withTooltip(boolean show) {
        return new ItemEnchantments(levels(), show);
    }

    public Set<Holder<Enchantment>> keySet() {
        return Collections.unmodifiableSet(levels().keySet());
    }

    public Set<Object2IntMap.Entry<Holder<Enchantment>>> entrySet() {
        return Collections.unmodifiableSet(levels().object2IntEntrySet());
    }

    public int size() {
        return levels().size();
    }

    public boolean isEmpty() {
        return carried == null && enchantments.isEmpty();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ItemEnchantments e) || isEmpty() != e.isEmpty()) return false;
        if (carried != null && e.carried != null && carried.equals(e.carried)) return true;
        return shown() == e.shown() && levels().equals(e.levels());
    }

    @Override
    public int hashCode() {
        return 31 * levels().hashCode() + (shown() ? 1 : 0);
    }

    @Override
    public String toString() {
        return "ItemEnchantments{enchantments=" + levels() + ", showInTooltip=" + shown() + "}";
    }

    /** The stand-in for ItemEnchantments.Mutable: some being changed. */
    public static class Mutable {
        private final Object2IntOpenHashMap<Holder<Enchantment>> enchantments = new Object2IntOpenHashMap<>();
        private final boolean showInTooltip;

        public Mutable(ItemEnchantments enchantments) {
            this.enchantments.putAll((Map<? extends Holder<Enchantment>, ? extends Integer>) enchantments.levels());
            this.showInTooltip = enchantments.shown();
        }

        /** 255 at most; none of it from 0 down. */
        public void set(Holder<Enchantment> enchantment, int level) {
            if (level <= 0) enchantments.removeInt(enchantment);
            else enchantments.put(enchantment, Math.min(level, 255));
        }

        /** The higher of both. */
        public void upgrade(Holder<Enchantment> enchantment, int level) {
            if (level > 0) enchantments.put(enchantment, Math.max(enchantments.getInt(enchantment), Math.min(level, 255)));
        }

        public void removeIf(Predicate<Holder<Enchantment>> predicate) {
            enchantments.keySet().removeIf(predicate);
        }

        public int getLevel(Holder<Enchantment> enchantment) {
            return enchantments.getInt(enchantment);
        }

        public Set<Holder<Enchantment>> keySet() {
            return enchantments.keySet();
        }

        public ItemEnchantments toImmutable() {
            return new ItemEnchantments(enchantments, showInTooltip);
        }
    }

    /** Horizon writes them in a stack's tooltip itself. */
    @Override
    public void addToTooltip(net.minecraft.world.item.Item.TooltipContext context, java.util.function.Consumer<net.minecraft.network.chat.Component> tooltipAdder, net.minecraft.world.item.TooltipFlag tooltipFlag) {
        throw new UnsupportedOperationException("the lines of a stack's enchantments aren't modelled (horizon-port-neoforge)");
    }
}
