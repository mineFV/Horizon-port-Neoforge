package net.minecraft.core.component;

import java.util.Map;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

/**
 * Not the game's: DataComponentPatch.CODEC, a stack's changed components, and the same to and from NBT as a server writes
 * and reads them (observed, `standins --horizon-src`: ComponentProbe through a stack, StackCodecProbe through the codec):
 * each value by its type's codec, a stack's through the ops it is saved with (RegistryOps over NbtOps). The game's types
 * whose codec is a number's (max stack size, max damage, damage and repair cost) by their range; a mod's own types by
 * the codecs it gave them, which run here (game/README.md, "Codecs"). Any other type of the game's isn't modelled:
 * writing or reading it says so.
 *
 * <p>Observed: a dispatched map (DataFixerUpper's), written in the patch's order, a transient type left out, a type taken
 * out as "!" its id with an empty map; an error of any value stops the whole (its messages joined). Read entry by entry,
 * what can't be read left out and named (an unknown or transient type, a value its codec refuses, a removal that isn't
 * a map), a value's partial one taken; a key and its removal both there, the later one in the map's order kept.
 */
public final class HorizonComponentCodecs {
    private HorizonComponentCodecs() {}

    /** The range each number's type takes (its codec's), or null for a type whose codec isn't a number's. */
    private static int[] range(DataComponentType<?> type) {
        if (type == DataComponents.MAX_STACK_SIZE) return new int[] {1, 99};
        if (type == DataComponents.MAX_DAMAGE) return new int[] {1, Integer.MAX_VALUE};
        if (type == DataComponents.DAMAGE || type == DataComponents.REPAIR_COST) return new int[] {0, Integer.MAX_VALUE};
        return null;
    }

    private static String rangeMessage(int[] r, int value) {
        if (r[1] == Integer.MAX_VALUE) return (r[0] == 1 ? "Value must be positive: " : "Value must be non-negative: ") + value;
        return "Value must be within range [" + r[0] + ";" + r[1] + "]: " + value;
    }

    /** The codec of a type's values: a number's range for the game's number types; else the type's own, when it runs. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static com.mojang.serialization.Codec<Object> valueCodec(DataComponentType<?> type, net.minecraft.resources.ResourceLocation id) {
        int[] r = range(type);
        if (r != null) {
            com.mojang.serialization.Codec<Integer> ranged = com.mojang.serialization.Codec.INT.validate(v -> v >= r[0] && v <= r[1]
                    ? com.mojang.serialization.DataResult.success(v) : com.mojang.serialization.DataResult.error(() -> rangeMessage(r, v)));
            return (com.mojang.serialization.Codec) ranged;
        }
        com.mojang.serialization.Codec<?> codec = type.codec();
        if (codec == null || codec instanceof HorizonCodec<?>) throw new IllegalStateException("the codec of " + id + " isn't modelled (horizon-port-neoforge)");
        return (com.mojang.serialization.Codec) codec;
    }

    /**
     * The ops a stack's components are written and read with: RegistryOps over NbtOps, as a stack is saved (null
     * registries throw, as the game's createSerializationContext on them does). Its record builder is DataFixerUpper's
     * own: several errors' messages come in the patch's order (NbtOps' own builder would give them last first).
     */
    private static com.mojang.serialization.DynamicOps<Tag> ops(net.minecraft.core.HolderLookup.Provider registries) {
        return registries.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE);
    }

    /** The patch's compound; what can't be written throws, as the game's getOrThrow does (an IllegalStateException). */
    public static Tag encode(DataComponentPatch patch, net.minecraft.core.HolderLookup.Provider registries) {
        return DataComponentPatch.CODEC.encodeStart(ops(registries), patch).getOrThrow();
    }

    /** The patch a compound says, what can't be read of it left out (see the class's text); none from what isn't a map. */
    public static DataComponentPatch decode(Tag tag, net.minecraft.core.HolderLookup.Provider registries) {
        return DataComponentPatch.CODEC.parse(ops(registries), tag).resultOrPartial().orElse(DataComponentPatch.EMPTY);
    }

    /** A patch's key: a type, set or taken out ("!" before its id). */
    private record PatchKey(DataComponentType<?> type, boolean removed) {}

    private static final com.mojang.serialization.Codec<PatchKey> PATCH_KEY = com.mojang.serialization.Codec.STRING.flatXmap(HorizonComponentCodecs::readKey, HorizonComponentCodecs::writeKey);

    /** Observed: the id after an optional "!"; one that isn't an id is named null. */
    private static com.mojang.serialization.DataResult<PatchKey> readKey(String key) {
        boolean removed = key.startsWith("!");
        net.minecraft.resources.ResourceLocation id = net.minecraft.resources.ResourceLocation.tryParse(removed ? key.substring(1) : key);
        DataComponentType<?> type = id == null ? null : byId(id);
        if (type == null) return com.mojang.serialization.DataResult.error(() -> "No component with type: '" + id + "'");
        if (type.isTransient()) return com.mojang.serialization.DataResult.error(() -> "'" + id + "' is not a persistent component");
        return com.mojang.serialization.DataResult.success(new PatchKey(type, removed));
    }

    private static com.mojang.serialization.DataResult<String> writeKey(PatchKey key) {
        net.minecraft.resources.ResourceLocation id = DataComponentType.horizonId(key.type());
        if (id == null) throw new IllegalStateException("Unregistered component: " + key.type());
        return com.mojang.serialization.DataResult.success(key.removed() ? "!" + id : id.toString());
    }

    private static com.mojang.serialization.Codec<?> patchValue(PatchKey key) {
        if (key.removed()) return com.mojang.serialization.Codec.EMPTY.codec();
        return valueCodec(key.type(), DataComponentType.horizonId(key.type()));
    }

    /** DataComponentPatch.CODEC (see the class's text). */
    static com.mojang.serialization.Codec<DataComponentPatch> patchCodec() {
        return com.mojang.serialization.Codec.<PatchKey, Object>dispatchedMap(PATCH_KEY, HorizonComponentCodecs::patchValue)
                .xmap(HorizonComponentCodecs::toPatch, HorizonComponentCodecs::fromPatch);
    }

    /** Observed (RegistryCodecProbe): a type by its id in the game's registry of them, one that isn't saved refused. */
    private static final com.mojang.serialization.Codec<DataComponentType<?>> PERSISTENT_TYPE = com.mojang.serialization.Codec
            .<DataComponentType<?>>lazyInitialized(() -> net.minecraft.core.registries.BuiltInRegistries.DATA_COMPONENT_TYPE.byNameCodec())
            .validate(type -> type.isTransient() ? com.mojang.serialization.DataResult.error(() -> "Encountered transient component " + type) : com.mojang.serialization.DataResult.success(type));

    /** Observed (RegistryCodecProbe): the values of several types by their ids, a dispatched map (DataFixerUpper's). */
    static com.mojang.serialization.Codec<Map<DataComponentType<?>, Object>> valueMapCodec() {
        return com.mojang.serialization.Codec.dispatchedMap(PERSISTENT_TYPE, type -> valueCodec(type, DataComponentType.horizonId(type)));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static DataComponentPredicate toPredicate(Map<DataComponentType<?>, Object> values) {
        java.util.List<TypedDataComponent<?>> listed = new java.util.ArrayList<>();
        for (Map.Entry<DataComponentType<?>, Object> e : values.entrySet()) listed.add(new TypedDataComponent(e.getKey(), e.getValue()));
        return new DataComponentPredicate(java.util.List.copyOf(listed));
    }

    private static DataComponentPatch toPatch(Map<PatchKey, Object> read) {
        if (read.isEmpty()) return DataComponentPatch.EMPTY;
        it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap<DataComponentType<?>, Optional<?>> map = new it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap<>();
        for (Map.Entry<PatchKey, Object> e : read.entrySet()) map.put(e.getKey().type(), e.getKey().removed() ? Optional.empty() : Optional.of(e.getValue()));
        return new DataComponentPatch(map);
    }

    private static Map<PatchKey, Object> fromPatch(DataComponentPatch patch) {
        Map<PatchKey, Object> out = new java.util.LinkedHashMap<>();
        for (Map.Entry<DataComponentType<?>, Optional<?>> e : patch.entrySet()) {
            if (e.getKey().isTransient()) continue;
            out.put(new PatchKey(e.getKey(), e.getValue().isEmpty()), e.getValue().isPresent() ? e.getValue().get() : com.mojang.datafixers.util.Unit.INSTANCE);
        }
        return out;
    }

    /**
     * A block entity's held components as it saves them (its components' codec, observed): {components: {...}}, each by
     * its type's codec in the map's order; null when it holds none, or when one of them can't be written (the game
     * then warns, and saves the rest of the block entity without them).
     */
    public static CompoundTag encodeMap(DataComponentMap components, net.minecraft.core.HolderLookup.Provider registries) {
        if (components.isEmpty()) return null;
        com.mojang.serialization.DynamicOps<Tag> ops = ops(registries);
        com.mojang.serialization.RecordBuilder<Tag> map = ops.mapBuilder();
        for (DataComponentType<?> type : components.keySet()) {
            if (type.isTransient()) continue;
            net.minecraft.resources.ResourceLocation id = DataComponentType.horizonId(type);
            if (id == null) throw new IllegalStateException("Unregistered component: " + type);
            map.add(com.mojang.serialization.DataResult.success(ops.createString(id.toString())), valueCodec(type, id).encodeStart(ops, components.get(type)));
        }
        Optional<Tag> made = map.build(ops.empty()).resultOrPartial();
        if (made.isEmpty()) return null;
        CompoundTag out = new CompoundTag();
        out.put("components", made.get());
        return out;
    }

    /**
     * A block entity's components as it reads them from what it saved (observed): none without a "components" entry,
     * nor when it isn't a compound; else each entry by its type's codec, what can't be read left out.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static DataComponentMap decodeMap(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        if (!(tag.get("components") instanceof CompoundTag c)) return DataComponentMap.EMPTY;
        com.mojang.serialization.DynamicOps<Tag> ops = ops(registries);
        DataComponentMap.Builder b = DataComponentMap.builder();
        for (String key : c.getAllKeys()) {
            net.minecraft.resources.ResourceLocation id = net.minecraft.resources.ResourceLocation.tryParse(key);
            if (id == null) continue;
            DataComponentType<?> type = byId(id);
            if (type == null || type.isTransient()) continue;
            Optional<Object> read = valueCodec(type, id).parse(ops, c.get(key)).resultOrPartial();
            if (read.isPresent()) b.set((DataComponentType) type, read.get());
        }
        return b.build();
    }

    /** The component type of an id: the game's modelled one, the mod's own; null when the game has none; the game's others say they aren't modelled. */
    public static DataComponentType<?> type(net.minecraft.resources.ResourceLocation id) {
        return byId(id);
    }

    private static DataComponentType<?> byId(net.minecraft.resources.ResourceLocation id) {
        DataComponentType<?>[] game = {DataComponents.MAX_STACK_SIZE, DataComponents.MAX_DAMAGE, DataComponents.DAMAGE, DataComponents.LORE,
            DataComponents.ENCHANTMENTS, DataComponents.REPAIR_COST, DataComponents.ATTRIBUTE_MODIFIERS, DataComponents.RARITY, DataComponents.TOOL};
        for (DataComponentType<?> t : game) if (id.equals(DataComponentType.horizonId(t))) return t;
        Object own = net.neoforged.neoforge.registries.HorizonRegistries.get(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DATA_COMPONENT_TYPE, id));
        if (own instanceof DataComponentType<?> t) return t;
        if (net.neoforged.neoforge.registries.HorizonRegistries.knownComponent(id.toString())) throw new IllegalStateException("the game's component " + id + " isn't modelled (horizon-port-neoforge)");
        return null;
    }
}
