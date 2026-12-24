package net.neoforged.neoforge.client.model.pipeline;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;

/** The stand-in for NeoForge's QuadBakingVertexConsumer: four corners drawn to it make a model's face; what is on its tint, side and shade stays for the next. */
public class QuadBakingVertexConsumer implements VertexConsumer {
    private final int[] quadData = new int[32];
    private int vertexIndex;
    private boolean building;
    private int tintIndex = -1;
    private Direction direction = Direction.DOWN;
    private TextureAtlasSprite sprite = net.minecraft.client.renderer.texture.TextureAtlasSprite.horizonUnit();
    private boolean shade;
    private boolean hasAmbientOcclusion;

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        if (building) {
            if (++vertexIndex > 4) throw new IllegalStateException("Expected quad export after fourth vertex");
        }
        building = true;
        int at = vertexIndex * 8;
        quadData[at] = Float.floatToRawIntBits(x);
        quadData[at + 1] = Float.floatToRawIntBits(y);
        quadData[at + 2] = Float.floatToRawIntBits(z);
        return this;
    }

    @Override
    public VertexConsumer setNormal(float normalX, float normalY, float normalZ) {
        quadData[vertexIndex * 8 + 7] = (int) (normalX * 127.0F) & 0xFF | ((int) (normalY * 127.0F) & 0xFF) << 8 | ((int) (normalZ * 127.0F) & 0xFF) << 16;
        return this;
    }

    @Override
    public VertexConsumer setColor(int red, int green, int blue, int alpha) {
        quadData[vertexIndex * 8 + 3] = (alpha & 0xFF) << 24 | (blue & 0xFF) << 16 | (green & 0xFF) << 8 | red & 0xFF;
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        quadData[vertexIndex * 8 + 4] = Float.floatToRawIntBits(u);
        quadData[vertexIndex * 8 + 5] = Float.floatToRawIntBits(v);
        return this;
    }

    /** A face of a block's holds none. */
    @Override
    public VertexConsumer setUv1(int u, int v) {
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        quadData[vertexIndex * 8 + 6] = u & 0xFFFF | (v & 0xFFFF) << 16;
        return this;
    }

    public void setTintIndex(int tintIndex) {
        this.tintIndex = tintIndex;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    public void setSprite(TextureAtlasSprite sprite) {
        this.sprite = sprite;
    }

    public void setShade(boolean shade) {
        this.shade = shade;
    }

    public void setHasAmbientOcclusion(boolean hasAmbientOcclusion) {
        this.hasAmbientOcclusion = hasAmbientOcclusion;
    }

    public BakedQuad bakeQuad() {
        if (!building || ++vertexIndex != 4) throw new IllegalStateException("Not enough vertices available. Vertices in buffer: " + vertexIndex);
        BakedQuad quad = new BakedQuad(quadData.clone(), tintIndex, direction, sprite, shade, hasAmbientOcclusion);
        vertexIndex = 0;
        building = false;
        java.util.Arrays.fill(quadData, 0);
        return quad;
    }
}
