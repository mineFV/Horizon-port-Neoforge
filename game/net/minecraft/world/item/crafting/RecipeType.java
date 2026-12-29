package net.minecraft.world.item.crafting;

/**
 * The stand-in for the game's RecipeType: a kind of recipe, and the game's seven, each an object of its own whose text
 * is its name (observed, `standins`), held by BuiltInRegistries.RECIPE_TYPE under the game's namespace
 * (HorizonRecipeTypes), as the game registers them. Registering one more in the game's own registry (register) isn't
 * here: a mod makes its own kinds (simple) and registers them itself.
 */
public interface RecipeType<T extends Recipe<?>> {
    RecipeType<CraftingRecipe> CRAFTING = make("crafting");
    RecipeType<SmeltingRecipe> SMELTING = make("smelting");
    RecipeType<AbstractCookingRecipe> BLASTING = make("blasting");
    RecipeType<AbstractCookingRecipe> SMOKING = make("smoking");
    RecipeType<?> CAMPFIRE_COOKING = make("campfire_cooking");
    RecipeType<?> STONECUTTING = make("stonecutting");
    RecipeType<?> SMITHING = make("smithing");

    /** One of the game's: an object of a class of its own (RecipeType$1), its text its name. */
    private static <T extends Recipe<?>> RecipeType<T> make(String identifier) {
        return new RecipeType<T>() {
            @Override
            public String toString() {
                return identifier;
            }
        };
    }

    /** One of a mod's: an object of another class of its own (RecipeType$2), its text its id's as it is made (observed, RecipeProbe). */
    static <T extends Recipe<?>> RecipeType<T> simple(net.minecraft.resources.ResourceLocation name) {
        String text = name.toString();
        return new RecipeType<T>() {
            @Override
            public String toString() {
                return text;
            }
        };
    }
}
