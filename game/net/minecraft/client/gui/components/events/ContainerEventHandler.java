package net.minecraft.client.gui.components.events;

import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;

/**
 * The stand-in for the game's ContainerEventHandler: what holds elements and hands them the mouse and the keys, observed
 * (ClientProbe): a press to the first child that takes it, which then has the focus and, by the left button, is dragged; a drag and
 * its release to the focused one; the wheel to the one under the mouse; the keys to the focused one. Moving the focus by the
 * keyboard (Tab, the arrows) isn't modelled: it refuses.
 */
public interface ContainerEventHandler extends GuiEventListener {
    List<? extends GuiEventListener> children();

    default Optional<GuiEventListener> getChildAt(double mouseX, double mouseY) {
        for (GuiEventListener child : children()) {
            if (child.isMouseOver(mouseX, mouseY)) return Optional.of(child);
        }
        return Optional.empty();
    }

    @Override
    default boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (GuiEventListener child : children()) {
            if (child.mouseClicked(mouseX, mouseY, button)) {
                setFocused(child);
                if (button == 0) setDragging(true);
                return true;
            }
        }
        return false;
    }

    @Override
    default boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && isDragging()) {
            setDragging(false);
            if (getFocused() != null) return getFocused().mouseReleased(mouseX, mouseY, button);
        }
        Optional<GuiEventListener> child = getChildAt(mouseX, mouseY);
        return child.isPresent() && child.get().mouseReleased(mouseX, mouseY, button);
    }

    @Override
    default boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        return getFocused() != null && isDragging() && button == 0 && getFocused().mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    boolean isDragging();

    void setDragging(boolean isDragging);

    @Override
    default boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        Optional<GuiEventListener> child = getChildAt(mouseX, mouseY);
        return child.isPresent() && child.get().mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    default boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return getFocused() != null && getFocused().keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    default boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        return getFocused() != null && getFocused().keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    default boolean charTyped(char codePoint, int modifiers) {
        return getFocused() != null && getFocused().charTyped(codePoint, modifiers);
    }

    GuiEventListener getFocused();

    void setFocused(GuiEventListener focused);

    @Override
    default void setFocused(boolean focused) {}

    @Override
    default boolean isFocused() {
        return getFocused() != null;
    }

    @Override
    default ComponentPath getCurrentFocusPath() {
        GuiEventListener focused = getFocused();
        return focused != null ? ComponentPath.path(this, focused.getCurrentFocusPath()) : null;
    }

    @Override
    default ComponentPath nextFocusPath(FocusNavigationEvent event) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.components.events.ContainerEventHandler.nextFocusPath");
    }

    default ComponentPath handleTabNavigation(FocusNavigationEvent.TabNavigation event) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.components.events.ContainerEventHandler.handleTabNavigation");
    }

    default ComponentPath handleArrowNavigation(FocusNavigationEvent.ArrowNavigation event) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.components.events.ContainerEventHandler.handleArrowNavigation");
    }
}
