package net.neoforged.neoforge.client.event;

import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.neoforged.bus.api.Event;

/** The stand-in for NeoForge's RegisterParticleProvidersEvent: the mod says what makes its particles. */
public class RegisterParticleProvidersEvent extends Event implements net.neoforged.fml.event.IModBusEvent {
    private final ParticleEngine particleEngine;

    public RegisterParticleProvidersEvent(ParticleEngine particleEngine) {
        this.particleEngine = particleEngine;
    }

    public <T extends ParticleOptions> void registerSpecial(ParticleType<T> type, ParticleProvider<T> provider) {
        particleEngine.horizonProviders().put(type, sprites -> provider);
    }

    public <T extends ParticleOptions> void registerSprite(ParticleType<T> type, ParticleProvider.Sprite<T> sprite) {
        particleEngine.horizonProviders().put(type, sprites -> (ParticleProvider<T>) (options, level, x, y, z, xSpeed, ySpeed, zSpeed) -> {
            net.minecraft.client.particle.TextureSheetParticle made = sprite.createParticle(options, level, x, y, z, xSpeed, ySpeed, zSpeed);
            if (made != null) made.pickSprite(sprites);
            return made;
        });
    }

    public <T extends ParticleOptions> void registerSpriteSet(ParticleType<T> type, ParticleEngine.SpriteParticleRegistration<T> registration) {
        particleEngine.horizonProviders().put(type, registration::create);
    }
}
