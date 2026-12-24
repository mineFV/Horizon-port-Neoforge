package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;

/** The stand-in for the game's RisingParticle: goes where it is thrown, from about where it is. */
public abstract class RisingParticle extends TextureSheetParticle {
    protected RisingParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);
        this.friction = 0.96F;
        this.xd = xd * 0.01F + xSpeed;
        this.yd = yd * 0.01F + ySpeed;
        this.zd = zd * 0.01F + zSpeed;
        this.x += (double) ((random.nextFloat() - random.nextFloat()) * 0.05F);
        this.y += (double) ((random.nextFloat() - random.nextFloat()) * 0.05F);
        this.z += (double) ((random.nextFloat() - random.nextFloat()) * 0.05F);
        this.lifetime = (int) (8.0 / ((double) random.nextFloat() * 0.8 + 0.2)) + 4;
    }
}
