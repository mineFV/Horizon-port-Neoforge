package net.minecraft.core;

import java.util.Optional;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

/** The stand-in for the game's HolderGetter: a registry's holders by their keys, its tags' sets (observed, RegistryCodecProbe). */
public interface HolderGetter<T> {
    Optional<Holder.Reference<T>> get(ResourceKey<T> key);

    /** Observed: the holder, or IllegalStateException naming the key. */
    default Holder.Reference<T> getOrThrow(ResourceKey<T> key) {
        return get(key).orElseThrow(() -> new IllegalStateException("Missing element " + key));
    }

    Optional<HolderSet.Named<T>> get(TagKey<T> tag);

    /** Observed: the set, or IllegalStateException naming the tag. */
    default HolderSet.Named<T> getOrThrow(TagKey<T> tag) {
        return get(tag).orElseThrow(() -> new IllegalStateException("Missing tag " + tag));
    }
}
