package net.neoforged.neoforge.client.event;

import net.minecraft.world.item.crafting.RecipeManager;

/** The stand-in for NeoForge's RecipesUpdatedEvent, on NeoForge.EVENT_BUS once a client has the recipes of the server it is on, another game's (HorizonBridge.dataReceived). */
public class RecipesUpdatedEvent extends net.neoforged.bus.api.Event {
    private final RecipeManager recipes;

    public RecipesUpdatedEvent(RecipeManager recipes) {
        this.recipes = recipes;
    }

    public RecipeManager getRecipeManager() {
        return recipes;
    }
}
