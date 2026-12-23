package net.neoforged.neoforge.event.server;

/** The stand-in for NeoForge's ServerAboutToStartEvent (its API): the server is there, before its levels are (their order observed: essais' explore Lifecycles). */
public class ServerAboutToStartEvent extends ServerLifecycleEvent {
    public ServerAboutToStartEvent(net.minecraft.server.MinecraftServer server) {
        super(server);
    }
}
