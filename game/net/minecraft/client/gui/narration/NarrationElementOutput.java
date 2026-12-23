package net.minecraft.client.gui.narration;

import net.minecraft.network.chat.Component;

/** The stand-in for the game's NarrationElementOutput: its type; nothing narrates here. */
public interface NarrationElementOutput {
    default void add(NarratedElementType type, Component contents) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.narration.NarrationElementOutput.add");
    }

    default void add(NarratedElementType type, String contents) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.narration.NarrationElementOutput.add");
    }

    default void add(NarratedElementType type, Component... contents) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.narration.NarrationElementOutput.add");
    }

    void add(NarratedElementType type, NarrationThunk<?> contents);

    NarrationElementOutput nest();
}
