package net.minecraft.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.HorizonPainter;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

/** The stand-in for the game's ParticleEngine: the mod's own particles, moved and drawn by their own classes; the game's are Horizon's. */
public class ParticleEngine implements net.minecraft.server.packs.resources.PreparableReloadListener {
    private static final int MAX_PARTICLES_PER_LAYER = 16384;

    /** What makes the particles of each of the mod's types, of its pictures. */
    private final Map<ParticleType<?>, java.util.function.Function<SpriteSet, ? extends ParticleProvider<?>>> registered = new HashMap<>();
    private final Map<ParticleType<?>, ParticleProvider<?>> providers = new HashMap<>();
    private final List<Particle> particles = new ArrayList<>();
    protected ClientLevel level;

    public ParticleEngine(ClientLevel level, net.minecraft.client.renderer.texture.TextureManager textureManager) {
        this.level = level;
    }

    /** Not the game's: those the mod registers (RegisterParticleProvidersEvent). */
    public Map<ParticleType<?>, java.util.function.Function<SpriteSet, ? extends ParticleProvider<?>>> horizonProviders() {
        return registered;
    }

    @SuppressWarnings("unchecked")
    public Particle createParticle(ParticleOptions particleData, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        ParticleType<?> type = particleData.getType();
        ParticleProvider<ParticleOptions> provider = (ParticleProvider<ParticleOptions>) providers.get(type);
        if (provider == null) {
            if (!registered.containsKey(type)) return null;
            provider = (ParticleProvider<ParticleOptions>) registered.get(type).apply(new HorizonPictures(BuiltInRegistries.PARTICLE_TYPE.getKey(type)));
            providers.put(type, provider);
        }
        Particle particle = provider.createParticle(particleData, level, x, y, z, xSpeed, ySpeed, zSpeed);
        if (particle != null) add(particle);
        return particle;
    }

    public void add(Particle effect) {
        if (particles.size() < MAX_PARTICLES_PER_LAYER) particles.add(effect);
    }

    public void tick() {
        for (Iterator<Particle> i = particles.iterator(); i.hasNext();) {
            Particle particle = i.next();
            particle.tick();
            if (!particle.isAlive()) i.remove();
        }
    }

    /** Not the game's: all of them drawn, from the eye, in the order they came; whether there was any. */
    public boolean horizonRender(Camera camera, float partialTick) {
        HorizonPainter.CLIENT.forget();
        for (Particle particle : particles) {
            ParticleRenderType type = particle.getRenderType();
            if (type == ParticleRenderType.NO_RENDER) continue;
            ResourceLocation atlas = type == ParticleRenderType.TERRAIN_SHEET ? TextureAtlas.LOCATION_BLOCKS : TextureAtlas.LOCATION_PARTICLES;
            VertexConsumer to = HorizonPainter.CLIENT.getBuffer(type.isTranslucent() ? RenderType.entityTranslucent(atlas) : RenderType.entityCutoutNoCull(atlas));
            particle.render(to, camera, partialTick);
        }
        HorizonPainter.CLIENT.endBatch();
        return !particles.isEmpty();
    }

    /** Not the game's: none any more: another world. */
    public void horizonClear() {
        particles.clear();
    }

    /** Horizon makes the crumbs of a block hit. */
    public void addBlockHitEffects(net.minecraft.core.BlockPos pos, net.minecraft.world.phys.BlockHitResult target) {}

    /** The stand-in for ParticleEngine.SpriteParticleRegistration. */
    @FunctionalInterface
    public interface SpriteParticleRegistration<T extends ParticleOptions> {
        ParticleProvider<T> create(SpriteSet sprites);
    }
}
