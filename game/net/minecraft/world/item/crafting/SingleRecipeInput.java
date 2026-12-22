package net.minecraft.world.item.crafting;

import net.minecraft.world.item.ItemStack;

/** The stand-in for the game's SingleRecipeInput: one stack to match, its one item at index 0 (observed: probe/CraftingProbe.java). */
public record SingleRecipeInput(ItemStack item) implements RecipeInput {
    @Override
    public ItemStack getItem(int index) {
        if (index != 0) throw new IllegalArgumentException("No item for index " + index);
        return item;
    }

    @Override
    public int size() {
        return 1;
    }
}
