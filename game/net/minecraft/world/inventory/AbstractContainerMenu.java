package net.minecraft.world.inventory;

import java.util.OptionalInt;
import java.util.Set;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * The stand-in for the game's AbstractContainerMenu: a mod's menu of slots, observed (MenuProbe): its slots numbered as they are
 * added, the stack carried. What a click does to a slot (taking it, putting it down, moving it away, a copy of it in creative) is
 * after Horizon's own menu (MIT: crates/horizon-client/src/menu.rs, click and pickup_inner), observed (ClickProbe), for the slots Horizon has
 * none of (a window's: HorizonBridge.menuClicked). The other clicks (spreading, dropping, the hotbar's keys) are Horizon's own menu's,
 * and what a server sends its client isn't sent: they refuse.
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

    /** All it holds, sent again to its player's client: Horizon sends its own menu's, and a screen of the mod's is over this very one. */
    public void sendAllDataToRemote() {}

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
        if (slot < 0 || button != 0 && button != 1 && clickType != ClickType.CLONE) throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AbstractContainerMenu.clicked, " + clickType + " " + button + " on " + slot);
        Slot of = slots.get(slot);
        if (clickType == ClickType.PICKUP) {
            pickup(of, button == 0, player);
            of.setChanged();
        } else if (clickType == ClickType.QUICK_MOVE) {
            if (!of.mayPickup(player)) return;
            ItemStack moved = quickMoveStack(player, slot);
            while (!moved.isEmpty() && ItemStack.isSameItem(of.getItem(), moved)) moved = quickMoveStack(player, slot);
        } else if (clickType == ClickType.CLONE) {
            if (player.isCreative() && carried.isEmpty() && of.hasItem()) carried = of.getItem().copyWithCount(of.getItem().getMaxStackSize());
        } else {
            throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AbstractContainerMenu.clicked, " + clickType);
        }
    }

    private void pickup(Slot slot, boolean primary, Player player) {
        ItemStack held = slot.getItem();
        if (held.isEmpty()) {
            if (!carried.isEmpty()) setCarried(slot.safeInsert(carried, primary ? carried.getCount() : 1));
            return;
        }
        if (!slot.mayPickup(player)) return;
        if (carried.isEmpty()) {
            slot.tryRemove(primary ? held.getCount() : (held.getCount() + 1) / 2, Integer.MAX_VALUE, player).ifPresent(taken -> {
                setCarried(taken);
                slot.onTake(player, taken);
            });
        } else if (slot.mayPlace(carried)) {
            if (ItemStack.isSameItemSameComponents(held, carried)) {
                setCarried(slot.safeInsert(carried, primary ? carried.getCount() : 1));
            } else if (carried.getCount() <= slot.getMaxStackSize(carried)) {
                ItemStack put = carried;
                setCarried(held);
                slot.setByPlayer(put);
            }
        } else if (ItemStack.isSameItemSameComponents(held, carried)) {
            slot.tryRemove(held.getCount(), carried.getMaxStackSize() - carried.getCount(), player).ifPresent(taken -> {
                carried.grow(taken.getCount());
                slot.onTake(player, taken);
            });
        }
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
