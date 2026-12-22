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

    public final NonNullList<ItemStack> items = NonNullList.withSize(INVENTORY_SIZE, ItemStack.EMPTY);
    public final NonNullList<ItemStack> armor = NonNullList.withSize(4, ItemStack.EMPTY);
    public final NonNullList<ItemStack> offhand = NonNullList.withSize(1, ItemStack.EMPTY);
    public int selected;
    public final Player player;
    private int timesChanged;

    public Inventory(Player player) {
        this.player = player;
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

    public boolean add(ItemStack stack) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.player.Inventory.add");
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
