package net.minecraft.client.gui.components;

/** The stand-in for the game's TabOrderedElement: where an element comes when the tab key goes over them (observed, ClientProbe). */
public interface TabOrderedElement {
    default int getTabOrderGroup() {
        return 0;
    }
}
