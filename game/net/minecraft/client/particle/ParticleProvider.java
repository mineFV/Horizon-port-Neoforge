package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;

/** The stand-in for the game's ParticleProvider: makes the particles of a type. */
@FunctionalInterface
public interface ParticleProvider<T extends ParticleOptions> {
    Particle createParticle(T type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed);

    /** The stand-in for ParticleProvider.Sprite. */
    @FunctionalInterface
    interface Sprite<T extends ParticleOptions> {
        TextureSheetParticle createParticle(T type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed);
    }
}
