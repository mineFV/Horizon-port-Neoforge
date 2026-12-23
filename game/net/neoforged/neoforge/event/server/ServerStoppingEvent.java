package net.neoforged.neoforge.event.server;

/** The stand-in for NeoForge's ServerStoppingEvent (its API): it is about to stop, its levels still there and not yet saved a last time (their order observed: essais' explore Lifecycles). */
public class ServerStoppingEvent extends ServerLifecycleEvent {
    public ServerStoppingEvent(net.minecraft.server.MinecraftServer server) {
        super(server);
    }
}
