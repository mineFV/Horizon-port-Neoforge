package net.minecraft.core;

import net.neoforged.neoforge.common.extensions.IHolderLookupProviderExtension;

/** The stand-in for the game's HolderLookup: its supertypes, and Provider, which a block entity's load and save take. */
public interface HolderLookup<T> extends HolderGetter<T> {
    /** What a block entity is given, which these stand-ins don't read; it makes a codec's ops of its registries. */
    interface Provider extends IHolderLookupProviderExtension {
        /** Observed: a new RegistryOps over ops and these registries each time (equal to each other). */
        default <V> net.minecraft.resources.RegistryOps<V> createSerializationContext(com.mojang.serialization.DynamicOps<V> ops) {
            return net.minecraft.resources.RegistryOps.create(ops, this);
        }

        /** Not modelled: a registry's lookup (the registries a block entity's load and save are given aren't read). */
        default net.minecraft.core.HolderLookup.RegistryLookup lookupOrThrow(net.minecraft.resources.ResourceKey<?> key) {
            throw new UnsupportedOperationException("the lookup of the registry " + key + " isn't modelled (horizon-port-neoforge)");
        }
    }

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static interface RegistryLookup extends net.minecraft.core.HolderLookup, net.minecraft.core.HolderOwner {
        default net.minecraft.core.HolderLookup.RegistryLookup filterElements(java.util.function.Predicate p0) {
            throw net.minecraft.HorizonRefused.of("net.minecraft.core.HolderLookup$RegistryLookup.filterElements");
        }
    }
}
