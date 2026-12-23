package com.mojang.blaze3d.systems;

import com.mojang.blaze3d.platform.GlStateManager;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;

/**
 * The stand-in for the game's RenderSystem: what a screen sets for what it draws next: the colour everything is multiplied by, the
 * texture a buffer of its own is drawn with. Horizon blends what it draws as the game's default blending does; another isn't modelled.
 */
public class RenderSystem {
    private static final float[] SHADER_COLOR = {1.0F, 1.0F, 1.0F, 1.0F};
    private static ResourceLocation texture;

    public static void setShaderColor(float red, float green, float blue, float alpha) {
        SHADER_COLOR[0] = red;
        SHADER_COLOR[1] = green;
        SHADER_COLOR[2] = blue;
        SHADER_COLOR[3] = alpha;
    }

    public static float[] getShaderColor() {
        return SHADER_COLOR;
    }

    public static void setShaderTexture(int shaderTexture, ResourceLocation textureId) {
        if (shaderTexture == 0) texture = textureId;
    }

    /** Not the game's: the texture a buffer is drawn with now. */
    public static String horizonTexture() {
        return texture == null ? null : texture.toString();
    }

    public static void setShader(Supplier<net.minecraft.client.renderer.ShaderInstance> shaderSupplier) {}

    public static void enableBlend() {}

    public static void disableBlend() {}

    public static void defaultBlendFunc() {}

    public static void blendFunc(GlStateManager.SourceFactor sourceFactor, GlStateManager.DestFactor destFactor) {}

    public static void enableDepthTest() {}

    public static void disableDepthTest() {}

    public static void setShaderFogStart(float shaderFogStart) {
        throw net.minecraft.HorizonRefused.of("com.mojang.blaze3d.systems.RenderSystem.setShaderFogStart");
    }

    public static void setShaderFogEnd(float shaderFogEnd) {
        throw net.minecraft.HorizonRefused.of("com.mojang.blaze3d.systems.RenderSystem.setShaderFogEnd");
    }

    public static void setShaderFogShape(com.mojang.blaze3d.shaders.FogShape shaderFogShape) {
        throw net.minecraft.HorizonRefused.of("com.mojang.blaze3d.systems.RenderSystem.setShaderFogShape");
    }
}
