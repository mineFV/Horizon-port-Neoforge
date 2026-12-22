package net.minecraft.world.item.crafting;

/**
 * The stand-in for the game's RecipeManager: the one the bridge's server has (MinecraftServer.getRecipeManager). Its
 * recipes aren't read yet: only what it gives an empty input is modelled, the rest refuses.
 */
public class RecipeManager extends net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener {
    /** The bridge's (horizonMade). */
    private RecipeManager() {}

    /** The game's own, reading a server's recipes for itself: refused. */
    public RecipeManager(net.minecraft.core.HolderLookup.Provider p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.RecipeManager.<init>");
    }

    /** Not the game's: the recipe manager of Horizon's server. */
    public static RecipeManager horizonMade() {
        return new RecipeManager();
    }

    public java.util.Optional byKey(net.minecraft.resources.ResourceLocation p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.RecipeManager.byKey");
    }

    public java.util.List getAllRecipesFor(net.minecraft.world.item.crafting.RecipeType p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.RecipeManager.getAllRecipesFor");
    }

    /** Observed (probe/CraftingProbe.java): no recipe for an empty input, whatever the kind and the level (null ones too). */
    public java.util.Optional getRecipeFor(net.minecraft.world.item.crafting.RecipeType p0, net.minecraft.world.item.crafting.RecipeInput p1, net.minecraft.world.level.Level p2) {
        if (p1.isEmpty()) return java.util.Optional.empty();
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.RecipeManager.getRecipeFor");
    }
}
