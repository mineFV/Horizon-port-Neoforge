package net.minecraft.world.inventory;

/** The stand-in for the game's MenuConstructor: what makes a menu for a player. */
@FunctionalInterface
public interface MenuConstructor {
    AbstractContainerMenu createMenu(int containerId, net.minecraft.world.entity.player.Inventory playerInventory, net.minecraft.world.entity.player.Player player);
}
