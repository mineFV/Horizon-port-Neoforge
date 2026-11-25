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
    }
}
