package com.mojang.blaze3d.vertex;

/** The stand-in for the game's Tesselator: it begins the buffers a mod's own drawing fills. */
public class Tesselator {
    private static final Tesselator INSTANCE = new Tesselator();

    public static Tesselator getInstance() {
        return INSTANCE;
    }

    public BufferBuilder begin(VertexFormat.Mode mode, VertexFormat format) {
        return new BufferBuilder(mode, format);
    }
}
