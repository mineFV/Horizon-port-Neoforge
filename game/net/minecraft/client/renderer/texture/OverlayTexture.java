package net.minecraft.client.renderer.texture;

/** The stand-in for the game's OverlayTexture: the numbers for how white and how red what is drawn is (hurt, about to explode). */
public class OverlayTexture implements AutoCloseable {
    public static final int NO_WHITE_U = 0;
    public static final int RED_OVERLAY_V = 3;
    public static final int WHITE_OVERLAY_V = 10;
    public static final int NO_OVERLAY = pack(0, 10);

    /** Its texture is Horizon's. */
    public OverlayTexture() {}

    public static int u(float u) {
        return (int) (u * 15.0F);
    }

    public static int v(boolean hurt) {
        return hurt ? 3 : 10;
    }

    public static int pack(int u, int v) {
        return u | v << 16;
    }

    public static int pack(float u, boolean hurt) {
        return pack(u(u), v(hurt));
    }

    @Override
    public void close() {}
}
