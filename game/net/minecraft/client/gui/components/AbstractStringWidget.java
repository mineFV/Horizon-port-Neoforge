package net.minecraft.client.gui.components;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

/** The stand-in for the game's AbstractStringWidget: a text of a screen's, its letters and its colour (observed: probe/client/WidgetProbe). */
public abstract class AbstractStringWidget extends AbstractWidget {
    private final Font font;
    private int color = 0xFFFFFF;

    public AbstractStringWidget(int x, int y, int width, int height, Component message, Font font) {
        super(x, y, width, height, message);
        this.font = font;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {}

    public AbstractStringWidget setColor(int color) {
        this.color = color;
        return this;
    }

    protected final Font getFont() {
        return font;
    }

    protected final int getColor() {
        return color;
    }
}
