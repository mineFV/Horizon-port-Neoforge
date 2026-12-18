package com.example.counter;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.util.thread.EffectiveSide;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/**
 * Listens to the server's ticks on the game's bus, registered by FML as an @EventBusSubscriber of this mod: what each
 * listener saw, in the order they ran (the counter's block entity saves it once there is any). At HIGH first; then, at
 * NORMAL, the Watcher the mod's constructor registered (before FML registers this class) and this class's own, which
 * reads whether the world runs (the server's tick rate manager), whether the tick has time, the current server, its
 * players and view distance, and NeoForge's effective side; at LOW one that asks the server for its overworld, which
 * isn't modelled: passed by. The first tick's start says where the mod noted its effective side (Counter.SIDES).
 */
@EventBusSubscriber(modid = Counter.MODID)
public final class ServerTicks {
    private ServerTicks() {}

    /** What the listeners saw, each followed by a space. */
    static final StringBuilder SEEN = new StringBuilder();

    @SubscribeEvent
    static void pre(ServerTickEvent.Pre event) {
        if (SEEN.isEmpty()) SEEN.append("sides:").append(Counter.SIDES).append(' ');
        SEEN.append("pre ");
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    static void early(ServerTickEvent.Post event) {
        SEEN.append("early ");
    }

    @SubscribeEvent
    private static void post(ServerTickEvent.Post event) {
        SEEN.append("post:").append(event.getServer().tickRateManager().runsNormally()).append(',').append(event.hasTime()).append(',')
                .append(ServerLifecycleHooks.getCurrentServer() == event.getServer()).append(',').append(event.getServer().getPlayerList().getPlayers().size())
                .append(',').append(event.getServer().getPlayerList().getViewDistance()).append(',').append(ModBusListener.capabilities).append(',')
                .append(EffectiveSide.get()).append(' ');
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    static void late(ServerTickEvent.Post event) {
        Object overworld = event.getServer().overworld();
        SEEN.append("late:").append(overworld).append(' ');
    }

    /** A listener's object (NeoForge.EVENT_BUS.register): its instance method listens, under its name. */
    record Watcher(String name) {
        @SubscribeEvent
        void post(ServerTickEvent.Post event) {
            SEEN.append(name).append(' ');
        }
    }

    /** Not this mod's: never registered here. */
    @EventBusSubscriber(modid = "another")
    static final class Another {
        @SubscribeEvent
        static void post(ServerTickEvent.Post event) {
            SEEN.append("another ");
        }
    }

    /** The client's alone: never registered on a dedicated server. */
    @EventBusSubscriber(modid = Counter.MODID, value = net.neoforged.api.distmarker.Dist.CLIENT)
    static final class ClientOnly {
        @SubscribeEvent
        static void post(ServerTickEvent.Post event) {
            SEEN.append("client ");
        }
    }

    /** Two listeners to one event at one priority, in one class: NeoForge calls them in an order not known, so neither runs here. */
    @EventBusSubscriber(modid = Counter.MODID)
    static final class Twins {
        @SubscribeEvent
        static void one(ServerTickEvent.Pre event) {
            SEEN.append("one ");
        }

        @SubscribeEvent
        static void two(ServerTickEvent.Pre event) {
            SEEN.append("two ");
        }
    }

    /** On the mod's bus: how many times the capabilities' event came to it, while the mod loaded. */
    @EventBusSubscriber(modid = Counter.MODID, bus = EventBusSubscriber.Bus.MOD)
    static final class ModBusListener {
        static int capabilities;

        @SubscribeEvent
        static void registered(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent event) {
            capabilities++;
        }
    }
}
