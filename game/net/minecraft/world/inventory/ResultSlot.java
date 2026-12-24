package net.minecraft.world.inventory;

import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * The stand-in for the game's ResultSlot: what a crafting grid makes. What taking it uses up is after Horizon's own menu (MIT:
 * crates/horizon-client/src/menu.rs, on_take), observed (probe/StationProbe).
 */
public class ResultSlot extends Slot {
    private final CraftingContainer craftSlots;
    private final Player player;
    private int removeCount;

    public ResultSlot(Player player, CraftingContainer craftSlots, Container container, int slot, int xPosition, int yPosition) {
        super(container, slot, xPosition, yPosition);
        this.player = player;
        this.craftSlots = craftSlots;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return false;
    }

    @Override
    public ItemStack remove(int amount) {
        if (hasItem()) removeCount += Math.min(amount, getItem().getCount());
        return super.remove(amount);
    }

    @Override
    protected void onQuickCraft(ItemStack stack, int amount) {
        removeCount += amount;
        checkTakeAchievements(stack);
    }

    @Override
    protected void onSwapCraft(int numItemsCrafted) {
        removeCount += numItemsCrafted;
    }

    /** The stack is told it was crafted, and the player knows its recipe from then on. */
    @Override
    protected void checkTakeAchievements(ItemStack stack) {
        if (removeCount > 0) stack.onCraftedBy(player.level(), player, removeCount);
        if (container instanceof RecipeCraftingHolder made) made.awardUsedRecipes(player, craftSlots.getItems());
        removeCount = 0;
    }

    @Override
    public void onTake(Player player, ItemStack stack) {
        checkTakeAchievements(stack);
        CraftingInput.Positioned grid = craftSlots.asPositionedCraftInput();
        CraftingInput input = grid.input();
        net.neoforged.neoforge.common.CommonHooks.setCraftingPlayer(player);
        NonNullList<ItemStack> remains = player.level().getRecipeManager().getRemainingItemsFor(RecipeType.CRAFTING, input, player.level());
        net.neoforged.neoforge.common.CommonHooks.setCraftingPlayer(null);
        for (int row = 0; row < input.height(); row++) {
            for (int column = 0; column < input.width(); column++) {
                int cell = column + grid.left() + (row + grid.top()) * craftSlots.getWidth();
                ItemStack there = craftSlots.getItem(cell), left = remains.get(column + row * input.width());
                if (!there.isEmpty()) {
                    craftSlots.removeItem(cell, 1);
                    there = craftSlots.getItem(cell);
                }
                if (left.isEmpty()) continue;
                if (there.isEmpty()) {
                    craftSlots.setItem(cell, left);
                } else if (ItemStack.isSameItemSameComponents(there, left)) {
                    left.grow(there.getCount());
                    craftSlots.setItem(cell, left);
                } else if (!this.player.getInventory().add(left)) {
                    this.player.drop(left, false);
                }
            }
        }
    }

    @Override
    public boolean isFake() {
        return true;
    }
}
