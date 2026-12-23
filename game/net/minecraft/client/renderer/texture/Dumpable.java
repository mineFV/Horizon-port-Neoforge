package net.minecraft.client.renderer.texture;

/** The stand-in for the game's Dumpable: its type. */
public interface Dumpable {
    void dumpContents(net.minecraft.resources.ResourceLocation resourceLocation, java.nio.file.Path path) throws java.io.IOException;
}
