package net.minecraft.network.protocol.game;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's ClientboundExplodePacket: an explosion as its clients see and feel it, which Horizon shows them itself. */
public class ClientboundExplodePacket implements net.minecraft.network.protocol.Packet<ClientGamePacketListener> {
    private final double x, y, z;
    private final float power;
    private final List<BlockPos> toBlow;
    private final float knockbackX, knockbackY, knockbackZ;
    private final ParticleOptions smallExplosionParticles, largeExplosionParticles;
    private final Explosion.BlockInteraction blockInteraction;
    private final Holder<SoundEvent> explosionSound;

    public ClientboundExplodePacket(double x, double y, double z, float power, List<BlockPos> toBlow, Vec3 knockback, Explosion.BlockInteraction blockInteraction,
            ParticleOptions smallExplosionParticles, ParticleOptions largeExplosionParticles, Holder<SoundEvent> explosionSound) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.power = power;
        this.toBlow = List.copyOf(toBlow);
        knockbackX = knockback == null ? 0.0F : (float) knockback.x;
        knockbackY = knockback == null ? 0.0F : (float) knockback.y;
        knockbackZ = knockback == null ? 0.0F : (float) knockback.z;
        this.blockInteraction = blockInteraction;
        this.smallExplosionParticles = smallExplosionParticles;
        this.largeExplosionParticles = largeExplosionParticles;
        this.explosionSound = explosionSound;
    }

    public float getKnockbackX() {
        return knockbackX;
    }

    public float getKnockbackY() {
        return knockbackY;
    }

    public float getKnockbackZ() {
        return knockbackZ;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getZ() {
        return z;
    }

    public float getPower() {
        return power;
    }

    public List<BlockPos> getToBlow() {
        return toBlow;
    }

    public Explosion.BlockInteraction getBlockInteraction() {
        return blockInteraction;
    }

    public ParticleOptions getSmallExplosionParticles() {
        return smallExplosionParticles;
    }

    public ParticleOptions getLargeExplosionParticles() {
        return largeExplosionParticles;
    }

    public Holder<SoundEvent> getExplosionSound() {
        return explosionSound;
    }
}
