package net.minecraft.server.packs.resources;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class SimplePreparableReloadListener extends net.neoforged.neoforge.resource.ContextAwareReloadListener implements net.minecraft.server.packs.resources.PreparableReloadListener {
    public SimplePreparableReloadListener() {
        super();
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.packs.resources.SimplePreparableReloadListener.<init>");
    }
}
