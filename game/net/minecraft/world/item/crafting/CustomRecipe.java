package net.minecraft.world.item.crafting;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class CustomRecipe implements net.minecraft.world.item.crafting.CraftingRecipe {
    public CustomRecipe(net.minecraft.world.item.crafting.CraftingBookCategory p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.CustomRecipe.<init>");
    }
}
