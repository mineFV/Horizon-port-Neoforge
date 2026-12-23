package net.minecraft.client.gui.screens;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** The stand-in for the game's MenuScreens: which screen a menu type has (RegisterMenuScreensEvent, HorizonScreens). */
public class MenuScreens {
    public interface ScreenConstructor<T extends AbstractContainerMenu, U extends Screen & net.minecraft.client.gui.screens.inventory.MenuAccess<T>> {
        U create(T menu, Inventory inventory, Component title);
    }
}
