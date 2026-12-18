package net.minecraft.world;

/**
 * The stand-in for the game's TickRateManager: whether the game's elements run this tick (runsNormally), as Horizon's
 * own TickRateManager says it (its tick, then runsNormally: horizon-client's clock.rs, `world_runs`, which Horizon hands
 * a server_tick hook as `world_running`: false while the world is frozen, but for a step asked for); the server's is
 * set by the bridge at each of its ticks (HorizonBridge.serverTick). What a mod names of the rest refuses when run.
 */
public class TickRateManager {
    /** Whether the game's elements run this tick: true until Horizon's tick says otherwise. */
    boolean horizonRuns = true;

    public TickRateManager() {}

    public boolean isEntityFrozen(net.minecraft.world.entity.Entity p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.TickRateManager.isEntityFrozen");
    }
    public boolean runsNormally() {
        return horizonRuns;
    }
    public float tickrate() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.TickRateManager.tickrate");
    }

    /** Not the game's: whether this tick runs, as Horizon's tick says. */
    public void horizonRuns(boolean runs) {
        horizonRuns = runs;
    }
}
