package net.minecraft.client.renderer;

/** The stand-in for the game's RenderBuffers: what the world is drawn to: Horizon (HorizonPainter). */
public class RenderBuffers {
    /** Not the game's: the client's own. */
    public static final RenderBuffers HORIZON = new RenderBuffers(0);

    public RenderBuffers(int sections) {}

    public MultiBufferSource.BufferSource bufferSource() {
        return HorizonPainter.CLIENT;
    }
}
