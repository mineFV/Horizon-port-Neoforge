package net.neoforged.neoforge.registries.holdersets;

/** The stand-in for NeoForge's ICustomHolderSet: a holder set of NeoForge's own, of a kind. */
public interface ICustomHolderSet<T> extends net.minecraft.core.HolderSet<T> {
    HolderSetType type();
}
