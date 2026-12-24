package net.neoforged.neoforge.client.extensions.common;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.world.item.Item;

/** Not NeoForge's: what the mod registered of how its items look (RegisterClientExtensionsEvent). */
public final class HorizonItemExtensions {
    private HorizonItemExtensions() {}

    static final Map<Item, IClientItemExtensions> REGISTERED = new IdentityHashMap<>();

    public static IClientItemExtensions find(Item item) {
        return REGISTERED.get(item);
    }

    static void register(IClientItemExtensions extensions, Item item) {
        if (REGISTERED.putIfAbsent(item, extensions) != null)
            throw new IllegalStateException(String.format(java.util.Locale.ROOT, "Duplicate client extensions registration for %s (old: %s, new: %s)", item, REGISTERED.get(item), extensions));
    }
}
