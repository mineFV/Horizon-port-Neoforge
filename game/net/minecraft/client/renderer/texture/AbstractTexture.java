package net.minecraft.client.renderer.texture;

/** The stand-in for the game's AbstractTexture: its type. */
public abstract class AbstractTexture implements AutoCloseable {
    @Override
    public void close() {}
}
