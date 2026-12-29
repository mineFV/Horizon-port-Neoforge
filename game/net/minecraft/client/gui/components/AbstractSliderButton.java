package net.minecraft.client.gui.components;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.InputType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** The stand-in for the game's AbstractSliderButton: a value from 0 to 1, slid by the mouse, or by the arrows once Enter let them (after Horizon's ui.rs, `slider_ext` and its own; observed: probe/client/WidgetProbe). */
public abstract class AbstractSliderButton extends AbstractWidget {
    protected static final int TEXT_MARGIN = 2;
    private static final int HANDLE = 8;
    private static final ResourceLocation TRACK = ResourceLocation.withDefaultNamespace("widget/slider"), TRACK_FOCUSED = ResourceLocation.withDefaultNamespace("widget/slider_highlighted"),
            GRIP = ResourceLocation.withDefaultNamespace("widget/slider_handle"), GRIP_FOCUSED = ResourceLocation.withDefaultNamespace("widget/slider_handle_highlighted");

    protected double value;
    /** Whether the arrows move it now. */
    private boolean slides;

    public AbstractSliderButton(int x, int y, int width, int height, Component message, double value) {
        super(x, y, width, height, message);
        this.value = value;
    }

    @Override
    protected MutableComponent createNarrationMessage() {
        return Component.translatable("gui.narrate.slider", getMessage());
    }

    @Override
    public void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.components.AbstractSliderButton.updateWidgetNarration");
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, alpha);
        RenderSystem.enableBlend();
        RenderSystem.enableDepthTest();
        guiGraphics.blitSprite(isFocused() && !slides ? TRACK_FOCUSED : TRACK, getX(), getY(), getWidth(), getHeight());
        guiGraphics.blitSprite(isHovered || slides ? GRIP_FOCUSED : GRIP, getX() + (int) (value * (width - HANDLE)), getY(), HANDLE, getHeight());
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        renderScrollingString(guiGraphics, Minecraft.getInstance().font, TEXT_MARGIN, getFGColor() | Mth.ceil(alpha * 255.0F) << 24);
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        slidTo(mouseX);
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(focused);
        InputType by = Minecraft.getInstance().getLastInputType();
        slides = focused && (slides || by == InputType.MOUSE || by == InputType.KEYBOARD_TAB);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (CommonInputs.selected(keyCode)) {
            slides = !slides;
            return true;
        }
        if (!slides || keyCode != 262 && keyCode != 263) return false;
        become(value + (keyCode == 263 ? -1.0F : 1.0F) / (width - HANDLE));
        return true;
    }

    private void slidTo(double mouseX) {
        become((mouseX - (getX() + HANDLE / 2)) / (width - HANDLE));
    }

    private void become(double value) {
        double before = this.value;
        this.value = Mth.clamp(value, 0.0, 1.0);
        if (before != this.value) applyValue();
        updateMessage();
    }

    @Override
    protected void onDrag(double mouseX, double mouseY, double dragX, double dragY) {
        slidTo(mouseX);
        super.onDrag(mouseX, mouseY, dragX, dragY);
    }

    @Override
    public void playDownSound(SoundManager handler) {}

    @Override
    public void onRelease(double mouseX, double mouseY) {
        super.playDownSound(Minecraft.getInstance().getSoundManager());
    }

    protected abstract void updateMessage();

    protected abstract void applyValue();
}
