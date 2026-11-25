package net.minecraft.world.entity.player;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class Inventory implements net.minecraft.world.Container, net.minecraft.world.Nameable {
    public net.minecraft.core.NonNullList armor;
    public net.minecraft.core.NonNullList items;
    public net.minecraft.core.NonNullList offhand;
    public net.minecraft.world.entity.player.Player player;
    public int selected;
    public Inventory(net.minecraft.world.entity.player.Player p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.player.Inventory.<init>");
    }
    public boolean add(net.minecraft.world.item.ItemStack p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.player.Inventory.add");
    }
    public net.minecraft.world.item.ItemStack getItem(int p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.player.Inventory.getItem");
    }
    public static int getSelectionSize() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.player.Inventory.getSelectionSize");
    }
    public void setChanged() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.player.Inventory.setChanged");
    }
    public void setItem(int p0, net.minecraft.world.item.ItemStack p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.player.Inventory.setItem");
    }
    public int getContainerSize() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.player.Inventory.getContainerSize");
    }
    public net.minecraft.network.chat.Component getName() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.player.Inventory.getName");
    }
}
