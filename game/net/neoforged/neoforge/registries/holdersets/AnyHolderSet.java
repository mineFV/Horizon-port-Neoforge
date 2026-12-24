package net.neoforged.neoforge.registries.holdersets;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.TagKey;

/**
 * The stand-in for NeoForge's AnyHolderSet: every holder of a registry, by its lookup (made, as Mekanism's tools'
 * rules make it); which holders that is isn't modelled (each question refuses), its equality a record's.
 */
public record AnyHolderSet<T>(HolderLookup.RegistryLookup<T> registryLookup) implements ICustomHolderSet<T> {
    private UnsupportedOperationException refused(String member) {
        return new UnsupportedOperationException("NeoForge's AnyHolderSet." + member + " isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public HolderSetType type() {
        throw refused("type");
    }

    @Override
    public java.util.Iterator<Holder<T>> iterator() {
        throw refused("iterator");
    }

    @Override
    public java.util.stream.Stream<Holder<T>> stream() {
        throw refused("stream");
    }

    @Override
    public com.mojang.datafixers.util.Either<TagKey<T>, java.util.List<Holder<T>>> unwrap() {
        throw refused("unwrap");
    }

    @Override
    public Holder<T> get(int index) {
        throw refused("get");
    }

    /** Observed (ToolProbe): every holder, wherever it is from. */
    @Override
    public boolean contains(Holder<T> holder) {
        return true;
    }

    @Override
    public int size() {
        throw refused("size");
    }

    @Override
    public java.util.Optional<TagKey<T>> unwrapKey() {
        throw refused("unwrapKey");
    }

    @Override
    public String toString() {
        throw refused("toString");
    }
}
