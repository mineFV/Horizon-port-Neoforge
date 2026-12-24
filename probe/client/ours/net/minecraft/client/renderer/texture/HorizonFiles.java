package net.minecraft.client.renderer.texture;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.Material;

/** The client probe's files and sprites, for the stand-ins: a file is what the probe says (HorizonAsk's "asset"), each sprite in the first place of its atlas. */
public final class HorizonFiles {
    private HorizonFiles() {}

    public static final Map<String, String> FILES = new HashMap<>();

    public static void start() {}

    public static net.minecraft.client.resources.sounds.Sound sound(net.minecraft.resources.ResourceLocation id, float volume, float pitch, int weight, int distance) {
        return new net.minecraft.client.resources.sounds.Sound(id, volume, pitch, weight, distance);
    }

    public static net.minecraft.client.sounds.SoundManager sounds(Map<net.minecraft.resources.ResourceLocation, net.minecraft.client.sounds.WeighedSoundEvents> of) {
        return net.minecraft.client.sounds.SoundManager.horizonOf(of);
    }

    public static void put(String id, String text) {
        FILES.put(id, text);
    }

    public static TextureAtlasSprite sprite(Material material) {
        return new TextureAtlasSprite(material.atlasLocation(), material.texture(), 0);
    }

    public static String name(TextureAtlasSprite sprite) {
        return sprite.horizonName().toString();
    }

    public static String type(RenderType type) {
        return type.horizonName();
    }
}
