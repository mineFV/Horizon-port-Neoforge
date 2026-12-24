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
        // One a player rides goes on; which are ridden by one isn't looked at when nothing is frozen.
        if (runsNormally() || p0 instanceof net.minecraft.world.entity.player.Player) return false;
        for (net.minecraft.world.entity.Entity rider : p0.getPassengers()) if (rider instanceof net.minecraft.world.entity.player.Player) return false;
        return true;
    }
    public boolean runsNormally() {
        return horizonRuns;
    }
    /** How many ticks a second the world goes by: twenty, until /tick rate says another (Horizon's server_tick_rate_changed). */
    public float tickrate() {
        String rate = net.minecraft.world.level.HorizonAsk.ask("tickrate");
        return rate == null ? 20.0F : Float.parseFloat(rate);
    }

    /** Not the game's: whether this tick runs, as Horizon's tick says. */
    public void horizonRuns(boolean runs) {
        horizonRuns = runs;
    }
}
