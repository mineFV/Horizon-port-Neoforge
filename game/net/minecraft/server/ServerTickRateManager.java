package net.minecraft.server;

/**
 * The stand-in for the game's ServerTickRateManager: the server's TickRateManager, whose runsNormally the bridge sets
 * from Horizon's at each server tick (TickRateManager). Nothing of the server given is read.
 */
public class ServerTickRateManager extends net.minecraft.world.TickRateManager {
    public ServerTickRateManager(net.minecraft.server.MinecraftServer p0) {
        super();
    }
}
