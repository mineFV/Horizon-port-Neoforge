package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;

/** The stand-in for the game's FlameParticle: shrinks and shines as it ages, whatever is in its way. */
public class FlameParticle extends RisingParticle {
    protected FlameParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    @Override
    public void move(double x, double y, double z) {
        setBoundingBox(getBoundingBox().move(x, y, z));
        setLocationFromBoundingbox();
    }

    @Override
    public float getQuadSize(float scaleFactor) {
        float old = ((float) age + scaleFactor) / (float) lifetime;
        return quadSize * (1.0F - old * old * 0.5F);
    }

    @Override
    public int getLightColor(float partialTick) {
        float old = Mth.clamp(((float) age + partialTick) / (float) lifetime, 0.0F, 1.0F);
        int light = super.getLightColor(partialTick);
        return Math.min((light & 0xFF) + (int) (old * 15.0F * 16.0F), 240) | (light >> 16 & 0xFF) << 16;
    }
}
