package net.minecraft.world;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

/** The stand-in for the game's ContainerHelper: a container's stacks taken from its list, and saved in it (observed: StorageProbe). */
public class ContainerHelper {
    public static final String TAG_ITEMS = "Items";

    public ContainerHelper() {}

    public static ItemStack removeItem(List<ItemStack> stacks, int index, int amount) {
        return index >= 0 && index < stacks.size() && !stacks.get(index).isEmpty() && amount > 0 ? stacks.get(index).split(amount) : ItemStack.EMPTY;
    }

    public static ItemStack takeItem(List<ItemStack> stacks, int index) {
        return index >= 0 && index < stacks.size() ? stacks.set(index, ItemStack.EMPTY) : ItemStack.EMPTY;
    }

    public static CompoundTag saveAllItems(CompoundTag tag, NonNullList<ItemStack> items, HolderLookup.Provider registries) {
        return saveAllItems(tag, items, true, registries);
    }

    /** Those there are, each with its slot; `alwaysPutTag`: a list of none too. */
    public static CompoundTag saveAllItems(CompoundTag tag, NonNullList<ItemStack> items, boolean alwaysPutTag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (int i = 0; i < items.size(); i++) {
            ItemStack stack = items.get(i);
            if (stack.isEmpty()) continue;
            CompoundTag one = new CompoundTag();
            one.putByte("Slot", (byte) i);
            list.add(stack.save(registries, one));
        }
        if (!list.isEmpty() || alwaysPutTag) tag.put(TAG_ITEMS, list);
        return tag;
    }

    public static void loadAllItems(CompoundTag tag, NonNullList<ItemStack> items, HolderLookup.Provider registries) {
        ListTag list = tag.getList(TAG_ITEMS, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag one = list.getCompound(i);
            int slot = one.getByte("Slot") & 255;
            if (slot < items.size()) items.set(slot, ItemStack.parse(registries, one).orElse(ItemStack.EMPTY));
        }
    }

    /** As many as `maxCount` of those that match gone, or counted alone with `simulate`; all of them below zero. */
    public static int clearOrCountMatchingItems(Container container, Predicate<ItemStack> matches, int maxCount, boolean simulate) {
        int found = 0;
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            int here = clearOrCountMatchingItems(stack, matches, maxCount - found, simulate);
            if (here > 0 && !simulate && stack.isEmpty()) container.setItem(i, ItemStack.EMPTY);
            found += here;
        }
        return found;
    }

    public static int clearOrCountMatchingItems(ItemStack stack, Predicate<ItemStack> matches, int maxCount, boolean simulate) {
        if (stack.isEmpty() || !matches.test(stack)) return 0;
        if (simulate) return stack.getCount();
        int gone = maxCount < 0 ? stack.getCount() : Math.min(maxCount, stack.getCount());
        stack.shrink(gone);
        return gone;
    }
}
