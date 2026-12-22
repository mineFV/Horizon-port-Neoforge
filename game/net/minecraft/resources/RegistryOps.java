package net.minecraft.resources;

import java.util.Optional;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderOwner;

/**
 * The stand-in for the game's RegistryOps: a codec's ops that also look up registries, for the codecs that need them
 * (RegistryFixedCodec, HolderSetCodec); equal when their ops and registries are (observed).
 */
public class RegistryOps<T> extends DelegatingOps<T> {
    public final RegistryInfoLookup lookupProvider;

    protected RegistryOps(com.mojang.serialization.DynamicOps<T> delegate, RegistryInfoLookup lookupProvider) {
        super(delegate);
        this.lookupProvider = lookupProvider;
    }

    public static <T> RegistryOps<T> create(com.mojang.serialization.DynamicOps<T> delegate, HolderLookup.Provider registries) {
        return create(delegate, new HolderLookupAdapter(registries));
    }

    public static <T> RegistryOps<T> create(com.mojang.serialization.DynamicOps<T> delegate, RegistryInfoLookup lookupProvider) {
        return new RegistryOps<>(delegate, lookupProvider);
    }

    /** These registries over other ops: itself over its own (observed, TextCodecProbe). */
    @SuppressWarnings("unchecked")
    public <U> RegistryOps<U> withParent(com.mojang.serialization.DynamicOps<U> ops) {
        return ops == delegate ? (RegistryOps<U>) this : new RegistryOps<>(ops, lookupProvider);
    }

    /** What owns a registry's holders; none when these ops haven't the registry. */
    public <E> Optional<HolderOwner<E>> owner(ResourceKey<? extends net.minecraft.core.Registry<? extends E>> registry) {
        return lookupProvider.<E>lookup(registry).map(RegistryInfo::owner);
    }

    /** What gives a registry's holders; none when these ops haven't the registry. */
    public <E> Optional<HolderGetter<E>> getter(ResourceKey<? extends net.minecraft.core.Registry<? extends E>> registry) {
        return lookupProvider.<E>lookup(registry).map(RegistryInfo::getter);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RegistryOps<?> other = (RegistryOps<?>) o;
        return delegate.equals(other.delegate) && lookupProvider.equals(other.lookupProvider);
    }

    @Override
    public int hashCode() {
        return delegate.hashCode() * 31 + lookupProvider.hashCode();
    }

    /** The stand-in for RegistryOps.RegistryInfo: a registry's owner and getter, and its values' lifecycle. */
    public record RegistryInfo<T>(HolderOwner<T> owner, HolderGetter<T> getter, com.mojang.serialization.Lifecycle elementsLifecycle) {
    }

    /** The stand-in for RegistryOps.RegistryInfoLookup: where registries are looked up. */
    public interface RegistryInfoLookup {
        <T> Optional<RegistryInfo<T>> lookup(ResourceKey<? extends net.minecraft.core.Registry<? extends T>> registry);
    }

    /** The stand-in for RegistryOps.HolderLookupAdapter: a Provider's registries, equal when the Provider is the same. */
    public static final class HolderLookupAdapter implements RegistryInfoLookup {
        public final HolderLookup.Provider lookupProvider;

        public HolderLookupAdapter(HolderLookup.Provider lookupProvider) {
            this.lookupProvider = lookupProvider;
        }

        /** Observed (RegistryCodecProbe): a registry's lookup, which owns and gives its holders; stable, the registries modelled being so. */
        @Override
        public <E> Optional<RegistryInfo<E>> lookup(ResourceKey<? extends net.minecraft.core.Registry<? extends E>> registry) {
            return lookupProvider.<E>lookup(registry).map(lookup -> new RegistryInfo<>(lookup, lookup, com.mojang.serialization.Lifecycle.stable()));
        }

        @Override
        public boolean equals(Object o) {
            return this == o || o instanceof HolderLookupAdapter a && lookupProvider.equals(a.lookupProvider);
        }

        @Override
        public int hashCode() {
            return lookupProvider.hashCode();
        }
    }
}
