package net.minecraft.world.entity.projectile;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HorizonFacts;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's AbstractHurtingProjectile: one that flies by itself, a ball of fire, after Horizon's (projectiles.rs, MIT) as 1.21.1 has them (observed: probe/ThrownProbe). */
public abstract class AbstractHurtingProjectile extends Projectile {
    public static final double INITAL_ACCELERATION_POWER = 0.1;
    public static final double DEFLECTION_SCALE = 0.5;
    public double accelerationPower = INITAL_ACCELERATION_POWER;

    protected AbstractHurtingProjectile(EntityType<? extends AbstractHurtingProjectile> entityType, Level level) {
        super(entityType, level);
    }

    protected AbstractHurtingProjectile(EntityType<? extends AbstractHurtingProjectile> entityType, double x, double y, double z, Level level) {
        this(entityType, level);
        setPos(x, y, z);
    }

    public AbstractHurtingProjectile(EntityType<? extends AbstractHurtingProjectile> entityType, double x, double y, double z, Vec3 movement, Level level) {
        this(entityType, level);
        moveTo(x, y, z, getYRot(), getXRot());
        reapplyPosition();
        aimed(movement);
    }

    public AbstractHurtingProjectile(EntityType<? extends AbstractHurtingProjectile> entityType, LivingEntity owner, Vec3 movement, Level level) {
        this(entityType, owner.getX(), owner.getY(), owner.getZ(), movement, level);
        setOwner(owner);
        setRot(owner.getYRot(), owner.getXRot());
    }

    /** Not the game's: one of Horizon's world's (HorizonKinds). */
    protected AbstractHurtingProjectile(HorizonFacts facts) {
        super(facts);
    }

    private void aimed(Vec3 movement) {
        setDeltaMovement(movement.normalize().scale(accelerationPower));
        hasImpulse = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        double far = getBoundingBox().getSize() * 4.0;
        if (Double.isNaN(far)) far = 4.0;
        far *= 64.0;
        return distance < far * far;
    }

    protected ClipContext.Block getClipType() {
        return ClipContext.Block.COLLIDER;
    }

    @Override
    public void tick() {
        Entity owner = getOwner();
        if (!level().isClientSide() && (owner != null && owner.isRemoved() || !level().hasChunk(blockPosition().getX() >> 4, blockPosition().getZ() >> 4))) {
            discard();
            return;
        }
        super.tick();
        if (shouldBurn()) igniteForSeconds(1.0F);
        HitResult met = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity, getClipType());
        if (met.getType() != HitResult.Type.MISS && !net.neoforged.neoforge.event.EventHooks.onProjectileImpact(this, met)) hitTargetOrDeflectSelf(met);
        checkInsideBlocks();
        Vec3 way = getDeltaMovement();
        double x = getX() + way.x, y = getY() + way.y, z = getZ() + way.z;
        ProjectileUtil.rotateTowardsMovement(this, 0.2F);
        float slows = getInertia();
        if (isInWater()) {
            for (int i = 0; i < 4; i++) level().addParticle(ParticleTypes.BUBBLE, x - way.x * 0.25, y - way.y * 0.25, z - way.z * 0.25, way.x, way.y, way.z);
            slows = getLiquidInertia();
        }
        setDeltaMovement(way.add(way.normalize().scale(accelerationPower)).scale(slows));
        ParticleOptions trail = getTrailParticle();
        if (trail != null) level().addParticle(trail, x, y + 0.5, z, 0.0, 0.0, 0.0);
        setPos(x, y, z);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return !isInvulnerableTo(source);
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        return super.canHitEntity(target) && !target.noPhysics;
    }

    protected boolean shouldBurn() {
        return true;
    }

    protected ParticleOptions getTrailParticle() {
        return ParticleTypes.SMOKE;
    }

    protected float getInertia() {
        return 0.95F;
    }

    protected float getLiquidInertia() {
        return 0.8F;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putDouble("acceleration_power", accelerationPower);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("acceleration_power", 6)) accelerationPower = compound.getDouble("acceleration_power");
    }

    public float getLightLevelDependentMagicValue() {
        return 1.0F;
    }

    @Override
    protected void onDeflection(Entity entity, boolean deflectedByPlayer) {
        super.onDeflection(entity, deflectedByPlayer);
        accelerationPower = deflectedByPlayer ? INITAL_ACCELERATION_POWER : accelerationPower * DEFLECTION_SCALE;
    }
}
