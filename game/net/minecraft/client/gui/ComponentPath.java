package net.minecraft.client.gui;

import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;

/** The stand-in for the game's ComponentPath: which of the containers' children has the focus (observed, ClientProbe). */
public interface ComponentPath {
    static ComponentPath leaf(GuiEventListener component) {
        return new Leaf(component);
    }

    static ComponentPath path(ContainerEventHandler component, ComponentPath childPath) {
        return childPath == null ? null : new Path(component, childPath);
    }

    static ComponentPath path(GuiEventListener leaf, ContainerEventHandler... containers) {
        ComponentPath path = leaf(leaf);
        for (ContainerEventHandler container : containers) path = path(container, path);
        return path;
    }

    GuiEventListener component();

    void applyFocus(boolean focused);

    record Path(ContainerEventHandler component, ComponentPath childPath) implements ComponentPath {
        @Override
        public void applyFocus(boolean focused) {
            if (!focused) component.setFocused(null);
            else component.setFocused(childPath.component());
            childPath.applyFocus(focused);
        }
    }

    record Leaf(GuiEventListener component) implements ComponentPath {
        @Override
        public void applyFocus(boolean focused) {
            component.setFocused(focused);
        }
    }
}
