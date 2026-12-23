package net.minecraft.world.inventory;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class CraftingMenu extends net.minecraft.world.inventory.RecipeBookMenu {
    public CraftingMenu(int p0, net.minecraft.world.entity.player.Inventory p1, net.minecraft.world.inventory.ContainerLevelAccess p2) {
        super(null, 0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.CraftingMenu.<init>");
    }
    public boolean canTakeItemForPickAll(net.minecraft.world.item.ItemStack p0, net.minecraft.world.inventory.Slot p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.CraftingMenu.canTakeItemForPickAll");
    }
    public void removed(net.minecraft.world.entity.player.Player p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.CraftingMenu.removed");
    }
    public void slotsChanged(net.minecraft.world.Container p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.CraftingMenu.slotsChanged");
    }
    public boolean stillValid(net.minecraft.world.entity.player.Player p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.CraftingMenu.stillValid");
    }
    public net.minecraft.world.item.ItemStack quickMoveStack(net.minecraft.world.entity.player.Player p0, int p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.CraftingMenu.quickMoveStack");
    }
}
