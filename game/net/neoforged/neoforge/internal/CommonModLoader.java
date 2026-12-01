package net.neoforged.neoforge.internal;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class CommonModLoader {
    public CommonModLoader() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.internal.CommonModLoader.<init>");
    }
}
