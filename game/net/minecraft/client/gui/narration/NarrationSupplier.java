package net.minecraft.client.gui.narration;

/** The stand-in for the game's NarrationSupplier: what the narrator reads of an element (never asked here: Horizon's narrator reads its own). */
public interface NarrationSupplier {
    void updateNarration(NarrationElementOutput narrationElementOutput);
}
