package net.minecraft.client.gui;

import net.minecraft.client.DeltaTracker;

/** The stand-in for the game's LayeredDraw: what is drawn over the world, layer after layer (HorizonClient has the mod's drawn). */
public class LayeredDraw {
    public static final float Z_SEPARATION = 200.0F;

    /** The stand-in for LayeredDraw.Layer. */
    @FunctionalInterface
    public interface Layer {
        void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker);
    }
}
