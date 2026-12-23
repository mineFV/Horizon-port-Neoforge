package net.minecraft.client.renderer.texture;

import net.minecraft.resources.ResourceLocation;

/**
 * The stand-in for the game's TextureAtlas: the blocks' atlas, each of its sprites by its name (Minecraft.getTextureAtlas). Horizon
 * keeps them where it does: a sprite here has a place of its own no other has, which says which it is when it is drawn (HorizonDrawing).
 */
public class TextureAtlas extends AbstractTexture implements Dumpable, Tickable {
    public static final ResourceLocation LOCATION_BLOCKS = ResourceLocation.withDefaultNamespace("textures/atlas/blocks.png");
    public static final ResourceLocation LOCATION_PARTICLES = ResourceLocation.withDefaultNamespace("textures/atlas/particles.png");

    private final ResourceLocation location;

    public TextureAtlas(ResourceLocation location) {
        this.location = location;
    }

    public TextureAtlasSprite getSprite(ResourceLocation name) {
        return TextureAtlasSprite.of(location, name);
    }

    public ResourceLocation location() {
        return location;
    }

    @Override
    public void tick() {}

    @Override
    public void dumpContents(ResourceLocation resourceLocation, java.nio.file.Path path) throws java.io.IOException {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.texture.TextureAtlas.dumpContents");
    }

    @Override
    public void close() {}
}
