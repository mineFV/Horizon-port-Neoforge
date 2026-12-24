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

    /** What is hurt is drawn red: Horizon's to do. */
    @Override
    public VertexConsumer setUv1(int u, int v) {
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
