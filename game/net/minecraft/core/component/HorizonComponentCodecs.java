package net.minecraft.core.component;

import java.util.Map;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

/**
 * Not the game's: DataComponentPatch.CODEC, a stack's changed components, and the same to and from NBT as a server writes
 * and reads them (observed, `standins --horizon-src`: ComponentProbe through a stack, StackCodecProbe through the codec):
 * each value by its type's codec, a stack's through the ops it is saved with (RegistryOps over NbtOps). The game's types
 * whose codec is a number's (max stack size, max damage, damage and repair cost) by their range, a name, a lore's lines
 * and a rarity by theirs; a mod's own types by the codecs it gave them, which run here (game/README.md, "Codecs"). Any
 * other type of the game's isn't read: its data are kept and written back as they are (HorizonCarried).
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
        com.mojang.serialization.Codec<?> codec = game(type);
        if (codec == null) codec = type.codec();
        if (codec == null || codec instanceof HorizonCodec<?>) throw new IllegalStateException("the codec of " + id + " isn't modelled (horizon-port-neoforge)");
        return (com.mojang.serialization.Codec) codec;
    }

    /**
     * Whether stacks come from a game of Minecraft 26.3's, which Horizon is (HorizonBridge): a text in one is NBT by its
     * structure, enchantments are their levels alone, and there are types 1.21.1 hasn't. Not in the probe, which asks
     * what 1.21.1 answers.
     */
    private static boolean later;

    public static void later() {
        later = true;
    }

    /** The codecs of the game's types that aren't numbers' (observed, TextCodecProbe); null for another type. */
    private static com.mojang.serialization.Codec<?> game(DataComponentType<?> type) {
        if (type == DataComponents.CUSTOM_NAME || type == DataComponents.ITEM_NAME) return text();
        if (type == DataComponents.LORE) return text().sizeLimitedListOf(256).xmap(net.minecraft.world.item.component.ItemLore::new, net.minecraft.world.item.component.ItemLore::lines);
        if (type == DataComponents.RARITY) return net.minecraft.util.StringRepresentable.fromEnum(net.minecraft.world.item.Rarity::values);
        if (type == DataComponents.FIRE_RESISTANT) return com.mojang.serialization.Codec.unit(net.minecraft.util.Unit.INSTANCE);
        if (type == DataComponents.POTION_CONTENTS) return net.minecraft.world.item.alchemy.PotionContents.CODEC;
        if (type == DataComponents.CUSTOM_DATA) return net.minecraft.world.item.component.CustomData.CODEC;
        if (type == DataComponents.UNBREAKABLE) return net.minecraft.world.item.component.Unbreakable.CODEC;
        // 26.3 keeps a colour as its number alone, and what a model is chosen by as a list of numbers among others (Horizon's reading of an old world: datafix).
        if (type == DataComponents.DYED_COLOR) {
            return later ? com.mojang.serialization.Codec.INT.xmap(rgb -> new net.minecraft.world.item.component.DyedItemColor(rgb, true), net.minecraft.world.item.component.DyedItemColor::rgb) : net.minecraft.world.item.component.DyedItemColor.CODEC;
        }
        if (type == DataComponents.CUSTOM_MODEL_DATA) return later ? HorizonCarried.CODEC.xmap(HorizonComponentCodecs::modelData, HorizonComponentCodecs::modelData) : net.minecraft.world.item.component.CustomModelData.CODEC;
        if (type == DataComponents.CHARGED_PROJECTILES) return net.minecraft.world.item.component.ChargedProjectiles.CODEC;
        if (type == DataComponents.MAP_COLOR) return net.minecraft.world.item.component.MapItemColor.CODEC;
        if (type == DataComponents.MAP_ID) return net.minecraft.world.level.saveddata.maps.MapId.CODEC;
        if (type == DataComponents.ENCHANTMENT_GLINT_OVERRIDE) return com.mojang.serialization.Codec.BOOL;
        if (type == DataComponents.INTANGIBLE_PROJECTILE) return com.mojang.serialization.Codec.unit(net.minecraft.util.Unit.INSTANCE);
        if (type == DataComponents.OMINOUS_BOTTLE_AMPLIFIER) return net.minecraft.util.ExtraCodecs.intRange(0, 4);
        if (type == DataComponents.NOTE_BLOCK_SOUND) return net.minecraft.resources.ResourceLocation.CODEC;
        if (type == DataComponents.BASE_COLOR) return net.minecraft.util.StringRepresentable.fromEnum(net.minecraft.world.item.DyeColor::values);
        if (type == DataComponents.CONTAINER) return net.minecraft.world.item.component.ItemContainerContents.CODEC;
        if (type == DataComponents.LOCK) return net.minecraft.world.LockCode.CODEC;
        if (type == DataComponents.ENTITY_DATA || type == DataComponents.BUCKET_ENTITY_DATA || type == DataComponents.BLOCK_ENTITY_DATA) return net.minecraft.world.item.component.CustomData.CODEC_WITH_ID;
        if (type == DataComponents.ENCHANTMENTS || type == DataComponents.STORED_ENCHANTMENTS) {
            if (!later) return net.minecraft.world.item.enchantment.ItemEnchantments.CODEC;
            return HorizonCarried.CODEC.xmap(c -> net.minecraft.world.item.enchantment.ItemEnchantments.horizonCarried(c.data()), e -> new HorizonCarried(e.horizonData(true)));
        }
        if (type == DataComponents.ATTRIBUTE_MODIFIERS) {
            return HorizonCarried.CODEC.xmap(c -> new net.minecraft.world.item.component.ItemAttributeModifiers(new HorizonCarried.Unread<>(c.data(), "an item's attribute modifiers"), true), m -> unread(m.modifiers(), "attribute modifiers"));
        }
        if (type == DataComponents.TOOL) {
            return HorizonCarried.CODEC.xmap(c -> new net.minecraft.world.item.component.Tool(new HorizonCarried.Unread<>(c.data(), "a tool's rules"), 1.0F, 1), tool -> unread(tool.rules(), "a tool"));
        }
        return null;
    }

    private static net.minecraft.world.item.component.CustomModelData modelData(HorizonCarried data) {
        if (data.data() instanceof net.minecraft.nbt.NumericTag number) return new net.minecraft.world.item.component.CustomModelData(number.getAsInt());
        if (data.data() instanceof CompoundTag tag && tag.get("floats") instanceof net.minecraft.nbt.CollectionTag<?> floats && !floats.isEmpty() && floats.get(0) instanceof net.minecraft.nbt.NumericTag number) {
            return new net.minecraft.world.item.component.CustomModelData((int) number.getAsFloat());
        }
        return net.minecraft.world.item.component.CustomModelData.DEFAULT;
    }

    private static HorizonCarried modelData(net.minecraft.world.item.component.CustomModelData model) {
        CompoundTag tag = new CompoundTag();
        net.minecraft.nbt.ListTag floats = new net.minecraft.nbt.ListTag();
        floats.add(net.minecraft.nbt.FloatTag.valueOf(model.value()));
        tag.put("floats", floats);
        return new HorizonCarried(tag);
    }

    private static com.mojang.serialization.Codec<net.minecraft.network.chat.Component> text() {
        return later ? net.minecraft.network.chat.HorizonCarriedText.LATER : net.minecraft.network.chat.ComponentSerialization.FLAT_CODEC;
    }

    private static HorizonCarried unread(java.util.List<?> kept, String what) {
        if (kept instanceof HorizonCarried.Unread<?> u) return new HorizonCarried(u.data);
        throw new UnsupportedOperationException("writing " + what + " of the mod's making isn't modelled (horizon-port-neoforge)");
    }

    /** The types kept as they are (HorizonCarried), one for each id. */
    private static final Map<net.minecraft.resources.ResourceLocation, DataComponentType<HorizonCarried>> CARRIED = new java.util.HashMap<>();
    /** The game's own by their ids: those DataComponents has made. */
    private static final Map<net.minecraft.resources.ResourceLocation, DataComponentType<?>> GAME = new java.util.HashMap<>();

    static synchronized void known(net.minecraft.resources.ResourceLocation id, DataComponentType<?> type) {
        GAME.put(id, type);
    }

    private static synchronized DataComponentType<?> game(net.minecraft.resources.ResourceLocation id) {
        return GAME.get(id);
    }

    static synchronized DataComponentType<?> carried(net.minecraft.resources.ResourceLocation id) {
        DataComponentType<HorizonCarried> type = CARRIED.get(id);
        if (type == null) {
            type = DataComponentType.<HorizonCarried>builder().persistent(HorizonCarried.CODEC).build();
            DataComponentType.horizonRegistered(type, id);
            CARRIED.put(id, type);
        }
        return type;
    }

    /**
     * Whether no item of the game's has one of its own: a stack's custom name (none of 26.3's 1658 items) and what this
     * model keeps unread, whose default isn't known here (Horizon saves in a stack what differs from its item's).
     */
    static boolean never(DataComponentType<?> type) {
        return type == DataComponents.CUSTOM_NAME || type.codec() == (Object) HorizonCarried.CODEC;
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

    /** DataComponentMap.CODEC (observed: probe/ShownProbe): its values that are saved, by their types' ids. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    static com.mojang.serialization.Codec<DataComponentMap> mapCodec() {
        return valueMapCodec().flatComapMap(values -> {
            DataComponentMap.Builder b = DataComponentMap.builder();
            for (Map.Entry<DataComponentType<?>, Object> e : values.entrySet()) b.set((DataComponentType) e.getKey(), e.getValue());
            return b.build();
        }, components -> {
            Map<DataComponentType<?>, Object> values = new java.util.LinkedHashMap<>();
            for (DataComponentType<?> type : components.keySet()) if (!type.isTransient()) values.put(type, components.get(type));
            return com.mojang.serialization.DataResult.success(values);
        });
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

    /** The component type of an id: the game's modelled one, the mod's own, another of the game's kept as it is; null when there is none. */
    public static DataComponentType<?> type(net.minecraft.resources.ResourceLocation id) {
        return byId(id);
    }

    private static DataComponentType<?> byId(net.minecraft.resources.ResourceLocation id) {
        // The game's are made with the class that holds them.
        DataComponentType<?> first = DataComponents.MAX_STACK_SIZE;
        DataComponentType<?> game = game(id);
        if (game != null) return game;
        Object own = net.neoforged.neoforge.registries.HorizonRegistries.get(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DATA_COMPONENT_TYPE, id));
        if (own instanceof DataComponentType<?> t) return t;
        // Another of the game's: kept as it is. So is one that only the later game has.
        if (net.neoforged.neoforge.registries.HorizonRegistries.knownComponent(id.toString()) || later && id.getNamespace().equals("minecraft")) return carried(id);
        return null;
    }
}
