package net.minecraft.world.item.crafting;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class RecipeManager extends net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener {
    public RecipeManager(net.minecraft.core.HolderLookup.Provider p0) {
        super();
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.RecipeManager.<init>");
    }
    public java.util.Optional byKey(net.minecraft.resources.ResourceLocation p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.RecipeManager.byKey");
    }
    public java.util.List getAllRecipesFor(net.minecraft.world.item.crafting.RecipeType p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.RecipeManager.getAllRecipesFor");
    }
    public java.util.Optional getRecipeFor(net.minecraft.world.item.crafting.RecipeType p0, net.minecraft.world.item.crafting.RecipeInput p1, net.minecraft.world.level.Level p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.RecipeManager.getRecipeFor");
    }
}
