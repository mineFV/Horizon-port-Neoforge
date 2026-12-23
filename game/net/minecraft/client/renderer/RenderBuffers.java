package net.minecraft.client.renderer;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class RenderBuffers {
    public RenderBuffers(int p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.RenderBuffers.<init>");
    }
    public net.minecraft.client.renderer.MultiBufferSource.BufferSource bufferSource() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.RenderBuffers.bufferSource");
    }
}
