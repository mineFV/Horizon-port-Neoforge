package net.minecraft.world.phys;

/** The stand-in for the game's HitResult: where on a block a player's hand is (HorizonBridge.used). */
public abstract class HitResult {
    protected final Vec3 location;

    protected HitResult(Vec3 location) {
        this.location = location;
    }

    public abstract Type getType();

    public Vec3 getLocation() {
        return location;
    }

    public enum Type {
        MISS, BLOCK, ENTITY
    }
}
