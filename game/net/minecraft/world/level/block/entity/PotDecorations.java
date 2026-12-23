package net.minecraft.world.level.block.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.Item;

/** The stand-in for the game's PotDecorations: what a decorated pot's sides are of, none where a brick is (observed: probe/PlacingProbe). */
public record PotDecorations(Optional<Item> back, Optional<Item> left, Optional<Item> right, Optional<Item> front) {
    public static final PotDecorations EMPTY = new PotDecorations(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());

    private static Optional<Item> side(List<Item> all, int at) {
        if (at >= all.size()) return Optional.empty();
        Item item = all.get(at);
        return String.valueOf(item.horizonId()).equals("minecraft:brick") ? Optional.empty() : Optional.of(item);
    }

    /** A pot's, from its data ("sherds"): none for one that says none, or what isn't an item's. */
    public static PotDecorations load(CompoundTag tag) {
        if (!(tag != null && tag.get("sherds") instanceof ListTag sherds)) return EMPTY;
        List<Item> all = new ArrayList<>();
        for (Tag one : sherds) {
            net.minecraft.resources.ResourceLocation id = net.minecraft.resources.ResourceLocation.tryParse(one.getAsString());
            Item item = id == null ? null : net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(id).orElse(null);
            if (item == null) return EMPTY;
            all.add(item);
        }
        return new PotDecorations(side(all, 0), side(all, 1), side(all, 2), side(all, 3));
    }
}
