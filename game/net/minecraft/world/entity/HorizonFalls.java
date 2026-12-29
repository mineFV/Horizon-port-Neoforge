package net.minecraft.world.entity;

/** Not the game's: one fell on a block of the mod's in Horizon's world: what that block's class makes of its fall is noted, not done: how far it counts, and by how much its harm is multiplied. */
public final class HorizonFalls {
    private HorizonFalls() {}

    private static Entity falls;
    private static float far, by;

    /** What `lands` (the block's fallOn) makes of its fall: how far, by how much; none of it when the block spares it whole. */
    public static float[] of(Entity entity, Runnable lands) {
        falls = entity;
        far = by = 0.0F;
        try {
            lands.run();
            return new float[] {far, by};
        } finally {
            falls = null;
        }
    }

    /** Whether it is that one whose harm is only asked. */
    static boolean noted(Entity entity, float fallDistance, float multiplier) {
        if (falls != entity) return false;
        far = fallDistance;
        by = multiplier;
        return true;
    }
}
