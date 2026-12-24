package net.minecraft.client.particle;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

/** Not the game's: the pictures of a kind of particles, as its file lists them (assets/<ns>/particles/<path>.json). */
final class HorizonPictures implements SpriteSet {
    private final List<TextureAtlasSprite> sprites = new ArrayList<>();

    HorizonPictures(ResourceLocation type) {
        String text = net.minecraft.client.resources.model.HorizonAssets.text(ResourceLocation.fromNamespaceAndPath(type.getNamespace(), "particles/" + type.getPath() + ".json"));
        TextureAtlas atlas = new TextureAtlas(TextureAtlas.LOCATION_PARTICLES);
        for (com.google.gson.JsonElement e : com.google.gson.JsonParser.parseString(text).getAsJsonObject().getAsJsonArray("textures")) sprites.add(atlas.getSprite(ResourceLocation.parse(e.getAsString())));
    }

    @Override
    public TextureAtlasSprite get(int age, int lifetime) {
        return sprites.get(age * (sprites.size() - 1) / lifetime);
    }

    @Override
    public TextureAtlasSprite get(RandomSource random) {
        return sprites.get(random.nextInt(sprites.size()));
    }
}
