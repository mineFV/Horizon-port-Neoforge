package net.neoforged.neoforge.registries.datamaps;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.HorizonAccess;
import net.minecraft.core.HorizonRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.neoforged.neoforge.registries.HorizonRegistries;
import net.neoforged.neoforge.registries.datamaps.builtin.FurnaceFuel;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

/**
 * Not NeoForge's: the data maps of a server, for the types a mod registers, from its own files, which the bridge gives
 * (Horizon has data maps of its own, for the registries its game names, not for a mod's); and NeoForge's furnace fuels,
 * given whole. Everything here is as NeoForge reads and fills them, observed (DataMapProbe, in a server): a file that
 * isn't right is left out whole and said, an entry for what isn't registered is left out alone. Not modelled, and
 * refused when the map is asked: an entry with conditions, a type for a registry that isn't modelled.
 */
public final class HorizonDataMaps {
    private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();

    /** The registries NeoForge's own types and files are for: DataMapsUpdatedEvent comes for each, whatever the mods register. */
    private static final List<String> NEOFORGE = List.of("item", "entity_type", "game_event", "block", "worldgen/biome", "villager_profession");

    /** The data packs' registries the game doesn't send its clients (those of 1.21.1 it sends, observed: eleven others). */
    private static final Set<String> UNSYNCED = Set.of("worldgen/configured_carver", "worldgen/configured_feature", "worldgen/placed_feature", "worldgen/structure", "worldgen/structure_set",
            "worldgen/processor_list", "worldgen/template_pool", "worldgen/noise_settings", "worldgen/noise", "worldgen/density_function", "worldgen/world_preset",
            "worldgen/flat_level_generator_preset", "worldgen/multi_noise_biome_source_parameter_list", "enchantment_provider");

    /** The types registered, by registry, in the order they were. */
    private static final Map<ResourceKey<Registry<?>>, Map<ResourceLocation, DataMapType<?, ?>>> TYPES = new LinkedHashMap<>();
    /** The mod's files, "NAMESPACE:PATH" under its data_maps/ folder, without .json: each its JSON on a line, nothing for one that isn't JSON. */
    private static final Map<String, String> FILES = new LinkedHashMap<>();
    /** What the types' files hold, read and not yet given to their registries. */
    private static final Map<DataMapType<?, ?>, Read> READ = new IdentityHashMap<>();
    /** Each registry's maps, by its id: what each type gives its keys. */
    private static final Map<ResourceLocation, Map<DataMapType<?, ?>, Map<ResourceKey<?>, Object>>> VALUES = new HashMap<>();
    /** The types whose map can't be told, and why. */
    private static final Map<DataMapType<?, ?>, String> UNKNOWN = new IdentityHashMap<>();
    private static final Set<String> SAID = new LinkedHashSet<>();
    /** The registries whose maps wait for the world to go on: their tags aren't told of as the data is read (Horizon's, of damage types and entity types). */
    private static final Set<ResourceKey<?>> LATER = new LinkedHashSet<>();

    private HorizonDataMaps() {}

    /** A file: its values by the ids and tags ("#...") it names, as written and in its order, and those it takes away. */
    private record Read(Map<String, Object> values, List<String> removed) {}

    /** A file that isn't right: its type's map is there, with nothing in it. */
    private static final Read NOTHING = new Read(Map.of(), List.of());

    static boolean unsynced(ResourceLocation registry) {
        return registry.getNamespace().equals("minecraft") && UNSYNCED.contains(registry.getPath());
    }

    /** The event a mod registers its types with, for the bridge to post. */
    public static synchronized RegisterDataMapTypesEvent event() {
        return new RegisterDataMapTypesEvent(TYPES);
    }

    /** The mod's files: two lines each, its name (FILES) and its text. */
    public static synchronized void files(String text) {
        FILES.clear();
        String[] lines = text.split("\n");
        for (int i = 0; i < lines.length; i += 2) if (!lines[i].isEmpty()) FILES.put(lines[i], i + 1 < lines.length ? lines[i + 1] : "");
    }

    /** The files read, as the server's data is: no tag of the new data there yet. */
    public static synchronized void read() {
        READ.clear();
        UNKNOWN.clear();
        RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, HorizonAccess.INSTANCE);
        Set<String> left = new LinkedHashSet<>(FILES.keySet());
        for (Map<ResourceLocation, DataMapType<?, ?>> types : TYPES.values()) {
            for (DataMapType<?, ?> type : types.values()) {
                ResourceLocation registry = type.registryKey().location();
                String file = type.id().getNamespace() + ":" + (registry.getNamespace().equals("minecraft") ? "" : registry.getNamespace() + "/") + registry.getPath() + "/" + type.id().getPath();
                left.remove(file);
                if (!FILES.containsKey(file)) continue;
                READ.put(type, NOTHING);
                try {
                    if (HorizonRegistries.registry(type.registryKey()) == null) throw new UnsupportedOperationException("the registry " + registry + " isn't modelled");
                    READ.put(type, file(FILES.get(file), type.codec(), ops));
                } catch (UnsupportedOperationException e) {
                    UNKNOWN.put(type, e.getMessage());
                    say("the data map " + type.id() + " isn't read: " + e.getMessage());
                } catch (RuntimeException e) {
                    LOGGER.error("Could not read data map of type {} for registry {}: {}", type.id(), type.registryKey(), e.getMessage());
                }
            }
        }
        for (String file : left) say("Found data map file for non-existent data map type: " + file);
    }

    private static void say(String words) {
        if (SAID.add(words)) LOGGER.warn(words);
    }

    /**
     * The registries that are there and have a type with a file, right or wrong: each has its maps filled, then its
     * DataMapsUpdatedEvent (observed; in NeoForge in no order known, another each time it runs).
     */
    public static synchronized List<ResourceKey<?>> registries() {
        Set<ResourceKey<?>> all = new LinkedHashSet<>();
        for (String id : NEOFORGE) all.add(ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace(id)));
        for (Map.Entry<ResourceKey<Registry<?>>, Map<ResourceLocation, DataMapType<?, ?>>> types : TYPES.entrySet()) {
            ResourceKey<?> key = types.getKey();
            if (!key.location().getNamespace().equals("minecraft") && HorizonRegistries.registry(key) == null) continue;
            for (DataMapType<?, ?> type : types.getValue().values()) if (READ.containsKey(type)) all.add(key);
        }
        return List.copyOf(all);
    }

    /** The bridge's: whether a registry's maps wait until the server ticks (due): one whose tags aren't told of as the data is read, when a file of its names one. */
    public static synchronized boolean waits(ResourceKey<?> key) {
        String path = key.location().getPath();
        if (!key.location().getNamespace().equals("minecraft") || path.equals("item") || path.equals("block") || path.equals("fluid")) return false;
        for (DataMapType<?, ?> type : TYPES.getOrDefault(key, Map.of()).values()) {
            Read read = READ.get(type);
            if (read == null) continue;
            for (String name : read.values().keySet()) if (name.startsWith("#")) return LATER.add(key) || true;
            for (String name : read.removed()) if (name.startsWith("#")) return LATER.add(key) || true;
        }
        return false;
    }

    /** The bridge's, as the server ticks: those that waited, each to be filled now. */
    public static synchronized List<ResourceKey<?>> due() {
        List<ResourceKey<?>> now = List.copyOf(LATER);
        LATER.clear();
        return now;
    }

    /** A registry's maps filled anew from the files read, once the new tags are bound: a type without a file has none. */
    public static synchronized void fill(ResourceKey<?> key) {
        fill(key, false);
    }

    /** Those a client is sent alone (`client`: the types that have a codec for it). */
    public static synchronized void fill(ResourceKey<?> key, boolean client) {
        Map<DataMapType<?, ?>, Map<ResourceKey<?>, Object>> maps = new IdentityHashMap<>();
        Registry<?> registry = HorizonRegistries.registry(key);
        for (DataMapType<?, ?> type : TYPES.getOrDefault(key, Map.of()).values()) {
            Read read = client && type.networkCodec() == null ? null : READ.get(type);
            if (read == null) continue;
            Map<ResourceKey<?>, Object> values = new IdentityHashMap<>();
            if (registry != null) {
                for (Map.Entry<String, Object> e : read.values().entrySet()) for (ResourceKey<?> k : keys(registry, e.getKey(), true)) values.put(k, e.getValue());
                for (String gone : read.removed()) for (ResourceKey<?> k : keys(registry, gone, false)) values.remove(k);
            }
            maps.put(type, values);
        }
        if (key == Registries.ITEM) fuels(maps);
        VALUES.put(key.location(), maps);
    }

    /** NeoForge's furnace fuels: its own map, its files' and the mod's together, given whole (HorizonRegistries). */
    private static void fuels(Map<DataMapType<?, ?>, Map<ResourceKey<?>, Object>> maps) {
        Map<String, Integer> given = HorizonRegistries.fuels();
        if (given == null) {
            UNKNOWN.put(NeoForgeDataMaps.FURNACE_FUELS, "the furnace fuels weren't given (HorizonRegistries.known)");
            return;
        }
        Map<ResourceKey<?>, Object> values = new IdentityHashMap<>();
        for (Map.Entry<String, Integer> e : given.entrySet()) values.put(ResourceKey.create(Registries.ITEM, ResourceLocation.parse(e.getKey())), new FurnaceFuel(e.getValue()));
        maps.put(NeoForgeDataMaps.FURNACE_FUELS, values);
    }

    /** What an id or a tag of a file names in the registry; an id it hasn't is said when a value is given it. */
    @SuppressWarnings("unchecked")
    private static <T> List<ResourceKey<?>> keys(Registry<T> registry, String name, boolean said) {
        List<ResourceKey<?>> keys = new ArrayList<>();
        if (name.startsWith("#")) {
            for (Holder<T> holder : registry.getTagOrEmpty((TagKey<T>) TagKey.create(registry.key(), ResourceLocation.parse(name.substring(1))))) holder.unwrapKey().ifPresent(keys::add);
            return keys;
        }
        ResourceLocation id = ResourceLocation.parse(name);
        Optional<Holder.Reference<T>> holder = registry.getHolder(id);
        if (holder.isPresent()) keys.add(holder.get().key());
        else if (said) LOGGER.error("Object with ID {} specified in data map for registry {} doesn't exist", id, registry.key().location());
        return keys;
    }

    /** DataMapsUpdatedEvent for a registry; one that isn't modelled refuses what is asked of it but its key. */
    public static DataMapsUpdatedEvent updated(ResourceKey<?> key) {
        Registry<?> registry = HorizonRegistries.registry(key);
        return new DataMapsUpdatedEvent(HorizonAccess.INSTANCE, registry != null ? registry : new HorizonRegistry<>(key, null), DataMapsUpdatedEvent.UpdateCause.SERVER_RELOAD);
    }

    /** Whether a client is sent any of a registry's. */
    public static synchronized boolean sent(ResourceKey<?> key) {
        for (DataMapType<?, ?> type : TYPES.getOrDefault(key, Map.of()).values()) if (type.networkCodec() != null) return true;
        return false;
    }

    /** As that, for a client whose server is another game's. */
    public static DataMapsUpdatedEvent synced(ResourceKey<?> key) {
        return new DataMapsUpdatedEvent(HorizonAccess.INSTANCE, updated(key).getRegistry(), DataMapsUpdatedEvent.UpdateCause.CLIENT_SYNC);
    }

    /** What a type gives a registry's keys, the same map until the data is read again; an empty one that can't change for a type it hasn't. */
    public static synchronized Map<ResourceKey<?>, Object> map(ResourceKey<?> registry, DataMapType<?, ?> type) {
        String why = type == null ? null : UNKNOWN.get(type);
        if (why != null) throw new UnsupportedOperationException("the data map " + type.id() + ": " + why + " (horizon-port-neoforge)");
        if (LATER.contains(registry)) throw new IllegalStateException("the data maps of " + registry.location() + " aren't there before the server ticks (horizon-port-neoforge)");
        Map<DataMapType<?, ?>, Map<ResourceKey<?>, Object>> maps = VALUES.get(registry.location());
        Map<ResourceKey<?>, Object> values = maps == null || type == null ? null : maps.get(type);
        return values == null ? Map.of() : values;
    }

    /** What a type gives a key of a registry; null when it gives it nothing. */
    @SuppressWarnings("unchecked")
    public static <A> A value(ResourceLocation registry, DataMapType<?, A> type, ResourceKey<?> key) {
        if (type == null || key == null) return null;
        return (A) map(ResourceKey.createRegistryKey(registry), type).get(key);
    }

    // ---- a file ----

    private static <A> Read file(String text, Codec<A> codec, RegistryOps<JsonElement> ops) {
        if (text.isEmpty()) throw new IllegalArgumentException("it isn't JSON");
        JsonObject file = object(JsonParser.parseString(text), "it");
        flag(file.get("replace"));
        Map<String, Object> values = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> e : object(file.get("values"), "its values").entrySet()) {
            // One id under two names ("dirt", "minecraft:dirt") isn't right; the same name twice is one entry of the JSON's.
            if (values.put(name(e.getKey()), value(e.getValue(), codec, ops)) != null) throw new IllegalArgumentException("two values for " + name(e.getKey()));
        }
        List<String> removed = new ArrayList<>();
        JsonElement remove = file.get("remove");
        if (there(remove)) {
            if (!(remove instanceof JsonArray names)) throw new IllegalArgumentException("what it removes isn't a list");
            for (JsonElement name : names) removed.add(name(text(name)));
        }
        return new Read(values, removed);
    }

    /**
     * An entry's value: read from an object of its own ({"value": ..., "replace": ...}) when that can be, else as it is
     * (observed: a codec that takes both forms gets the first).
     */
    private static <A> A value(JsonElement json, Codec<A> codec, RegistryOps<JsonElement> ops) {
        if (json instanceof JsonObject o) {
            if (o.has("neoforge:conditions") || o.has("neoforge:value")) throw new UnsupportedOperationException("a data map's conditions aren't modelled");
            if (there(o.get("value")) && (!there(o.get("replace")) || bool(o.get("replace")))) {
                Optional<A> read = codec.parse(ops, o.get("value")).result();
                if (read.isPresent()) return read.get();
            }
        }
        return codec.parse(ops, json).getOrThrow(IllegalArgumentException::new);
    }

    private static boolean there(JsonElement json) {
        return json != null && !(json instanceof JsonNull);
    }

    private static boolean bool(JsonElement json) {
        return json instanceof JsonPrimitive p && p.isBoolean();
    }

    /** A flag of the file's: true, false or not there. One jar's files alone are read, so what "replace" replaces isn't here. */
    private static void flag(JsonElement json) {
        if (there(json) && !bool(json)) throw new IllegalArgumentException("its \"replace\" is neither true nor false");
    }

    private static JsonObject object(JsonElement json, String what) {
        if (json instanceof JsonObject o) return o;
        throw new IllegalArgumentException(what + (there(json) ? " isn't an object" : " isn't there"));
    }

    private static String text(JsonElement json) {
        if (json instanceof JsonPrimitive p && p.isString()) return p.getAsString();
        throw new IllegalArgumentException("not a name: " + json);
    }

    /** An id or a tag as the file names it, "minecraft:" before an id without a namespace. */
    private static String name(String text) {
        boolean tag = text.startsWith("#");
        ResourceLocation id = ResourceLocation.parse(tag ? text.substring(1) : text);
        return tag ? "#" + id : id.toString();
    }
}
