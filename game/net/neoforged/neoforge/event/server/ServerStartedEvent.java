package net.neoforged.neoforge.event.server;

/** The stand-in for NeoForge's ServerStartedEvent (its API): it is about to tick (their order observed: essais' explore Lifecycles). */
public class ServerStartedEvent extends ServerLifecycleEvent {
    public ServerStartedEvent(net.minecraft.server.MinecraftServer server) {
        super(server);
    }
}
