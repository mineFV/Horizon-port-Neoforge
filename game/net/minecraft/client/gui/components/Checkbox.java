package net.minecraft.client.gui.components;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

/** The stand-in for the game's Checkbox: a box to tick and its words, cut in lines when they are too long (observed: probe/client/WidgetProbe). */
public class Checkbox extends AbstractButton {
    private static final ResourceLocation TICKED_OVER = ResourceLocation.withDefaultNamespace("widget/checkbox_selected_highlighted"), TICKED = ResourceLocation.withDefaultNamespace("widget/checkbox_selected"),
            OVER = ResourceLocation.withDefaultNamespace("widget/checkbox_highlighted"), PLAIN = ResourceLocation.withDefaultNamespace("widget/checkbox");
    private static final int BESIDE = 4;

    private final Font font;
    private final List<FormattedCharSequence> lines;
    private final OnValueChange told;
    private boolean selected;

    private Checkbox(int x, int y, int most, Component message, Font font, boolean selected, OnValueChange told) {
        super(x, y, 0, 0, message);
        this.font = font;
        this.width = Math.min(getBoxSize(font) + BESIDE + font.width(message), most);
        // Cut at the whole's width, its box counted for nothing.
        this.lines = font.split(message, width);
        this.selected = selected;
        this.told = told;
        this.height = Math.max(getBoxSize(font), lines.size() * 9);
    }

    public static Builder builder(Component message, Font font) {
        return new Builder(message, font);
    }

    public static int getBoxSize(Font font) {
        return 17;
    }

    @Override
    public void onPress() {
        selected = !selected;
        told.onValueChange(this, selected);
    }

    public boolean selected() {
        return selected;
    }

    @Override
    public void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.components.Checkbox.updateWidgetNarration");
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        RenderSystem.enableDepthTest();
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, alpha);
        RenderSystem.enableBlend();
        int box = getBoxSize(font);
        guiGraphics.blitSprite(selected ? isFocused() ? TICKED_OVER : TICKED : isFocused() ? OVER : PLAIN, getX(), getY(), box, box);
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        int y = getY() + box / 2 - lines.size() * 9 / 2;
        for (FormattedCharSequence line : lines) {
            guiGraphics.drawString(font, line, getX() + box + BESIDE, y, 0xE0E0E0);
            y += 9;
        }
    }

    public static class Builder {
        private final Component message;
        private final Font font;
        private int most, x, y;
        private OnValueChange told = OnValueChange.NOP;
        private boolean selected;
        private OptionInstance<Boolean> option;
        private Tooltip tooltip;

        Builder(Component message, Font font) {
            this.message = message;
            this.font = font;
            this.most = getBoxSize(font) + BESIDE + font.width(message);
        }

        public Builder pos(int x, int y) {
            this.x = x;
            this.y = y;
            return this;
        }

        public Builder onValueChange(OnValueChange onValueChange) {
            this.told = onValueChange;
            return this;
        }

        public Builder selected(boolean selected) {
            this.selected = selected;
            this.option = null;
            return this;
        }

        public Builder selected(OptionInstance<Boolean> option) {
            this.option = option;
            this.selected = option.get();
            return this;
        }

        public Builder tooltip(Tooltip tooltip) {
            this.tooltip = tooltip;
            return this;
        }

        public Builder maxWidth(int maxWidth) {
            this.most = maxWidth;
            return this;
        }

        public Checkbox build() {
            if (option != null) throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.components.Checkbox$Builder.build, of a setting of the game's");
            Checkbox made = new Checkbox(x, y, most, message, font, selected, told);
            made.setTooltip(tooltip);
            return made;
        }
    }

    public interface OnValueChange {
        OnValueChange NOP = (checkbox, value) -> {};

        void onValueChange(Checkbox checkbox, boolean value);
    }
}
