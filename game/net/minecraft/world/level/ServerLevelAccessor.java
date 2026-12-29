package net.minecraft.world.level;

/** The stand-in for the game's ServerLevelAccessor: a server's level, or what stands for one. */
public interface ServerLevelAccessor extends net.minecraft.world.level.LevelAccessor {
    net.minecraft.server.level.ServerLevel getLevel();

    default void addFreshEntityWithPassengers(net.minecraft.world.entity.Entity entity) {
        addFreshEntity(entity);
        for (net.minecraft.world.entity.Entity rider : entity.getIndirectPassengers()) addFreshEntity(rider);
    }
}
