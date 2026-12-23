package net.neoforged.neoforge.client.extensions;

/** The stand-in for NeoForge's IAbstractWidgetExtension: a press by a button, handed over as a press (observed, ClientProbe). */
public interface IAbstractWidgetExtension {
    default void onClick(double mouseX, double mouseY, int button) {
        ((net.minecraft.client.gui.components.AbstractWidget) this).onClick(mouseX, mouseY);
    }
}
