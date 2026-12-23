package net.minecraft.client.gui.screens.inventory;

import net.minecraft.world.inventory.AbstractContainerMenu;

/** The stand-in for the game's MenuAccess: a screen over a menu. */
public interface MenuAccess<T extends AbstractContainerMenu> {
    T getMenu();
}
