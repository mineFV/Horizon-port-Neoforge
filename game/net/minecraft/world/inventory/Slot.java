package net.minecraft.world.inventory;

/**
 * The stand-in for the game's Slot: made with its container, its index there and its place on the screen, which it
 * keeps (observed: `standins`, MenuSlotProbe); its index in a menu 0 until a menu adds it. Its other members refuse
 * when run (made from the game's signatures): a mod's slot overrides what a menu asks of it (Mekanism's
 * InventoryContainerSlot, which the bridge asks whether it takes a stack).
 */
public class Slot {
    private final int slot;
    public net.minecraft.world.Container container;
    public int index;
    public int x;
    public int y;
    public Slot(net.minecraft.world.Container p0, int p1, int p2, int p3) {
        this.container = p0;
        this.slot = p1;
        this.x = p2;
        this.y = p3;
    }
    public int getContainerSlot() {
        return slot;
    }
    protected void checkTakeAchievements(net.minecraft.world.item.ItemStack p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.Slot.checkTakeAchievements");
    }
    public net.minecraft.world.item.ItemStack getItem() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.Slot.getItem");
    }
    public int getMaxStackSize(net.minecraft.world.item.ItemStack p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.Slot.getMaxStackSize");
    }
    public int getSlotIndex() {
        return slot;
    }
    public boolean hasItem() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.Slot.hasItem");
    }
    public boolean isActive() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.Slot.isActive");
    }
    public boolean mayPickup(net.minecraft.world.entity.player.Player p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.Slot.mayPickup");
    }
    public boolean mayPlace(net.minecraft.world.item.ItemStack p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.Slot.mayPlace");
    }
    public void onTake(net.minecraft.world.entity.player.Player p0, net.minecraft.world.item.ItemStack p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.Slot.onTake");
    }
    public net.minecraft.world.item.ItemStack remove(int p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.Slot.remove");
    }
    public void set(net.minecraft.world.item.ItemStack p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.Slot.set");
    }
    public net.minecraft.world.inventory.Slot setBackground(net.minecraft.resources.ResourceLocation p0, net.minecraft.resources.ResourceLocation p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.Slot.setBackground");
    }
    public void setByPlayer(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.ItemStack p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.Slot.setByPlayer");
    }
    public void setChanged() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.Slot.setChanged");
    }
    public java.util.Optional tryRemove(int p0, int p1, net.minecraft.world.entity.player.Player p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.Slot.tryRemove");
    }
}
