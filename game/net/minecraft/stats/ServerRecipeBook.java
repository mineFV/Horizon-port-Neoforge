package net.minecraft.stats;

/** The stand-in for the game's ServerRecipeBook: a server's player's. */
public class ServerRecipeBook extends RecipeBook {
    /** Not the game's constructor: the player's, by what Horizon's questions name them by. */
    public ServerRecipeBook(String horizonKey) {
        super(horizonKey);
    }
}
