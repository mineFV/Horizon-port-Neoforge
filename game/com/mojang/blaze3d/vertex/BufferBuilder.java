package com.mojang.blaze3d.vertex;

import java.util.ArrayList;
import java.util.List;

/** The stand-in for the game's BufferBuilder: the corners a mod's own drawing gives, kept as they are (their light and normals aren't: a screen has none). */
public class BufferBuilder implements VertexConsumer {
    final VertexFormat.Mode mode;
    final VertexFormat format;
    /** Whether its quads may be no rectangles (HorizonBuffers). */
    boolean slanted;
    /** x, y, z, u, v of each. */
    final List<float[]> corners = new ArrayList<>();
    /** Its colour, ARGB: white until it is given. */
    final List<Integer> colors = new ArrayList<>();

    BufferBuilder(VertexFormat.Mode mode, VertexFormat format) {
        this.mode = mode;
        this.format = format;
    }

    public MeshData build() {
        return corners.isEmpty() ? null : new MeshData(this);
    }

    public MeshData buildOrThrow() {
        MeshData made = build();
        if (made == null) throw new IllegalStateException("BufferBuilder was empty");
        return made;
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        corners.add(new float[] {x, y, z, 0.0F, 0.0F});
        colors.add(-1);
        return this;
    }

    @Override
    public VertexConsumer setColor(int red, int green, int blue, int alpha) {
        colors.set(colors.size() - 1, (alpha & 255) << 24 | (red & 255) << 16 | (green & 255) << 8 | blue & 255);
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        float[] corner = corners.get(corners.size() - 1);
        corner[3] = u;
        corner[4] = v;
        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        return this;
    }

    @Override
    public VertexConsumer setNormal(float normalX, float normalY, float normalZ) {
        return this;
    }
}
