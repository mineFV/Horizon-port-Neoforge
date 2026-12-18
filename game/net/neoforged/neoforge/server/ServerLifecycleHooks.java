package net.neoforged.neoforge.server;

/**
 * The stand-in for NeoForge's ServerLifecycleHooks: the current server, Horizon's (HorizonServer) from the bridge's first
 * server tick on, null before (NeoForge's is null until the server is about to start, after every mod is loaded). What a
 * mod names of the rest refuses when run.
 */
public class ServerLifecycleHooks {
    public ServerLifecycleHooks() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.server.ServerLifecycleHooks.<init>");
    }
    public static net.minecraft.server.MinecraftServer getCurrentServer() {
        return net.minecraft.server.HorizonServer.current();
    }
}
