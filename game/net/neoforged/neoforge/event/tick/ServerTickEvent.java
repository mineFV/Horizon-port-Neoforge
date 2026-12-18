package net.neoforged.neoforge.event.tick;

import java.util.function.BooleanSupplier;
import net.minecraft.server.MinecraftServer;

/**
 * The stand-in for NeoForge's ServerTickEvent (its API): fired on NeoForge.EVENT_BUS before each server tick (Pre) and
 * after it (Post), with whether the tick still has time (asked when read) and the server. The bridge fires both from
 * Horizon's server_tick (HorizonBridge.serverTick).
 */
public abstract class ServerTickEvent extends net.neoforged.bus.api.Event {
    private final BooleanSupplier hasTime;
    private final MinecraftServer server;

    protected ServerTickEvent(BooleanSupplier hasTime, MinecraftServer server) {
        this.hasTime = hasTime;
        this.server = server;
    }

    /** Whether the server's tick still has time before the next is due: its supplier's answer, asked now. */
    public boolean hasTime() {
        return hasTime.getAsBoolean();
    }

    public MinecraftServer getServer() {
        return server;
    }

    /** Before the server ticks its levels. */
    public static class Pre extends ServerTickEvent {
        public Pre(BooleanSupplier hasTime, MinecraftServer server) {
            super(hasTime, server);
        }
    }

    /** After the server ticked its levels. */
    public static class Post extends ServerTickEvent {
        public Post(BooleanSupplier hasTime, MinecraftServer server) {
            super(hasTime, server);
        }
    }
}
