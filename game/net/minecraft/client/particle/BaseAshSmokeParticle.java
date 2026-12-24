package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;

/** The stand-in for the game's BaseAshSmokeParticle: smoke and ashes, which grow in a moment and go through their pictures as they age. */
public class BaseAshSmokeParticle extends TextureSheetParticle {
    private final SpriteSet sprites;

    protected BaseAshSmokeParticle(ClientLevel level, double x, double y, double z, float xSeed, float ySeed, float zSeed, double xSpeed, double ySpeed, double zSpeed, float quadSizeMultiplier,
            SpriteSet sprites, float rColMultiplier, int lifetime, float gravity, boolean hasPhysics) {
        super(level, x, y, z, 0.0, 0.0, 0.0);
        this.friction = 0.96F;
        this.gravity = gravity;
        this.speedUpWhenYMotionIsBlocked = true;
        this.sprites = sprites;
        this.xd *= xSeed;
        this.yd *= ySeed;
        this.zd *= zSeed;
        this.xd += xSpeed;
        this.yd += ySpeed;
        this.zd += zSpeed;
        float grey = level.random.nextFloat() * rColMultiplier;
        this.rCol = grey;
        this.gCol = grey;
        this.bCol = grey;
        this.quadSize *= 0.75F * quadSizeMultiplier;
        this.lifetime = Math.max((int) ((double) lifetime / ((double) level.random.nextFloat() * 0.8 + 0.2) * (double) quadSizeMultiplier), 1);
        setSpriteFromAge(sprites);
        this.hasPhysics = hasPhysics;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    @Override
    public float getQuadSize(float scaleFactor) {
        return quadSize * Mth.clamp(((float) age + scaleFactor) / (float) lifetime * 32.0F, 0.0F, 1.0F);
    }

    @Override
    public void tick() {
        super.tick();
        setSpriteFromAge(sprites);
    }
}
