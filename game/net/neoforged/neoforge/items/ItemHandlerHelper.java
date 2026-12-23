package net.neoforged.neoforge.items;

import net.minecraft.world.item.ItemStack;

/** The stand-in for NeoForge's ItemHandlerHelper: a stack put in a handler (observed: probe/MatcherProbe). */
public class ItemHandlerHelper {
    /** In the first slots that take some of it; what is left. */
    public static ItemStack insertItem(IItemHandler dest, ItemStack stack, boolean simulate) {
        if (dest == null || stack.isEmpty()) return stack;
        for (int i = 0; i < dest.getSlots(); i++) {
            stack = dest.insertItem(i, stack, simulate);
            if (stack.isEmpty()) return ItemStack.EMPTY;
        }
        return stack;
    }

    /** On those of its kind first, then in the slots with nothing; what is left. */
    public static ItemStack insertItemStacked(IItemHandler inventory, ItemStack stack, boolean simulate) {
        if (inventory == null || stack.isEmpty()) return stack;
        if (!stack.isStackable()) return insertItem(inventory, stack, simulate);
        int slots = inventory.getSlots();
        for (int i = 0; i < slots; i++) {
            if (!ItemStack.isSameItemSameComponents(inventory.getStackInSlot(i), stack)) continue;
            stack = inventory.insertItem(i, stack, simulate);
            if (stack.isEmpty()) return stack;
        }
        for (int i = 0; i < slots; i++) {
            if (!inventory.getStackInSlot(i).isEmpty()) continue;
            stack = inventory.insertItem(i, stack, simulate);
            if (stack.isEmpty()) return stack;
        }
        return stack;
    }
}
