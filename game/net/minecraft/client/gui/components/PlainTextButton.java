package net.minecraft.client.gui.components;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;

/** The stand-in for the game's PlainTextButton: words to click, underlined while they are pointed at (observed: probe/client/WidgetProbe). */
public class PlainTextButton extends Button {
    private final Font font;
    private final Component plain, underlined;

    public PlainTextButton(int x, int y, int width, int height, Component message, OnPress onPress, Font font) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
        this.font = font;
        this.plain = message;
        this.underlined = ComponentUtils.mergeStyles(message.copy(), Style.EMPTY.withUnderlined(true));
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.drawString(font, isHoveredOrFocused() ? underlined : plain, getX(), getY(), 0xFFFFFF | Mth.ceil(alpha * 255.0F) << 24);
    }
}
