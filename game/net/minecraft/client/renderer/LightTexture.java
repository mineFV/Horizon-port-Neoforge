package net.minecraft.client.renderer;

/** The stand-in for the game's LightTexture: how a block's and the sky's light are packed in one number (observed, ClientProbe); the texture is Horizon's. */
public class LightTexture implements AutoCloseable {
    public static final int FULL_BRIGHT = 15728880;
    public static final int FULL_SKY = 15728640;
    public static final int FULL_BLOCK = 240;

    private LightTexture() {}

    @Override
    public void close() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.LightTexture.close");
    }

    public static int pack(int blockLight, int skyLight) {
        return blockLight << 4 | skyLight << 20;
    }

    public static int block(int packedLight) {
        return (packedLight & 0xFFFF) >> 4;
    }

    public static int sky(int packedLight) {
        return packedLight >> 20 & 0xFFFF;
    }
}
