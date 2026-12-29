package net.minecraft.core;

import java.util.Optional;
import net.minecraft.resources.ResourceKey;

/** The stand-in for the game's RegistryAccess: the registries of a server and its levels, by their keys (HorizonAccess). */
public interface RegistryAccess extends HolderLookup.Provider {
    /** One that has no registry. */
    Frozen EMPTY = new HorizonNoRegistries();

    <E> Optional<Registry<E>> registry(ResourceKey<? extends Registry<? extends E>> key);

    /** Observed (RegistryCodecProbe): a registry's own lookup (Registry.asLookup). */
    @Override
    @SuppressWarnings("unchecked")
    default <T> Optional<HolderLookup.RegistryLookup<T>> lookup(ResourceKey<? extends Registry<? extends T>> key) {
        return this.<T>registry(key).map(registry -> (HolderLookup.RegistryLookup<T>) registry.asLookup());
    }

    /** Observed: the registry, or IllegalStateException naming its key. */
    default <E> Registry<E> registryOrThrow(ResourceKey<? extends Registry<? extends E>> key) {
        return this.<E>registry(key).orElseThrow(() -> new IllegalStateException("Missing registry: " + key));
    }

    /** The stand-in for RegistryAccess.Frozen: registries that don't change any more. */
    interface Frozen extends RegistryAccess {
    }
}
