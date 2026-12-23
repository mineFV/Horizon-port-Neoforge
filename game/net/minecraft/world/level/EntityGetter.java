package net.minecraft.world.level;

import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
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

    default Player getPlayerByUUID(UUID uniqueId) {
        for (Player player : players()) if (uniqueId.equals(player.getUUID())) return player;
        return null;
    }
}
