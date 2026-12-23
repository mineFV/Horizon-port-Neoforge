package net.minecraft.world.entity;

/** The stand-in for the game's TraceableEntity: one that comes from another. */
public interface TraceableEntity {
    Entity getOwner();
}
