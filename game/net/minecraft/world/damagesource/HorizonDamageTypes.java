package net.minecraft.world.damagesource;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

/** Not the game's: the damage types of Horizon's data, the mods' among them, each read from its file (data/NAMESPACE/damage_type/NAME.json) the first time it is asked for. */
public final class HorizonDamageTypes {
    private HorizonDamageTypes() {}

    /** Their registry, as a level gives it (HorizonAccess). */
    public static final net.minecraft.core.Registry<DamageType> REGISTRY = new net.minecraft.core.HorizonRegistry<>(net.minecraft.core.registries.Registries.DAMAGE_TYPE, null);

    private static final Map<ResourceLocation, DamageType> TYPES = new HashMap<>();
    private static int version = -1;

    static ResourceKey<DamageType> key(String name) {
        return ResourceKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE, ResourceLocation.withDefaultNamespace(name));
    }

    private static <E extends Enum<E> & net.minecraft.util.StringRepresentable> E named(E[] all, String name) {
        for (E e : all) if (e.getSerializedName().equals(name)) return e;
        throw new IllegalArgumentException("no " + name);
    }

    /** As a server's tick begins, once for a set of data (HorizonTags.ahead): all of them read, since somebody may be hurt where Horizon answers nothing (events.rs, incoming_damage). */
    public static synchronized void ahead() {
        String all = net.minecraft.world.level.HorizonAsk.ask("entries damage_type");
        if (all != null) for (String id : all.split(",")) if (!id.isEmpty()) type(ResourceLocation.parse(id));
    }

    /** That of an id; null for none. */
    public static synchronized DamageType type(ResourceLocation id) {
        if (version != net.minecraft.tags.HorizonTags.version()) {
            // Another set of data may hold others.
            TYPES.clear();
            version = net.minecraft.tags.HorizonTags.version();
        }
        DamageType known = TYPES.get(id);
        if (known != null) return known;
        String file = net.minecraft.world.level.HorizonWorld.file(id.getNamespace() + ":damage_type/" + id.getPath() + ".json");
        if (file == null) return null;
        // While the world was asked for its file, another thread may have made it.
        known = TYPES.get(id);
        if (known != null) return known;
        com.google.gson.JsonObject json = com.google.gson.JsonParser.parseString(file).getAsJsonObject();
        DamageType made = new DamageType(json.get("message_id").getAsString(), named(DamageScaling.values(), json.get("scaling").getAsString()), json.get("exhaustion").getAsFloat(),
                json.has("effects") ? named(DamageEffects.values(), json.get("effects").getAsString()) : DamageEffects.HURT,
                json.has("death_message_type") ? named(DeathMessageType.values(), json.get("death_message_type").getAsString()) : DeathMessageType.DEFAULT);
        TYPES.put(id, made);
        return made;
    }
}
