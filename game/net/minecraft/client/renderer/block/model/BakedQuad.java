package net.minecraft.client.renderer.block.model;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;

/** The stand-in for the game's BakedQuad: a face, its four corners eight ints each (place, colour, texture, light, normal: DefaultVertexFormat.BLOCK). */
public class BakedQuad {
    protected final int[] vertices;
    protected final int tintIndex;
    protected final Direction direction;
    protected final TextureAtlasSprite sprite;
    private final boolean shade;
    private final boolean hasAmbientOcclusion;

    public BakedQuad(int[] vertices, int tintIndex, Direction direction, TextureAtlasSprite sprite, boolean shade) {
        this(vertices, tintIndex, direction, sprite, shade, true);
    }

    public BakedQuad(int[] vertices, int tintIndex, Direction direction, TextureAtlasSprite sprite, boolean shade, boolean hasAmbientOcclusion) {
        this.vertices = vertices;
        this.tintIndex = tintIndex;
        this.direction = direction;
        this.sprite = sprite;
        this.shade = shade;
        this.hasAmbientOcclusion = hasAmbientOcclusion;
    }

    public TextureAtlasSprite getSprite() {
        return sprite;
    }

    public int[] getVertices() {
        return vertices;
    }

    public boolean isTinted() {
        return tintIndex != -1;
    }

    public int getTintIndex() {
        return tintIndex;
    }

    public Direction getDirection() {
        return direction;
    }

    public boolean isShade() {
        return shade;
    }

    public boolean hasAmbientOcclusion() {
        return hasAmbientOcclusion;
    }
}
