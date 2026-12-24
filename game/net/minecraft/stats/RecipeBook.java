package net.minecraft.stats;

import net.minecraft.world.item.crafting.RecipeHolder;

/** The stand-in for the game's RecipeBook: the recipes a player knows, Horizon's own. */
public class RecipeBook {
    /** Whose, as Horizon's questions name them; null for no one there: they know none. */
    private final String horizonKey;

    RecipeBook(String horizonKey) {
        this.horizonKey = horizonKey;
    }

    public boolean contains(RecipeHolder<?> recipe) {
        if (recipe == null || horizonKey == null) return false;
        String knows = net.minecraft.world.level.HorizonAsk.ask("knowsrecipe " + horizonKey + " " + recipe.id());
        if (knows == null) throw new IllegalStateException("no world answers what recipes a player knows");
        return knows.equals("true");
    }
}
