package net.minecraft.client.renderer;

import net.minecraft.client.renderer.texture.TextureAtlas;

/** The stand-in for the game's Sheets: the ways to draw what is on the blocks' atlas as an entity is drawn; the other atlases aren't modelled. */
public class Sheets {
    public static RenderType solidBlockSheet() {
        return RenderType.entitySolid(TextureAtlas.LOCATION_BLOCKS);
    }

    public static RenderType cutoutBlockSheet() {
        return RenderType.entityCutout(TextureAtlas.LOCATION_BLOCKS);
    }

    public static RenderType translucentItemSheet() {
        return RenderType.itemEntityTranslucentCull(TextureAtlas.LOCATION_BLOCKS);
    }

    public static RenderType translucentCullBlockSheet() {
        return RenderType.entityTranslucentCull(TextureAtlas.LOCATION_BLOCKS);
    }
}
