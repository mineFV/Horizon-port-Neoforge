package net.neoforged.neoforge.registries.holdersets;

/**
 * The stand-in for NeoForge's AnyHolderSet: every holder of a registry, by its lookup (made, as Mekanism's tools'
 * rules make it); which holders that is isn't modelled (each question refuses), its equality a record's.
 */
public record AnyHolderSet<T>(net.minecraft.core.HolderLookup.RegistryLookup registryLookup) implements ICustomHolderSet<T> {
    private UnsupportedOperationException refused(String member) {
        return new UnsupportedOperationException("NeoForge's AnyHolderSet." + member + " isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public HolderSetType type() {
        throw refused("type");
    }

    @Override
    public java.util.Iterator iterator() {
        throw refused("iterator");
    }

    @Override
    public java.util.stream.Stream stream() {
        throw refused("stream");
    }

    @Override
    public boolean contains(net.minecraft.core.Holder holder) {
        throw refused("contains");
    }

    public int size() {
        throw refused("size");
    }

    public java.util.Optional unwrapKey() {
        throw refused("unwrapKey");
    }

    @Override
    public String toString() {
        throw refused("toString");
    }
}
