package net.minecraft.resources;

/**
 * The stand-in for the game's RegistryOps: a codec's ops that also look up registries; equal when their ops and
 * registries are (observed). What a codec does with them isn't here: codecs don't encode nor decode yet.
 */
public class RegistryOps<T> extends DelegatingOps<T> {
    public final RegistryInfoLookup lookupProvider;

    protected RegistryOps(com.mojang.serialization.DynamicOps<T> delegate, RegistryInfoLookup lookupProvider) {
        super(delegate);
        this.lookupProvider = lookupProvider;
    }

    public static <T> RegistryOps<T> create(com.mojang.serialization.DynamicOps<T> delegate, net.minecraft.core.HolderLookup.Provider registries) {
        return create(delegate, new HolderLookupAdapter(registries));
    }

    public static <T> RegistryOps<T> create(com.mojang.serialization.DynamicOps<T> delegate, RegistryInfoLookup lookupProvider) {
        return new RegistryOps<>(delegate, lookupProvider);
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

    /** The stand-in for RegistryOps.RegistryInfoLookup: where registries are looked up (its lookup isn't here). */
    public interface RegistryInfoLookup {
    }

    /** The stand-in for RegistryOps.HolderLookupAdapter: a Provider's registries, equal when the Provider is the same. */
    public static final class HolderLookupAdapter implements RegistryInfoLookup {
        public final net.minecraft.core.HolderLookup.Provider lookupProvider;

        public HolderLookupAdapter(net.minecraft.core.HolderLookup.Provider lookupProvider) {
            this.lookupProvider = lookupProvider;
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
