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
