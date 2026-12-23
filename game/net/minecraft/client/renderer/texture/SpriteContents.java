package net.minecraft.client.renderer.texture;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class SpriteContents implements net.minecraft.client.renderer.texture.Stitcher.Entry, java.lang.AutoCloseable {
    protected SpriteContents() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.texture.SpriteContents.<init>");
    }
    public int height() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.texture.SpriteContents.height");
    }
    public net.minecraft.resources.ResourceLocation name() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.texture.SpriteContents.name");
    }
    public java.lang.String toString() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.texture.SpriteContents.toString");
    }
    public int width() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.texture.SpriteContents.width");
    }
    public void close() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.texture.SpriteContents.close");
    }
}
