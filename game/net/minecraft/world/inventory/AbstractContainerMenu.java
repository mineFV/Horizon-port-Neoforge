package net.minecraft.world.inventory;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.OptionalInt;
import java.util.Set;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/**
 * The stand-in for the game's AbstractContainerMenu: a mod's menu of slots, observed (MenuProbe): its slots numbered as they are
 * added, the stack carried. What each kind of click does is after Horizon's own menu (MIT: crates/horizon-client/src/menu.rs, click,
 * pickup_inner, swap, pickup_all, move_to), observed (ClickProbe). What a server sends its client isn't sent: the mod's screen is over this very menu
 * (HorizonScreens), and Horizon sends its own menu's.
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
    /** What each slot held as its listeners were last told. */
    private final List<ItemStack> told = new ArrayList<>();
    private final List<DataSlot> dataSlots = new ArrayList<>();
    private final List<ContainerListener> listeners = new ArrayList<>();
    private int spreadType = -1;
    private int spreadStatus;
    private final Set<Slot> spreadOver = new LinkedHashSet<>();

    protected AbstractContainerMenu(MenuType<?> menuType, int containerId) {
        this.menuType = menuType;
        this.containerId = containerId;
    }

    /** Observed: that block is still there and the player near it; true where the menu is of no place. */
    protected static boolean stillValid(ContainerLevelAccess access, Player player, Block targetBlock) {
        return access.evaluate((level, pos) -> level.getBlockState(pos).is(targetBlock) && player.canInteractWithBlock(pos, 4.0), true);
    }

    public MenuType<?> getType() {
        if (menuType == null) throw new UnsupportedOperationException("Unable to construct this menu by type");
        return menuType;
    }

    public boolean isValidSlotIndex(int slot) {
        return slot == -1 || slot == SLOT_CLICKED_OUTSIDE || slot < slots.size();
    }

    /** Observed (StorageProbe). */
    protected static void checkContainerSize(net.minecraft.world.Container container, int minSize) {
        int size = container.getContainerSize();
        if (size < minSize) throw new IllegalArgumentException("Container size " + size + " is smaller than expected " + minSize);
    }

    protected static void checkContainerDataCount(ContainerData intArray, int minSize) {
        int count = intArray.getCount();
        if (count < minSize) throw new IllegalArgumentException("Container data count " + count + " is smaller than expected " + minSize);
    }

    protected Slot addSlot(Slot slot) {
        slot.index = slots.size();
        slots.add(slot);
        return slot;
    }

    protected void addDataSlots(ContainerData array) {
        for (int i = 0; i < array.getCount(); i++) addDataSlot(DataSlot.forContainer(array, i));
    }

    protected DataSlot addDataSlot(DataSlot dataSlot) {
        dataSlots.add(dataSlot);
        return dataSlot;
    }

    /** Observed: told at once of what its slots hold, but for what the menu's listeners were told already; not added twice. */
    public void addSlotListener(ContainerListener listener) {
        if (listeners.contains(listener)) return;
        listeners.add(listener);
        broadcastChanges();
    }

    public void removeSlotListener(ContainerListener listener) {
        listeners.remove(listener);
    }

    /** All it holds, sent again to its player's client: Horizon sends its own menu's, and a screen of the mod's is over this very one. */
    public void sendAllDataToRemote() {}

    /** What has changed told to its listeners; nothing is sent (see the class). */
    public void broadcastChanges() {
        horizonTell();
    }

    /** What of its slots and numbers has changed since they were last told, told to its listeners. Not the game's API: the bridge's, as a tick ends. */
    public final void horizonTell() {
        for (int i = 0; i < slots.size(); i++) {
            ItemStack now = slots.get(i).getItem();
            while (told.size() <= i) told.add(ItemStack.EMPTY);
            if (ItemStack.matches(told.get(i), now)) continue;
            ItemStack said = now.copy();
            told.set(i, said);
            for (ContainerListener listener : List.copyOf(listeners)) listener.slotChanged(this, i, said);
        }
        for (int i = 0; i < dataSlots.size(); i++) {
            if (!dataSlots.get(i).checkAndClearUpdateFlag()) continue;
            for (ContainerListener listener : List.copyOf(listeners)) listener.dataChanged(this, i, dataSlots.get(i).get());
        }
    }

    /** Whether someone listens to it. Not the game's API. */
    public final boolean horizonHeard() {
        return !listeners.isEmpty();
    }

    /** What is on the cursor goes back to Horizon's as what runs ends (HorizonBridge). */
    public void synchronizeCarriedToRemote() {}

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
        if (clickType == ClickType.QUICK_CRAFT) {
            spread(slot, button, player);
        } else if (spreadStatus != 0) {
            resetQuickCraft();
        } else if ((clickType == ClickType.PICKUP || clickType == ClickType.QUICK_MOVE) && (button == 0 || button == 1)) {
            if (slot == SLOT_CLICKED_OUTSIDE) {
                if (carried.isEmpty()) return;
                if (button == 0) {
                    player.drop(carried, true);
                    setCarried(ItemStack.EMPTY);
                } else {
                    player.drop(carried.split(1), true);
                }
            } else if (slot >= 0 && clickType == ClickType.QUICK_MOVE) {
                Slot of = slots.get(slot);
                if (!of.mayPickup(player)) return;
                ItemStack moved = quickMoveStack(player, slot);
                while (!moved.isEmpty() && ItemStack.isSameItem(of.getItem(), moved)) moved = quickMoveStack(player, slot);
            } else if (slot >= 0) {
                Slot of = slots.get(slot);
                pickup(of, button == 0, player);
                of.setChanged();
            }
        } else if (clickType == ClickType.SWAP && (button >= 0 && button < 9 || button == Inventory.SLOT_OFFHAND)) {
            swap(slots.get(slot), button, player);
        } else if (clickType == ClickType.CLONE && player.hasInfiniteMaterials() && carried.isEmpty() && slot >= 0) {
            Slot of = slots.get(slot);
            if (of.hasItem()) setCarried(of.getItem().copyWithCount(of.getItem().getMaxStackSize()));
        } else if (clickType == ClickType.THROW && carried.isEmpty() && slot >= 0) {
            Slot of = slots.get(slot);
            player.drop(of.safeTake(button == 0 ? 1 : of.getItem().getCount(), Integer.MAX_VALUE, player), true);
        } else if (clickType == ClickType.PICKUP_ALL && slot >= 0) {
            gather(slots.get(slot), button, player);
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

    /** A key of the hotbar's, or the off hand's: what is in that slot of the player's and in this one change places. */
    private void swap(Slot slot, int key, Player player) {
        Inventory inventory = player.getInventory();
        ItemStack source = inventory.getItem(key), there = slot.getItem();
        if (source.isEmpty() && there.isEmpty()) return;
        if (source.isEmpty()) {
            if (!slot.mayPickup(player)) return;
            inventory.setItem(key, there);
            slot.onSwapCraft(there.getCount());
            slot.setByPlayer(ItemStack.EMPTY);
            slot.onTake(player, there);
        } else if (there.isEmpty()) {
            if (!slot.mayPlace(source)) return;
            int most = slot.getMaxStackSize(source);
            if (source.getCount() > most) {
                slot.setByPlayer(source.split(most));
            } else {
                inventory.setItem(key, ItemStack.EMPTY);
                slot.setByPlayer(source);
            }
        } else if (slot.mayPickup(player) && slot.mayPlace(source)) {
            int most = slot.getMaxStackSize(source);
            if (source.getCount() > most) {
                slot.setByPlayer(source.split(most));
                slot.onTake(player, there);
                if (!inventory.add(there)) player.drop(there, true);
            } else {
                inventory.setItem(key, there);
                slot.setByPlayer(source);
                slot.onTake(player, there);
            }
        }
    }

    /** A double click: more of what is carried is taken from the slots, those that aren't full first. */
    private void gather(Slot clicked, int button, Player player) {
        if (carried.isEmpty() || clicked.hasItem() && clicked.mayPickup(player)) return;
        int first = button == 0 ? 0 : slots.size() - 1, step = button == 0 ? 1 : -1;
        for (int pass = 0; pass < 2; pass++) {
            for (int i = first; i >= 0 && i < slots.size() && carried.getCount() < carried.getMaxStackSize(); i += step) {
                Slot slot = slots.get(i);
                if (!slot.hasItem() || !canItemQuickReplace(slot, carried, true) || !slot.mayPickup(player) || !canTakeItemForPickAll(carried, slot)) continue;
                ItemStack there = slot.getItem();
                if (pass == 0 && there.getCount() == there.getMaxStackSize()) continue;
                carried.grow(slot.safeTake(there.getCount(), carried.getMaxStackSize() - carried.getCount(), player).getCount());
            }
        }
    }

    /** What is carried spread over the slots gone over with a button held: it starts, goes over one, ends. */
    private void spread(int slot, int button, Player player) {
        int before = spreadStatus;
        spreadStatus = getQuickcraftHeader(button);
        if ((before != 1 || spreadStatus != 2) && before != spreadStatus || carried.isEmpty()) {
            resetQuickCraft();
        } else if (spreadStatus == 0) {
            spreadType = getQuickcraftType(button);
            if (isValidQuickcraftType(spreadType, player)) {
                spreadStatus = 1;
                spreadOver.clear();
            } else {
                resetQuickCraft();
            }
        } else if (spreadStatus == 1) {
            Slot of = slots.get(slot);
            if (canItemQuickReplace(of, carried, true) && of.mayPlace(carried) && (spreadType == QUICKCRAFT_TYPE_CLONE || carried.getCount() > spreadOver.size()) && canDragTo(of)) {
                spreadOver.add(of);
            }
        } else if (spreadStatus == 2) {
            if (spreadOver.size() == 1) {
                int only = spreadOver.iterator().next().index, type = spreadType;
                resetQuickCraft();
                clicked(only, type, ClickType.PICKUP, player);
                return;
            }
            if (!spreadOver.isEmpty()) {
                ItemStack source = carried.copy();
                if (source.isEmpty()) {
                    resetQuickCraft();
                    return;
                }
                int left = carried.getCount();
                for (Slot of : spreadOver) {
                    if (of == null || !canItemQuickReplace(of, carried, true) || !of.mayPlace(carried) || spreadType != QUICKCRAFT_TYPE_CLONE && carried.getCount() < spreadOver.size() || !canDragTo(of)) continue;
                    int there = of.hasItem() ? of.getItem().getCount() : 0;
                    int then = Math.min(getQuickCraftPlaceCount(spreadOver, spreadType, source) + there, Math.min(source.getMaxStackSize(), of.getMaxStackSize(source)));
                    left -= then - there;
                    of.setByPlayer(source.copyWithCount(then));
                }
                source.setCount(left);
                setCarried(source);
            }
            resetQuickCraft();
        } else {
            resetQuickCraft();
        }
    }

    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return true;
    }

    /** The menu closed: what was carried goes back to the player. */
    public void removed(Player player) {
        if (carried.isEmpty() || !(player instanceof net.minecraft.server.level.ServerPlayer)) return;
        giveBack(player, carried);
        setCarried(ItemStack.EMPTY);
    }

    /** What a place of the menu's held given back as it closes. */
    protected void clearContainer(Player player, Container container) {
        for (int i = 0; i < container.getContainerSize(); i++) giveBack(player, container.removeItemNoUpdate(i));
    }

    private static void giveBack(Player player, ItemStack stack) {
        if (player.isAlive()) player.getInventory().placeItemBackInInventory(stack);
        else player.drop(stack, false);
    }

    public void slotsChanged(Container container) {
        broadcastChanges();
    }

    public void setItem(int slot, int stateId, ItemStack stack) {
        getSlot(slot).set(stack);
        this.stateId = stateId;
    }

    public abstract boolean stillValid(Player player);

    /** As much of the stack as those slots take: first where there is some of it, then in the first empty one that takes it. */
    protected boolean moveItemStackTo(ItemStack stack, int startIndex, int endIndex, boolean reverseDirection) {
        boolean moved = false;
        int first = reverseDirection ? endIndex - 1 : startIndex, step = reverseDirection ? -1 : 1;
        if (stack.isStackable()) {
            for (int i = first; !stack.isEmpty() && i >= startIndex && i < endIndex; i += step) {
                Slot slot = slots.get(i);
                ItemStack there = slot.getItem();
                if (there.isEmpty() || !ItemStack.isSameItemSameComponents(stack, there)) continue;
                int all = there.getCount() + stack.getCount(), most = slot.getMaxStackSize(there);
                if (all <= most) {
                    stack.setCount(0);
                    there.setCount(all);
                } else if (there.getCount() < most) {
                    stack.shrink(most - there.getCount());
                    there.setCount(most);
                } else {
                    continue;
                }
                slot.setChanged();
                moved = true;
            }
        }
        if (stack.isEmpty()) return moved;
        for (int i = first; i >= startIndex && i < endIndex; i += step) {
            Slot slot = slots.get(i);
            if (!slot.getItem().isEmpty() || !slot.mayPlace(stack)) continue;
            slot.setByPlayer(stack.split(Math.min(stack.getCount(), slot.getMaxStackSize(stack))));
            slot.setChanged();
            return true;
        }
        return moved;
    }

    public static int getQuickcraftType(int eventButton) {
        return eventButton >> 2 & 3;
    }

    public static int getQuickcraftHeader(int clickedButton) {
        return clickedButton & 3;
    }

    public static int getQuickcraftMask(int quickCraftingHeader, int quickCraftingType) {
        return quickCraftingHeader & 3 | (quickCraftingType & 3) << 2;
    }

    public static boolean isValidQuickcraftType(int dragMode, Player player) {
        return dragMode == QUICKCRAFT_TYPE_CHARITABLE || dragMode == QUICKCRAFT_TYPE_GREEDY || dragMode == QUICKCRAFT_TYPE_CLONE && player.hasInfiniteMaterials();
    }

    protected void resetQuickCraft() {
        spreadStatus = 0;
        spreadOver.clear();
    }

    /** Observed: into an empty slot, or onto the same thing while it isn't full, with that stack's own count (`stackSizeMatters`: without). */
    public static boolean canItemQuickReplace(Slot slot, ItemStack stack, boolean stackSizeMatters) {
        if (slot == null || !slot.hasItem()) return true;
        return ItemStack.isSameItemSameComponents(stack, slot.getItem()) && slot.getItem().getCount() + (stackSizeMatters ? 0 : stack.getCount()) <= stack.getMaxStackSize();
    }

    /** Observed: its share of the stack, one, a whole stack; the stack's count for no kind there is. */
    public static int getQuickCraftPlaceCount(Set<Slot> slots, int type, ItemStack stack) {
        return switch (type) {
            case QUICKCRAFT_TYPE_CHARITABLE -> stack.getCount() / slots.size();
            case QUICKCRAFT_TYPE_GREEDY -> 1;
            case QUICKCRAFT_TYPE_CLONE -> stack.getMaxStackSize();
            default -> stack.getCount();
        };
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
