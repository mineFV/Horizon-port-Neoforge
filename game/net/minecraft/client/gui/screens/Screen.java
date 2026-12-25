package net.minecraft.client.gui.screens;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/**
 * The stand-in for the game's Screen: a mod's own screen and its elements, observed (ClientProbe): made at its first opening,
 * made again when the window's size changes; its elements drawn in the order they were added; a tooltip kept for the end of the frame.
 * What is under it (the darkened world), the narrator and moving the focus by the keyboard are Horizon's: Escape and the keys no
 * element takes go back to it (HorizonScreens).
 */
public abstract class Screen extends AbstractContainerEventHandler implements Renderable {
    protected final Component title;
    private final List<GuiEventListener> children = new ArrayList<>();
    private final List<NarratableEntry> narratables = new ArrayList<>();
    protected Minecraft minecraft;
    private boolean initialized;
    public int width;
    public int height;
    public final List<Renderable> renderables = new ArrayList<>();
    protected Font font;
    public DeferredTooltipRendering deferredTooltipRendering;

    protected Screen(Component title) {
        this.title = title;
    }

    public Component getTitle() {
        return title;
    }

    public Component getNarrationMessage() {
        return getTitle();
    }

    public final void renderWithTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        render(guiGraphics, mouseX, mouseY, partialTick);
        if (deferredTooltipRendering != null) {
            guiGraphics.renderTooltip(font, deferredTooltipRendering.tooltip(), deferredTooltipRendering.positioner(), mouseX, mouseY);
            deferredTooltipRendering = null;
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        for (Renderable renderable : renderables) renderable.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    /** Escape closes it, which Horizon does. A key the one with the focus doesn't take may move it: Tab, from the last back to the first, shift held the other way; the arrows, no further than the last. */
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256 && shouldCloseOnEsc()) {
            HorizonScreens.pass();
            return true;
        }
        if (super.keyPressed(keyCode, scanCode, modifiers)) return true;
        FocusNavigationEvent event = switch (keyCode) {
            case 258 -> new FocusNavigationEvent.TabNavigation(!hasShiftDown());
            case 262 -> new FocusNavigationEvent.ArrowNavigation(net.minecraft.client.gui.navigation.ScreenDirection.RIGHT);
            case 263 -> new FocusNavigationEvent.ArrowNavigation(net.minecraft.client.gui.navigation.ScreenDirection.LEFT);
            case 264 -> new FocusNavigationEvent.ArrowNavigation(net.minecraft.client.gui.navigation.ScreenDirection.DOWN);
            case 265 -> new FocusNavigationEvent.ArrowNavigation(net.minecraft.client.gui.navigation.ScreenDirection.UP);
            default -> null;
        };
        if (event == null) return false;
        ComponentPath path = nextFocusPath(event);
        if (path == null && keyCode == 258) {
            clearFocus();
            path = nextFocusPath(event);
        }
        if (path != null) changeFocus(path);
        return false;
    }

    protected void setInitialFocus() {
        if (minecraft.getLastInputType().isKeyboard()) throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.screens.Screen.setInitialFocus, opened by the keyboard");
    }

    protected void setInitialFocus(GuiEventListener listener) {
        ComponentPath path = ComponentPath.path(this, listener.nextFocusPath(new FocusNavigationEvent.InitialFocus()));
        if (path != null) changeFocus(path);
    }

    public void clearFocus() {
        ComponentPath path = getCurrentFocusPath();
        if (path != null) path.applyFocus(false);
    }

    protected void changeFocus(ComponentPath path) {
        clearFocus();
        path.applyFocus(true);
    }

    public boolean shouldCloseOnEsc() {
        return true;
    }

    public void onClose() {
        minecraft.setScreen(null);
    }

    protected <T extends GuiEventListener & Renderable & NarratableEntry> T addRenderableWidget(T widget) {
        renderables.add(widget);
        return addWidget(widget);
    }

    protected <T extends Renderable> T addRenderableOnly(T renderable) {
        renderables.add(renderable);
        return renderable;
    }

    protected <T extends GuiEventListener & NarratableEntry> T addWidget(T listener) {
        children.add(listener);
        narratables.add(listener);
        return listener;
    }

    protected void removeWidget(GuiEventListener listener) {
        if (listener instanceof Renderable renderable) renderables.remove(renderable);
        if (listener instanceof NarratableEntry narratable) narratables.remove(narratable);
        children.remove(listener);
    }

    protected void clearWidgets() {
        renderables.clear();
        children.clear();
        narratables.clear();
    }

    public static List<Component> getTooltipFromItem(Minecraft minecraft, ItemStack item) {
        net.minecraft.world.item.TooltipFlag flag = minecraft.options.advancedItemTooltips ? net.minecraft.world.item.TooltipFlag.ADVANCED : net.minecraft.world.item.TooltipFlag.NORMAL;
        return item.getTooltipLines(net.minecraft.world.item.Item.TooltipContext.of(minecraft.level), minecraft.player, flag);
    }

    protected void insertText(String text, boolean overwrite) {}

    public final void init(Minecraft minecraft, int width, int height) {
        this.minecraft = minecraft;
        this.font = minecraft.font;
        this.width = width;
        this.height = height;
        if (initialized) {
            repositionElements();
        } else {
            init();
            setInitialFocus();
        }
        initialized = true;
    }

    protected void rebuildWidgets() {
        clearWidgets();
        clearFocus();
        init();
        setInitialFocus();
    }

    @Override
    public List<? extends GuiEventListener> children() {
        return children;
    }

    protected void init() {}

    public void tick() {}

    public void removed() {}

    public void added() {}

    /** The darkened world behind it is Horizon's. */
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {}

    /** The world behind it, darker: Horizon's, but behind one of the mod's own alone. */
    public void renderTransparentBackground(GuiGraphics guiGraphics) {
        if (HorizonScreens.whole()) guiGraphics.fillGradient(0, 0, width, height, 0xC0101010, 0xD0101010);
    }

    public boolean isPauseScreen() {
        return true;
    }

    public static boolean hasControlDown() {
        return (HorizonScreens.modifiers() & 2) != 0;
    }

    public static boolean hasShiftDown() {
        return (HorizonScreens.modifiers() & 1) != 0;
    }

    public static boolean hasAltDown() {
        return (HorizonScreens.modifiers() & 4) != 0;
    }

    public static boolean isCut(int keyCode) {
        return keyCode == 88 && hasControlDown() && !hasShiftDown() && !hasAltDown();
    }

    public static boolean isPaste(int keyCode) {
        return keyCode == 86 && hasControlDown() && !hasShiftDown() && !hasAltDown();
    }

    public static boolean isCopy(int keyCode) {
        return keyCode == 67 && hasControlDown() && !hasShiftDown() && !hasAltDown();
    }

    public static boolean isSelectAll(int keyCode) {
        return keyCode == 65 && hasControlDown() && !hasShiftDown() && !hasAltDown();
    }

    protected void repositionElements() {
        rebuildWidgets();
    }

    public void resize(Minecraft minecraft, int width, int height) {
        init(minecraft, width, height);
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return true;
    }

    public Minecraft getMinecraft() {
        return minecraft;
    }

    protected void clearTooltipForNextRenderPass() {
        this.deferredTooltipRendering = null;
    }

    public void setTooltipForNextRenderPass(List<FormattedCharSequence> tooltip) {
        setTooltipForNextRenderPass(tooltip, DefaultTooltipPositioner.INSTANCE, true);
    }

    public void setTooltipForNextRenderPass(List<FormattedCharSequence> tooltip, ClientTooltipPositioner positioner, boolean override) {
        if (deferredTooltipRendering == null || override) this.deferredTooltipRendering = new DeferredTooltipRendering(tooltip, positioner);
    }

    public void setTooltipForNextRenderPass(Component tooltip) {
        setTooltipForNextRenderPass(Tooltip.splitTooltip(minecraft, tooltip));
    }

    public void setTooltipForNextRenderPass(Tooltip tooltip, ClientTooltipPositioner positioner, boolean override) {
        setTooltipForNextRenderPass(tooltip.toCharSequence(minecraft), positioner, override);
    }

    @Override
    public ScreenRectangle getRectangle() {
        return new ScreenRectangle(0, 0, width, height);
    }

    public record DeferredTooltipRendering(List<FormattedCharSequence> tooltip, ClientTooltipPositioner positioner) {}
}
