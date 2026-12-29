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

    /** What it meets on its way: the first block, or the nearest entity before it. */
    public static net.minecraft.world.phys.HitResult getHitResultOnMoveVector(Entity projectile, Predicate<Entity> filter) {
        return getHitResultOnMoveVector(projectile, filter, net.minecraft.world.level.ClipContext.Block.COLLIDER);
    }

    public static net.minecraft.world.phys.HitResult getHitResultOnMoveVector(Entity projectile, Predicate<Entity> filter, net.minecraft.world.level.ClipContext.Block clipContext) {
        return met(projectile.position(), projectile, filter, projectile.getDeltaMovement(), 0.3F, clipContext);
    }

    /** What one looks at, so far. */
    public static net.minecraft.world.phys.HitResult getHitResultOnViewVector(Entity projectile, Predicate<Entity> filter, double scale) {
        return met(projectile.getEyePosition(), projectile, filter, projectile.getViewVector(0.0F).scale(scale), 0.0F, net.minecraft.world.level.ClipContext.Block.COLLIDER);
    }

    private static net.minecraft.world.phys.HitResult met(Vec3 from, Entity projectile, Predicate<Entity> filter, Vec3 way, float grown, net.minecraft.world.level.ClipContext.Block clipContext) {
        Vec3 to = from.add(way);
        net.minecraft.world.phys.HitResult met = projectile.level().clip(new net.minecraft.world.level.ClipContext(from, to, clipContext, net.minecraft.world.level.ClipContext.Fluid.NONE, projectile));
        if (met.getType() != net.minecraft.world.phys.HitResult.Type.MISS) to = met.getLocation();
        EntityHitResult one = getEntityHitResult(projectile.level(), projectile, from, to, projectile.getBoundingBox().expandTowards(way).inflate(1.0), filter, grown);
        return one != null ? one : met;
    }

    /** The nearest one points at, no further than that distance, squared; where the line meets its box. */
    public static EntityHitResult getEntityHitResult(Entity shooter, Vec3 startVec, Vec3 endVec, AABB boundingBox, Predicate<Entity> filter, double distance) {
        double best = distance;
        Entity nearest = null;
        Vec3 there = null;
        for (Entity e : shooter.level().getEntities(shooter, boundingBox, filter)) {
            AABB box = e.getBoundingBox().inflate(e.getPickRadius());
            java.util.Optional<Vec3> at = box.clip(startVec, endVec);
            if (box.contains(startVec)) {
                if (best >= 0.0) {
                    nearest = e;
                    there = at.orElse(startVec);
                    best = 0.0;
                }
            } else if (at.isPresent()) {
                double far = startVec.distanceToSqr(at.get());
                if (!(far < best) && best != 0.0) continue;
                if (e.getRootVehicle() == shooter.getRootVehicle() && !e.canRiderInteract()) {
                    if (best == 0.0) {
                        nearest = e;
                        there = at.get();
                    }
                } else {
                    nearest = e;
                    there = at.get();
                    best = far;
                }
            }
        }
        return nearest == null ? null : new EntityHitResult(nearest, there);
    }

    public static net.minecraft.world.InteractionHand getWeaponHoldingHand(net.minecraft.world.entity.LivingEntity shooter, net.minecraft.world.item.Item weapon) {
        return shooter.getMainHandItem().is(weapon) ? net.minecraft.world.InteractionHand.MAIN_HAND : net.minecraft.world.InteractionHand.OFF_HAND;
    }

    public static net.minecraft.world.InteractionHand getWeaponHoldingHand(net.minecraft.world.entity.LivingEntity livingEntity, Predicate<net.minecraft.world.item.Item> itemPredicate) {
        return itemPredicate.test(livingEntity.getMainHandItem().getItem()) ? net.minecraft.world.InteractionHand.MAIN_HAND : net.minecraft.world.InteractionHand.OFF_HAND;
    }

    /** The arrow a mob shoots, as strong as its bow is drawn. */
    public static AbstractArrow getMobArrow(net.minecraft.world.entity.LivingEntity shooter, net.minecraft.world.item.ItemStack arrow, float velocity, net.minecraft.world.item.ItemStack weapon) {
        net.minecraft.world.item.ArrowItem of = (net.minecraft.world.item.ArrowItem) (arrow.getItem() instanceof net.minecraft.world.item.ArrowItem ? arrow.getItem() : net.minecraft.world.item.Items.ARROW);
        AbstractArrow made = of.createArrow(shooter.level(), arrow, shooter, weapon);
        made.setBaseDamageFromMob(velocity);
        return made;
    }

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
