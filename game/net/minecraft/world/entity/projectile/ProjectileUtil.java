package net.minecraft.world.entity.projectile;

import java.util.function.Predicate;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's ProjectileUtil: what a projectile meets on its way, and how it turns (after Horizon's projectiles; observed: probe/OwnEntityProbe). */
public final class ProjectileUtil {
    private ProjectileUtil() {}

    /** The nearest whose box, grown by 0.3, the way from start to end goes through; one it starts within isn't. */
    public static EntityHitResult getEntityHitResult(Level level, Entity projectile, Vec3 startVec, Vec3 endVec, AABB boundingBox, Predicate<Entity> filter) {
        return getEntityHitResult(level, projectile, startVec, endVec, boundingBox, filter, 0.3F);
    }

    public static EntityHitResult getEntityHitResult(Level level, Entity projectile, Vec3 startVec, Vec3 endVec, AABB boundingBox, Predicate<Entity> filter, float inflationAmount) {
        double best = Double.MAX_VALUE;
        Entity nearest = null;
        for (Entity e : level.getEntities(projectile, boundingBox, filter)) {
            java.util.Optional<Vec3> at = e.getBoundingBox().inflate(inflationAmount).clip(startVec, endVec);
            if (at.isEmpty()) continue;
            double far = startVec.distanceToSqr(at.get());
            if (far < best) {
                nearest = e;
                best = far;
            }
        }
        return nearest == null ? null : new EntityHitResult(nearest);
    }

    /** Turned from how it was the tick before towards where it goes, that part of the way. */
    public static void rotateTowardsMovement(Entity projectile, float rotationSpeed) {
        Vec3 v = projectile.getDeltaMovement();
        if (v.lengthSqr() == 0.0) return;
        projectile.setYRot((float) (Mth.atan2(v.z, v.x) * 180.0F / (float) Math.PI) + 90.0F);
        projectile.setXRot((float) (Mth.atan2(v.horizontalDistance(), v.y) * 180.0F / (float) Math.PI) - 90.0F);
        while (projectile.getXRot() - projectile.xRotO < -180.0F) projectile.xRotO -= 360.0F;
        while (projectile.getXRot() - projectile.xRotO >= 180.0F) projectile.xRotO += 360.0F;
        while (projectile.getYRot() - projectile.yRotO < -180.0F) projectile.yRotO -= 360.0F;
        while (projectile.getYRot() - projectile.yRotO >= 180.0F) projectile.yRotO += 360.0F;
        projectile.setXRot(Mth.lerp(rotationSpeed, projectile.xRotO, projectile.getXRot()));
        projectile.setYRot(Mth.lerp(rotationSpeed, projectile.yRotO, projectile.getYRot()));
    }
}
