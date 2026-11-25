package net.minecraft.world.item.crafting;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public interface RecipeInput {
    net.minecraft.world.item.ItemStack getItem(int p0);
    int size();
}
