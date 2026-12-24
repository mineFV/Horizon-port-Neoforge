package net.minecraft.world.inventory;

import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/**
 * The stand-in for the game's CraftingMenu: a crafting table's grid, what it makes and the player's inventory. Where a click moves a stack to is after
 * Horizon's own menu (MIT: crates/horizon-client/src/menu.rs, quick_move), observed (probe/StationProbe).
 */
public class CraftingMenu extends RecipeBookMenu<CraftingInput, CraftingRecipe> {
    public static final int RESULT_SLOT = 0;
    private static final int ROWS = 10;
    private static final int BAR = 37;
    private static final int END = 46;

    private final CraftingContainer craftSlots = new TransientCraftingContainer(this, 3, 3);
    private final ResultContainer resultSlots = new ResultContainer();
    private final ContainerLevelAccess access;
    private final Player player;

    public CraftingMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, ContainerLevelAccess.NULL);
    }

    public CraftingMenu(int containerId, Inventory playerInventory, ContainerLevelAccess access) {
        super(MenuType.CRAFTING, containerId);
        this.access = access;
        this.player = playerInventory.player;
        addSlot(new ResultSlot(playerInventory.player, craftSlots, resultSlots, 0, 124, 35));
        for (int row = 0; row < 3; row++) for (int column = 0; column < 3; column++) addSlot(new Slot(craftSlots, column + row * 3, 30 + column * 18, 17 + row * 18));
        for (int row = 0; row < 3; row++) for (int column = 0; column < 9; column++) addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
        for (int column = 0; column < 9; column++) addSlot(new Slot(playerInventory, column, 8 + column * 18, 142));
    }

    /** What the grid makes now, by the first recipe it is; none the player doesn't know in a world where only those do anything. */
    protected static void slotChangedCraftingGrid(AbstractContainerMenu menu, Level level, Player player, CraftingContainer craftSlots, ResultContainer resultSlots, RecipeHolder<CraftingRecipe> recipe) {
        CraftingInput input = craftSlots.asCraftInput();
        ItemStack result = ItemStack.EMPTY;
        Optional<RecipeHolder<CraftingRecipe>> found = level.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level, recipe);
        if (found.isPresent()) {
            RecipeHolder<CraftingRecipe> holder = found.get();
            boolean known = holder.value().isSpecial() || !level.getGameRules().getBoolean(GameRules.RULE_LIMITED_CRAFTING) || ((ServerPlayer) player).getRecipeBook().contains(holder);
            if (known) {
                resultSlots.setRecipeUsed(holder);
                result = holder.value().assemble(input, level.registryAccess());
            }
        }
        resultSlots.setItem(0, result);
    }

    @Override
    public void slotsChanged(Container inventory) {
        access.execute((level, pos) -> slotChangedCraftingGrid(this, level, player, craftSlots, resultSlots, null));
    }

    public void clearCraftingContent() {
        craftSlots.clearContent();
        resultSlots.clearContent();
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        access.execute((level, pos) -> clearContainer(player, craftSlots));
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, Blocks.CRAFTING_TABLE);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), before = stack.copy();
        if (index == RESULT_SLOT) {
            access.execute((level, pos) -> stack.getItem().onCraftedBy(stack, level, player));
            if (!moveItemStackTo(stack, ROWS, END, true)) return ItemStack.EMPTY;
            slot.onQuickCraft(stack, before);
        } else if (index >= ROWS && index < END) {
            if (!moveItemStackTo(stack, 1, ROWS, false) && !(index < BAR ? moveItemStackTo(stack, BAR, END, false) : moveItemStackTo(stack, ROWS, BAR, false))) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, ROWS, END, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == before.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        if (index == RESULT_SLOT) player.drop(stack, false);
        return before;
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return slot.container != resultSlots && super.canTakeItemForPickAll(stack, slot);
    }

    public int getResultSlotIndex() {
        return RESULT_SLOT;
    }

    public int getGridWidth() {
        return craftSlots.getWidth();
    }

    public int getGridHeight() {
        return craftSlots.getHeight();
    }

    public int getSize() {
        return 10;
    }

    public boolean shouldMoveToInventory(int slotIndex) {
        return slotIndex != getResultSlotIndex();
    }
}
