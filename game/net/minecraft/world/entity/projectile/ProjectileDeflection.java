package net.minecraft.world.entity.projectile;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's ProjectileDeflection: how a projectile is turned by what it meets, after Horizon's (arrows.rs, `deflect_reverse`; observed: probe/ArrowProbe). */
@FunctionalInterface
public interface ProjectileDeflection {
    ProjectileDeflection NONE = (projectile, entity, random) -> {};

    /** Half as fast the way it came, turned round give or take ten degrees. */
    ProjectileDeflection REVERSE = (projectile, entity, random) -> {
        float turned = 170.0F + random.nextFloat() * 20.0F;
        projectile.setDeltaMovement(projectile.getDeltaMovement().scale(-0.5));
        projectile.setYRot(projectile.getYRot() + turned);
        projectile.yRotO += turned;
        projectile.hasImpulse = true;
    };

    /** Where the one who turns it looks. */
    ProjectileDeflection AIM_DEFLECT = (projectile, entity, random) -> {
        if (entity == null) return;
        Vec3 way = entity.getLookAngle().normalize();
        projectile.setDeltaMovement(way);
        projectile.hasImpulse = true;
    };

    /** Where the one who turns it goes. */
    ProjectileDeflection MOMENTUM_DEFLECT = (projectile, entity, random) -> {
        if (entity == null) return;
        Vec3 way = entity.getDeltaMovement().normalize();
        projectile.setDeltaMovement(way);
        projectile.hasImpulse = true;
    };

    void deflect(Projectile projectile, Entity entity, RandomSource random);
}
