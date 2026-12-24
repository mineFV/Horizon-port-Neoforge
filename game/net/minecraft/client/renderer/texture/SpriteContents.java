package net.minecraft.client.renderer.texture;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.resources.model.HorizonAssets;
import net.minecraft.resources.ResourceLocation;

/**
 * The stand-in for the game's SpriteContents: a sprite's name, and how large it is, read in its picture's own first lines (a PNG's header); one that moves, as large as a frame of its is: as its
 * ".mcmeta" says, else as wide as it is high.
 */
public class SpriteContents implements Stitcher.Entry, AutoCloseable {
    private final ResourceLocation name;
    private int width = -1;
    private int height = -1;

    /** Not the game's constructor, which is given the picture. */
    SpriteContents(ResourceLocation name) {
        this.name = name;
    }

    private static int number(byte[] file, int at) {
        return (file[at] & 255) << 24 | (file[at + 1] & 255) << 16 | (file[at + 2] & 255) << 8 | file[at + 3] & 255;
    }

    private void read() {
        if (width >= 0) return;
        ResourceLocation file = name.withPrefix("textures/").withSuffix(".png");
        byte[] picture = HorizonAssets.bytes(file);
        if (picture == null || picture.length < 24) {
            width = height = 16;
            return;
        }
        width = number(picture, 16);
        height = number(picture, 20);
        String about = HorizonAssets.find(file.withSuffix(".mcmeta"));
        if (about == null || !(JsonParser.parseString(about) instanceof JsonObject all) || !(all.get("animation") instanceof JsonObject moves)) return;
        boolean wide = moves.has("width"), high = moves.has("height");
        int least = Math.min(width, height);
        if (wide) width = moves.get("width").getAsInt();
        if (high) height = moves.get("height").getAsInt();
        if (!wide && !high) width = height = least;
    }

    public int width() {
        read();
        return width;
    }

    public int height() {
        read();
        return height;
    }

    public ResourceLocation name() {
        return name;
    }

    @Override
    public void close() {}

    @Override
    public String toString() {
        return "SpriteContents{name=" + name + ", frameCount=" + 1 + ", height=" + height() + ", width=" + width() + "}";
    }
}
