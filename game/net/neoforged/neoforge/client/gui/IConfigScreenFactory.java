package net.neoforged.neoforge.client.gui;

import net.minecraft.client.gui.screens.Screen;
import net.neoforged.fml.ModContainer;

/** The stand-in for NeoForge's IConfigScreenFactory: a mod's own settings screen, asked from the list of mods: Horizon has its own. */
@FunctionalInterface
public interface IConfigScreenFactory extends net.neoforged.fml.IExtensionPoint {
    Screen createScreen(ModContainer container, Screen modListScreen);
}
