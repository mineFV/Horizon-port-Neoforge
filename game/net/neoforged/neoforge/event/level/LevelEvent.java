package net.neoforged.neoforge.event.level;

import net.minecraft.world.level.LevelAccessor;

/**
 * The stand-in for NeoForge's LevelEvent (its API): what is told of a level, on NeoForge.EVENT_BUS. The bridge fires the
 * loading and the unloading of the one level the Java has, with the server's start and stop (HorizonBridge.serverStarted, serverStopped).
 */
public abstract class LevelEvent extends net.neoforged.bus.api.Event {
    private final LevelAccessor level;

    public LevelEvent(LevelAccessor level) {
        this.level = level;
    }

    public LevelAccessor getLevel() {
        return level;
    }

    /** The level is loaded, before the server has started. */
    public static class Load extends LevelEvent {
        public Load(LevelAccessor level) {
            super(level);
        }
    }

    /** The level goes, the server stopping. */
    public static class Unload extends LevelEvent {
        public Unload(LevelAccessor level) {
            super(level);
        }
    }
}
