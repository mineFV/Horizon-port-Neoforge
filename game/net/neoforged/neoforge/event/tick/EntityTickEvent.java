package net.neoforged.neoforge.event.tick;

import net.minecraft.world.entity.Entity;

/** The stand-in for NeoForge's EntityTickEvent: an entity ticks. */
public abstract class EntityTickEvent extends net.neoforged.neoforge.event.entity.EntityEvent {
    protected EntityTickEvent(Entity entity) {
        super(entity);
    }

    /** The stand-in for EntityTickEvent.Pre: is about to. */
    public static class Pre extends EntityTickEvent implements net.neoforged.bus.api.ICancellableEvent {
        public Pre(Entity entity) {
            super(entity);
        }
    }

    /** The stand-in for EntityTickEvent.Post: has. */
    public static class Post extends EntityTickEvent {
        public Post(Entity entity) {
            super(entity);
        }
    }
}
