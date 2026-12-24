package net.minecraft.core.particles;

/** The stand-in for the game's ParticleGroup: particles there may be so many of at once. */
public class ParticleGroup {
    private final int limit;

    public ParticleGroup(int limit) {
        this.limit = limit;
    }

    public int getLimit() {
        return limit;
    }
}
