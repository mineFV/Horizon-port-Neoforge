package com.example.counter;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/**
 * A server's life as the mod hears of it, noted with what its listeners to the ticks saw (ServerTicks.SEEN), and how many times its
 * world was opened, kept with the world (SavedData): one more each time, and one more as it stops.
 */
@EventBusSubscriber(modid = Counter.MODID)
public final class Worlds {
    private Worlds() {}

    static final class Opened extends SavedData {
        private int times;

        static Opened read(CompoundTag tag, HolderLookup.Provider registries) {
            Opened read = new Opened();
            read.times = tag.getInt("times");
            return read;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            tag.putInt("times", times);
            return tag;
        }

        int more() {
            setDirty();
            return ++times;
        }
    }

    private static Opened opened() {
        return ServerLifecycleHooks.getCurrentServer().overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Opened::new, Opened::read), "counter_opened");
    }

    private static void note(String what) {
        ServerTicks.SEEN.append(what).append(' ');
    }

    @SubscribeEvent
    static void about(ServerAboutToStartEvent event) {
        note("about:" + (event.getServer() == ServerLifecycleHooks.getCurrentServer()));
    }

    @SubscribeEvent
    static void load(LevelEvent.Load event) {
        note("load:" + (event.getLevel() == ServerLifecycleHooks.getCurrentServer().overworld()));
    }

    @SubscribeEvent
    static void starting(ServerStartingEvent event) {
        note("starting");
    }

    @SubscribeEvent
    static void started(ServerStartedEvent event) {
        note("started:" + opened().more());
    }

    @SubscribeEvent
    static void stopping(ServerStoppingEvent event) {
        note("stopping:" + opened().more());
    }

    @SubscribeEvent
    static void unload(LevelEvent.Unload event) {
        note("unload");
    }

    @SubscribeEvent
    static void stopped(ServerStoppedEvent event) {
        note("stopped:" + (event.getServer() == ServerLifecycleHooks.getCurrentServer()));
    }
}
