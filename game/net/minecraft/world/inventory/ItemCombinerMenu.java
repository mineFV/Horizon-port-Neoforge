package net.minecraft.world.inventory;

import java.util.List;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The stand-in for the game's ItemCombinerMenu: a menu that makes one thing of several, over the player's inventory. Where a click moves a
 * stack to is after Horizon's own menu (MIT: crates/horizon-client/src/menu.rs, quick_move), observed (probe/StationProbe).
 */
public abstract class ItemCombinerMenu extends AbstractContainerMenu {
    protected final ContainerLevelAccess access;
    protected final Player player;
    protected final Container inputSlots;
    private final List<Integer> inputSlotIndexes;
    protected final ResultContainer resultSlots = new ResultContainer();
    private final int resultSlotIndex;

    protected abstract boolean mayPickup(Player player, boolean hasStack);

    protected abstract void onTake(Player player, ItemStack stack);

    protected abstract boolean isValidBlock(BlockState state);

    public ItemCombinerMenu(MenuType<?> type, int containerId, Inventory playerInventory, ContainerLevelAccess access) {
        super(type, containerId);
        this.access = access;
        this.player = playerInventory.player;
        ItemCombinerMenuSlotDefinition definition = createInputSlotDefinitions();
        this.inputSlots = new HorizonMenuContainer(this, definition.getNumOfInputSlots());
        this.inputSlotIndexes = definition.getInputSlotIndexes();
        this.resultSlotIndex = definition.getResultSlotIndex();
        for (ItemCombinerMenuSlotDefinition.SlotDefinition slot : definition.getSlots()) addSlot(new HorizonCombinerSlot(this, inputSlots, slot, false));
        ItemCombinerMenuSlotDefinition.SlotDefinition result = definition.getResultSlot();
        addSlot(new HorizonCombinerSlot(this, resultSlots, result, true));
        for (int row = 0; row < 3; row++) for (int column = 0; column < 9; column++) addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
        for (int column = 0; column < 9; column++) addSlot(new Slot(playerInventory, column, 8 + column * 18, 142));
    }

    public abstract void createResult();

    protected abstract ItemCombinerMenuSlotDefinition createInputSlotDefinitions();

    @Override
    public void slotsChanged(Container inventory) {
        super.slotsChanged(inventory);
        if (inventory == inputSlots) createResult();
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        access.execute((level, pos) -> clearContainer(player, inputSlots));
    }

    @Override
    public boolean stillValid(Player player) {
        return access.evaluate((level, pos) -> isValidBlock(level.getBlockState(pos)) && player.canInteractWithBlock(pos, 4.0), true);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), before = stack.copy();
        int result = getResultSlot(), rows = result + 1, bar = rows + 27, end = bar + 9;
        if (index == result) {
            if (!moveItemStackTo(stack, rows, end, true)) return ItemStack.EMPTY;
            slot.onQuickCraft(stack, before);
        } else if (inputSlotIndexes.contains(index)) {
            if (!moveItemStackTo(stack, rows, end, false)) return ItemStack.EMPTY;
        } else if (canMoveIntoInputSlots(stack) && index >= rows && index < end) {
            if (!moveItemStackTo(stack, getSlotToQuickMoveTo(stack), result, false)) return ItemStack.EMPTY;
        } else if (index >= rows && index < bar) {
            if (!moveItemStackTo(stack, bar, end, false)) return ItemStack.EMPTY;
        } else if (index >= bar && index < end && !moveItemStackTo(stack, rows, bar, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == before.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return before;
    }

    protected boolean canMoveIntoInputSlots(ItemStack stack) {
        return true;
    }

    public int getSlotToQuickMoveTo(ItemStack stack) {
        return inputSlots.isEmpty() ? 0 : inputSlotIndexes.get(0);
    }

    public int getResultSlot() {
        return resultSlotIndex;
    }
}
