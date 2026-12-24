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
}
