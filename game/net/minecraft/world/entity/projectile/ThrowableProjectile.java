package net.minecraft.world.entity.projectile;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HorizonFacts;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's ThrowableProjectile: one thrown by hand, after Horizon's (projectiles.rs, MIT) as 1.21.1 has them (observed: probe/ThrownProbe). */
public abstract class ThrowableProjectile extends Projectile {
    protected ThrowableProjectile(EntityType<? extends ThrowableProjectile> entityType, Level level) {
        super(entityType, level);
    }

    protected ThrowableProjectile(EntityType<? extends ThrowableProjectile> entityType, double x, double y, double z, Level level) {
        this(entityType, level);
        setPos(x, y, z);
    }

    protected ThrowableProjectile(EntityType<? extends ThrowableProjectile> entityType, LivingEntity shooter, Level level) {
        this(entityType, shooter.getX(), shooter.getEyeY() - 0.1F, shooter.getZ(), level);
        setOwner(shooter);
    }

    /** Not the game's: one of Horizon's world's (HorizonKinds). */
    protected ThrowableProjectile(HorizonFacts facts) {
        super(facts);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        double far = getBoundingBox().getSize() * 4.0;
        if (Double.isNaN(far)) far = 4.0;
        far *= 64.0;
        return distance < far * far;
    }

    @Override
    public boolean canUsePortal(boolean allowPassengers) {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        HitResult met = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (met.getType() != HitResult.Type.MISS && !net.neoforged.neoforge.event.EventHooks.onProjectileImpact(this, met)) hitTargetOrDeflectSelf(met);
        checkInsideBlocks();
        Vec3 way = getDeltaMovement();
        double x = getX() + way.x, y = getY() + way.y, z = getZ() + way.z;
        updateRotation();
        float slows = 0.99F;
        if (isInWater()) {
            for (int i = 0; i < 4; i++) level().addParticle(net.minecraft.core.particles.ParticleTypes.BUBBLE, x - way.x * 0.25, y - way.y * 0.25, z - way.z * 0.25, way.x, way.y, way.z);
            slows = 0.8F;
        }
        setDeltaMovement(way.scale(slows));
        applyGravity();
        setPos(x, y, z);
    }

    @Override
    protected double getDefaultGravity() {
        return 0.03;
    }
}
