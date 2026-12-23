package net.minecraft.client.gui.narration;

import net.minecraft.client.gui.components.TabOrderedElement;

/** The stand-in for the game's NarratableEntry (observed, ClientProbe). */
public interface NarratableEntry extends TabOrderedElement, NarrationSupplier {
    NarrationPriority narrationPriority();

    default boolean isActive() {
        return true;
    }

    enum NarrationPriority {
        NONE, HOVERED, FOCUSED;

        public boolean isTerminal() {
            return this == FOCUSED;
        }
    }
}
