package net.neoforged.fml.util.thread;

import net.neoforged.fml.LogicalSide;

/**
 * Not NeoForge's: the side the bridge's current call stands for, as EffectiveSide.get gives it, on the thread the bridge
 * runs the mod's Java on. The bridge sets it around each call it knows the side of (HorizonBridge.side); null where it
 * doesn't, and on any other thread, where EffectiveSide.get refuses.
 */
public final class HorizonSide {
    private HorizonSide() {}

    private static Thread thread;
    private static LogicalSide side;

    /** From here, the current thread is the bridge's and stands for `now` (null: not known): the side it stood for. */
    public static synchronized LogicalSide set(LogicalSide now) {
        LogicalSide was = Thread.currentThread() == thread ? side : null;
        thread = Thread.currentThread();
        side = now;
        return was;
    }

    /** Whether the client's is what runs now: a screen of the mod's drawn, or told of a click (or the mod's loading). */
    public static synchronized boolean client() {
        return side == LogicalSide.CLIENT && Thread.currentThread() == thread;
    }

    static synchronized LogicalSide get() {
        if (side == null || Thread.currentThread() != thread) {
            throw new UnsupportedOperationException("NeoForge's effective side isn't modelled here (horizon-port-neoforge): EffectiveSide.get"
                    + " outside the server's ticks and the mod's loading, or on a thread the mod made");
        }
        return side;
    }
}
