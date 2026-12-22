package net.minecraft.world.item.crafting;

/** The stand-in for the game's CraftingRecipe: a recipe matched against a crafting grid. */
public interface CraftingRecipe extends Recipe<CraftingInput> {
    @Override
    default RecipeType<?> getType() {
        return RecipeType.CRAFTING;
    }

    CraftingBookCategory category();
}
