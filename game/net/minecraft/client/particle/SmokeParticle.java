package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;

/** The stand-in for the game's SmokeParticle. */
public class SmokeParticle extends BaseAshSmokeParticle {
    protected SmokeParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, float quadSizeMultiplier, SpriteSet sprites) {
        super(level, x, y, z, 0.1F, 0.1F, 0.1F, xSpeed, ySpeed, zSpeed, quadSizeMultiplier, sprites, 0.3F, 8, -0.1F, true);
    }
}
