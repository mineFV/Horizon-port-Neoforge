package net.minecraft.world.entity.animal;

/** The stand-in for the game's AbstractGolem: the type alone. */
public abstract class AbstractGolem extends net.minecraft.world.entity.PathfinderMob {
    protected AbstractGolem(net.minecraft.world.entity.EntityType<? extends AbstractGolem> entityType, net.minecraft.world.level.Level level) {
        super(entityType, level);
    }

    /** Not the game's: one of Horizon's world's (HorizonEntities). */
    protected AbstractGolem(net.minecraft.world.entity.HorizonFacts facts) {
        super(facts);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public boolean removeWhenFarAway(double a0) {
        return false;
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource a0) {
        return null;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return null;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 120;
    }
}
