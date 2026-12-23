package net.neoforged.neoforge.event.server;

/** The stand-in for NeoForge's ServerStoppedEvent (its API): its levels saved and gone (their order observed: essais' explore Lifecycles). */
public class ServerStoppedEvent extends ServerLifecycleEvent {
    public ServerStoppedEvent(net.minecraft.server.MinecraftServer server) {
        super(server);
    }
}
