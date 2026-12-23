package net.minecraft.world.entity;

import java.util.function.Predicate;

/** The stand-in for the game's EntitySelector: which entities something is about (observed, EntityProbe). */
public final class EntitySelector {
    public static final Predicate<Entity> ENTITY_STILL_ALIVE = Entity::isAlive;
    public static final Predicate<Entity> LIVING_ENTITY_STILL_ALIVE = entity -> entity.isAlive() && entity instanceof LivingEntity;
    public static final Predicate<Entity> NO_SPECTATORS = entity -> !entity.isSpectator();
    public static final Predicate<Entity> NO_CREATIVE_OR_SPECTATOR = entity -> !(entity instanceof net.minecraft.world.entity.player.Player player) || !entity.isSpectator() && !player.isCreative();

    private EntitySelector() {}

    public static Predicate<Entity> withinDistance(double x, double y, double z, double range) {
        double most = range * range;
        return entity -> entity.distanceToSqr(x, y, z) <= most;
    }
}
