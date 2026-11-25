package net.neoforged.neoforge.resource;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class ContextAwareReloadListener implements net.minecraft.server.packs.resources.PreparableReloadListener {
    public ContextAwareReloadListener() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.resource.ContextAwareReloadListener.<init>");
    }
}
