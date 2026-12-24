package com.mojang.blaze3d.platform;

import java.io.IOException;
import java.io.InputStream;

/** The stand-in for the game's NativeImage: a picture read from a PNG file (HorizonPng), its pixels alpha, blue, green, red (observed: DrawProbe). */
public final class NativeImage implements AutoCloseable {
    private final int width, height;
    private final int[] pixels;

    public NativeImage(int width, int height, boolean useCalloc) {
        if (width <= 0 || height <= 0) throw new IllegalArgumentException("Invalid texture size: " + width + "x" + height);
        this.width = width;
        this.height = height;
        this.pixels = new int[width * height];
    }

    private NativeImage(HorizonPng png) {
        this.width = png.width;
        this.height = png.height;
        this.pixels = png.pixels;
    }

    public static NativeImage read(InputStream textureStream) throws IOException {
        return read(textureStream.readAllBytes());
    }

    public static NativeImage read(byte[] bytes) throws IOException {
        return new NativeImage(new HorizonPng(bytes));
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    private int at(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) throw new IllegalArgumentException("(" + x + ", " + y + ") outside of image bounds (" + width + ", " + height + ")");
        return y * width + x;
    }

    public int getPixelRGBA(int x, int y) {
        return pixels[at(x, y)];
    }

    public void setPixelRGBA(int x, int y, int abgrColor) {
        pixels[at(x, y)] = abgrColor;
    }

    @Override
    public void close() {}

    @Override
    public String toString() {
        throw net.minecraft.HorizonRefused.of("com.mojang.blaze3d.platform.NativeImage.toString");
    }
}
