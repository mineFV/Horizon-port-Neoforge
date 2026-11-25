package net.minecraft.world.inventory;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class AbstractContainerMenu {
    public int containerId;
    public net.minecraft.core.NonNullList slots;
    protected net.minecraft.world.inventory.Slot addSlot(net.minecraft.world.inventory.Slot p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AbstractContainerMenu.addSlot");
    }
    public void addSlotListener(net.minecraft.world.inventory.ContainerListener p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AbstractContainerMenu.addSlotListener");
    }
    public void broadcastChanges() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AbstractContainerMenu.broadcastChanges");
    }
    public boolean canDragTo(net.minecraft.world.inventory.Slot p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AbstractContainerMenu.canDragTo");
    }
    public static boolean canItemQuickReplace(net.minecraft.world.inventory.Slot p0, net.minecraft.world.item.ItemStack p1, boolean p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AbstractContainerMenu.canItemQuickReplace");
    }
    public boolean canTakeItemForPickAll(net.minecraft.world.item.ItemStack p0, net.minecraft.world.inventory.Slot p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AbstractContainerMenu.canTakeItemForPickAll");
    }
    public void clicked(int p0, int p1, net.minecraft.world.inventory.ClickType p2, net.minecraft.world.entity.player.Player p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AbstractContainerMenu.clicked");
    }
    public net.minecraft.world.item.ItemStack getCarried() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AbstractContainerMenu.getCarried");
    }
    public static int getQuickCraftPlaceCount(java.util.Set p0, int p1, net.minecraft.world.item.ItemStack p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AbstractContainerMenu.getQuickCraftPlaceCount");
    }
    public net.minecraft.world.inventory.Slot getSlot(int p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AbstractContainerMenu.getSlot");
    }
    public void removeSlotListener(net.minecraft.world.inventory.ContainerListener p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AbstractContainerMenu.removeSlotListener");
    }
    public void removed(net.minecraft.world.entity.player.Player p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AbstractContainerMenu.removed");
    }
    public void sendAllDataToRemote() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AbstractContainerMenu.sendAllDataToRemote");
    }
    public void setCarried(net.minecraft.world.item.ItemStack p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AbstractContainerMenu.setCarried");
    }
    public void synchronizeCarriedToRemote() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AbstractContainerMenu.synchronizeCarriedToRemote");
    }
}
