package com.mojang.blaze3d.vertex;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.HorizonDrawing;

/**
 * The stand-in for the game's BufferUploader: a buffer drawn with the texture and the colour set then (RenderSystem), its rectangles
 * written down for Horizon to draw (HorizonDrawing). What isn't made of rectangles along the screen's edges isn't modelled.
 */
public class BufferUploader {
    public static void drawWithShader(MeshData meshData) {
        draw(meshData.of);
    }

    private static UnsupportedOperationException refused(String what) {
        return net.minecraft.HorizonRefused.of("com.mojang.blaze3d.vertex.BufferUploader.drawWithShader, " + what);
    }

    /** What a buffer's rectangles draw, in their order. */
    public static void draw(BufferBuilder buffer) {
        if (buffer.mode != VertexFormat.Mode.QUADS) throw refused(buffer.mode.toString());
        String texture = null;
        if (buffer.format == DefaultVertexFormat.POSITION_TEX || buffer.format == DefaultVertexFormat.POSITION_TEX_COLOR || buffer.format == DefaultVertexFormat.PARTICLE) {
            texture = RenderSystem.horizonTexture();
            if (texture == null) throw refused("without a texture");
        } else if (buffer.format != DefaultVertexFormat.POSITION_COLOR) {
            throw refused("another format");
        }
        for (int i = 0; i + 3 < buffer.corners.size(); i += 4) {
            if (buffer.slanted) slanted(buffer, i);
            else rectangle(buffer, i, texture);
        }
    }

    /** A quad of any slant, in the middle of its corners' colours. */
    private static void slanted(BufferBuilder buffer, int at) {
        float[] places = new float[9];
        int[] sum = new int[4];
        for (int i = 0; i < 4; i++) {
            float[] c = buffer.corners.get(at + i);
            places[2 * i] = c[0];
            places[2 * i + 1] = c[1];
            places[8] += c[2] / 4.0F;
            for (int part = 0; part < 4; part++) sum[part] += buffer.colors.get(at + i) >>> 8 * part & 255;
        }
        HorizonDrawing.slanted(places, sum[3] / 4 << 24 | sum[2] / 4 << 16 | sum[1] / 4 << 8 | sum[0] / 4);
    }

    private static void rectangle(BufferBuilder buffer, int at, String texture) {
        float[] first = buffer.corners.get(at);
        float x0 = first[0], x1 = first[0], y0 = first[1], y1 = first[1];
        for (int i = 1; i < 4; i++) {
            float[] c = buffer.corners.get(at + i);
            x0 = Math.min(x0, c[0]);
            x1 = Math.max(x1, c[0]);
            y0 = Math.min(y0, c[1]);
            y1 = Math.max(y1, c[1]);
        }
        // The texture's place and the colour at each corner: left and right, top and bottom.
        float u0 = 0.0F, u1 = 0.0F, v0 = 0.0F, v1 = 0.0F;
        int[] colors = new int[4];
        for (int i = 0; i < 4; i++) {
            float[] c = buffer.corners.get(at + i);
            boolean left = c[0] == x0, top = c[1] == y0;
            if (!left && c[0] != x1 || !top && c[1] != y1) throw refused("a quad that is no rectangle");
            if (left) u0 = c[3];
            else u1 = c[3];
            if (top) v0 = c[4];
            else v1 = c[4];
            colors[(left ? 0 : 1) + (top ? 0 : 2)] = buffer.colors.get(at + i);
        }
        if (x0 == x1 || y0 == y1) return;
        float z = first[2];
        if (colors[0] == colors[1] && colors[2] == colors[3]) {
            if (texture != null && colors[0] != colors[2]) throw refused("a texture under two colours");
            HorizonDrawing.quad(texture, x0, y0, x1, y1, z, u0, v0, u1, v1, colors[0], colors[2]);
            return;
        }
        if (texture != null) throw refused("a texture under two colours");
        // Colours going across: a column for each pixel, each going downwards.
        int columns = Math.max(1, (int) Math.ceil(x1 - x0));
        for (int i = 0; i < columns; i++) {
            float middle = (i + 0.5F) / columns;
            HorizonDrawing.quad(null, x0 + (x1 - x0) * i / columns, y0, x0 + (x1 - x0) * (i + 1) / columns, y1, z, 0.0F, 0.0F, 0.0F, 0.0F, between(colors[0], colors[1], middle), between(colors[2], colors[3], middle));
        }
    }

    private static int between(int from, int to, float part) {
        int out = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int a = from >>> shift & 255, b = to >>> shift & 255;
            out |= Math.round(a + (b - a) * part) << shift;
        }
        return out;
    }
}
