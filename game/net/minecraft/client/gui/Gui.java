package net.minecraft.client.gui;

/** The stand-in for the game's Gui: how many ticks the client has run (HorizonScreens counts them while a screen of the mod's is open). */
public class Gui {
    public int leftHeight = 39;
    public int rightHeight = 39;
    public int overlayMessageTime;

    /** Opened by a mod's access transformer (Mekanism's). */
    public final net.minecraft.client.gui.components.SubtitleOverlay subtitleOverlay;
    private final net.minecraft.client.Minecraft minecraft;
    private int tickCount;

    public Gui(net.minecraft.client.Minecraft minecraft) {
        this.minecraft = minecraft;
        this.subtitleOverlay = new net.minecraft.client.gui.components.SubtitleOverlay(minecraft);
    }

    /** Not the game's: a tick of the client's. */
    public void horizonTick() {
        tickCount++;
    }

    public int getGuiTicks() {
        return tickCount;
    }

    public Font getFont() {
        return minecraft.font;
    }
}
