package net.minecraft.client.gui.components;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

/** The stand-in for the game's StringWidget: a line of words in its box, cut with three dots when it is too long (observed: probe/client/WidgetProbe). */
public class StringWidget extends AbstractStringWidget {
    private float along = 0.5F;

    public StringWidget(Component message, Font font) {
        this(0, 0, font.width(message.getVisualOrderText()), 9, message, font);
    }

    public StringWidget(int width, int height, Component message, Font font) {
        this(0, 0, width, height, message, font);
    }

    public StringWidget(int x, int y, int width, int height, Component message, Font font) {
        super(x, y, width, height, message, font);
        this.active = false;
    }

    @Override
    public StringWidget setColor(int color) {
        super.setColor(color);
        return this;
    }

    private StringWidget at(float along) {
        this.along = along;
        return this;
    }

    public StringWidget alignLeft() {
        return at(0.0F);
    }

    public StringWidget alignCenter() {
        return at(0.5F);
    }

    public StringWidget alignRight() {
        return at(1.0F);
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        Component words = getMessage();
        Font font = getFont();
        int box = getWidth(), wide = font.width(words);
        int x = getX() + Math.round(along * (box - wide)), y = getY() + (getHeight() - 9) / 2;
        guiGraphics.drawString(font, wide > box ? cut(words, box) : words.getVisualOrderText(), x, y, getColor());
    }

    private FormattedCharSequence cut(Component words, int box) {
        Font font = getFont();
        return Language.getInstance().getVisualOrder(FormattedText.composite(font.substrByWidth(words, box - font.width(CommonComponents.ELLIPSIS)), CommonComponents.ELLIPSIS));
    }
}
