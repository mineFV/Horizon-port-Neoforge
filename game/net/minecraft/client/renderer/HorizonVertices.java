package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Arrays;

/** Not the game's: the corners a mod's renderer draws one way (a RenderType), kept as they come: each one's place, texture, colour and light. */
public final class HorizonVertices implements VertexConsumer {
    final RenderType type;
    float[] places = new float[5 * 32];
    int[] numbers = new int[2 * 32];
    int count;

    HorizonVertices(RenderType type) {
        this.type = type;
    }

    static boolean lines(com.mojang.blaze3d.vertex.VertexFormat.Mode mode) {
        return switch (mode) {
            case LINES, LINE_STRIP, DEBUG_LINES, DEBUG_LINE_STRIP -> true;
            default -> false;
        };
    }

    /** The corners as Horizon takes them: lines two by two, faces four by four, a triangle's last one twice; and their picture moved where the type says so. */
    void inFours() {
        float[] moved = type.horizonState() == null ? new float[2] : type.horizonState().horizonMoved();
        for (int i = 0; i < count; i++) {
            places[i * 5 + 3] += moved[0];
            places[i * 5 + 4] += moved[1];
        }
        switch (type.mode()) {
            case QUADS, LINES, DEBUG_LINES -> {}
            case LINE_STRIP, DEBUG_LINE_STRIP -> taken(2 * (count - 1), i -> (i + 1) / 2);
            // Two triangles of a strip that share an edge are a face.
            case TRIANGLE_STRIP -> taken((count - 1) / 2 * 4, i -> Math.min(count - 1, i / 4 * 2 + (i % 4 == 2 ? 3 : i % 4 == 3 ? 2 : i % 4)));
            case TRIANGLES -> taken(count / 3 * 4, i -> i / 4 * 3 + Math.min(2, i % 4));
            case TRIANGLE_FAN -> taken((count - 2) * 4, i -> i % 4 == 0 ? 0 : i / 4 + Math.min(2, i % 4));
        }
    }

    private void taken(int all, java.util.function.IntUnaryOperator from) {
        all = Math.max(all, 0);
        float[] places = new float[5 * all];
        int[] numbers = new int[2 * all];
        for (int i = 0; i < all; i++) {
            System.arraycopy(this.places, from.applyAsInt(i) * 5, places, i * 5, 5);
            System.arraycopy(this.numbers, from.applyAsInt(i) * 2, numbers, i * 2, 2);
        }
        this.places = places;
        this.numbers = numbers;
        count = all;
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        if (count * 5 == places.length) {
            places = Arrays.copyOf(places, places.length * 2);
            numbers = Arrays.copyOf(numbers, numbers.length * 2);
        }
        int at = count * 5;
        places[at] = x;
        places[at + 1] = y;
        places[at + 2] = z;
        places[at + 3] = 0.0F;
        places[at + 4] = 0.0F;
        numbers[count * 2] = -1;
        numbers[count * 2 + 1] = LightTexture.FULL_BRIGHT;
        count++;
        return this;
    }

    @Override
    public VertexConsumer setColor(int red, int green, int blue, int alpha) {
        numbers[count * 2 - 2] = (alpha & 255) << 24 | (red & 255) << 16 | (green & 255) << 8 | blue & 255;
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        places[count * 5 - 2] = u;
        places[count * 5 - 1] = v;
        return this;
    }

    /** What is hurt is drawn red: the game mixes 178 parts of its colour with 77 of red, of which a tint, all Horizon takes, can do the first for its green and its blue. */
    @Override
    public VertexConsumer setUv1(int u, int v) {
        if (v >= 8) return this;
        int color = numbers[count * 2 - 2];
        numbers[count * 2 - 2] = color & 0xFFFF0000 | (color >> 8 & 255) * 178 / 255 << 8 | (color & 255) * 178 / 255;
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        numbers[count * 2 - 1] = u & 0xFFFF | v << 16;
        return this;
    }

    /** Horizon lights a face by where it looks. */
    @Override
    public VertexConsumer setNormal(float normalX, float normalY, float normalZ) {
        return this;
    }
}
