package net.minecraft.core;

/** The stand-in for the game's HolderOwner: whose holders they are, a registry's lookup's (Registry.holderOwner). */
public interface HolderOwner<T> {
    /** Observed (RegistryCodecProbe): whether it is that owner. */
    default boolean canSerializeIn(HolderOwner<T> owner) {
        return owner == this;
    }
}
