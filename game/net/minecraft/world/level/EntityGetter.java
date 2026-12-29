package net.minecraft.world.level;

import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;

/** The stand-in for the game's EntityGetter: the entities of a level by where they are, those of Horizon's (Level); its defaults observed (essais' explore Entities). */
public interface EntityGetter {
    List<Entity> getEntities(Entity entity, AABB area, Predicate<? super Entity> predicate);

    <T extends Entity> List<T> getEntities(EntityTypeTest<Entity, T> entityTypeTest, AABB bounds, Predicate<? super T> predicate);

    default <T extends Entity> List<T> getEntitiesOfClass(Class<T> entityClass, AABB area, Predicate<? super T> filter) {
        return getEntities(EntityTypeTest.forClass(entityClass), area, filter);
    }

    List<? extends Player> players();

    default List<Entity> getEntities(Entity entity, AABB area) {
        return getEntities(entity, area, EntitySelector.NO_SPECTATORS);
    }

    /** Observed: but spectators. */
    default <T extends Entity> List<T> getEntitiesOfClass(Class<T> entityClass, AABB area) {
        return getEntitiesOfClass(entityClass, area, EntitySelector.NO_SPECTATORS);
    }

    /** The nearest that passes; as far as it takes when `distance` is below zero. */
    default Player getNearestPlayer(double x, double y, double z, double distance, Predicate<Entity> predicate) {
        double nearest = -1.0;
        Player found = null;
        for (Player player : players()) {
            if (predicate != null && !predicate.test(player)) continue;
            double far = player.distanceToSqr(x, y, z);
            if ((distance < 0.0 || far < distance * distance) && (nearest == -1.0 || far < nearest)) {
                nearest = far;
                found = player;
            }
        }
        return found;
    }

    default Player getNearestPlayer(Entity entity, double distance) {
        return getNearestPlayer(entity.getX(), entity.getY(), entity.getZ(), distance, false);
    }

    default Player getNearestPlayer(double x, double y, double z, double distance, boolean creativePlayers) {
        return getNearestPlayer(x, y, z, distance, creativePlayers ? EntitySelector.NO_CREATIVE_OR_SPECTATOR : EntitySelector.NO_SPECTATORS);
    }

    /** Whether no one that stands in the way of building is in that shape, but `entity` and what rides with it (after Horizon's entity_obstruction; observed: probe/ShownProbe). */
    default boolean isUnobstructed(Entity entity, net.minecraft.world.phys.shapes.VoxelShape shape) {
        if (shape.isEmpty()) return true;
        for (Entity e : getEntities(entity, shape.bounds())) {
            if (e.isRemoved() || !e.horizonBlocksBuilding() || entity != null && e.isPassengerOfSameVehicle(entity)) continue;
            if (net.minecraft.world.phys.shapes.Shapes.joinIsNotEmpty(shape, net.minecraft.world.phys.shapes.Shapes.create(e.getBoundingBox()), net.minecraft.world.phys.shapes.BooleanOp.AND)) return false;
        }
        return true;
    }

    default boolean hasNearbyAlivePlayer(double x, double y, double z, double distance) {
        for (Player player : players()) {
            if (!EntitySelector.NO_SPECTATORS.test(player) || !EntitySelector.LIVING_ENTITY_STILL_ALIVE.test(player)) continue;
            if (distance < 0.0 || player.distanceToSqr(x, y, z) < distance * distance) return true;
        }
        return false;
    }

    // ---- those one looks for, by what it asks of them (compared: probe/MindProbe)

    default Player getNearestPlayer(TargetingConditions predicate, LivingEntity target) {
        return getNearestEntity(players(), predicate, target, target.getX(), target.getY(), target.getZ());
    }

    default Player getNearestPlayer(TargetingConditions predicate, LivingEntity target, double x, double y, double z) {
        return getNearestEntity(players(), predicate, target, x, y, z);
    }

    default Player getNearestPlayer(TargetingConditions predicate, double x, double y, double z) {
        return getNearestEntity(players(), predicate, null, x, y, z);
    }

    default <T extends LivingEntity> T getNearestEntity(Class<? extends T> entityClazz, TargetingConditions conditions, LivingEntity target, double x, double y, double z, AABB boundingBox) {
        return getNearestEntity(getEntitiesOfClass(entityClazz, boundingBox, any -> true), conditions, target, x, y, z);
    }

    /** The nearest to a point of those that pass; the first of two as near. */
    default <T extends LivingEntity> T getNearestEntity(List<? extends T> entities, TargetingConditions predicate, LivingEntity target, double x, double y, double z) {
        double least = -1.0;
        T nearest = null;
        for (T one : entities) {
            if (!predicate.test(target, one)) continue;
            double far = one.distanceToSqr(x, y, z);
            if (least != -1.0 && far >= least) continue;
            least = far;
            nearest = one;
        }
        return nearest;
    }

    default List<Player> getNearbyPlayers(TargetingConditions predicate, LivingEntity target, AABB area) {
        List<Player> near = new java.util.ArrayList<>();
        for (Player player : players()) if (area.contains(player.getX(), player.getY(), player.getZ()) && predicate.test(target, player)) near.add(player);
        return near;
    }

    default <T extends LivingEntity> List<T> getNearbyEntities(Class<T> entityClazz, TargetingConditions entityPredicate, LivingEntity livingEntity, AABB area) {
        List<T> near = new java.util.ArrayList<>();
        for (T one : getEntitiesOfClass(entityClazz, area, any -> true)) if (entityPredicate.test(livingEntity, one)) near.add(one);
        return near;
    }

    default Player getPlayerByUUID(UUID uniqueId) {
        for (Player player : players()) if (uniqueId.equals(player.getUUID())) return player;
        return null;
    }
}
