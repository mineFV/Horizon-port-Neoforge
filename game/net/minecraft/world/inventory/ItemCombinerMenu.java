package net.minecraft.world.inventory;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class ItemCombinerMenu extends net.minecraft.world.inventory.AbstractContainerMenu {
    protected ItemCombinerMenu() {
        // no constructor of the superclass to call
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.ItemCombinerMenu.<init>");
    }
    public void removed(net.minecraft.world.entity.player.Player p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.ItemCombinerMenu.removed");
    }
}
