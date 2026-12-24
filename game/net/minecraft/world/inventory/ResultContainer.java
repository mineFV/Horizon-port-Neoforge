package net.minecraft.world.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

/** The stand-in for the game's ResultContainer: the one stack a menu makes, taken whole, whatever the slot asked for (observed: probe/StationProbe). */
public class ResultContainer implements Container, RecipeCraftingHolder {
    private ItemStack made = ItemStack.EMPTY;
    private RecipeHolder<?> recipeUsed;

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return made.isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return made;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return removeItemNoUpdate(slot);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack taken = made;
        made = ItemStack.EMPTY;
        return taken;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        made = stack;
    }

    @Override
    public void setChanged() {}

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void clearContent() {
        made = ItemStack.EMPTY;
    }

    @Override
    public void setRecipeUsed(RecipeHolder<?> recipe) {
        recipeUsed = recipe;
    }

    @Override
    public RecipeHolder<?> getRecipeUsed() {
        return recipeUsed;
    }
}
