package net.minecraft.world.item.crafting;

/** The stand-in for the game's RecipeInput: what a recipe is matched against (its items by index, how many). */
public interface RecipeInput {
    net.minecraft.world.item.ItemStack getItem(int index);

    int size();

    /** Observed: its items asked in their order, its size before each, until one isn't empty. */
    default boolean isEmpty() {
        for (int i = 0; i < size(); i++) if (!getItem(i).isEmpty()) return false;
        return true;
    }
}
