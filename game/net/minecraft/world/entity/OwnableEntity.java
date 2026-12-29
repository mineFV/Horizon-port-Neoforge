package net.minecraft.world.entity;

import java.util.UUID;
import net.minecraft.world.level.EntityGetter;

/** The stand-in for the game's OwnableEntity: one that has an owner, among those of its level. */
public interface OwnableEntity {
    UUID getOwnerUUID();

    EntityGetter level();

    default LivingEntity getOwner() {
        UUID whose = getOwnerUUID();
        return whose == null ? null : level().getPlayerByUUID(whose);
    }
}
