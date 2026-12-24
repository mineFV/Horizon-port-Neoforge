package net.minecraft.world.entity;

/** The stand-in for the game's ExperienceOrb: the type alone. */
public class ExperienceOrb extends Entity {
    public ExperienceOrb(net.minecraft.world.entity.EntityType<? extends ExperienceOrb> entityType, net.minecraft.world.level.Level level) {
        super(entityType, level);
    }

    /** Not the game's: one of Horizon's world's (HorizonEntities). */
    public ExperienceOrb(net.minecraft.world.entity.HorizonFacts facts) {
        super(facts);
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    // ---- what the game's own says again of itself: here, as its supertype does (Horizon's own answer, for one of its world's)

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        return super.hurt(source, amount);
    }

    @Override
    public net.minecraft.sounds.SoundSource getSoundSource() {
        return super.getSoundSource();
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder a0) {
        super.defineSynchedData(a0);
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag a0) {
        super.addAdditionalSaveData(a0);
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag a0) {
        super.readAdditionalSaveData(a0);
    }
}
