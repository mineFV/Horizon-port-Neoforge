package net.neoforged.neoforge.common.util;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenCustomHashMap;
import java.util.Map;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;

/** The stand-in for NeoForge's ItemStackMap: a map whose keys are stacks, one for each item with its components, whatever their counts (observed: CustomMapProbe). Its linked one isn't modelled. */
public class ItemStackMap {
    public ItemStackMap() {}

    public static <V> Map<ItemStack, V> createTypeAndTagMap() {
        return new Object2ObjectOpenCustomHashMap<>(ItemStackLinkedSet.TYPE_AND_TAG);
    }

    public static <V> Map<ItemStack, V> createTypeAndTagLinkedMap() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.common.util.ItemStackMap.createTypeAndTagLinkedMap");
    }
}
