package net.minecraft.world.inventory;

import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

/** The stand-in for the game's RecipeCraftingHolder: what remembers the recipe it last made something by. */
public interface RecipeCraftingHolder {
    void setRecipeUsed(RecipeHolder<?> recipe);

    RecipeHolder<?> getRecipeUsed();

    /** Observed: the player is told of the recipe, and knows it from then on; one worked out in code isn't one to know. */
    default void awardUsedRecipes(Player player, List<ItemStack> items) {
        RecipeHolder<?> recipe = getRecipeUsed();
        if (recipe == null) return;
        player.triggerRecipeCrafted(recipe, items);
        if (recipe.value().isSpecial()) return;
        player.awardRecipes(List.of(recipe));
        setRecipeUsed(null);
    }
}
