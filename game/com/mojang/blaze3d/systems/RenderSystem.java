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

    /** Where the fog begins and ends, and what it is around, as a mod's fluid sets it: kept, for Horizon to be told (HorizonFog). */
    private static float shaderFogStart;
    private static float shaderFogEnd = 1.0F;
    private static com.mojang.blaze3d.shaders.FogShape shaderFogShape = com.mojang.blaze3d.shaders.FogShape.SPHERE;

    public static void setShaderFogStart(float shaderFogStart) {
        RenderSystem.shaderFogStart = shaderFogStart;
    }

    public static float getShaderFogStart() {
        return shaderFogStart;
    }

    public static void setShaderFogEnd(float shaderFogEnd) {
        RenderSystem.shaderFogEnd = shaderFogEnd;
    }

    public static float getShaderFogEnd() {
        return shaderFogEnd;
    }

    public static void setShaderFogShape(com.mojang.blaze3d.shaders.FogShape shaderFogShape) {
        RenderSystem.shaderFogShape = shaderFogShape;
    }

    public static com.mojang.blaze3d.shaders.FogShape getShaderFogShape() {
        return shaderFogShape;
    }
}
