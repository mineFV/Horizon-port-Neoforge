package net.neoforged.neoforge.items.wrapper;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

/** The stand-in for NeoForge's InvWrapper: a container of the game's as an item handler (observed, EntityProbe). */
public class InvWrapper implements IItemHandlerModifiable {
    private final Container inv;

    public InvWrapper(Container inv) {
        this.inv = inv;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o != null && getClass() == o.getClass() && getInv().equals(((InvWrapper) o).getInv());
    }

    @Override
    public int hashCode() {
        return getInv().hashCode();
    }

    @Override
    public int getSlots() {
        return getInv().getContainerSize();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return getInv().getItem(slot);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack there = getInv().getItem(slot);
        int room = Math.min(stack.getMaxStackSize(), getSlotLimit(slot));
        if (!there.isEmpty()) {
            if (there.getCount() >= Math.min(there.getMaxStackSize(), getSlotLimit(slot)) || !ItemStack.isSameItemSameComponents(stack, there)) return stack;
            room -= there.getCount();
        }
        if (!getInv().canPlaceItem(slot, stack)) return stack;
        int put = Math.min(room, stack.getCount());
        if (!simulate) {
            ItemStack now = stack.copyWithCount(put + there.getCount());
            getInv().setItem(slot, now);
            getInv().setChanged();
        }
        return put == stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - put);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        ItemStack there = amount == 0 ? ItemStack.EMPTY : getInv().getItem(slot);
        if (there.isEmpty()) return ItemStack.EMPTY;
        int took = Math.min(there.getCount(), simulate ? amount : Math.min(there.getMaxStackSize(), amount));
        if (simulate) return there.copyWithCount(took);
        ItemStack out = getInv().removeItem(slot, took);
        getInv().setChanged();
        return out;
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        getInv().setItem(slot, stack);
    }

    @Override
    public int getSlotLimit(int slot) {
        return getInv().getMaxStackSize();
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return getInv().canPlaceItem(slot, stack);
    }

    public Container getInv() {
        return inv;
    }
}
