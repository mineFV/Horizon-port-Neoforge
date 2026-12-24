package net.neoforged.neoforge.event.entity;

import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.Event;

/** The stand-in for NeoForge's EntityEvent: whom it is about. */
public abstract class EntityEvent extends Event {
    private final Entity entity;

    public EntityEvent(Entity entity) {
        this.entity = entity;
    }

    public Entity getEntity() {
        return entity;
    }

    /** The stand-in for EntityEvent.EntityConstructing: an entity is being made, its class's own fields not yet. */
    public static class EntityConstructing extends EntityEvent {
        public EntityConstructing(net.minecraft.world.entity.Entity entity) {
            super(entity);
        }
    }
}
