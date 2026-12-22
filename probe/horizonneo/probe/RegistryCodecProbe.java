package horizonneo.probe;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPredicate;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * What a recipe's file is read with below the ingredients: a registry's codecs of its values and holders, a value
 * outside it, its tags' sets and those listed, their codec through RegistryOps and without, tags' keys', the registries
 * a server gives and their lookups, and component predicates. As GameProbe observes the rest; in a server only.
 */
final class RegistryCodecProbe {
    private RegistryCodecProbe() {}

    static DynamicOps<JsonElement> json() {
        return GameProbe.registries().createSerializationContext(JsonOps.INSTANCE);
    }

    static Item item(String id) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
    }

    static TagKey<Item> tag(String id) {
        return TagKey.create(Registries.ITEM, ResourceLocation.parse(id));
    }

    static <T> ResourceKey<T> key(ResourceKey<? extends Registry<T>> registry, String id) {
        return ResourceKey.create(registry, ResourceLocation.parse(id));
    }

    static void run() {
        DynamicOps<JsonElement> json = json();
        DataComponentType<Integer> unregistered = DataComponentType.<Integer>builder().persistent(Codec.INT).build();
        registry(json, "item", BuiltInRegistries.ITEM, Items.STONE, null, "minecraft:stone", "stone", "nope:x", "minecraft:air", "horizonprobe:plain", "Bad Id!");
        registry(json, "fluid", BuiltInRegistries.FLUID, Fluids.WATER, null, "minecraft:water", "nope:x", "minecraft:empty");
        registry(json, "block", BuiltInRegistries.BLOCK, BuiltInRegistries.BLOCK.get(ResourceLocation.parse("minecraft:stone")), null, "minecraft:stone", "nope:x");
        registry(json, "recipe type", BuiltInRegistries.RECIPE_TYPE, RecipeType.SMELTING, new Kind(), "minecraft:smelting", "smelting", "nope:x");
        registry(json, "component type", BuiltInRegistries.DATA_COMPONENT_TYPE, DataComponents.DAMAGE, unregistered, "minecraft:damage", "nope:x");
        registry(json, "ingredient type", NeoForgeRegistries.INGREDIENT_TYPES, NeoForgeRegistries.INGREDIENT_TYPES.get(ResourceLocation.parse("neoforge:compound")), ingredientType(), "neoforge:compound", "nope:x");
        sets();
        lists(json);
        keys(json);
        lookups();
        predicates(json);
    }

    /** A recipe type of the probe's, in no registry. */
    @SuppressWarnings("rawtypes")
    private static final class Kind implements RecipeType {
        @Override
        public String toString() {
            return "a:b";
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static IngredientType<?> ingredientType() {
        return new IngredientType<>((MapCodec) MapCodec.unit("x"));
    }

    /** A text with each ingredient's type (its codecs whole, asked elsewhere) cut to its name. */
    static String cut(String text) {
        StringBuilder b = new StringBuilder();
        int from = 0;
        for (int at; (at = text.indexOf("IngredientType[", from)) >= 0; ) {
            int end = at + "IngredientType[".length();
            for (int open = 1; open > 0; end++) open += text.charAt(end) == '[' ? 1 : text.charAt(end) == ']' ? -1 : 0;
            b.append(text, from, at).append("IngredientType[..]");
            from = end;
        }
        return b.append(text, from, text.length()).toString();
    }

    static String shown(com.mojang.serialization.DataResult<?> r) {
        return cut(ExtraCodecProbe.shown(r));
    }

    static String text(Object o) {
        return cut(ExtraCodecProbe.masked(o));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static void registry(DynamicOps<JsonElement> ops, String name, Registry reg, Object known, Object unknown, String... ids) {
        String k = "registry codec " + name;
        Codec values = reg.byNameCodec(), holders = reg.holderByNameCodec();
        p(k, () -> text(values) + " | " + text(holders) + " | " + (reg.byNameCodec() == values) + (reg.holderByNameCodec() == holders));
        for (String id : ids) {
            p(k + " value " + id, () -> shown(values.parse(ops, new JsonPrimitive(id))));
            p(k + " holder " + id, () -> shown(holders.parse(ops, new JsonPrimitive(id))));
        }
        p(k + " value 3", () -> shown(values.parse(ops, new JsonPrimitive(3))));
        p(k + " write known", () -> shown(values.encodeStart(ops, known)));
        p(k + " write known holder", () -> shown(holders.encodeStart(ops, reg.wrapAsHolder(known))));
        p(k + " write unknown", () -> shown(values.encodeStart(ops, unknown)));
        p(k + " write unknown holder", () -> shown(holders.encodeStart(ops, Holder.direct(unknown))));
        p(k + " wrap unknown", () -> text(reg.wrapAsHolder(unknown)) + " " + reg.wrapAsHolder(unknown).kind() + " " + reg.wrapAsHolder(unknown).getClass().getName());
    }

    /** The probe's own tag (TagProbe), and one no pack has, made here (the stand-ins know the game's own tags in part only, outside a world). */
    static final TagKey<Item> WOODS = tag("horizonprobe:woods"), NOPE = tag("horizonprobe:made");

    static void sets() {
        Holder<Item> stone = Items.STONE.builtInRegistryHolder(), dirt = item("minecraft:dirt").builtInRegistryHolder(), oak = item("minecraft:oak_log").builtInRegistryHolder(), direct = Holder.direct(Items.STONE);
        DeferredHolder<Item, Item> deferred = DeferredHolder.create(Registries.ITEM, ResourceLocation.parse("minecraft:oak_log")), nowhere = DeferredHolder.create(Registries.ITEM, ResourceLocation.parse("nope:x"));
        List<Holder<Item>> asked = java.util.Arrays.asList(stone, dirt, oak, direct, deferred, nowhere);
        p("holder direct", () -> direct + " " + direct.kind() + " " + direct.isBound() + " " + direct.unwrapKey() + " " + direct.value() + " " + direct.is(stone) + " " + stone.is(direct) + " " + direct.is(ResourceLocation.parse("minecraft:stone"))
                + " " + direct.is(WOODS) + " " + direct.tags().count() + " " + direct.equals(Holder.direct(Items.STONE)) + " " + direct.equals(stone) + " " + stone.equals(direct) + " " + direct.getRegisteredName());
        p("holder deferred equal", () -> deferred.equals(oak) + " " + oak.equals(deferred) + " " + deferred.equals(stone) + " " + deferred.equals(Holder.direct(item("minecraft:oak_log"))) + " " + nowhere.equals(deferred)
                + " " + deferred.equals(DeferredHolder.create(Registries.ITEM, ResourceLocation.parse("minecraft:oak_log"))) + " " + deferred.equals(null) + " " + deferred.equals("x"));
        set("tag", BuiltInRegistries.ITEM.getTag(WOODS).get(), asked);
        p("holder set no tag", () -> BuiltInRegistries.ITEM.getTag(NOPE) + " " + BuiltInRegistries.ITEM.getTagOrEmpty(NOPE) + " " + BuiltInRegistries.ITEM.getTagOrEmpty(NOPE).iterator().hasNext());
        set("tag made", BuiltInRegistries.ITEM.getOrCreateTag(NOPE), asked);
        p("holder set tag made then", () -> BuiltInRegistries.ITEM.getTag(NOPE) + " " + (BuiltInRegistries.ITEM.getOrCreateTag(NOPE) == BuiltInRegistries.ITEM.getOrCreateTag(NOPE))
                + " " + (BuiltInRegistries.ITEM.getTag(WOODS).get() == BuiltInRegistries.ITEM.getOrCreateTag(WOODS)) + " " + (BuiltInRegistries.ITEM.getTagOrEmpty(WOODS) == BuiltInRegistries.ITEM.getOrCreateTag(WOODS)));
        set("direct", HolderSet.direct(stone, dirt), asked);
        set("direct one", HolderSet.direct(oak), asked);
        set("direct twice", HolderSet.direct(stone, stone), asked);
        set("direct none", HolderSet.direct(), asked);
        set("direct list", HolderSet.direct(List.of(stone, dirt)), asked);
        set("direct holder", HolderSet.direct(direct), asked);
        p("holder sets equal", () -> HolderSet.direct(stone, dirt).equals(HolderSet.direct(stone, dirt)) + " " + HolderSet.direct(stone, dirt).equals(HolderSet.direct(dirt, stone)) + " " + HolderSet.direct(stone).equals(null)
                + " " + (HolderSet.direct(stone, dirt).hashCode() == List.of(stone, dirt).hashCode()) + " " + HolderSet.direct(stone, dirt).equals((Object) List.of(stone, dirt))
                + " " + BuiltInRegistries.ITEM.getTag(WOODS).get().equals(HolderSet.direct(BuiltInRegistries.ITEM.getTag(WOODS).get().stream().toList()))
                + " " + HolderSet.direct(BuiltInRegistries.ITEM.getTag(WOODS).get().stream().toList()).equals(BuiltInRegistries.ITEM.getTag(WOODS).get()));
        p("holder set direct changed", () -> {
            List<Holder<Item>> list = new ArrayList<>(List.of(stone));
            HolderSet<Item> set = HolderSet.direct(list);
            list.add(dirt);
            return set.size();
        });
    }

    static void set(String name, HolderSet<Item> set, List<Holder<Item>> asked) {
        String k = "holder set " + name;
        p(k, () -> set.getClass().getName() + " size " + set.size() + " key " + set.unwrapKey() + " unwrap " + text(set.unwrap()) + " text " + text(set));
        p(k + " stream", () -> text(set.stream().toList()));
        p(k + " iterator", () -> {
            List<Object> all = new ArrayList<>();
            Iterator<Holder<Item>> i = set.iterator();
            while (i.hasNext()) all.add(i.next());
            return all.size();
        });
        p(k + " remove", () -> {
            Iterator<Holder<Item>> i = set.iterator();
            i.next();
            i.remove();
            return "removed";
        });
        for (int n : new int[] {0, 1, 100, -1}) p(k + " get " + n, () -> text(set.get(n)));
        p(k + " contains", () -> {
            StringBuilder b = new StringBuilder();
            for (Holder<Item> h : asked) b.append(set.contains(h) ? 1 : 0);
            return b;
        });
        p(k + " hash", () -> (set.hashCode() == set.stream().toList().hashCode()) + " " + set.equals(set));
        p(k + " spliterator", () -> set.spliterator().characteristics() + " " + set.spliterator().getExactSizeIfKnown());
    }

    static void lists(DynamicOps<JsonElement> json) {
        Holder<Item> stone = Items.STONE.builtInRegistryHolder(), dirt = item("minecraft:dirt").builtInRegistryHolder();
        Map<String, Codec<HolderSet<Item>>> codecs = new LinkedHashMap<>();
        codecs.put("list", RegistryCodecs.homogeneousList(Registries.ITEM));
        codecs.put("only list", RegistryCodecs.homogeneousList(Registries.ITEM, true));
        codecs.forEach((name, codec) -> {
            String k = "holder set codec " + name;
            p(k, () -> text(codec));
            for (String t : List.of("\"minecraft:stone\"", "\"stone\"", "\"nope:x\"", "[]", "[\"minecraft:stone\"]", "[\"minecraft:stone\",\"minecraft:dirt\"]", "[\"minecraft:stone\",\"nope:x\"]", "[\"minecraft:stone\",\"minecraft:stone\"]",
                    "\"#horizonprobe:woods\"", "\"#horizonprobe:none\"", "\"#Bad Id\"", "3", "{}", "[3]", "[\"#horizonprobe:woods\"]", "\"minecraft:air\"")) {
                p(k + " " + t, () -> shown(codec.parse(json, JsonParser.parseString(t))));
                p(k + " plain ops " + t, () -> shown(codec.parse(JsonOps.INSTANCE, JsonParser.parseString(t))));
            }
            for (HolderSet<Item> s : List.<HolderSet<Item>>of(HolderSet.direct(stone), HolderSet.direct(stone, dirt), HolderSet.direct(), BuiltInRegistries.ITEM.getTag(WOODS).get(), BuiltInRegistries.ITEM.getOrCreateTag(NOPE), HolderSet.direct(Holder.direct(Items.STONE)))) {
                p(k + " write " + text(s), () -> shown(codec.encodeStart(json, s)));
                p(k + " write plain ops " + text(s), () -> shown(codec.encodeStart(JsonOps.INSTANCE, s)));
            }
        });
    }

    static void keys(DynamicOps<JsonElement> json) {
        Map<String, Codec<TagKey<Item>>> codecs = new LinkedHashMap<>();
        codecs.put("codec", TagKey.codec(Registries.ITEM));
        codecs.put("hashed codec", TagKey.hashedCodec(Registries.ITEM));
        codecs.forEach((name, codec) -> {
            String k = "tag key " + name;
            p(k, () -> text(codec));
            for (String t : List.of("\"minecraft:x\"", "\"x\"", "\"#minecraft:x\"", "\"#x\"", "\"#Bad Id\"", "\"Bad Id\"", "\"#\"", "\"\"", "3")) {
                p(k + " " + t, () -> shown(codec.parse(json, JsonParser.parseString(t))) + " " + (codec.parse(json, JsonParser.parseString(t)).result().orElse(null) == tag("minecraft:x")));
            }
            p(k + " write", () -> shown(codec.encodeStart(json, WOODS)));
        });
        Codec<ResourceKey<Item>> keys = ResourceKey.codec(Registries.ITEM);
        p("resource key codec", () -> text(keys));
        for (String t : List.of("\"minecraft:stone\"", "\"nope:x\"", "\"Bad Id\"", "3")) p("resource key codec " + t, () -> shown(keys.parse(json, JsonParser.parseString(t))) + " " + (keys.parse(json, JsonParser.parseString(t)).result().orElse(null) == key(Registries.ITEM, "minecraft:stone")));
        p("resource key codec write", () -> shown(keys.encodeStart(json, key(Registries.ITEM, "a:b"))));
        p("resource key registry", () -> key(Registries.ITEM, "a:b").registryKey() + " " + (key(Registries.ITEM, "a:b").registryKey() == Registries.ITEM));
    }

    static void lookups() {
        RegistryAccess access = (RegistryAccess) GameProbe.registries();
        HolderLookup.RegistryLookup<Item> items = access.lookupOrThrow(Registries.ITEM);
        Holder<Item> stone = Items.STONE.builtInRegistryHolder();
        p("lookup", () -> (items == access.lookupOrThrow(Registries.ITEM)) + " " + (items == BuiltInRegistries.ITEM.asLookup()) + " " + items.key() + " " + (items == access.lookup(Registries.ITEM).get()));
        p("lookup get", () -> items.get(key(Registries.ITEM, "minecraft:stone")) + " " + items.get(key(Registries.ITEM, "nope:x")) + " " + (items.getOrThrow(key(Registries.ITEM, "minecraft:stone")) == stone) + " " + items.get(key(Registries.ITEM, "horizonprobe:plain")));
        p("lookup none", () -> items.getOrThrow(key(Registries.ITEM, "nope:x")));
        p("lookup tag", () -> (items.get(WOODS).get() == BuiltInRegistries.ITEM.getTag(WOODS).get()) + " " + items.get(tag("horizonprobe:none")) + " " + items.get(NOPE) + " " + (items.getOrThrow(WOODS) == items.get(WOODS).get()));
        p("lookup no tag", () -> items.getOrThrow(tag("horizonprobe:none")));
        p("registry access", () -> (access.registryOrThrow(Registries.ITEM) == BuiltInRegistries.ITEM) + " " + (access.registry(Registries.FLUID).get() == BuiltInRegistries.FLUID) + " " + (access.registryOrThrow(NeoForgeRegistries.Keys.INGREDIENT_TYPES) == NeoForgeRegistries.INGREDIENT_TYPES));
        p("registry access holder", () -> access.holder(key(Registries.ITEM, "minecraft:stone")) + " " + access.holder(key(Registries.ITEM, "nope:x")) + " " + (access.holderOrThrow(key(Registries.ITEM, "minecraft:stone")) == stone));
        p("registry access holder none", () -> access.holderOrThrow(key(Registries.ITEM, "nope:x")));
    }

    static void predicates(DynamicOps<JsonElement> json) {
        ItemStack plain = new ItemStack(Items.STONE), seven = new ItemStack(Items.STONE), named = new ItemStack(Items.STONE);
        seven.set(DataComponents.MAX_STACK_SIZE, 7);
        named.set(DataComponents.MAX_STACK_SIZE, 7);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("x"));
        DataComponentPredicate empty = DataComponentPredicate.EMPTY, max = DataComponentPredicate.builder().expect(DataComponents.MAX_STACK_SIZE, 7).build();
        Map<String, DataComponentPredicate> all = new LinkedHashMap<>();
        all.put("empty", empty);
        all.put("max", max);
        all.put("two", DataComponentPredicate.builder().expect(DataComponents.MAX_STACK_SIZE, 7).expect(DataComponents.CUSTOM_NAME, Component.literal("x")).build());
        all.put("one of a map", DataComponentPredicate.allOf(DataComponentMap.builder().set(DataComponents.MAX_STACK_SIZE, 7).build()));
        all.put("built empty", DataComponentPredicate.builder().build());
        all.put("all of none", DataComponentPredicate.allOf(DataComponentMap.EMPTY));
        all.forEach((name, d) -> {
            p("component predicate " + name, () -> d + " always " + d.alwaysMatches() + " patch " + d.asPatch() + " tests " + d.test(plain) + d.test(seven) + d.test(named) + d.test(ItemStack.EMPTY) + d.test(DataComponentMap.EMPTY)
                    + " EMPTY " + (d == empty) + " " + d.equals(empty) + d.equals(max) + d.equals(null) + " hash " + (d.hashCode() == empty.hashCode()) + (d.hashCode() == max.hashCode()));
            if (!name.equals("two")) p("component predicate write " + name, () -> shown(DataComponentPredicate.CODEC.encodeStart(json, d)));
        });
        p("component predicate all of a stack's", () -> {
            DataComponentPredicate stone = DataComponentPredicate.allOf(plain.getComponents());
            return stone.test(plain) + " " + stone.test(seven) + " " + stone.test(new ItemStack(item("minecraft:dirt"))) + " " + stone.test(ItemStack.EMPTY) + " " + stone.alwaysMatches();
        });
        p("component predicate codec", () -> text(DataComponentPredicate.CODEC));
        for (String t : List.of("{}", "{\"minecraft:max_stack_size\":7}", "{\"minecraft:max_stack_size\":700}", "{\"nope:x\":7}", "{\"!minecraft:max_stack_size\":{}}", "{\"max_stack_size\":7}", "3", "[]", "null",
                "{\"minecraft:max_stack_size\":7,\"minecraft:damage\":\"x\"}", "{\"horizonprobe:level\":4}", "{\"horizonprobe:level\":40}", "{\"horizonprobe:unsaved\":4}")) {
            p("component predicate read " + t, () -> shown(DataComponentPredicate.CODEC.parse(json, JsonParser.parseString(t))));
        }
        p("component predicate twice", () -> DataComponentPredicate.builder().expect(DataComponents.MAX_STACK_SIZE, 7).expect(DataComponents.MAX_STACK_SIZE, 8).build());
    }

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
