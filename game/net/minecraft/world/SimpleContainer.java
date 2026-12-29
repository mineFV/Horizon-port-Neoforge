package net.minecraft.world;

import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * The stand-in for the game's SimpleContainer: a list of stacks, observed (MenuSlotProbe, MenuProbe): empty past its ends, a
 * stack put in cut to the most its container holds, its text those it has. Mekanism makes its menu slots with an empty one.
 * Putting a stack where there is room, taking one kind out, its listeners and what it saves: observed (ContainerProbe).
 */
public class SimpleContainer implements Container, net.minecraft.world.inventory.StackedContentsCompatible {
    private final int size;
    public final NonNullList<ItemStack> items;

    public SimpleContainer(int size) {
        this.size = size;
        this.items = NonNullList.withSize(size, ItemStack.EMPTY);
    }

    public SimpleContainer(ItemStack... items) {
        this.size = items.length;
        this.items = NonNullList.of(ItemStack.EMPTY, items);
    }

    public NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    public int getContainerSize() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack s : items) if (!s.isEmpty()) return false;
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot >= 0 && slot < items.size() ? items.get(slot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack taken = slot >= 0 && slot < items.size() && !items.get(slot).isEmpty() && amount > 0 ? items.get(slot).split(amount) : ItemStack.EMPTY;
        if (!taken.isEmpty()) setChanged();
        return taken;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack there = items.get(slot);
        if (there.isEmpty()) return ItemStack.EMPTY;
        items.set(slot, ItemStack.EMPTY);
        return there;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (!stack.isEmpty() && stack.getCount() > getMaxStackSize(stack)) stack.setCount(getMaxStackSize(stack));
        setChanged();
    }

    private java.util.List<ContainerListener> listeners;

    public void addListener(ContainerListener listener) {
        if (listeners == null) listeners = new java.util.ArrayList<>();
        listeners.add(listener);
    }

    public void removeListener(ContainerListener listener) {
        if (listeners != null) listeners.remove(listener);
    }

    @Override
    public void setChanged() {
        if (listeners != null) for (ContainerListener listener : listeners) listener.containerChanged(this);
    }

    /** All it held, no empty one. */
    public java.util.List<ItemStack> removeAllItems() {
        java.util.List<ItemStack> all = new java.util.ArrayList<>();
        for (ItemStack stack : items) if (!stack.isEmpty()) all.add(stack);
        clearContent();
        return all;
    }

    /** So many of an item, from the last slot back. */
    public ItemStack removeItemType(net.minecraft.world.item.Item item, int amount) {
        ItemStack out = new ItemStack(item, 0);
        for (int i = size - 1; i >= 0 && out.getCount() < amount; i--) {
            ItemStack there = getItem(i);
            if (there.getItem() == item) out.grow(there.split(amount - out.getCount()).getCount());
        }
        if (!out.isEmpty()) setChanged();
        return out;
    }

    /** A stack put with those like it, then in the first empty slot; what found no room. */
    public ItemStack addItem(ItemStack stack) {
        if (stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack left = stack.copy();
        for (int i = 0; i < size && !left.isEmpty(); i++) {
            ItemStack there = getItem(i);
            if (!ItemStack.isSameItemSameComponents(there, left)) continue;
            int more = Math.min(left.getCount(), getMaxStackSize(there) - there.getCount());
            if (more <= 0) continue;
            there.grow(more);
            left.shrink(more);
            setChanged();
        }
        if (left.isEmpty()) return ItemStack.EMPTY;
        for (int i = 0; i < size; i++) {
            if (!getItem(i).isEmpty()) continue;
            setItem(i, left.copyAndClear());
            return ItemStack.EMPTY;
        }
        return left;
    }

    public boolean canAddItem(ItemStack stack) {
        for (ItemStack there : items) if (there.isEmpty() || ItemStack.isSameItemSameComponents(there, stack) && there.getCount() < there.getMaxStackSize()) return true;
        return false;
    }

    public void fromTag(net.minecraft.nbt.ListTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        clearContent();
        for (int i = 0; i < tag.size(); i++) ItemStack.parse(registries, tag.getCompound(i)).ifPresent(this::addItem);
    }

    public net.minecraft.nbt.ListTag createTag(net.minecraft.core.HolderLookup.Provider registries) {
        net.minecraft.nbt.ListTag tag = new net.minecraft.nbt.ListTag();
        for (ItemStack stack : items) if (!stack.isEmpty()) tag.add(stack.save(registries));
        return tag;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void clearContent() {
        items.clear();
        setChanged();
    }

    @Override
    public void fillStackedContents(net.minecraft.world.entity.player.StackedContents contents) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.SimpleContainer.fillStackedContents");
    }

    @Override
    public String toString() {
        java.util.List<ItemStack> there = new java.util.ArrayList<>();
        for (ItemStack s : items) if (!s.isEmpty()) there.add(s);
        return there.toString();
    }
}
