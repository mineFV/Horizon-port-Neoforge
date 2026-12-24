package net.minecraft.client.particle;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.RandomSource;

/** The stand-in for the game's SpriteSet: the pictures of a particle, by its age or at random. */
public interface SpriteSet {
    TextureAtlasSprite get(int age, int lifetime);

    TextureAtlasSprite get(RandomSource random);
}
