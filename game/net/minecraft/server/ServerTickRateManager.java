package net.minecraft.server;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class ServerTickRateManager extends net.minecraft.world.TickRateManager {
    public ServerTickRateManager(net.minecraft.server.MinecraftServer p0) {
        super();
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.ServerTickRateManager.<init>");
    }
}
