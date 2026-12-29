package net.minecraft.world.entity.monster;

/** The stand-in for the game's Shulker: the type alone (its colour isn't modelled). */
public class Shulker extends net.minecraft.world.entity.animal.AbstractGolem implements net.minecraft.world.entity.VariantHolder<java.util.Optional<net.minecraft.world.item.DyeColor>>, Enemy {
    public Shulker(net.minecraft.world.entity.EntityType<? extends Shulker> entityType, net.minecraft.world.level.Level level) {
        super(entityType, level);
    }

    /** Not the game's: one of Horizon's world's (HorizonEntities). */
    public Shulker(net.minecraft.world.entity.HorizonFacts facts) {
        super(facts);
    }

    // ---- what the game's own says again of itself: here, as its supertype does (Horizon's own answer, for one of its world's)

    @Override
    public net.minecraft.sounds.SoundSource getSoundSource() {
        return super.getSoundSource();
    }

    @Override
    protected net.minecraft.world.phys.AABB makeBoundingBox() {
        return super.makeBoundingBox();
    }

    @Override
    public void stopRiding() {
        super.stopRiding();
    }

    @Override
    public net.minecraft.world.phys.Vec3 getDeltaMovement() {
        return super.getDeltaMovement();
    }

    @Override
    public void setDeltaMovement(net.minecraft.world.phys.Vec3 deltaMovement) {
        super.setDeltaMovement(deltaMovement);
    }

    @Override
    public void setPos(double x, double y, double z) {
        super.setPos(x, y, z);
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        return super.hurt(source, amount);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected void registerGoals() {
        super.registerGoals();
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder a0) {
        super.defineSynchedData(a0);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag a0) {
        super.readAdditionalSaveData(a0);
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag a0) {
        super.addAdditionalSaveData(a0);
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    public void onSyncedDataUpdated(net.minecraft.network.syncher.EntityDataAccessor<?> a0) {
        super.onSyncedDataUpdated(a0);
    }

    @Override
    public int getMaxHeadXRot() {
        return 180;
    }

    @Override
    public int getMaxHeadYRot() {
        return 180;
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected net.minecraft.world.entity.Entity.MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }

    @Override
    public void move(net.minecraft.world.entity.MoverType a0, net.minecraft.world.phys.Vec3 a1) {
        super.move(a0, a1);
    }

    @Override
    public void lerpTo(double a0, double a1, double a2, float a3, float a4, int a5) {
        super.lerpTo(a0, a1, a2, a3, a4, a5);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return net.minecraft.sounds.SoundEvents.SHULKER_AMBIENT;
    }

    @Override
    public void playAmbientSound() {
        super.playAmbientSound();
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return net.minecraft.sounds.SoundEvents.SHULKER_DEATH;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource a0) {
        return super.getHurtSound(a0);
    }

    @Override
    protected net.minecraft.world.entity.ai.control.BodyRotationControl createBodyControl() {
        return super.createBodyControl();
    }

    @Override
    public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor a0, net.minecraft.world.DifficultyInstance a1, net.minecraft.world.entity.MobSpawnType a2, net.minecraft.world.entity.SpawnGroupData a3) {
        return super.finalizeSpawn(a0, a1, a2, a3);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected float sanitizeScale(float a0) {
        return super.sanitizeScale(a0);
    }
}
