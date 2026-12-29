package net.minecraft.core;

import java.util.Optional;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

/**
 * The stand-in for the game's Registry: a value's id, an id's value, their holders (HorizonRegistry). What needs the
 * whole of a registry (its keys, its entries, its size, numbers) isn't modelled.
 */
public interface Registry<T> extends com.mojang.serialization.Keyable, IdMap<T>, net.neoforged.neoforge.registries.IRegistryExtension<T> {
    /** A registry's keys as a map codec's (the whole of a registry) aren't modelled, and refused. */
    @Override
    default <U> java.util.stream.Stream<U> keys(com.mojang.serialization.DynamicOps<U> ops) {
        throw new UnsupportedOperationException("a registry's keys aren't modelled (horizon-port-neoforge)");
    }

    ResourceKey<? extends Registry<T>> key();

    /** Its values by their ids (HorizonRegistryCodecs). */
    default com.mojang.serialization.Codec<T> byNameCodec() {
        return HorizonRegistryCodecs.byName(this);
    }

    /** Its values' holders by their ids (HorizonRegistryCodecs). */
    default com.mojang.serialization.Codec<Holder<T>> holderByNameCodec() {
        return HorizonRegistryCodecs.holderByName(this);
    }

    /** The mod's own value put in one of the game's registries, or of the mod's, as its RegisterEvent has it done; the value. */
    static <T> T register(Registry<? super T> registry, String name, T value) {
        return register(registry, ResourceLocation.parse(name), value);
    }

    static <V, T extends V> T register(Registry<V> registry, ResourceLocation name, T value) {
        net.neoforged.neoforge.registries.HorizonRegistries.registered(registry.key(), name, value);
        return value;
    }

    static <V, T extends V> T register(Registry<V> registry, ResourceKey<V> key, T value) {
        return register(registry, key.location(), value);
    }

    static <T> Holder.Reference<T> registerForHolder(Registry<T> registry, ResourceKey<T> key, T value) {
        return registerForHolder(registry, key.location(), value);
    }

    static <T> Holder.Reference<T> registerForHolder(Registry<T> registry, ResourceLocation name, T value) {
        register(registry, name, value);
        return registry.getHolder(name).orElseThrow();
    }

    ResourceLocation getKey(T value);

    Optional<ResourceKey<T>> getResourceKey(T value);

    /** The named set of a tag, one for each, made when there is none (HolderSet.Named: what the tag holds now). */
    HolderSet.Named<T> getOrCreateTag(net.minecraft.tags.TagKey<T> key);

    /** What owns its holders: its lookup. */
    HolderOwner<T> holderOwner();

    /** Its lookup: one, which owns its holders. */
    HolderLookup.RegistryLookup<T> asLookup();

    /** The set of a tag there is: one that holds something, or was made (getOrCreateTag). */
    Optional<HolderSet.Named<T>> getTag(net.minecraft.tags.TagKey<T> key);

    /** Observed: a tag's set, or an empty list when there is none. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    default Iterable<Holder<T>> getTagOrEmpty(net.minecraft.tags.TagKey<T> key) {
        Optional<HolderSet.Named<T>> tag = getTag(key);
        return tag.isPresent() ? tag.get() : java.util.List.of();
    }

    T get(ResourceKey<T> key);

    T get(ResourceLocation id);

    default Optional<T> getOptional(ResourceLocation id) {
        return Optional.ofNullable(get(id));
    }

    default Optional<T> getOptional(ResourceKey<T> key) {
        return Optional.ofNullable(get(key));
    }

    /** Observed: the value, else IllegalStateException naming the key and the registry. */
    default T getOrThrow(ResourceKey<T> key) {
        T value = get(key);
        if (value == null) throw new IllegalStateException("Missing key in " + key() + ": " + key);
        return value;
    }

    java.util.Set<ResourceLocation> keySet();

    java.util.Set<java.util.Map.Entry<ResourceKey<T>, T>> entrySet();

    default java.util.stream.Stream<T> stream() {
        return java.util.stream.StreamSupport.stream(spliterator(), false);
    }

    boolean containsKey(ResourceLocation id);

    boolean containsKey(ResourceKey<T> key);

    Optional<Holder.Reference<T>> getHolder(ResourceLocation id);

    Optional<Holder.Reference<T>> getHolder(ResourceKey<T> key);

    /** Observed: by its number, none past the last. */
    default Optional<Holder.Reference<T>> getHolder(int id) {
        return id < 0 ? Optional.empty() : holders().skip(id).findFirst();
    }

    /** Observed: the first. */
    default Optional<Holder.Reference<T>> getAny() {
        return holders().findFirst();
    }

    /** Observed: by the generator's next number below how many there are. */
    default Optional<Holder.Reference<T>> getRandom(net.minecraft.util.RandomSource random) {
        return net.minecraft.Util.getRandomSafe(holders().toList(), random);
    }

    /** Observed: none of an empty tag, nor of one that isn't there. */
    default Optional<Holder<T>> getRandomElementOf(net.minecraft.tags.TagKey<T> key, net.minecraft.util.RandomSource random) {
        java.util.List<Holder<T>> all = new java.util.ArrayList<>();
        for (Holder<T> one : getTagOrEmpty(key)) all.add(one);
        return net.minecraft.Util.getRandomSafe(all, random);
    }

    /** Its values' holders by the same numbers. */
    default IdMap<Holder<T>> asHolderIdMap() {
        return new HorizonHolderIds<>(this);
    }

    Holder<T> wrapAsHolder(T value);

    Holder.Reference<T> createIntrusiveHolder(T value);

    /** Observed: the holder, else IllegalStateException naming the key. */
    default Holder.Reference<T> getHolderOrThrow(ResourceKey<T> key) {
        return getHolder(key).orElseThrow(() -> new IllegalStateException("Missing key in " + key() + ": " + key));
    }

    java.util.stream.Stream<Holder.Reference<T>> holders();

    /** Its tags, those that hold nothing too, each with its set. The game's own order isn't the same twice. */
    java.util.stream.Stream<com.mojang.datafixers.util.Pair<net.minecraft.tags.TagKey<T>, HolderSet.Named<T>>> getTags();

    java.util.stream.Stream<net.minecraft.tags.TagKey<T>> getTagNames();
}
