package net.minecraft.world.inventory;

import com.mojang.datafixers.util.Pair;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * The stand-in for the game's Slot: a container's stack at a place of a menu's screen (observed: MenuSlotProbe, MenuProbe), its
 * index in a menu 0 until a menu adds it; what a click takes of it and puts in it, after Horizon's menu (MIT:
 * crates/horizon-client/src/menu.rs, try_remove, safe_take, safe_insert), observed (ClickProbe). A mod's slot overrides what a menu
 * asks of it (Mekanism's InventoryContainerSlot, which has no container).
 */
public class Slot {
    private final int slot;
    public final Container container;
    public int index;
    public final int x;
    public final int y;
    private Pair<ResourceLocation, ResourceLocation> background;

    public Slot(Container container, int slot, int x, int y) {
        this.container = container;
        this.slot = slot;
        this.x = x;
        this.y = y;
    }

    /** Observed: told of what left it, when some did. */
    public void onQuickCraft(ItemStack oldStack, ItemStack newStack) {
        int gone = newStack.getCount() - oldStack.getCount();
        if (gone > 0) onQuickCraft(newStack, gone);
    }

    protected void onQuickCraft(ItemStack stack, int amount) {}

    protected void onSwapCraft(int crafted) {}

    protected void checkTakeAchievements(ItemStack stack) {}

    public void onTake(Player player, ItemStack stack) {
        setChanged();
    }

    public boolean mayPlace(ItemStack stack) {
        return true;
    }

    public ItemStack getItem() {
        return container.getItem(slot);
    }

    public boolean hasItem() {
        return !getItem().isEmpty();
    }

    public void setByPlayer(ItemStack stack) {
        setByPlayer(stack, getItem());
    }

    public void setByPlayer(ItemStack stack, ItemStack before) {
        set(stack);
    }

    public void set(ItemStack stack) {
        container.setItem(slot, stack);
        setChanged();
    }

    public void setChanged() {
        container.setChanged();
    }

    public int getMaxStackSize() {
        return container.getMaxStackSize();
    }

    public int getMaxStackSize(ItemStack stack) {
        return Math.min(getMaxStackSize(), stack.getMaxStackSize());
    }

    public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
        return background;
    }

    public ItemStack remove(int amount) {
        return container.removeItem(slot, amount);
    }

    public boolean mayPickup(Player player) {
        return true;
    }

    public boolean isActive() {
        return true;
    }

    public int getSlotIndex() {
        return slot;
    }

    public boolean isSameInventory(Slot other) {
        return container == other.container;
    }

    public Slot setBackground(ResourceLocation atlas, ResourceLocation sprite) {
        background = Pair.of(atlas, sprite);
        return this;
    }

    public Optional<ItemStack> tryRemove(int count, int decrement, Player player) {
        if (!mayPickup(player) || !allowModification(player) && decrement < getItem().getCount()) return Optional.empty();
        ItemStack taken = remove(Math.min(count, decrement));
        if (taken.isEmpty()) return Optional.empty();
        if (getItem().isEmpty()) setByPlayer(ItemStack.EMPTY, taken);
        return Optional.of(taken);
    }

    public ItemStack safeTake(int count, int decrement, Player player) {
        Optional<ItemStack> taken = tryRemove(count, decrement, player);
        if (taken.isEmpty()) return ItemStack.EMPTY;
        onTake(player, taken.get());
        return taken.get();
    }

    public ItemStack safeInsert(ItemStack stack) {
        return safeInsert(stack, stack.getCount());
    }

    /** What is left of the stack, itself, once at most that many went in. */
    public ItemStack safeInsert(ItemStack stack, int increment) {
        if (stack.isEmpty() || !mayPlace(stack)) return stack;
        ItemStack held = getItem();
        int in = Math.min(Math.min(increment, stack.getCount()), getMaxStackSize(stack) - held.getCount());
        if (held.isEmpty()) {
            setByPlayer(stack.split(in));
        } else if (ItemStack.isSameItemSameComponents(held, stack)) {
            stack.shrink(in);
            held.grow(in);
            setByPlayer(held);
        }
        return stack;
    }

    public boolean allowModification(Player player) {
        return mayPickup(player) && mayPlace(getItem());
    }

    public int getContainerSlot() {
        return slot;
    }

    public boolean isHighlightable() {
        return true;
    }

    public boolean isFake() {
        return false;
    }
}
