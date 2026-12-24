package net.minecraft.world.entity.monster;

/** The stand-in for the game's Monster: the type alone, for what names it. */
public abstract class Monster extends net.minecraft.world.entity.PathfinderMob implements Enemy {
    protected Monster(net.minecraft.world.entity.EntityType<? extends Monster> entityType, net.minecraft.world.level.Level level) {
        super(entityType, level);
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
}
