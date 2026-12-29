package net.minecraft.world.entity.monster;

/** The stand-in for the game's Monster: one that likes the dark, and goes where the world is peaceful (observed: essais' explore Says). */
public abstract class Monster extends net.minecraft.world.entity.PathfinderMob implements Enemy {
    protected Monster(net.minecraft.world.entity.EntityType<? extends Monster> entityType, net.minecraft.world.level.Level level) {
        super(entityType, level);
        xpReward = 5;
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public net.minecraft.sounds.SoundSource getSoundSource() {
        return super.getSoundSource();
    }

    @Override
    public void aiStep() {
        super.aiStep();
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public net.minecraft.world.item.ItemStack getProjectile(net.minecraft.world.item.ItemStack a0) {
        return super.getProjectile(a0);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return true;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource a0) {
        return net.minecraft.sounds.SoundEvents.HOSTILE_HURT;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return net.minecraft.sounds.SoundEvents.HOSTILE_DEATH;
    }

    @Override
    public float getWalkTargetValue(net.minecraft.core.BlockPos a0, net.minecraft.world.level.LevelReader a1) {
        return -a1.getPathfindingCostFromLightLevels(a0);
    }

    @Override
    public boolean shouldDropExperience() {
        return true;
    }

    @Override
    protected boolean shouldDropLoot() {
        return true;
    }

    // ---- observed (essais' explore Says)

    @Override
    protected net.minecraft.sounds.SoundEvent getSwimSound() {
        return net.minecraft.sounds.SoundEvents.HOSTILE_SWIM;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getSwimSplashSound() {
        return net.minecraft.sounds.SoundEvents.HOSTILE_SPLASH;
    }

    @Override
    public net.minecraft.world.entity.LivingEntity.Fallsounds getFallSounds() {
        return new net.minecraft.world.entity.LivingEntity.Fallsounds(net.minecraft.sounds.SoundEvents.HOSTILE_SMALL_FALL, net.minecraft.sounds.SoundEvents.HOSTILE_BIG_FALL);
    }
}
