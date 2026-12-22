package net.minecraft.core;

import java.util.Optional;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.common.extensions.IHolderLookupProviderExtension;

/** The stand-in for the game's HolderLookup: its supertypes, and Provider, which a block entity's load and save take. */
public interface HolderLookup<T> extends HolderGetter<T> {
    /** The registries a block entity is given: those the game makes at its start (BuiltInRegistries), and what a codec's ops need of them. */
    interface Provider extends IHolderLookupProviderExtension {
        /** Observed: a new RegistryOps over ops and these registries each time (equal to each other). */
        default <V> net.minecraft.resources.RegistryOps<V> createSerializationContext(com.mojang.serialization.DynamicOps<V> ops) {
            return net.minecraft.resources.RegistryOps.create(ops, this);
        }

        /** A registry's lookup: one of the game's start or of the mod's (HorizonAccess.lookup); a data pack's isn't modelled (refused). */
        <T> Optional<RegistryLookup<T>> lookup(ResourceKey<? extends Registry<? extends T>> key);

        /** Observed: the lookup, or IllegalStateException naming the registry. */
        default <T> RegistryLookup<T> lookupOrThrow(ResourceKey<? extends Registry<? extends T>> key) {
            return this.<T>lookup(key).orElseThrow(() -> new IllegalStateException("Registry " + key.location() + " not found"));
        }
    }

    /** The stand-in for HolderLookup.RegistryLookup: a registry's (HorizonRegistryLookup). */
    interface RegistryLookup<T> extends HolderLookup<T>, HolderOwner<T> {
        ResourceKey<? extends Registry<? extends T>> key();

        default RegistryLookup<T> filterElements(java.util.function.Predicate<T> p0) {
            throw net.minecraft.HorizonRefused.of("net.minecraft.core.HolderLookup$RegistryLookup.filterElements");
        }
    }
}
