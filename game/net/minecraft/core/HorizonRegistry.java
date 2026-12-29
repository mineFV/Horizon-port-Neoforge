package net.minecraft.core;

import java.util.Optional;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.HorizonRegistries;

/**
 * Not the game's: a registry of BuiltInRegistries. An id's value is the mod's registration, else the game's (items,
 * blocks, fluids, component types and entity types, as given: HorizonRegistries; the game's seven recipe types, its kinds of block entities); a value's id the one it was registered under. A
 * defaulted registry gives its default for an unknown id and value. The game's values of the other registries (menus,
 * sounds...) aren't modelled, nor the whole of one of the game's (its keys, entries, size, numbers) but the entity types'
 * order (a mod iterating them, observed): asking says so. A registry the mod made holds its registrations alone
 * (another mod registering in it isn't modelled), and is there whole.
 */
public final class HorizonRegistry<T> implements DefaultedRegistry<T> {
    private final ResourceKey<?> key;
    private final String kind;
    private final ResourceLocation defaultKey;
    /** A registry the mod made (RegistryBuilder): what it holds is the mod's registrations alone. */
    private final boolean own;
    /** Whether its values make their holders themselves (RegistryBuilder.withIntrusiveHolders). */
    private final boolean intrusive;

    public HorizonRegistry(ResourceKey<?> key, ResourceLocation defaultKey) {
        this(key, defaultKey, false);
    }

    public HorizonRegistry(ResourceKey<?> key, ResourceLocation defaultKey, boolean own) {
        this(key, defaultKey, own, false);
    }

    public HorizonRegistry(ResourceKey<?> key, ResourceLocation defaultKey, boolean own, boolean intrusive) {
        this.key = key;
        this.kind = key.location().getPath();
        this.defaultKey = defaultKey;
        this.own = own;
        this.intrusive = intrusive;
    }

    /**
     * Observed: a value's holder, made before it is registered and bound to its key then (HorizonRegistries.get); only
     * a registry of the mod's made with intrusive holders makes them here.
     */
    @Override
    public Holder.Reference<T> createIntrusiveHolder(T value) {
        if (!own) throw new UnsupportedOperationException("intrusive holders of the game's registry " + key.location() + " aren't modelled (horizon-port-neoforge)");
        if (!intrusive) throw new IllegalStateException("This registry can't create intrusive holders");
        return HorizonRegistries.intrusive(value, this);
    }

    @Override
    @SuppressWarnings("unchecked")
    public ResourceKey<? extends Registry<T>> key() {
        return (ResourceKey<? extends Registry<T>>) key;
    }

    private final java.util.Map<net.minecraft.tags.TagKey<T>, HolderSet.Named<T>> tags = new java.util.HashMap<>();
    private HorizonRegistryLookup<T> lookup;

    @Override
    public synchronized HolderSet.Named<T> getOrCreateTag(net.minecraft.tags.TagKey<T> tag) {
        return tags.computeIfAbsent(tag, t -> new HolderSet.Named<>(holderOwner(), t));
    }

    /**
     * Observed: a tag's own set, the same each time; none for a tag the data hasn't, unless getOrCreateTag made it. A tag
     * the data has with nothing in it can't be told from one it hasn't here: none too.
     */
    @Override
    public synchronized Optional<HolderSet.Named<T>> getTag(net.minecraft.tags.TagKey<T> tag) {
        HolderSet.Named<T> made = tags.get(tag);
        if (made != null) return Optional.of(made);
        return members(tag).isEmpty() ? Optional.empty() : Optional.of(getOrCreateTag(tag));
    }

    /** What a tag held when the tags were of a version. */
    private record Members<T>(int version, java.util.List<Holder<T>> holders) {}

    private final java.util.Map<net.minecraft.tags.TagKey<T>, Members<T>> members = new java.util.HashMap<>();

    /**
     * What a tag holds, in its order (HorizonTags.members), an immutable list kept until the tags change. An item, block
     * or fluid of Horizon's that the game's ids weren't given (a later version's) is one like another; a member of
     * another registry that isn't registered is left out.
     */
    @Override
    public java.util.stream.Stream<net.minecraft.tags.TagKey<T>> getTagNames() {
        java.util.List<net.minecraft.tags.TagKey<T>> all = new java.util.ArrayList<>();
        for (ResourceLocation id : net.minecraft.tags.HorizonTags.names(key.location())) {
            all.add(net.minecraft.tags.TagKey.create(key, id));
        }
        return all.stream();
    }

    @Override
    public java.util.stream.Stream<com.mojang.datafixers.util.Pair<net.minecraft.tags.TagKey<T>, HolderSet.Named<T>>> getTags() {
        return getTagNames().map(tag -> com.mojang.datafixers.util.Pair.of(tag, getOrCreateTag(tag)));
    }

    synchronized java.util.List<Holder<T>> members(net.minecraft.tags.TagKey<T> tag) {
        int version = net.minecraft.tags.HorizonTags.version();
        Members<T> kept = members.get(tag);
        if (kept != null && kept.version() == version) return kept.holders();
        java.util.List<Holder<T>> holders = new java.util.ArrayList<>();
        for (String id : net.minecraft.tags.HorizonTags.members(tag)) {
            Holder<T> holder = member(ResourceLocation.parse(id));
            if (holder != null) holders.add(holder);
        }
        java.util.List<Holder<T>> made = java.util.List.copyOf(holders);
        members.put(tag, new Members<>(version, made));
        return made;
    }

    @SuppressWarnings("unchecked")
    private Holder<T> member(ResourceLocation id) {
        Object value = find(id);
        if (value == null && !own) {
            value = switch (kind) {
                case "item" -> HorizonRegistries.item(id.toString());
                case "block" -> HorizonRegistries.block(id.toString());
                case "fluid" -> HorizonRegistries.fluid(id.toString());
                default -> null;
            };
        }
        return value == null ? null : holder((T) value, id);
    }

    @Override
    public synchronized HolderLookup.RegistryLookup<T> asLookup() {
        if (lookup == null) lookup = new HorizonRegistryLookup<>(this);
        return lookup;
    }

    @Override
    public HolderOwner<T> holderOwner() {
        return asLookup();
    }

    /** The game's own registries, by their names, with the default of those that have one (observed: essais' explore Constants2). */
    private static final String GAMES = "root game_event=step sound_event fluid=empty mob_effect block=air entity_type=pig item=air potion particle_type block_entity_type custom_stat chunk_status=empty " +
            "rule_test rule_block_entity_modifier pos_rule_test menu recipe_type recipe_serializer attribute position_source_type command_argument_type stat_type villager_type=plains " +
            "villager_profession=none point_of_interest_type memory_module_type=dummy sensor_type=dummy schedule activity loot_pool_entry_type loot_function_type loot_condition_type " +
            "loot_number_provider_type loot_nbt_provider_type loot_score_provider_type float_provider_type int_provider_type height_provider_type block_predicate_type worldgen/carver " +
            "worldgen/feature worldgen/structure_placement worldgen/structure_piece worldgen/structure_type worldgen/placement_modifier_type worldgen/block_state_provider_type " +
            "worldgen/foliage_placer_type worldgen/trunk_placer_type worldgen/root_placer_type worldgen/tree_decorator_type worldgen/feature_size_type worldgen/biome_source " +
            "worldgen/chunk_generator worldgen/material_condition worldgen/material_rule worldgen/density_function_type block_type worldgen/structure_processor " +
            "worldgen/structure_pool_element worldgen/pool_alias_binding cat_variant frog_variant instrument decorated_pot_pattern creative_mode_tab trigger_type number_format_type " +
            "armor_material data_component_type entity_sub_predicate_type item_sub_predicate_type map_decoration_type enchantment_effect_component_type " +
            "enchantment_level_based_value_type enchantment_entity_effect_type enchantment_location_based_effect_type enchantment_value_effect_type enchantment_provider_type root";
    private static final java.util.Map<ResourceLocation, HorizonRegistry<?>> MADE = new java.util.HashMap<>();

    /** One of the game's own, the same object each time: BuiltInRegistries' constant. */
    @SuppressWarnings("unchecked")
    public static synchronized <T> HorizonRegistry<T> horizonGame(ResourceKey<?> key, ResourceLocation defaultKey) {
        HorizonRegistry<?> made = MADE.get(key.location());
        if (made == null) MADE.put(key.location(), made = new HorizonRegistry<>(key, defaultKey));
        return (HorizonRegistry<T>) made;
    }

    /** One of the game's by its id; null when the game has none of that id. */
    private static HorizonRegistry<?> horizonGame(ResourceLocation id) {
        if (!id.getNamespace().equals("minecraft")) return null;
        for (String one : GAMES.split(" ")) {
            int at = one.indexOf('=');
            if (!id.getPath().equals(at < 0 ? one : one.substring(0, at))) continue;
            return horizonGame(ResourceKey.createRegistryKey(id), at < 0 ? null : ResourceLocation.withDefaultNamespace(one.substring(at + 1)));
        }
        return null;
    }

    /** The value of an id, without the default; null when there is none. */
    @SuppressWarnings("unchecked")
    private T find(ResourceLocation id) {
        if (id == null) return null;
        Object own = HorizonRegistries.get(ResourceKey.create(key, id));
        if (own != null) return (T) own;
        if (this.own) return null;
        String text = id.toString();
        return (T) switch (kind) {
            case "root" -> horizonGame(id);
            case "item" -> HorizonRegistries.knownItem(text);
            case "block" -> HorizonRegistries.knownBlock(text);
            case "fluid" -> HorizonRegistries.knownFluid(text);
            case "data_component_type" -> net.minecraft.core.component.HorizonComponentCodecs.type(id);
            case "damage_type" -> net.minecraft.world.damagesource.HorizonDamageTypes.type(id);
            case "enchantment" -> net.minecraft.world.item.enchantment.HorizonEnchantments.enchantment(id);
            case "sound_event" -> net.minecraft.sounds.SoundEvents.horizonKnown(id);
            case "attribute" -> net.minecraft.world.entity.ai.attributes.Attributes.horizonOf(id);
            case "mob_effect" -> net.minecraft.world.effect.HorizonEffects.effect(id);
            case "potion" -> net.minecraft.world.item.alchemy.HorizonPotions.potion(id);
            case "recipe_type" -> net.minecraft.world.item.crafting.HorizonRecipeTypes.byId(text);
            case "recipe_serializer" -> net.minecraft.world.item.crafting.HorizonRecipeTypes.serializer(text);
            case "entity_type" -> HorizonRegistries.knownEntityType(text);
            case "particle_type" -> net.minecraft.core.particles.ParticleTypes.horizonOf(id);
            case "block_entity_type" -> net.minecraft.world.level.block.entity.BlockEntityType.horizonOf(id);
            case "ingredient_serializer" -> net.neoforged.neoforge.common.crafting.HorizonIngredientTypes.item(text);
            case "fluid_ingredient_type" -> net.neoforged.neoforge.common.crafting.HorizonIngredientTypes.fluid(text);
            default -> throw new UnsupportedOperationException("the game's values of the registry " + key.location() + " aren't modelled (horizon-port-neoforge)");
        };
    }

    private UnsupportedOperationException whole() {
        return new UnsupportedOperationException("the whole of the registry " + key.location() + " isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public T get(ResourceLocation id) {
        T found = find(id);
        return found != null || defaultKey == null ? found : find(defaultKey);
    }

    /** Observed: an unknown id gives nothing, even in a defaulted registry. */
    @Override
    public Optional<T> getOptional(ResourceLocation id) {
        return Optional.ofNullable(find(id));
    }

    @Override
    @SuppressWarnings("unchecked")
    public T get(ResourceKey<T> key) {
        return key == null || !key.isFor((ResourceKey<?>) this.key) ? null : find(key.location());
    }

    @Override
    public ResourceLocation getKey(T value) {
        ResourceLocation id = registered(value);
        return id != null ? id : defaultKey;
    }

    /** The id a value of this registry was registered under; null when it isn't one. */
    private ResourceLocation registered(T value) {
        ResourceLocation id = HorizonRegistries.idOf(value);
        return id != null && find(id) == value ? id : null;
    }

    @Override
    public Optional<ResourceKey<T>> getResourceKey(T value) {
        ResourceLocation id = registered(value);
        return id == null ? Optional.empty() : Optional.of(ResourceKey.create(key, id));
    }

    @Override
    public boolean containsValue(T value) {
        return registered(value) != null;
    }

    @Override
    public boolean containsKey(ResourceLocation id) {
        return find(id) != null;
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean containsKey(ResourceKey<T> key) {
        return key.isFor((ResourceKey<?>) this.key) && find(key.location()) != null;
    }

    @Override
    public Optional<Holder.Reference<T>> getHolder(ResourceLocation id) {
        T value = find(id);
        return value == null ? Optional.empty() : Optional.of(holder(value, id));
    }

    @Override
    public Optional<Holder.Reference<T>> getHolder(ResourceKey<T> key) {
        return getHolder(key.location());
    }

    /** Observed (RegistryCodecProbe): its holder, or one of the value alone when it isn't one of the registry's. */
    @Override
    public Holder<T> wrapAsHolder(T value) {
        ResourceLocation id = registered(value);
        return id == null ? Holder.direct(value) : holder(value, id);
    }

    @SuppressWarnings("unchecked")
    private Holder.Reference<T> holder(T value, ResourceLocation id) {
        if (value instanceof net.minecraft.world.item.Item item) return (Holder.Reference<T>) item.builtInRegistryHolder();
        if (value instanceof net.minecraft.world.level.block.Block block) return (Holder.Reference<T>) block.builtInRegistryHolder();
        if (value instanceof net.minecraft.world.level.material.Fluid fluid) return (Holder.Reference<T>) fluid.builtInRegistryHolder();
        return HorizonRegistries.holder(ResourceKey.create(key, id), value);
    }

    @Override
    public ResourceLocation getDefaultKey() {
        return defaultKey;
    }

    /** A registry the mod made, whole: its values' holders by their numbers, and its values, once its RegisterEvent is over (horizonFill). */
    private java.util.List<Holder.Reference<T>> all;
    private java.util.List<T> values;
    /** Why it isn't there whole: a value of it couldn't be made. */
    private String lacking;

    /**
     * The registry filled, as the game's is once its RegisterEvent is over: each value made if it wasn't, in the order it
     * holds them (HorizonRegistries.registeredKeys). A value that can't be made (what the translation lacks) leaves the
     * registry without its whole, which says why. Kept apart from what iterates it: any iteration in the mod's code may
     * reach a registry's iterator, which so makes nothing. Not the game's API.
     */
    @SuppressWarnings("unchecked")
    public void horizonFill() {
        if (!own) return;
        java.util.List<Holder.Reference<T>> holders = new java.util.ArrayList<>();
        java.util.List<T> filled = new java.util.ArrayList<>();
        for (ResourceKey<?> k : HorizonRegistries.registeredKeys(key)) {
            try {
                Holder.Reference<T> holder = getHolder((ResourceKey<T>) k).orElseThrow();
                holders.add(holder);
                filled.add(holder.value());
            } catch (UnsupportedOperationException e) {
                lacking = k.location() + " couldn't be made: " + e.getMessage();
            }
        }
        all = java.util.List.copyOf(holders);
        values = java.util.Collections.unmodifiableList(filled);
    }

    /** Who lists the whole of one of the game's (HorizonBridge); null when no one does. */
    private static HorizonWhole lists;

    public static void horizonLists(HorizonWhole whole) {
        lists = whole;
    }

    /**
     * The game's items or blocks, all of them as Horizon has them, in its registry's order; its fluids then the mod's (observed: BuiltInProbe), and so for the registries HorizonOrders lists. None where no world
     * says ("items", "blocks"), or for another of the game's registries. For HorizonGameWhole alone.
     */
    void horizonList() {
        String ids = kind.equals("item") ? net.minecraft.world.level.HorizonWorld.items() : kind.equals("block") ? net.minecraft.world.level.HorizonWorld.blocks() : null;
        if (kind.equals("fluid")) {
            StringBuilder all = new StringBuilder("minecraft:empty,minecraft:flowing_water,minecraft:water,minecraft:flowing_lava,minecraft:lava");
            for (ResourceKey<?> of : HorizonRegistries.registeredKeys(key)) all.append(',').append(of.location());
            ids = all.toString();
        }
        String listed = ids == null ? HorizonOrders.of(kind) : null;
        if (listed != null) {
            StringBuilder all = new StringBuilder(listed.replace(' ', ','));
            for (ResourceKey<?> of : HorizonRegistries.registeredKeys(key)) all.append(',').append(of.location());
            ids = all.toString();
        }
        if (ids == null) return;
        java.util.List<Holder.Reference<T>> holders = new java.util.ArrayList<>();
        java.util.List<T> filled = new java.util.ArrayList<>();
        for (String id : ids.split(",")) {
            T value = id.isEmpty() ? null : find(ResourceLocation.parse(id));
            if (value == null && listed != null) throw new UnsupportedOperationException("the whole of the registry " + key.location() + " isn't there: " + id + " isn't modelled (horizon-port-neoforge)");
            if (value == null) continue;
            holders.add(holder(value, ResourceLocation.parse(id)));
            filled.add(value);
        }
        all = java.util.List.copyOf(holders);
        values = java.util.Collections.unmodifiableList(filled);
    }

    private java.util.List<Holder.Reference<T>> all() {
        if (!own) {
            if (all == null && lists != null) lists.list(this);
            if (all == null) throw whole();
            return all;
        }
        if (all == null || lacking != null) throw new UnsupportedOperationException("the whole of the registry " + key.location() + " isn't there: " + (lacking != null ? lacking : "it isn't filled yet") + " (horizon-port-neoforge)");
        return all;
    }

    private java.util.List<T> values() {
        all();
        return values;
    }

    /** Observed: a view that can't change, in the order of a HashMap of the ids put in as they were registered. */
    @Override
    public java.util.Set<ResourceLocation> keySet() {
        java.util.Map<ResourceLocation, Boolean> ids = new java.util.HashMap<>();
        for (Holder.Reference<T> holder : all()) ids.put(holder.key().location(), true);
        return java.util.Collections.unmodifiableSet(ids.keySet());
    }

    /** Its entries, which can't change; the game's come in the order of their keys' identities, another each time it runs: here, as registered. */
    @Override
    public java.util.Set<java.util.Map.Entry<ResourceKey<T>, T>> entrySet() {
        java.util.Map<ResourceKey<T>, T> entries = new java.util.LinkedHashMap<>();
        for (Holder.Reference<T> holder : all()) entries.put(holder.key(), holder.value());
        return java.util.Collections.unmodifiableMap(entries).entrySet();
    }

    @Override
    public java.util.stream.Stream<Holder.Reference<T>> holders() {
        return all().stream();
    }

    /** The entity types, whole and in order, as given (HorizonRegistries.allEntityTypes); the mod's own registry; another's whole isn't modelled. */
    @Override
    @SuppressWarnings("unchecked")
    public java.util.Iterator<T> iterator() {
        if (key.location().equals(ResourceLocation.withDefaultNamespace("root"))) return (java.util.Iterator<T>) HorizonRegistries.all();
        if (kind.equals("entity_type") && !own) return (java.util.Iterator<T>) java.util.Collections.unmodifiableList(HorizonRegistries.allEntityTypes()).iterator();
        return values().iterator();
    }

    /** Observed: its place in the order; for a value that isn't the registry's, its default's, -1 without one. */
    @Override
    public int getId(T value) {
        java.util.List<T> values = values();
        for (int i = 0; i < values.size(); i++) if (values.get(i) == value) return i;
        return defaultNumber();
    }

    /** Observed: the value of a number; for one the registry hasn't, its default, null without one. */
    @Override
    public T byId(int id) {
        java.util.List<T> values = values();
        int there = id >= 0 && id < values.size() ? id : defaultNumber();
        return there < 0 ? null : values.get(there);
    }

    private int defaultNumber() {
        java.util.List<Holder.Reference<T>> all = all();
        for (int i = 0; i < all.size(); i++) if (all.get(i).key().location().equals(defaultKey)) return i;
        return -1;
    }

    @Override
    public int size() {
        return all().size();
    }

    @Override
    public <A> A getData(net.neoforged.neoforge.registries.datamaps.DataMapType<T, A> type, ResourceKey<T> key) {
        return net.neoforged.neoforge.registries.datamaps.HorizonDataMaps.value(this.key.location(), type, key);
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public <A> java.util.Map<ResourceKey<T>, A> getDataMap(net.neoforged.neoforge.registries.datamaps.DataMapType<T, A> type) {
        return (java.util.Map) net.neoforged.neoforge.registries.datamaps.HorizonDataMaps.map(key, type);
    }

    /** Observed: "Registry[" its key " (" its lifecycle ")]". */
    @Override
    public String toString() {
        return "Registry[" + key + " (Stable)]";
    }
}
