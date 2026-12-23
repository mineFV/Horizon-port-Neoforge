package net.minecraft.client.renderer.texture;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class OverlayTexture implements java.lang.AutoCloseable {
    public static final int NO_OVERLAY = net.minecraft.HorizonRefused.<Integer>value("net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY");
    public OverlayTexture() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.texture.OverlayTexture.<init>");
    }
    public void close() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.texture.OverlayTexture.close");
    }
}
