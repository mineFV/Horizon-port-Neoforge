package net.minecraft.world.item.crafting;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class ShapedRecipe implements net.minecraft.world.item.crafting.CraftingRecipe {
    public net.minecraft.world.item.crafting.ShapedRecipePattern pattern;
    public ShapedRecipe(java.lang.String p0, net.minecraft.world.item.crafting.CraftingBookCategory p1, net.minecraft.world.item.crafting.ShapedRecipePattern p2, net.minecraft.world.item.ItemStack p3, boolean p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.ShapedRecipe.<init>");
    }
    public boolean canCraftInDimensions(int p0, int p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.ShapedRecipe.canCraftInDimensions");
    }
    public net.minecraft.world.item.crafting.CraftingBookCategory category() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.ShapedRecipe.category");
    }
    public java.lang.String getGroup() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.ShapedRecipe.getGroup");
    }
    public int getHeight() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.ShapedRecipe.getHeight");
    }
    public net.minecraft.core.NonNullList<net.minecraft.world.item.crafting.Ingredient> getIngredients() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.ShapedRecipe.getIngredients");
    }
    public net.minecraft.world.item.ItemStack getResultItem(net.minecraft.core.HolderLookup.Provider p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.ShapedRecipe.getResultItem");
    }
    public int getWidth() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.ShapedRecipe.getWidth");
    }
    public boolean isIncomplete() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.ShapedRecipe.isIncomplete");
    }
    public net.minecraft.world.item.ItemStack assemble(net.minecraft.world.item.crafting.CraftingInput p0, net.minecraft.core.HolderLookup.Provider p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.ShapedRecipe.assemble");
    }
    public net.minecraft.world.item.crafting.RecipeSerializer<?> getSerializer() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.ShapedRecipe.getSerializer");
    }
    public boolean matches(net.minecraft.world.item.crafting.CraftingInput p0, net.minecraft.world.level.Level p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.ShapedRecipe.matches");
    }
    public boolean showNotification() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.ShapedRecipe.showNotification");
    }
}
