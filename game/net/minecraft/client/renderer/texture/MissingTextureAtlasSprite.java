package net.minecraft.client.renderer.texture;

import net.minecraft.resources.ResourceLocation;

/** The stand-in for the game's MissingTextureAtlasSprite: the name of the sprite of what has none (observed, ClientProbe). */
public final class MissingTextureAtlasSprite {
    private static final ResourceLocation MISSING_TEXTURE_LOCATION = ResourceLocation.withDefaultNamespace("missingno");

    public static ResourceLocation getLocation() {
        return MISSING_TEXTURE_LOCATION;
    }
}
