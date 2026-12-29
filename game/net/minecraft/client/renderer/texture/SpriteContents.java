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

    /** Its picture, where it was given one (the game's constructor), or once something asked for it. */
    private com.mojang.blaze3d.platform.NativeImage image;

    /** Without what its file says besides: one whose picture is larger than it has as many as fit. */
    public SpriteContents(ResourceLocation name, net.minecraft.client.resources.metadata.animation.FrameSize frameSize, com.mojang.blaze3d.platform.NativeImage originalImage, net.minecraft.server.packs.resources.ResourceMetadata metadata) {
        this.name = name;
        this.width = frameSize.width();
        this.height = frameSize.height();
        this.image = originalImage;
    }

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

    /** Its picture, whole: a missing one's is one clear point. */
    public com.mojang.blaze3d.platform.NativeImage getOriginalImage() {
        if (image == null) {
            byte[] file = HorizonAssets.bytes(name.withPrefix("textures/").withSuffix(".png"));
            try {
                image = file == null ? new com.mojang.blaze3d.platform.NativeImage(width(), height(), true) : com.mojang.blaze3d.platform.NativeImage.read(file);
            } catch (java.io.IOException e) {
                throw new java.io.UncheckedIOException(e);
            }
        }
        return image;
    }

    /** Its pictures one after another, across then down; of one that says in which order they come, those alone. */
    public java.util.stream.IntStream getUniqueFrames() {
        int across = getOriginalImage().getWidth() / width(), all = across * (getOriginalImage().getHeight() / height());
        String about = HorizonAssets.find(name.withPrefix("textures/").withSuffix(".png.mcmeta"));
        if (all <= 1) return java.util.stream.IntStream.of(0);
        if (about != null && JsonParser.parseString(about) instanceof JsonObject said && said.get("animation") instanceof JsonObject moves && moves.get("frames") instanceof com.google.gson.JsonArray frames) {
            java.util.Set<Integer> named = new java.util.TreeSet<>();
            for (com.google.gson.JsonElement one : frames) named.add(one instanceof JsonObject frame ? frame.get("index").getAsInt() : one.getAsInt());
            return named.stream().filter(n -> n < all).mapToInt(Integer::intValue);
        }
        return java.util.stream.IntStream.range(0, all);
    }

    public boolean isTransparent(int frame, int x, int y) {
        int across = Math.max(1, getOriginalImage().getWidth() / width());
        return (getOriginalImage().getPixelRGBA(x + frame % across * width(), y + frame / across * height()) >> 24 & 255) == 0;
    }

    @Override
    public void close() {}

    @Override
    public String toString() {
        return "SpriteContents{name=" + name + ", frameCount=" + 1 + ", height=" + height() + ", width=" + width() + "}";
    }
}
