package net.minecraft.core;

import java.util.Optional;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

/**
 * Not the game's: a registry's lookup (Registry.asLookup), which owns its holders: a key's holder, a tag's set, as the
 * registry's own (observed, RegistryCodecProbe).
 */
public final class HorizonRegistryLookup<T> implements HolderLookup.RegistryLookup<T> {
    private final HorizonRegistry<T> registry;

    HorizonRegistryLookup(HorizonRegistry<T> registry) {
        this.registry = registry;
    }

    /** Its registry's key. */
    @Override
    public ResourceKey<? extends Registry<? extends T>> key() {
        return registry.key();
    }

    @Override
    public Optional<Holder.Reference<T>> get(ResourceKey<T> key) {
        return registry.getHolder(key);
    }

    @Override
    public Optional<HolderSet.Named<T>> get(TagKey<T> tag) {
        return registry.getTag(tag);
    }

    @Override
    public java.util.stream.Stream<Holder.Reference<T>> listElements() {
        return registry.holders();
    }

    @Override
    public java.util.stream.Stream<HolderSet.Named<T>> listTags() {
        return registry.getTags().map(com.mojang.datafixers.util.Pair::getSecond);
    }

    /** What a tag holds now (HolderSet.Named's). */
    java.util.List<Holder<T>> members(TagKey<T> tag) {
        return registry.members(tag);
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("the lookup of " + key().location() + ": its text isn't modelled (horizon-port-neoforge)");
    }
}
