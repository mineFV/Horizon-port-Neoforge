package net.minecraft.client.particle;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import net.minecraft.client.renderer.texture.TextureManager;

/** The stand-in for the game's ParticleRenderType: from which atlas a particle is drawn, and whether what is behind shows through (ParticleEngine). */
public interface ParticleRenderType {
    ParticleRenderType TERRAIN_SHEET = new HorizonParticleType("TERRAIN_SHEET", true);
    ParticleRenderType PARTICLE_SHEET_OPAQUE = new HorizonParticleType("PARTICLE_SHEET_OPAQUE", false);
    ParticleRenderType PARTICLE_SHEET_TRANSLUCENT = new HorizonParticleType("PARTICLE_SHEET_TRANSLUCENT", true);
    ParticleRenderType PARTICLE_SHEET_LIT = new HorizonParticleType("PARTICLE_SHEET_LIT", false);
    ParticleRenderType CUSTOM = new HorizonParticleType("CUSTOM", true);
    ParticleRenderType NO_RENDER = new HorizonParticleType("NO_RENDER", true);

    BufferBuilder begin(Tesselator tesselator, TextureManager textureManager);

    default boolean isTranslucent() {
        return true;
    }
}
