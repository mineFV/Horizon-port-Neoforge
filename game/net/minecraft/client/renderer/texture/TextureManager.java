package net.minecraft.client.renderer.texture;

/** The stand-in for the game's TextureManager: the textures are Horizon's. */
public class TextureManager implements net.minecraft.server.packs.resources.PreparableReloadListener, Tickable, AutoCloseable {
    /** Not the game's: the client's own (Minecraft.getTextureManager). */
    public static final TextureManager HORIZON = new TextureManager(null);

    public TextureManager(net.minecraft.server.packs.resources.ResourceManager resourceManager) {}

    @Override
    public void tick() {}

    @Override
    public void close() {}
}
