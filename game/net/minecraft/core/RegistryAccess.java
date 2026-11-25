package net.minecraft.core;

/** The stand-in for the game's RegistryAccess: its type alone, for the signatures that name it. */
public interface RegistryAccess extends HolderLookup.Provider {

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static interface Frozen extends net.minecraft.core.RegistryAccess {
    }
}
