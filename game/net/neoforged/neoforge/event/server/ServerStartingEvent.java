package net.neoforged.neoforge.event.server;

/** The stand-in for NeoForge's ServerStartingEvent (its API): its levels loaded (their order observed: essais' explore Lifecycles). */
public class ServerStartingEvent extends ServerLifecycleEvent {
    public ServerStartingEvent(net.minecraft.server.MinecraftServer server) {
        super(server);
    }
}
