package net.minecraft.server;

import net.minecraft.world.item.crafting.RecipeManager;

/**
 * The stand-in for the game's ReloadableServerResources: what a server's data is read into, given to
 * AddReloadListenerEvent. Its recipe manager; what a mod names of the rest isn't there.
 */
public class ReloadableServerResources {
    private final RecipeManager recipes;

    private ReloadableServerResources(RecipeManager recipes) {
        this.recipes = recipes;
    }

    /** The bridge's, for the recipe manager the data is read into. Not the game's API. */
    public static ReloadableServerResources horizonMade(RecipeManager recipes) {
        return new ReloadableServerResources(recipes);
    }

    public RecipeManager getRecipeManager() {
        return recipes;
    }
}
