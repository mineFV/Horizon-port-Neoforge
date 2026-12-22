package net.neoforged.neoforge.capabilities;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

/**
 * Not NeoForge's: the capabilities made, one for each name and kind, and the event that registers their providers,
 * which the bridge fires on the mod's bus once it is loaded (HorizonBridge.capabilities).
 */
public final class HorizonCapabilities {
    private HorizonCapabilities() {}

    private static final Map<String, BaseCapability<?, ?>> MADE = new LinkedHashMap<>();

    /** The capability of a kind ("block", "item", "entity") and name: the one made first, or the one maker makes now. */
    @SuppressWarnings("unchecked")
    static synchronized <K extends BaseCapability<?, ?>> K made(String kind, ResourceLocation name, Class<?> type, Class<?> context, java.util.function.Supplier<K> maker) {
        String key = kind + " " + name;
        BaseCapability<?, ?> old = MADE.get(key);
        if (old != null) {
            // Observed: the type class is checked first, then the context class.
            if (old.typeClass() != type) throw new IllegalStateException("Attempted to register capability " + name + " with existing type class " + old.typeClass() + " != " + type);
            if (old.contextClass() != context) throw new IllegalStateException("Attempted to register capability " + name + " with existing context class " + old.contextClass() + " != " + context);
            return (K) old;
        }
        K made = maker.get();
        MADE.put(key, made);
        return made;
    }

    /** Those of a kind, in the order they were made. */
    @SuppressWarnings("unchecked")
    static synchronized <K> List<K> all(Class<K> kind) {
        List<K> out = new ArrayList<>();
        for (BaseCapability<?, ?> c : MADE.values()) if (kind.isInstance(c)) out.add((K) c);
        return out;
    }

    /**
     * What NeoForge itself gives for an item no mod's provider gave anything for: a bucket as a fluid container
     * (FluidBucketWrapper), the game's empty, water and lava ones, milk's once a mod asked for it as a fluid, and a mod's of
     * the game's own class (observed on every item of a server with Mekanism, essais' explore Buckets, and BucketProbe).
     * Not here: the shulker boxes' items as item handlers (no mod's code asks them for one yet).
     */
    @SuppressWarnings("unchecked")
    static <T> T neoForges(ItemCapability<T, ?> capability, net.minecraft.world.item.ItemStack stack) {
        if (capability != Capabilities.FluidHandler.ITEM || stack.isEmpty()) return null;
        net.minecraft.world.item.Item item = stack.getItem();
        boolean bucket = item.getClass() == net.minecraft.world.item.BucketItem.class || switch (String.valueOf(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item))) {
            case "minecraft:bucket", "minecraft:water_bucket", "minecraft:lava_bucket" -> true;
            case "minecraft:milk_bucket" -> net.neoforged.neoforge.common.NeoForgeMod.horizonMilkFluid();
            default -> false;
        };
        return bucket ? (T) new net.neoforged.neoforge.fluids.capability.wrappers.FluidBucketWrapper(stack) : null;
    }

    /** A new event of registration, for the bridge to fire. */
    public static RegisterCapabilitiesEvent event() {
        return new RegisterCapabilitiesEvent();
    }
}
