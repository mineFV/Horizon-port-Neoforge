package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;

/** The stand-in for the game's ShaderInstance: a way to colour what is drawn, by its name: Horizon has its own. */
public class ShaderInstance implements com.mojang.blaze3d.shaders.Shader, AutoCloseable {
    private final String name;

    ShaderInstance() {
        this.name = "";
    }

    public ShaderInstance(ResourceProvider resourceProvider, ResourceLocation shaderLocation, VertexFormat vertexFormat) throws java.io.IOException {
        this.name = shaderLocation.toString();
    }

    public String getName() {
        return name;
    }

    @Override
    public void close() {}
}
