package net.minecraft.client.resources;

import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;

/** The stand-in for the game's TextureAtlasHolder: an atlas of the mod's own: its sprites by their names, which Horizon has among its own. */
public abstract class TextureAtlasHolder implements net.minecraft.server.packs.resources.PreparableReloadListener, AutoCloseable {
    protected final TextureAtlas textureAtlas;

    public TextureAtlasHolder(TextureManager textureManager, ResourceLocation textureAtlasLocation, ResourceLocation atlasInfoLocation) {
        this.textureAtlas = new TextureAtlas(textureAtlasLocation);
    }

    protected TextureAtlasSprite getSprite(ResourceLocation location) {
        return textureAtlas.getSprite(location);
    }

    @Override
    public void close() {}
}
