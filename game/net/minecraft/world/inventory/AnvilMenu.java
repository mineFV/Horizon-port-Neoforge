package net.minecraft.world.inventory;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class AnvilMenu extends net.minecraft.world.inventory.ItemCombinerMenu {
    public AnvilMenu(int p0, net.minecraft.world.entity.player.Inventory p1, net.minecraft.world.inventory.ContainerLevelAccess p2) {
        super();
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AnvilMenu.<init>");
    }
    public int getCost() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AnvilMenu.getCost");
    }
    public boolean setItemName(java.lang.String p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.AnvilMenu.setItemName");
    }
}
