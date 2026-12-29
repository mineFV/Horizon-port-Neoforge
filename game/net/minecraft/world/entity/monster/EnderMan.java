package net.minecraft.world.entity.monster;

/** The stand-in for the game's EnderMan: the type alone, for what names it (whether an item hides one's eyes from it). */
public class EnderMan extends Monster implements net.minecraft.world.entity.NeutralMob {
    public EnderMan(net.minecraft.world.entity.EntityType<? extends EnderMan> entityType, net.minecraft.world.level.Level level) {
        super(entityType, level);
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
    public void onSyncedDataUpdated(net.minecraft.network.syncher.EntityDataAccessor<?> a0) {
        super.onSyncedDataUpdated(a0);
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag a0) {
        super.addAdditionalSaveData(a0);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag a0) {
        super.readAdditionalSaveData(a0);
    }

    @Override
    public void aiStep() {
        super.aiStep();
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource a0, float a1) {
        return super.hurt(a0, a1);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public void setTarget(net.minecraft.world.entity.LivingEntity a0) {
        super.setTarget(a0);
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return net.minecraft.sounds.SoundEvents.ENDERMAN_AMBIENT;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource a0) {
        return net.minecraft.sounds.SoundEvents.ENDERMAN_HURT;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return net.minecraft.sounds.SoundEvents.ENDERMAN_DEATH;
    }

    @Override
    protected void dropCustomDeathLoot(net.minecraft.server.level.ServerLevel a0, net.minecraft.world.damagesource.DamageSource a1, boolean a2) {
        super.dropCustomDeathLoot(a0, a1, a2);
    }

    @Override
    public boolean requiresCustomPersistence() {
        return super.requiresCustomPersistence();
    }
}
