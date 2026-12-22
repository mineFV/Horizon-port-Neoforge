package net.minecraft.world.item.crafting;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.HorizonRegistries;

/** The stand-in for the game's SmeltingRecipe: a furnace's (observed: RecipeProbe). */
public class SmeltingRecipe extends AbstractCookingRecipe {
    public SmeltingRecipe(String group, CookingBookCategory category, Ingredient ingredient, ItemStack result, float experience, int cookingTime) {
        super(RecipeType.SMELTING, group, category, ingredient, result, experience, cookingTime);
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(HorizonRegistries.item("minecraft:furnace"));
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializer.SMELTING_RECIPE;
    }
}
