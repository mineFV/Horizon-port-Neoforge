package net.minecraft.client.renderer.block.model;

/** The stand-in for the game's BlockFaceUV: the part of its texture a face shows, in sixteenths (left, top, right, bottom), and how it is turned. */
public class BlockFaceUV {
    public float[] uvs;
    public final int rotation;

    public BlockFaceUV(float[] uvs, int rotation) {
        this.uvs = uvs;
        this.rotation = rotation;
    }

    public float getU(int corner) {
        if (uvs == null) throw new NullPointerException("uvs");
        return uvs[turned(corner) < 2 ? 0 : 2];
    }

    public float getV(int corner) {
        if (uvs == null) throw new NullPointerException("uvs");
        int at = turned(corner);
        return uvs[at == 0 || at == 3 ? 1 : 3];
    }

    private int turned(int corner) {
        return (corner + rotation / 90) % 4;
    }

    public int getReverseIndex(int corner) {
        return (corner + 4 - rotation / 90) % 4;
    }

    public void setMissingUv(float[] uvs) {
        if (this.uvs == null) this.uvs = uvs;
    }
}
