package net.minecraft.world.item.crafting;

/** The stand-in for the game's RecipeInput: what a recipe is matched against (its items by index, how many). */
public interface RecipeInput {
    net.minecraft.world.item.ItemStack getItem(int index);

    int size();

    /** The game's default asks its items: not observed yet, refused (an input of the mod's gives its own answer). */
    default boolean isEmpty() {
        throw new UnsupportedOperationException("RecipeInput.isEmpty's default isn't modelled (horizon-port-neoforge)");
    }
}
