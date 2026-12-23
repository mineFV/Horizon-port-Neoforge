package net.minecraft.client.renderer.block.model;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class BakedQuad {
    public BakedQuad(int[] p0, int p1, net.minecraft.core.Direction p2, net.minecraft.client.renderer.texture.TextureAtlasSprite p3, boolean p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.block.model.BakedQuad.<init>");
    }
    public net.minecraft.core.Direction getDirection() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.block.model.BakedQuad.getDirection");
    }
    public net.minecraft.client.renderer.texture.TextureAtlasSprite getSprite() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.block.model.BakedQuad.getSprite");
    }
    public int getTintIndex() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.block.model.BakedQuad.getTintIndex");
    }
    public int[] getVertices() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.block.model.BakedQuad.getVertices");
    }
    public boolean hasAmbientOcclusion() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.block.model.BakedQuad.hasAmbientOcclusion");
    }
    public boolean isShade() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.block.model.BakedQuad.isShade");
    }
}
