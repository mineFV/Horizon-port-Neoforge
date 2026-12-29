package net.neoforged.neoforge.registries;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.HorizonAccess;
import net.minecraft.core.HorizonRegistry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.HorizonWorld;

/**
 * Not NeoForge's: the mod's own registries that a world's data packs fill (DataPackRegistryEvent): each entry a file of its own, data/NAMESPACE/REGISTRY'S NAMESPACE/REGISTRY'S PATH/NAME.json, read
 * with the codec the mod gave, as the world opens and never after, a /reload included. In the order of their names (observed: essais' explore DataOrder). One that can't be read is left out,
 * and said, where the game wouldn't open the world.
 */
public final class HorizonDataRegistries {
    private HorizonDataRegistries() {}

    private record Kind(Codec<?> codec, HorizonRegistry<?> registry) {}

    private static final Map<ResourceKey<?>, Kind> KINDS = new LinkedHashMap<>();

    static synchronized void declare(ResourceKey<?> key, Codec<?> codec) {
        if (KINDS.containsKey(key)) throw new IllegalArgumentException("Registry " + key.location() + " is already registered");
        KINDS.put(key, new Kind(codec, new HorizonRegistry<>(key, null, true)));
    }

    /** That of a key; null for one the mod declared none of. */
    static synchronized HorizonRegistry<?> registry(ResourceKey<?> key) {
        Kind kind = KINDS.get(key);
        return kind == null ? null : kind.registry;
    }

    /** A world's data are there: all of them read, each with those before it to look its own names up in, and the game's. */
    public static void read() {
        Map<ResourceKey<?>, Kind> all;
        synchronized (HorizonDataRegistries.class) {
            all = new LinkedHashMap<>(KINDS);
        }
        DynamicOps<JsonElement> ops = HorizonAccess.INSTANCE.createSerializationContext(JsonOps.INSTANCE);
        for (Map.Entry<ResourceKey<?>, Kind> one : all.entrySet()) {
            ResourceLocation of = one.getKey().location();
            String folder = of.getNamespace() + "/" + of.getPath(), listed = HorizonWorld.files(folder, ".json");
            if (listed == null) throw new IllegalStateException("no world says what is in " + folder);
            Map<ResourceLocation, Object> values = new LinkedHashMap<>();
            for (String file : listed.split(",")) {
                if (file.isEmpty()) continue;
                ResourceLocation path = ResourceLocation.parse(file);
                ResourceLocation id = ResourceLocation.fromNamespaceAndPath(path.getNamespace(), path.getPath().substring(folder.length() + 1, path.getPath().length() - ".json".length()));
                try {
                    values.put(id, one.getValue().codec.parse(ops, JsonParser.parseString(HorizonWorld.file(file))).getOrThrow());
                } catch (RuntimeException e) {
                    com.mojang.logging.LogUtils.getLogger().error(of + ": " + id + " can't be read, and is left out: " + net.minecraft.HorizonRefused.why(e));
                }
            }
            HorizonRegistries.horizonData(one.getKey(), values);
            one.getValue().registry.horizonFill();
        }
    }
}
