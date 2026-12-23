package net.minecraft.client.gui.font;

/** The stand-in for the game's FontSet: its type (Horizon draws the letters). */
public class FontSet implements AutoCloseable {
    FontSet() {}

    @Override
    public void close() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.font.FontSet.close");
    }
}
