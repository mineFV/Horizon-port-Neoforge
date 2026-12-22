package horizonneo.probe;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.DataMapsUpdatedEvent;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;
import net.neoforged.neoforge.registries.datamaps.builtin.FurnaceFuel;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

/**
 * Data maps: their types, the events they come with, what a server gives of the probe's own files, right and wrong
 * (probe/server/data/horizonprobe/data_maps/), for the game's items and for a registry of the probe's; and what such a
 * registry gives whole: its values, holders, ids and numbers. The stand-ins are given the files as the bridge gives them
 * a jar's (given()). In a server only.
 */
final class DataMapProbe {
    private DataMapProbe() {}

    /** A value that refuses to be made below none. */
    record Count(int value) {
        static final Codec<Count> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.fieldOf("value").forGetter(Count::value)).apply(i, Count::new));

        Count {
            if (value < 0) throw new IllegalArgumentException("A count can't be below none.");
        }
    }

    /** Two registries of the probe's, one with a default, filled by two registers attached in the other order than they were filled. */
    static final ResourceKey<Registry<String>> KINDS_KEY = ResourceKey.createRegistryKey(ResourceLocation.parse("horizonprobe:kinds"));
    static final ResourceKey<Registry<String>> SORTS_KEY = ResourceKey.createRegistryKey(ResourceLocation.parse("horizonprobe:sorts"));
    static final Registry<String> KINDS = new RegistryBuilder<>(KINDS_KEY).defaultKey(ResourceLocation.parse("horizonprobe:kind5")).create();
    static final Registry<String> SORTS = new RegistryBuilder<>(SORTS_KEY).create();
    static final DeferredRegister<String> LATER = DeferredRegister.create(KINDS_KEY, "horizonprobe"), FIRST = DeferredRegister.create(KINDS_KEY, "horizonprobe"),
            SORT_ENTRIES = DeferredRegister.create(SORTS_KEY, "horizonprobe");

    static {
        LATER.register("kind2", () -> "Kind 2");
        for (int i : new int[] {9, 1, 3, 5, 7, 12, 11, 20, 14, 15, 16, 17, 18, 19}) FIRST.register("kind" + i, () -> "Kind " + i);
        LATER.register("kind4", () -> "Kind 4");
        SORT_ENTRIES.register("one", () -> "Sort 1");
        SORT_ENTRIES.register("two", () -> "Sort 2");
    }

    /** The types of the items' files, by their names; those whose text no JSON reader takes as the game reads it. */
    static final Map<String, DataMapType<Item, ?>> ITEMS = new LinkedHashMap<>();
    static final Set<String> NOT_JSON = Set.of("broken", "lenient", "comment", "trailing", "after");
    static final DataMapType<String, Integer> COUNTED = kind("counted"), DEEP = kind("sub/deep"), FILELESS = kind("fileless"), NOT_REGISTERED = kind("unregistered");
    /** For a data packs' registries, one with a file and one without, and for one that isn't there. */
    static final DataMapType<Object, Integer> HURTS = other("hurts", "minecraft:damage_type"), TRIMS = other("trims", "minecraft:trim_material"), NOWHERE = other("nowhere", "horizonprobe:nowhere");

    static {
        for (String name : List.of("plain", "bad_value", "unknown_id", "tags", "tags_after", "unknown_tag", "long_form", "removed", "replaced", "replace_null", "replace_text", "no_values", "values_list",
                "empty_values", "extra_key", "bad_id", "two_names", "remove_map", "remove_bad", "remove_text", "null_value", "value_null", "other_replace", "null_replace", "whole_list", "root_condition",
                "broken", "lenient", "comment", "trailing", "after", "twice")) {
            item(name, Codec.INT);
        }
        item("either", Codec.either(Count.CODEC, Codec.INT).xmap(e -> e.map(l -> "itself " + l, r -> "inside " + r), s -> Either.right(0)));
        item("record", Count.CODEC);
        item("shared", Count.CODEC);
        item("thrown", Count.CODEC);
        item("numbers", Codec.DOUBLE);
        item("named", BuiltInRegistries.ITEM.byNameCodec());
        item("named_wrong", BuiltInRegistries.ITEM.byNameCodec());
        item("tagged", TagKey.codec(Registries.ITEM));
    }

    private static <T> void item(String name, Codec<T> codec) {
        ITEMS.put(name, DataMapType.<T, Item>builder(ResourceLocation.parse("horizonprobe:" + name), Registries.ITEM, codec).build());
    }

    private static DataMapType<String, Integer> kind(String name) {
        return DataMapType.<Integer, String>builder(ResourceLocation.parse("horizonprobe:" + name), KINDS_KEY, Codec.INT).build();
    }

    private static DataMapType<Object, Integer> other(String name, String registry) {
        return DataMapType.<Integer, Object>builder(ResourceLocation.parse("horizonprobe:" + name), ResourceKey.<Object>createRegistryKey(ResourceLocation.parse(registry)), Codec.INT).build();
    }

    /** What the probe's mod does with its bus (InServer, and given()). */
    static void attach(IEventBus bus) {
        FIRST.register(bus);
        LATER.register(bus);
        SORT_ENTRIES.register(bus);
        bus.addListener(NewRegistryEvent.class, e -> {
            e.register(KINDS);
            e.register(SORTS);
        });
        bus.addListener(RegisterDataMapTypesEvent.class, e -> {
            ITEMS.values().forEach(e::register);
            e.register(COUNTED);
            e.register(DEEP);
            e.register(FILELESS);
            e.register(HURTS);
            e.register(TRIMS);
            e.register(NOWHERE);
        });
        NeoForge.EVENT_BUS.addListener(DataMapsUpdatedEvent.class, DataMapProbe::updated);
    }

    /** The events that came, by their registries' ids: NeoForge's order isn't the same from run to run. */
    static final Map<String, String> SEEN = new TreeMap<>();

    private static void updated(DataMapsUpdatedEvent e) {
        StringBuilder b = new StringBuilder().append(e.getCause());
        e.ifRegistry(KINDS_KEY, r -> b.append(" the probe's ").append(r == KINDS).append(e.getRegistry() == KINDS).append(' ').append(named(KINDS.getDataMap(COUNTED))));
        e.ifRegistry(Registries.ITEM, r -> b.append(" the items ").append(r == BuiltInRegistries.ITEM).append(' ').append(IngredientProbe.item("dirt").builtInRegistryHolder().getData(ITEMS.get("plain"))).append(' ')
                .append(Items.COAL.builtInRegistryHolder().getData(NeoForgeDataMaps.FURNACE_FUELS)));
        e.ifRegistry(SORTS_KEY, r -> b.append(" one without a type"));
        SEEN.merge(e.getRegistryKey().location().toString(), b.toString(), (x, y) -> x + "; " + y);
    }

    private static String file(String path) {
        try (InputStream in = DataMapProbe.class.getResourceAsStream("/data/horizonprobe/data_maps/" + path + ".json")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).strip().replace('\n', ' ');
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    /** The stand-ins' files and loading, as the bridge gives them; NeoForge reads its own. */
    private static void given() {
        try {
            Class<?> maps = Class.forName("net.neoforged.neoforge.registries.datamaps.HorizonDataMaps"), registries = Class.forName("net.neoforged.neoforge.registries.HorizonRegistries");
            IEventBus bus = (IEventBus) Class.forName("net.neoforged.bus.api.HorizonEventBus").getConstructor().newInstance();
            attach(bus);
            bus.post((Event) registries.getMethod("newRegistryEvent").invoke(null));
            for (Registry<String> own : List.of(KINDS, SORTS)) own.getClass().getMethod("horizonFill").invoke(own);
            bus.post((Event) maps.getMethod("event").invoke(null));
            java.lang.reflect.Method known = registries.getMethod("known", String.class, String.class);
            known.invoke(null, "tags_horizonprobe:kinds", "horizonprobe:odd=horizonprobe:kind5,horizonprobe:kind1,horizonprobe:kind3,horizonprobe:kind7");
            StringBuilder files = new StringBuilder();
            for (String name : ITEMS.keySet()) files.append("horizonprobe:item/").append(name).append('\n').append(NOT_JSON.contains(name) ? "" : file("item/" + name)).append('\n');
            for (String name : List.of("counted", "sub/deep", "unregistered")) files.append("horizonprobe:horizonprobe/kinds/").append(name).append('\n').append(file("horizonprobe/kinds/" + name)).append('\n');
            files.append("horizonprobe:damage_type/hurts\n").append(file("damage_type/hurts")).append('\n');
            known.invoke(null, "data_maps", files.toString());
            maps.getMethod("read").invoke(null);
            for (Object key : (List<?>) maps.getMethod("registries").invoke(null)) {
                maps.getMethod("fill", ResourceKey.class).invoke(null, key);
                NeoForge.EVENT_BUS.post((Event) maps.getMethod("updated", ResourceKey.class).invoke(null, key));
            }
        } catch (ClassNotFoundException e) {
            // NeoForge's own.
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static String named(Map<? extends ResourceKey<?>, ?> map) {
        Map<String, Object> named = new TreeMap<>();
        map.forEach((k, v) -> named.put(k.location().getPath(), v));
        return named.toString();
    }

    static void run() {
        given();
        types();
        registering();
        events();
        ITEMS.forEach((name, type) -> p("data map " + name, () -> named(BuiltInRegistries.ITEM.getDataMap(type))));
        p("data map of one value", () -> {
            List<Object> values = new ArrayList<>(BuiltInRegistries.ITEM.getDataMap(ITEMS.get("shared")).values());
            return values.size() + " " + values.stream().allMatch(v -> v == values.get(0));
        });
        kinds();
        whole();
    }

    private static void types() {
        ResourceLocation id = ResourceLocation.parse("horizonprobe:made");
        p("data map type", () -> COUNTED.id() + " " + COUNTED.registryKey() + " " + (COUNTED.registryKey() == KINDS_KEY) + (COUNTED.codec() == Codec.INT) + " " + COUNTED.networkCodec() + COUNTED.mandatorySync()
                + " " + COUNTED.toString().equals(COUNTED.getClass().getName() + "@" + Integer.toHexString(System.identityHashCode(COUNTED))) + COUNTED.equals(kind("counted")));
        p("data map type synced", () -> {
            DataMapType.Builder<Integer, String> b = DataMapType.builder(id, KINDS_KEY, Codec.INT);
            DataMapType<String, Integer> type = b.synced(Codec.INT, true).build();
            return (type.networkCodec() == Codec.INT) + " " + type.mandatorySync() + " " + b.synced(null, false).build().networkCodec() + " " + (b.build() == b.build())
                    + " " + t(() -> b.synced(null, true) == b) + " " + t(() -> b.build().mandatorySync());
        });
        p("data map type of nulls", () -> t(() -> DataMapType.builder(null, KINDS_KEY, Codec.INT) != null) + " " + t(() -> DataMapType.builder(null, KINDS_KEY, Codec.INT).build()) + " "
                + t(() -> DataMapType.builder(id, (ResourceKey<Registry<String>>) null, Codec.INT).build()) + " " + t(() -> DataMapType.builder(id, KINDS_KEY, null).build()));
    }

    private static void registering() {
        p("data map registered", () -> {
            Map<ResourceKey<Registry<?>>, Map<ResourceLocation, DataMapType<?, ?>>> given = new HashMap<>();
            RegisterDataMapTypesEvent e = new RegisterDataMapTypesEvent(given);
            StringBuilder b = new StringBuilder();
            for (DataMapType<?, ?> type : List.of(COUNTED, COUNTED, kind("counted"), DEEP, ITEMS.get("plain"), HURTS, NOWHERE)) b.append(t(() -> registered(e, type))).append("; ");
            b.append(t(() -> registered(e, null)).startsWith("java.lang.NullPointerException"));
            return b + " " + given.size() + " " + new TreeSet<>(given.get(COUNTED.registryKey()).keySet());
        });
        String[] packs = {"dimension_type", "worldgen/biome", "chat_type", "worldgen/configured_carver", "worldgen/configured_feature", "worldgen/placed_feature", "worldgen/structure", "worldgen/structure_set",
            "worldgen/processor_list", "worldgen/template_pool", "worldgen/noise_settings", "worldgen/noise", "worldgen/density_function", "worldgen/world_preset", "worldgen/flat_level_generator_preset",
            "trim_pattern", "trim_material", "wolf_variant", "painting_variant", "damage_type", "worldgen/multi_noise_biome_source_parameter_list", "banner_pattern", "enchantment", "enchantment_provider",
            "jukebox_song", "dimension", "item", "nothing"};
        for (String pack : packs) {
            p("data map synced for " + pack, () -> t(() -> registered(new RegisterDataMapTypesEvent(new HashMap<>()),
                    DataMapType.<Integer, Object>builder(ResourceLocation.parse("horizonprobe:synced"), ResourceKey.<Object>createRegistryKey(ResourceLocation.withDefaultNamespace(pack)), Codec.INT).synced(Codec.INT, false).build())));
        }
    }

    private static <R, T> Object registered(RegisterDataMapTypesEvent e, DataMapType<R, T> type) {
        e.register(type);
        return "registered";
    }

    private static void events() {
        p("data maps updated", () -> SEEN);
        p("data maps event", () -> {
            DataMapsUpdatedEvent e = new DataMapsUpdatedEvent(null, KINDS, DataMapsUpdatedEvent.UpdateCause.CLIENT_SYNC);
            StringBuilder b = new StringBuilder();
            e.ifRegistry(KINDS_KEY, r -> b.append(r == KINDS));
            e.ifRegistry(SORTS_KEY, r -> b.append("another's"));
            return b + " " + e.getRegistries() + " " + (e.getRegistry() == KINDS) + " " + e.getRegistryKey() + " " + e.getCause() + " " + List.of(DataMapsUpdatedEvent.UpdateCause.values());
        });
    }

    private static void kinds() {
        ResourceKey<String> three = ResourceKey.create(KINDS_KEY, ResourceLocation.parse("horizonprobe:kind3")), none = ResourceKey.create(KINDS_KEY, ResourceLocation.parse("horizonprobe:none"));
        p("data map of a mod's", () -> named(KINDS.getDataMap(COUNTED)) + " " + named(KINDS.getDataMap(DEEP)) + " " + named(KINDS.getDataMap(FILELESS)) + " " + named(KINDS.getDataMap(NOT_REGISTERED)));
        p("data map itself", () -> KINDS.getDataMap(COUNTED).getClass().getName() + " " + (KINDS.getDataMap(COUNTED) == KINDS.getDataMap(COUNTED)) + " " + ((Object) KINDS.getDataMap(null) == KINDS.getDataMap(NOT_REGISTERED))
                + " " + t(() -> KINDS.getDataMap(NOT_REGISTERED).put(three, 1)) + " " + (BuiltInRegistries.ITEM.getDataMap(ITEMS.get("broken")) instanceof IdentityHashMap) + " " + (KINDS.getDataMap(FILELESS) instanceof IdentityHashMap));
        p("data of a key", () -> KINDS.getData(COUNTED, three) + " " + KINDS.getData(COUNTED, none) + " " + KINDS.getData(COUNTED, null) + " " + KINDS.getData(null, three) + " " + KINDS.getData(NOT_REGISTERED, three));
        p("data of a holder", () -> KINDS.getHolder(three).get().getData(COUNTED) + " " + KINDS.wrapAsHolder(KINDS.byId(4)).getData(COUNTED) + " " + DeferredHolder.<String, String>create(three).getData(COUNTED) + " "
                + DeferredHolder.<String, String>create(none).getData(COUNTED) + " " + Holder.direct("Kind 3").getData(COUNTED) + " " + KINDS.getHolder(three).get().getData(null) + " "
                + DeferredHolder.<String, String>create(three).getData(null) + " " + KINDS.getHolder(three).get().getData(NOT_REGISTERED));
        p("data map of fuels", () -> {
            Map<ResourceKey<Item>, FurnaceFuel> fuels = BuiltInRegistries.ITEM.getDataMap(NeoForgeDataMaps.FURNACE_FUELS);
            return fuels.getClass().getName() + " " + fuels.get(Items.COAL.builtInRegistryHolder().key()) + " " + fuels.get(Items.DIAMOND.builtInRegistryHolder().key()) + " "
                    + BuiltInRegistries.ITEM.getData(NeoForgeDataMaps.FURNACE_FUELS, Items.STICK.builtInRegistryHolder().key());
        });
    }

    /** Observed: a registry of a mod's own, whole. */
    private static void whole() {
        for (Registry<String> r : List.of(KINDS, SORTS)) {
            String of = r.key().location().getPath() + " ";
            p(of + "values", () -> r.stream().toList() + " " + r.size());
            p(of + "iterated", () -> {
                List<String> all = new ArrayList<>();
                for (String s : r) all.add(s);
                Iterator<String> i = r.iterator();
                return all + " " + i.hasNext() + i.next();
            });
            p(of + "holders", () -> r.holders().map(h -> h.key().location().getPath() + "=" + h.value()).toList() + " " + r.holders().allMatch(h -> h == r.getHolder(h.key()).get()));
            p(of + "ids", () -> r.keySet() + " " + t(() -> r.keySet().add(ResourceLocation.parse("a:b"))) + " " + r.keySet().contains(ResourceLocation.parse("horizonprobe:one")));
            p(of + "entries", () -> {
                Map<String, String> entries = new TreeMap<>();
                for (Map.Entry<ResourceKey<String>, String> e : r.entrySet()) entries.put(e.getKey().location().getPath(), e.getValue() + (e.toString().equals(e.getKey() + "=" + e.getValue()) ? "" : "?"));
                return entries + " " + r.entrySet().size() + " " + t(() -> r.entrySet().iterator().next().setValue("x")) + " " + t(() -> r.entrySet().add(Map.entry(ResourceKey.create(r.key(), ResourceLocation.parse("a:b")), "x")));
            });
            p(of + "numbers", () -> r.stream().map(r::getId).toList() + " " + Stream.of(0, 1, 2, 5, 99, -1).map(i -> t(() -> r.byId(i))).toList() + " " + r.getId("None") + " " + t(() -> r.getId((String) null)));
        }
    }

    private static String t(java.util.function.Supplier<Object> call) {
        try {
            return String.valueOf(call.get());
        } catch (RuntimeException e) {
            return e.getClass().getName() + ": " + e.getMessage();
        }
    }

    static void p(String key, java.util.function.Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
