package net.minecraft.world.entity.projectile;

/** The stand-in for the game's Projectile: one shot or thrown, by whom. */
public abstract class Projectile extends net.minecraft.world.entity.Entity implements net.minecraft.world.entity.TraceableEntity {
    protected Projectile(net.minecraft.world.entity.EntityType<? extends Projectile> entityType, net.minecraft.world.level.Level level) {
        super(entityType, level);
    }

    /** Not the game's: one of Horizon's world's (HorizonEntities). */
    protected Projectile(net.minecraft.world.entity.HorizonFacts facts) {
        super(facts);
    }

    /** Who shot it: Horizon's own answer; null for no one known. */
    @Override
    public net.minecraft.world.entity.Entity getOwner() {
        return horizonOwner();
    }
}
