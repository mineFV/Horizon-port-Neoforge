package net.minecraft.world.entity;

/** The stand-in for the game's Pose: how an entity holds itself, by its number (observed: EntityTypeProbe). */
public enum Pose {
    STANDING, FALL_FLYING, SLEEPING, SWIMMING, SPIN_ATTACK, CROUCHING, LONG_JUMPING, DYING, CROAKING, USING_TONGUE, SITTING, ROARING, SNIFFING, EMERGING, DIGGING, SLIDING, SHOOTING, INHALING;

    public int id() {
        return ordinal();
    }
}
