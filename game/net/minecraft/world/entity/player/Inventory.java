package net.minecraft.world.entity.player;

import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/**
 * The stand-in for the game's Inventory: a player's 36 slots, the armour's four and the off hand's, observed (MenuProbe). A
 * player of Horizon's (HorizonPlayer) has one that says it doesn't know what they hold.
 */
public class Inventory implements Container, net.minecraft.world.Nameable {
    public static final int INVENTORY_SIZE = 36;
    private static final int SELECTION_SIZE = 9;
    public static final int SLOT_OFFHAND = 40;
    public static final int NOT_FOUND_INDEX = -1;

    public final NonNullList<ItemStack> items;
    public final NonNullList<ItemStack> armor;
    public final NonNullList<ItemStack> offhand;
    public int selected;
    public final Player player;
    private int timesChanged;

    public Inventory(Player player) {
        this.player = player;
        this.items = NonNullList.withSize(INVENTORY_SIZE, ItemStack.EMPTY);
        this.armor = NonNullList.withSize(4, ItemStack.EMPTY);
        this.offhand = NonNullList.withSize(1, ItemStack.EMPTY);
    }

    private Inventory(Player player, Inventory of) {
        this.player = player;
        this.items = of.items;
        this.armor = of.armor;
        this.offhand = of.offhand;
    }

    /** Not the game's: a client's player's, of what their server's has: the very same slots (LocalPlayer). */
    public static Inventory horizonOver(Player player, Inventory of) {
        return new Inventory(player, of);
    }

    public ItemStack getSelected() {
        return isHotbarSlot(selected) ? getItem(selected) : ItemStack.EMPTY;
    }

    public static int getSelectionSize() {
        return SELECTION_SIZE;
    }

    public static boolean isHotbarSlot(int index) {
        return index >= 0 && index < SELECTION_SIZE;
    }

    public int getFreeSlot() {
        for (int i = 0; i < INVENTORY_SIZE; i++) if (getItem(i).isEmpty()) return i;
        return -1;
    }

    // ---- what is put in it: after Horizon's own (horizon-world's inventory_pickup, MIT), observed (probe/InventoryProbe.java) ----

    /** Whether some of the stack can join what is in a slot. */
    private boolean takesMore(ItemStack there, ItemStack stack) {
        return !there.isEmpty() && ItemStack.isSameItemSameComponents(there, stack) && there.isStackable() && there.getCount() < getMaxStackSize(there);
    }

    /** The slot held first, then the off hand, then the others in order; -1 when none takes more of it. */
    public int getSlotWithRemainingSpace(ItemStack stack) {
        if (takesMore(getItem(selected), stack)) return selected;
        if (takesMore(getItem(SLOT_OFFHAND), stack)) return SLOT_OFFHAND;
        for (int i = 0; i < INVENTORY_SIZE; i++) if (takesMore(items.get(i), stack)) return i;
        return -1;
    }

    public int findSlotMatchingItem(ItemStack stack) {
        for (int i = 0; i < INVENTORY_SIZE; i++) if (!items.get(i).isEmpty() && ItemStack.isSameItemSameComponents(stack, items.get(i))) return i;
        return -1;
    }

    /** As much of it as that slot takes; what is left of its count. */
    private int join(int slot, ItemStack stack) {
        int count = stack.getCount();
        ItemStack there = getItem(slot);
        if (there.isEmpty()) {
            there = stack.copyWithCount(0);
            setItem(slot, there);
        }
        int more = Math.min(count, getMaxStackSize(there) - there.getCount());
        if (more == 0) return count;
        there.grow(more);
        return count - more;
    }

    public boolean add(ItemStack stack) {
        return add(-1, stack);
    }

    /** Into that slot, or wherever there is room (-1): whether any of it went in, the rest left in the stack. A player with infinite materials takes it all. */
    public boolean add(int slot, ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (stack.isDamaged()) {
            int to = slot == -1 ? getFreeSlot() : slot;
            if (to >= 0) {
                items.set(to, stack.copyAndClear());
                return true;
            }
            if (!player.hasInfiniteMaterials()) return false;
            stack.setCount(0);
            return true;
        }
        int before;
        do {
            before = stack.getCount();
            int to = slot;
            if (to == -1) to = getSlotWithRemainingSpace(stack);
            if (to == -1) to = getFreeSlot();
            stack.setCount(to == -1 ? before : join(to, stack));
        } while (!stack.isEmpty() && stack.getCount() < before);
        if (stack.getCount() == before && player.hasInfiniteMaterials()) {
            stack.setCount(0);
            return true;
        }
        return stack.getCount() < before;
    }

    public void placeItemBackInInventory(ItemStack stack) {
        placeItemBackInInventory(stack, true);
    }

    /** Where there is room, a slot's worth at a time, the rest dropped before the player. Horizon tells its client of what changed. */
    public void placeItemBackInInventory(ItemStack stack, boolean sendPacket) {
        while (!stack.isEmpty()) {
            int to = getSlotWithRemainingSpace(stack);
            if (to == -1) to = getFreeSlot();
            if (to == -1) {
                player.drop(stack, false);
                return;
            }
            add(to, stack.split(stack.getMaxStackSize() - getItem(to).getCount()));
        }
    }

    public boolean contains(ItemStack stack) {
        for (int i = 0; i < getContainerSize(); i++) if (!getItem(i).isEmpty() && ItemStack.isSameItemSameComponents(getItem(i), stack)) return true;
        return false;
    }

    /** That very stack, taken out of the slot it is in. */
    public void removeItem(ItemStack stack) {
        for (int i = 0; i < getContainerSize(); i++) {
            if (getItem(i) != stack) continue;
            setItem(i, ItemStack.EMPTY);
            return;
        }
    }

    @Override
    public int getContainerSize() {
        return items.size() + armor.size() + offhand.size();
    }

    @Override
    public boolean isEmpty() {
        for (int i = 0; i < getContainerSize(); i++) if (!getItem(i).isEmpty()) return false;
        return true;
    }

    private NonNullList<ItemStack> part(int slot) {
        return slot < 0 ? null : slot < 36 ? items : slot < 40 ? armor : slot < 41 ? offhand : null;
    }

    private static int within(int slot) {
        return slot < 36 ? slot : slot < 40 ? slot - 36 : slot - 40;
    }

    @Override
    public ItemStack getItem(int slot) {
        NonNullList<ItemStack> part = part(slot);
        return part == null ? ItemStack.EMPTY : part.get(within(slot));
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack there = getItem(slot);
        return there.isEmpty() || amount <= 0 ? ItemStack.EMPTY : there.split(amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack there = getItem(slot);
        if (there.isEmpty()) return ItemStack.EMPTY;
        setItem(slot, ItemStack.EMPTY);
        return there;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        NonNullList<ItemStack> part = part(slot);
        if (part != null) part.set(within(slot), stack);
    }

    public ItemStack getArmor(int slot) {
        return getItem(36 + slot);
    }

    @Override
    public Component getName() {
        return Component.translatable("container.inventory");
    }

    @Override
    public void setChanged() {
        timesChanged++;
    }

    public int getTimesChanged() {
        return timesChanged;
    }

    @Override
    public boolean stillValid(Player player) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.player.Inventory.stillValid");
    }

    @Override
    public void clearContent() {
        items.clear();
        armor.clear();
        offhand.clear();
    }
}
