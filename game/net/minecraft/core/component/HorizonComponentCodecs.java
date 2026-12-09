package net.minecraft.core.component;

import java.util.Map;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

/**
 * Not the game's: a stack's changed components to and from NBT, as a server writes and reads them (DataComponentPatch's
 * codec, observed, `standins --horizon-src`): each value by its type's codec, through the ops a stack is saved with
 * (RegistryOps over NbtOps). The game's types whose codec is a number's (max stack size, max damage, damage and repair
 * cost) by their range; a mod's own types by the codecs it gave them, which run here (game/README.md, "Codecs"). Any
 * other type of the game's isn't modelled: writing or reading it says so.
 *
 * <p>Observed: written in the patch's order, a type taken out as "!" its id with an empty compound; an error of any value
 * stops the whole (its messages joined); read entry by entry, what can't be read left out (an unknown or transient type,
 * a value its codec refuses, a removal that isn't a compound, a compound that isn't one), a value's partial one taken.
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
        com.mojang.serialization.DynamicOps<Tag> ops = ops(registries);
        com.mojang.serialization.RecordBuilder<Tag> map = ops.mapBuilder();
        for (Map.Entry<DataComponentType<?>, Optional<?>> e : patch.entrySet()) {
            DataComponentType<?> type = e.getKey();
            if (type.isTransient()) continue;
            net.minecraft.resources.ResourceLocation id = DataComponentType.horizonId(type);
            if (id == null) throw new IllegalStateException("Unregistered component: " + type);
            if (e.getValue().isEmpty()) {
                map.add(com.mojang.serialization.DataResult.success(ops.createString("!" + id)),
                        com.mojang.serialization.Codec.EMPTY.codec().encodeStart(ops, com.mojang.datafixers.util.Unit.INSTANCE));
                continue;
            }
            map.add(com.mojang.serialization.DataResult.success(ops.createString(id.toString())), valueCodec(type, id).encodeStart(ops, e.getValue().get()));
        }
        return map.build(ops.empty()).getOrThrow();
    }

    /** The patch a compound says, what can't be read of it left out (see the class's text). */
    public static DataComponentPatch decode(Tag tag, net.minecraft.core.HolderLookup.Provider registries) {
        if (!(tag instanceof CompoundTag c)) return DataComponentPatch.EMPTY;
        com.mojang.serialization.DynamicOps<Tag> ops = ops(registries);
        it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap<DataComponentType<?>, Optional<?>> map = new it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap<>();
        for (String key : c.getAllKeys()) {
            boolean removed = key.startsWith("!");
            net.minecraft.resources.ResourceLocation id = net.minecraft.resources.ResourceLocation.tryParse(removed ? key.substring(1) : key);
            if (id == null) continue;
            DataComponentType<?> type = byId(id);
            if (type == null || type.isTransient()) continue;
            Tag value = c.get(key);
            if (removed) {
                if (com.mojang.serialization.Codec.EMPTY.codec().parse(ops, value).result().isPresent()) map.put(type, Optional.empty());
                continue;
            }
            Optional<Object> read = valueCodec(type, id).parse(ops, value).resultOrPartial();
            if (read.isPresent()) map.put(type, Optional.of(read.get()));
        }
        return map.isEmpty() ? DataComponentPatch.EMPTY : new DataComponentPatch(map);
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
