package com.mojang.blaze3d.platform;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public final class NativeImage implements java.lang.AutoCloseable {
    public NativeImage(int p0, int p1, boolean p2) {
        throw net.minecraft.HorizonRefused.of("com.mojang.blaze3d.platform.NativeImage.<init>");
    }
    public void close() {
        throw net.minecraft.HorizonRefused.of("com.mojang.blaze3d.platform.NativeImage.close");
    }
    public int getPixelRGBA(int p0, int p1) {
        throw net.minecraft.HorizonRefused.of("com.mojang.blaze3d.platform.NativeImage.getPixelRGBA");
    }
    public static com.mojang.blaze3d.platform.NativeImage read(java.io.InputStream p0) {
        throw net.minecraft.HorizonRefused.of("com.mojang.blaze3d.platform.NativeImage.read");
    }
    public java.lang.String toString() {
        throw net.minecraft.HorizonRefused.of("com.mojang.blaze3d.platform.NativeImage.toString");
    }
}
