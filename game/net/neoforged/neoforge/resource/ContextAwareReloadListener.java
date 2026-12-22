package net.neoforged.neoforge.resource;

/**
 * The stand-in for NeoForge's ContextAwareReloadListener: its supertype alone. The bridge's recipe manager is one; what
 * NeoForge gives it as its data load again (conditions, registries) isn't here, loading resources being Horizon's.
 */
public abstract class ContextAwareReloadListener implements net.minecraft.server.packs.resources.PreparableReloadListener {
    public ContextAwareReloadListener() {}
}
