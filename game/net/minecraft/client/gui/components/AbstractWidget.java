package net.minecraft.client.gui.components;

import java.util.function.Consumer;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.neoforge.client.extensions.IAbstractWidgetExtension;

/**
 * The stand-in for the game's AbstractWidget: an element of a screen, observed (ClientProbe): whether the mouse is over it as it is
 * drawn, the presses it takes (the left button's, inside it, while it is active and visible), its release, its drag, its colour, its
 * tooltip. Its narration isn't modelled.
 */
public abstract class AbstractWidget implements Renderable, GuiEventListener, LayoutElement, NarratableEntry, IAbstractWidgetExtension {
    public static final int UNSET_FG_COLOR = -1;

    protected int width;
    protected int height;
    private int x;
    private int y;
    private Component message;
    protected boolean isHovered;
    public boolean active = true;
    public boolean visible = true;
    protected float alpha = 1.0F;
    private int tabOrderGroup;
    private boolean focused;
    public final WidgetTooltipHolder tooltip = new WidgetTooltipHolder();
    protected int packedFGColor = UNSET_FG_COLOR;

    public AbstractWidget(int x, int y, int width, int height, Component message) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.message = message;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public final void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (!visible) return;
        this.isHovered = guiGraphics.containsPointInScissor(mouseX, mouseY) && mouseX >= getX() && mouseY >= getY() && mouseX < getX() + width && mouseY < getY() + height;
        renderWidget(guiGraphics, mouseX, mouseY, partialTick);
        tooltip.refreshTooltipForNextRenderPass(isHovered(), isFocused(), getRectangle());
    }

    public void setTooltip(Tooltip tooltip) {
        this.tooltip.set(tooltip);
    }

    public Tooltip getTooltip() {
        return tooltip.get();
    }

    public void setTooltipDelay(java.time.Duration delay) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.components.AbstractWidget.setTooltipDelay");
    }

    protected MutableComponent createNarrationMessage() {
        return wrapDefaultNarrationMessage(getMessage());
    }

    public static MutableComponent wrapDefaultNarrationMessage(Component message) {
        return Component.translatable("gui.narrate.button", message);
    }

    protected abstract void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick);

    protected static void renderScrollingString(GuiGraphics guiGraphics, Font font, Component text, int minX, int minY, int maxX, int maxY, int color) {
        renderScrollingString(guiGraphics, font, text, (minX + maxX) / 2, minX, minY, maxX, maxY, color);
    }

    /** In its middle where there is room for it; else it slides, there and back, by the clock (after Horizon's screen_draw.rs, `scrolling_text` and `scroll_offset`; observed: probe/client/WidgetProbe). */
    protected static void renderScrollingString(GuiGraphics guiGraphics, Font font, Component text, int centerX, int minX, int minY, int maxX, int maxY, int color) {
        int wide = font.width(text), y = (minY + maxY - 9) / 2 + 1, over = wide - (maxX - minX);
        if (over <= 0) {
            guiGraphics.drawCenteredString(font, text, net.minecraft.util.Mth.clamp(centerX, minX + wide / 2, maxX - wide / 2), y, color);
            return;
        }
        double seconds = net.minecraft.Util.getMillis() / 1000.0, round = Math.max(over * 0.5, 3.0);
        double along = Math.sin(Math.PI / 2 * Math.cos(Math.PI * 2 * seconds / round)) / 2.0 + 0.5;
        guiGraphics.enableScissor(minX, minY, maxX, maxY);
        guiGraphics.drawString(font, text, minX - (int) net.minecraft.util.Mth.lerp(along, 0.0, (double) over), y, color);
        guiGraphics.disableScissor();
    }

    protected void renderScrollingString(GuiGraphics guiGraphics, Font font, int width, int color) {
        renderScrollingString(guiGraphics, font, getMessage(), getX() + width, getY(), getX() + getWidth() - width, getY() + getHeight(), color);
    }

    public void onClick(double mouseX, double mouseY) {}

    public void onRelease(double mouseX, double mouseY) {}

    protected void onDrag(double mouseX, double mouseY, double dragX, double dragY) {}

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!active || !visible) return false;
        if (!isValidClickButton(button) || !clicked(mouseX, mouseY)) return false;
        playDownSound(net.minecraft.client.Minecraft.getInstance().getSoundManager());
        onClick(mouseX, mouseY, button);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (!isValidClickButton(button)) return false;
        onRelease(mouseX, mouseY);
        return true;
    }

    protected boolean isValidClickButton(int button) {
        return button == 0;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (!isValidClickButton(button)) return false;
        onDrag(mouseX, mouseY, dragX, dragY);
        return true;
    }

    protected boolean clicked(double mouseX, double mouseY) {
        return active && visible && mouseX >= getX() && mouseY >= getY() && mouseX < getX() + getWidth() && mouseY < getY() + getHeight();
    }

    @Override
    public ComponentPath nextFocusPath(FocusNavigationEvent event) {
        if (!active || !visible) return null;
        return isFocused() ? null : ComponentPath.leaf(this);
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return active && visible && mouseX >= getX() && mouseY >= getY() && mouseX < getX() + width && mouseY < getY() + height;
    }

    public void playDownSound(SoundManager handler) {
        handler.play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    @Override
    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public void setAlpha(float alpha) {
        this.alpha = alpha;
    }

    public void setMessage(Component message) {
        this.message = message;
    }

    public Component getMessage() {
        return message;
    }

    @Override
    public boolean isFocused() {
        return focused;
    }

    public boolean isHovered() {
        return isHovered;
    }

    public boolean isHoveredOrFocused() {
        return isHovered() || isFocused();
    }

    @Override
    public boolean isActive() {
        return visible && active;
    }

    @Override
    public void setFocused(boolean focused) {
        this.focused = focused;
    }

    public int getFGColor() {
        if (packedFGColor != UNSET_FG_COLOR) return packedFGColor;
        return active ? 16777215 : 10526880;
    }

    public void setFGColor(int color) {
        this.packedFGColor = color;
    }

    public void clearFGColor() {
        this.packedFGColor = UNSET_FG_COLOR;
    }

    @Override
    public NarratableEntry.NarrationPriority narrationPriority() {
        if (isFocused()) return NarratableEntry.NarrationPriority.FOCUSED;
        return isHovered ? NarratableEntry.NarrationPriority.HOVERED : NarratableEntry.NarrationPriority.NONE;
    }

    @Override
    public final void updateNarration(NarrationElementOutput narrationElementOutput) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.components.AbstractWidget.updateNarration");
    }

    protected abstract void updateWidgetNarration(NarrationElementOutput narrationElementOutput);

    protected void defaultButtonNarrationText(NarrationElementOutput narrationElementOutput) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.components.AbstractWidget.defaultButtonNarrationText");
    }

    @Override
    public int getX() {
        return x;
    }

    @Override
    public void setX(int x) {
        this.x = x;
    }

    @Override
    public int getY() {
        return y;
    }

    @Override
    public void setY(int y) {
        this.y = y;
    }

    public int getRight() {
        return getX() + getWidth();
    }

    public int getBottom() {
        return getY() + getHeight();
    }

    @Override
    public void visitWidgets(Consumer<AbstractWidget> consumer) {
        consumer.accept(this);
    }

    public void setSize(int width, int height) {
        this.width = width;
        this.height = height;
    }

    @Override
    public ScreenRectangle getRectangle() {
        return LayoutElement.super.getRectangle();
    }

    public void setRectangle(int width, int height, int x, int y) {
        setSize(width, height);
        setPosition(x, y);
    }

    @Override
    public int getTabOrderGroup() {
        return tabOrderGroup;
    }

    public void setTabOrderGroup(int tabOrderGroup) {
        this.tabOrderGroup = tabOrderGroup;
    }
}
