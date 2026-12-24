package net.minecraft.client.renderer.texture;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

/**
 * The stand-in for the game's TextureAtlasSprite: a sprite of an atlas by its name. Where it is in the atlas is made up: from twice
 * its number to one more across, from 0 to 1 down, so that a part of it drawn says which sprite it is and which part (`at`).
 */
public class TextureAtlasSprite {
    private static final Map<String, TextureAtlasSprite> SPRITES = new HashMap<>();
    private static final List<TextureAtlasSprite> BY_NUMBER = new ArrayList<>();

    private final ResourceLocation atlasLocation;
    private final ResourceLocation name;
    private final int number;

    TextureAtlasSprite(ResourceLocation atlasLocation, ResourceLocation name, int number) {
        this.atlasLocation = atlasLocation;
        this.name = name;
        this.number = number;
    }

    /** Not the game's: the sprite of that name in that atlas, whether Horizon has it or not. */
    static TextureAtlasSprite of(ResourceLocation atlas, ResourceLocation name) {
        String key = atlas + " " + name;
        TextureAtlasSprite sprite = SPRITES.get(key);
        if (sprite == null) {
            sprite = new TextureAtlasSprite(atlas, name, BY_NUMBER.size());
            SPRITES.put(key, sprite);
            BY_NUMBER.add(sprite);
        }
        return sprite;
    }

    /** Not the game's: the sprite whose place in its atlas `u` is in; null when none is. */
    public static TextureAtlasSprite at(float u) {
        int number = (int) (u / 2.0F);
        return number >= 0 && number < BY_NUMBER.size() ? BY_NUMBER.get(number) : null;
    }

    /** Not the game's: NeoForge's sprite of one white point, which a face drawn without saying which shows. */
    public static TextureAtlasSprite horizonUnit() {
        return of(ResourceLocation.fromNamespaceAndPath("neoforge", "unit"), ResourceLocation.fromNamespaceAndPath("neoforge", "unit"));
    }

    /** Not the game's: its name. */
    public ResourceLocation horizonName() {
        return name;
    }

    public float getU0() {
        return number * 2.0F;
    }

    public float getU1() {
        return number * 2.0F + 1.0F;
    }

    public float getU(float u) {
        return getU0() + u;
    }

    public float getV0() {
        return 0.0F;
    }

    public float getV1() {
        return 1.0F;
    }

    public float getV(float v) {
        return v;
    }

    private SpriteContents contents;

    public SpriteContents contents() {
        if (contents == null) contents = new SpriteContents(name);
        return contents;
    }

    public ResourceLocation atlasLocation() {
        return atlasLocation;
    }

    @Override
    public String toString() {
        return "TextureAtlasSprite{contents='" + contents() + "', u0=" + getU0() + ", u1=" + getU1() + ", v0=" + getV0() + ", v1=" + getV1() + "}";
    }
}
