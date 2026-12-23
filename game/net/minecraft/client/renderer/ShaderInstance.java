package net.minecraft.client.renderer;

/** The stand-in for the game's ShaderInstance: its type; what a screen draws is drawn by Horizon. */
public class ShaderInstance implements com.mojang.blaze3d.shaders.Shader, AutoCloseable {
    ShaderInstance() {}

    @Override
    public void close() {}
}
