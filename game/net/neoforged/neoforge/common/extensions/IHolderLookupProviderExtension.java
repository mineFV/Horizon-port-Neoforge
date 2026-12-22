package net.neoforged.neoforge.common.extensions;

import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;

/** The stand-in for NeoForge's IHolderLookupProviderExtension: a key's holder in its registry (observed, RegistryCodecProbe). */
public interface IHolderLookupProviderExtension {
    /** Observed: the holder, or IllegalStateException naming the key. */
    default <T> Holder<T> holderOrThrow(ResourceKey<T> key) {
        return ((HolderLookup.Provider) this).<T>lookupOrThrow(key.registryKey()).getOrThrow(key);
    }

    default <T> Optional<Holder.Reference<T>> holder(ResourceKey<T> key) {
        return ((HolderLookup.Provider) this).<T>lookup(key.registryKey()).flatMap(lookup -> lookup.get(key));
    }
}
