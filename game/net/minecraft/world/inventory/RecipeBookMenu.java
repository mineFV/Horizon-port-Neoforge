package net.minecraft.world.inventory;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class RecipeBookMenu extends net.minecraft.world.inventory.AbstractContainerMenu {
    protected RecipeBookMenu() {
        // no constructor of the superclass to call
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.RecipeBookMenu.<init>");
    }
}
