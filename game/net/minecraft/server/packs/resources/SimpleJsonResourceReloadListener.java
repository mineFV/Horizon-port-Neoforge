package net.minecraft.server.packs.resources;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class SimpleJsonResourceReloadListener extends net.minecraft.server.packs.resources.SimplePreparableReloadListener {
    protected SimpleJsonResourceReloadListener() {
        super();
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener.<init>");
    }
}
