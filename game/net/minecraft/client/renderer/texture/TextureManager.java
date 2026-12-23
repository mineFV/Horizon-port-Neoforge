package net.minecraft.client.renderer.texture;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class TextureManager implements net.minecraft.server.packs.resources.PreparableReloadListener, net.minecraft.client.renderer.texture.Tickable, java.lang.AutoCloseable {
    public TextureManager(net.minecraft.server.packs.resources.ResourceManager p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.texture.TextureManager.<init>");
    }
    public void close() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.texture.TextureManager.close");
    }
    public void tick() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.texture.TextureManager.tick");
    }
}
