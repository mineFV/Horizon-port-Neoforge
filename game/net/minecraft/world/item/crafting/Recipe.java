package net.minecraft.world.item.crafting;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public interface Recipe {
    default boolean isIncomplete() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.Recipe.isIncomplete");
    }
    default boolean isSpecial() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.Recipe.isSpecial");
    }
}
