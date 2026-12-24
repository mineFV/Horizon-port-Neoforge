package net.minecraft.client.particle;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import net.minecraft.client.renderer.texture.TextureManager;

/** Not the game's: one of its own ways to draw particles, by its name. */
final class HorizonParticleType implements ParticleRenderType {
    private final String name;
    private final boolean translucent;

    HorizonParticleType(String name, boolean translucent) {
        this.name = name;
        this.translucent = translucent;
    }

    @Override
    public BufferBuilder begin(Tesselator tesselator, TextureManager textureManager) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.particle.ParticleRenderType.begin");
    }

    @Override
    public boolean isTranslucent() {
        return translucent;
    }

    @Override
    public String toString() {
        return name;
    }
}
