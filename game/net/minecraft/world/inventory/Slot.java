package net.minecraft.world.inventory;

import com.mojang.datafixers.util.Pair;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * The stand-in for the game's Slot: a container's stack at a place of a menu's screen (observed: MenuSlotProbe, MenuProbe), its
 * index in a menu 0 until a menu adds it. What a click does with it (taking, putting in as much as fits) is Horizon's own menu's: it
 * refuses. A mod's slot overrides what a menu asks of it (Mekanism's InventoryContainerSlot, which has no container).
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

    public void onQuickCraft(ItemStack before, ItemStack after) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.Slot.onQuickCraft");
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
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.Slot.tryRemove");
    }

    public ItemStack safeTake(int count, int decrement, Player player) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.Slot.safeTake");
    }

    public ItemStack safeInsert(ItemStack stack) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.Slot.safeInsert");
    }

    public ItemStack safeInsert(ItemStack stack, int increment) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.Slot.safeInsert");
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
