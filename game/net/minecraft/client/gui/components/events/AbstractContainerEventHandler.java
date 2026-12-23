package net.minecraft.client.gui.components.events;

/** The stand-in for the game's AbstractContainerEventHandler: which child has the focus, told when it changes (observed, ClientProbe). */
public abstract class AbstractContainerEventHandler implements ContainerEventHandler {
    private GuiEventListener focused;
    private boolean isDragging;

    @Override
    public final boolean isDragging() {
        return isDragging;
    }

    @Override
    public final void setDragging(boolean dragging) {
        this.isDragging = dragging;
    }

    @Override
    public GuiEventListener getFocused() {
        return focused;
    }

    @Override
    public void setFocused(GuiEventListener listener) {
        if (focused != null) focused.setFocused(false);
        if (listener != null) listener.setFocused(true);
        this.focused = listener;
    }
}
