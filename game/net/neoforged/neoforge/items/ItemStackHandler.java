package net.neoforged.neoforge.items;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.INBTSerializable;

/** The stand-in for NeoForge's ItemStackHandler: a list of stacks as an item handler, which most mods' machines keep their items in (observed: HandlerProbe). */
public class ItemStackHandler implements IItemHandler, IItemHandlerModifiable, INBTSerializable<CompoundTag> {
    protected NonNullList<ItemStack> stacks;

    public ItemStackHandler() {
        this(1);
    }

    public ItemStackHandler(int size) {
        this(NonNullList.withSize(size, ItemStack.EMPTY));
    }

    public ItemStackHandler(NonNullList<ItemStack> stacks) {
        this.stacks = stacks;
    }

    public void setSize(int size) {
        stacks = NonNullList.withSize(size, ItemStack.EMPTY);
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        validateSlotIndex(slot);
        stacks.set(slot, stack);
        onContentsChanged(slot);
    }

    @Override
    public int getSlots() {
        return stacks.size();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        validateSlotIndex(slot);
        return stacks.get(slot);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) return ItemStack.EMPTY;
        if (!isItemValid(slot, stack)) return stack;
        validateSlotIndex(slot);
        ItemStack there = stacks.get(slot);
        if (!there.isEmpty() && !ItemStack.isSameItemSameComponents(stack, there)) return stack;
        int fits = getStackLimit(slot, stack) - there.getCount();
        if (fits <= 0) return stack;
        int put = Math.min(fits, stack.getCount());
        if (!simulate) {
            if (there.isEmpty()) stacks.set(slot, put < stack.getCount() ? stack.copyWithCount(put) : stack);
            else there.grow(put);
            onContentsChanged(slot);
        }
        return put < stack.getCount() ? stack.copyWithCount(stack.getCount() - put) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (amount == 0) return ItemStack.EMPTY;
        validateSlotIndex(slot);
        ItemStack there = stacks.get(slot);
        if (there.isEmpty()) return ItemStack.EMPTY;
        int most = Math.min(amount, there.getMaxStackSize());
        if (there.getCount() <= most) {
            if (simulate) return there.copy();
            stacks.set(slot, ItemStack.EMPTY);
            onContentsChanged(slot);
            return there;
        }
        if (!simulate) {
            stacks.set(slot, there.copyWithCount(there.getCount() - most));
            onContentsChanged(slot);
        }
        return there.copyWithCount(most);
    }

    @Override
    public int getSlotLimit(int slot) {
        return 99;
    }

    protected int getStackLimit(int slot, ItemStack stack) {
        return Math.min(getSlotLimit(slot), stack.getMaxStackSize());
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return true;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        ListTag items = new ListTag();
        for (int i = 0; i < stacks.size(); i++) {
            ItemStack stack = stacks.get(i);
            if (stack.isEmpty()) continue;
            CompoundTag at = new CompoundTag();
            at.putInt("Slot", i);
            items.add(stack.save(provider, at));
        }
        CompoundTag tag = new CompoundTag();
        tag.put("Items", items);
        tag.putInt("Size", stacks.size());
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
        setSize(nbt.contains("Size", Tag.TAG_INT) ? nbt.getInt("Size") : stacks.size());
        ListTag items = nbt.getList("Items", Tag.TAG_COMPOUND);
        for (int i = 0; i < items.size(); i++) {
            CompoundTag at = items.getCompound(i);
            int slot = at.getInt("Slot");
            if (slot >= 0 && slot < stacks.size()) ItemStack.parse(provider, at).ifPresent(stack -> stacks.set(slot, stack));
        }
        onLoad();
    }

    protected void validateSlotIndex(int slot) {
        if (slot < 0 || slot >= stacks.size()) throw new RuntimeException("Slot " + slot + " not in valid range - [0," + stacks.size() + ")");
    }

    protected void onLoad() {}

    protected void onContentsChanged(int slot) {}
}
