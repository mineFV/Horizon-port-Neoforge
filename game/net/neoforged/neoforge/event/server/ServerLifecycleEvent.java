package net.neoforged.neoforge.event.server;

import net.minecraft.server.MinecraftServer;

/**
 * The stand-in for NeoForge's ServerLifecycleEvent (its API): what a server tells as it starts and stops, on NeoForge.EVENT_BUS.
 * The bridge fires each as Horizon's server does the same (HorizonBridge.serverStarted, serverStopping, serverStopped).
 */
public abstract class ServerLifecycleEvent extends net.neoforged.bus.api.Event {
    protected final MinecraftServer server;

    public ServerLifecycleEvent(MinecraftServer server) {
        this.server = server;
    }

    public MinecraftServer getServer() {
        return server;
    }
}
