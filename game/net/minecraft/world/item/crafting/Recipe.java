package net.minecraft.world.item.crafting;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * The stand-in for the game's Recipe: what a recipe answers, its defaults observed (RecipeProbe). How the game's data
 * files are read into recipes is RecipeManager's.
 */
public interface Recipe<T extends RecipeInput> {
    boolean matches(T input, Level level);

    ItemStack assemble(T input, HolderLookup.Provider registries);

    boolean canCraftInDimensions(int width, int height);

    ItemStack getResultItem(HolderLookup.Provider registries);

    /** Observed: a list as long as the input, holding what each of its items leaves behind (a bucket). */
    default NonNullList<ItemStack> getRemainingItems(T input) {
        NonNullList<ItemStack> left = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        for (int i = 0; i < left.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.hasCraftingRemainingItem()) left.set(i, stack.getCraftingRemainingItem());
        }
        return left;
    }

    /** Observed: none, a new list each time. */
    default NonNullList<Ingredient> getIngredients() {
        return NonNullList.create();
    }

    default boolean isSpecial() {
        return false;
    }

    default boolean showNotification() {
        return true;
    }

    default String getGroup() {
        return "";
    }

    default ItemStack getToastSymbol() {
        return new ItemStack(Items.CRAFTING_TABLE);
    }

    RecipeSerializer<?> getSerializer();

    RecipeType<?> getType();

    /** Observed: without an ingredient, or with one that has no items. */
    default boolean isIncomplete() {
        NonNullList<Ingredient> ingredients = getIngredients();
        if (ingredients.isEmpty()) return true;
        for (Ingredient ingredient : ingredients) if (ingredient.hasNoItems()) return true;
        return false;
    }
}
