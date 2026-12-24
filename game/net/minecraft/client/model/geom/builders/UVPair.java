package net.minecraft.client.model.geom.builders;

/** The stand-in for the game's UVPair: two numbers of a texture. */
public class UVPair {
    private final float u;
    private final float v;

    public UVPair(float u, float v) {
        this.u = u;
        this.v = v;
    }

    public float u() {
        return u;
    }

    public float v() {
        return v;
    }

    @Override
    public String toString() {
        return "(" + u + "," + v + ")";
    }
}
