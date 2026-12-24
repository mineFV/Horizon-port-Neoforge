package net.minecraft.client.renderer.item;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

/** The stand-in for the game's ItemProperties: the numbers the mod's items' models change by, kept by item. */
public class ItemProperties {
    private static final Map<Item, Map<ResourceLocation, ItemPropertyFunction>> PROPERTIES = new HashMap<>();

    public static void register(Item item, ResourceLocation name, ItemPropertyFunction property) {
        PROPERTIES.computeIfAbsent(item, of -> new HashMap<>()).put(name, property);
    }

    /** Not the game's: an item's own, by name. */
    public static Map<ResourceLocation, ItemPropertyFunction> horizonOf(Item item) {
        return PROPERTIES.getOrDefault(item, Map.of());
    }

    public static ItemPropertyFunction getProperty(net.minecraft.world.item.ItemStack stack, ResourceLocation name) {
        Map<ResourceLocation, ItemPropertyFunction> own = PROPERTIES.get(stack.getItem());
        return own == null ? null : own.get(name);
    }
}
