package net.minecraft.client.gui.components;

import net.minecraft.client.gui.GuiGraphics;

/** The stand-in for the game's Renderable: what a screen draws. */
public interface Renderable {
    void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick);
}
