package net.minecraft.world.inventory;

import java.util.OptionalInt;
import java.util.Set;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * The stand-in for the game's AbstractContainerMenu: a mod's menu of slots, observed (MenuProbe): its slots numbered as they are
 * added, the stack carried. What a click does to them (moving, spreading, dropping stacks) is Horizon's own menu's, and what a
 * server sends its client isn't sent: they refuse.
 */
public abstract class AbstractContainerMenu {
    public static final int SLOT_CLICKED_OUTSIDE = -999;
    public static final int QUICKCRAFT_TYPE_CHARITABLE = 0;
    public static final int QUICKCRAFT_TYPE_GREEDY = 1;
    public static final int QUICKCRAFT_TYPE_CLONE = 2;
    public static final int QUICKCRAFT_HEADER_START = 0;
    public static final int QUICKCRAFT_HEADER_CONTINUE = 1;
    public static final int QUICKCRAFT_HEADER_END = 2;

    public final NonNullList<Slot> slots = NonNullList.create();
    public final int containerId;
    private final MenuType<?> menuType;
    private ItemStack carried = ItemStack.EMPTY;
    private int stateId;

    protected AbstractContainerMenu(MenuType<?> menuType, int containerId) {
        this.menuType = menuType;
        this.containerId = containerId;
    }

    public MenuType<?> getType() {
        if (menuType == null) throw new UnsupportedOperationException("Unable to construct this menu by type");
        return menuType;
    }

    public boolean isValidSlotIndex(int slot) {
        return slot == -1 || slot == SLOT_CLICKED_OUTSIDE || slot < slots.size();
    }

    protected Slot addSlot(Slot slot) {
        slot.index = slots.size();
        slots.add(slot);
        return slot;
    }

    public void addSlotListener(ContainerListener listener) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AbstractContainerMenu.addSlotListener");
    }

    public void removeSlotListener(ContainerListener listener) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AbstractContainerMenu.removeSlotListener");
    }

    public void sendAllDataToRemote() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AbstractContainerMenu.sendAllDataToRemote");
    }

    public void broadcastChanges() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AbstractContainerMenu.broadcastChanges");
    }

    public void synchronizeCarriedToRemote() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AbstractContainerMenu.synchronizeCarriedToRemote");
    }

    public NonNullList<ItemStack> getItems() {
        NonNullList<ItemStack> items = NonNullList.create();
        for (Slot slot : slots) items.add(slot.getItem());
        return items;
    }

    public boolean clickMenuButton(Player player, int id) {
        return false;
    }

    public Slot getSlot(int slot) {
        return slots.get(slot);
    }

    public abstract ItemStack quickMoveStack(Player player, int index);

    public void clicked(int slot, int button, ClickType clickType, Player player) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AbstractContainerMenu.clicked");
    }

    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return true;
    }

    /** The menu closed: what was carried goes back to the player, which only a menu without anything carried does here. */
    public void removed(Player player) {
        if (!carried.isEmpty()) throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AbstractContainerMenu.removed, a stack carried");
    }

    public void slotsChanged(Container container) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AbstractContainerMenu.slotsChanged");
    }

    public void setItem(int slot, int stateId, ItemStack stack) {
        getSlot(slot).set(stack);
        this.stateId = stateId;
    }

    public abstract boolean stillValid(Player player);

    protected boolean moveItemStackTo(ItemStack stack, int startIndex, int endIndex, boolean reverseDirection) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AbstractContainerMenu.moveItemStackTo");
    }

    public static boolean canItemQuickReplace(Slot slot, ItemStack stack, boolean stackSizeMatters) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AbstractContainerMenu.canItemQuickReplace");
    }

    public static int getQuickCraftPlaceCount(Set<Slot> slots, int type, ItemStack stack) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AbstractContainerMenu.getQuickCraftPlaceCount");
    }

    public boolean canDragTo(Slot slot) {
        return true;
    }

    public void setCarried(ItemStack stack) {
        this.carried = stack;
    }

    public ItemStack getCarried() {
        return carried;
    }

    public OptionalInt findSlot(Container container, int slotIndex) {
        for (int i = 0; i < slots.size(); i++) {
            Slot slot = slots.get(i);
            if (slot.container == container && slot.getContainerSlot() == slotIndex) return OptionalInt.of(i);
        }
        return OptionalInt.empty();
    }

    public int getStateId() {
        return stateId;
    }

    public int incrementStateId() {
        stateId = stateId + 1 & 32767;
        return stateId;
    }
}
