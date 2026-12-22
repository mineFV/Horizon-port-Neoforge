package net.minecraft.world.level;

/** The stand-in for the game's LevelTimeAccess: its supertypes, its day time and the time of day (game/README.md, "What isn't here"). */
public interface LevelTimeAccess extends net.minecraft.world.level.LevelReader {
    long dayTime();

    /**
     * The time of day, 0 at noon and 0.5 at midnight: its dimension type's for its day time, whatever the partial tick
     * (observed in a server, 2026-12-22: the day time moves once a tick).
     */
    default float getTimeOfDay(float partialTick) {
        return dimensionType().timeOfDay(dayTime());
    }
}
