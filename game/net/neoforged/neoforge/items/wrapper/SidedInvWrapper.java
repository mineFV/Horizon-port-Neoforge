package net.neoforged.neoforge.items.wrapper;

import net.minecraft.core.Direction;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

/** The stand-in for NeoForge's SidedInvWrapper: what one side of a container reaches, as an item handler; all of it, by its own slots, for no side (observed: StorageProbe). */
public class SidedInvWrapper implements IItemHandlerModifiable {
    protected final WorldlyContainer inv;
    protected final Direction side;

    public SidedInvWrapper(WorldlyContainer inv, Direction side) {
        this.inv = inv;
        this.side = side;
    }

    /** The container's slot behind the side's n-th; -1 for none. */
    public static int getSlot(WorldlyContainer inv, int slot, Direction side) {
        if (side == null) return slot;
        int[] reached = inv.getSlotsForFace(side);
        return slot < reached.length ? reached[slot] : -1;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o != null && getClass() == o.getClass() && inv.equals(((SidedInvWrapper) o).inv) && side == ((SidedInvWrapper) o).side;
    }

    @Override
    public int hashCode() {
        return 31 * inv.hashCode() + (side == null ? 0 : side.hashCode());
    }

    @Override
    public int getSlots() {
        return side == null ? inv.getContainerSize() : inv.getSlotsForFace(side).length;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        int at = getSlot(inv, slot, side);
        return at == -1 ? ItemStack.EMPTY : inv.getItem(at);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) return ItemStack.EMPTY;
        int at = getSlot(inv, slot, side);
        if (at == -1) return stack;
        ItemStack there = inv.getItem(at);
        int room = Math.min(stack.getMaxStackSize(), getSlotLimit(slot));
        if (!there.isEmpty()) {
            if (there.getCount() >= Math.min(there.getMaxStackSize(), getSlotLimit(slot)) || !ItemStack.isSameItemSameComponents(stack, there)) return stack;
            room -= there.getCount();
        }
        if (!inv.canPlaceItemThroughFace(at, stack, side) || !inv.canPlaceItem(at, stack)) return stack;
        int put = Math.min(room, stack.getCount());
        if (!simulate) setInventorySlotContents(at, stack.copyWithCount(put + there.getCount()));
        return put == stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - put);
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        int at = getSlot(inv, slot, side);
        if (at != -1) setInventorySlotContents(at, stack);
    }

    private void setInventorySlotContents(int at, ItemStack stack) {
        inv.setChanged();
        inv.setItem(at, stack);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (amount == 0) return ItemStack.EMPTY;
        int at = getSlot(inv, slot, side);
        if (at == -1) return ItemStack.EMPTY;
        ItemStack there = inv.getItem(at);
        if (there.isEmpty() || side != null && !inv.canTakeItemThroughFace(at, there, side)) return ItemStack.EMPTY;
        if (simulate) return there.copyWithCount(Math.min(there.getCount(), amount));
        ItemStack out = inv.removeItem(at, Math.min(there.getCount(), amount));
        inv.setChanged();
        return out;
    }

    @Override
    public int getSlotLimit(int slot) {
        return inv.getMaxStackSize();
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        int at = getSlot(inv, slot, side);
        return at != -1 && inv.canPlaceItem(at, stack);
    }
}
