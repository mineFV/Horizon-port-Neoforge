package net.minecraft.server.packs.resources;

/**
 * The stand-in for the game's SimplePreparableReloadListener: its supertypes. The bridge's recipe manager
 * (net.minecraft.world.item.crafting.RecipeManager.horizonMade) is one; loading resources again is Horizon's.
 */
public abstract class SimplePreparableReloadListener extends net.neoforged.neoforge.resource.ContextAwareReloadListener implements net.minecraft.server.packs.resources.PreparableReloadListener {
    public SimplePreparableReloadListener() {
        super();
    }
}
