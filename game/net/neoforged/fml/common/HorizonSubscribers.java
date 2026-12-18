package net.neoforged.fml.common;

import java.util.function.Consumer;
import net.neoforged.bus.api.IEventBus;

/**
 * Not FML's: what FML does with a mod's @EventBusSubscriber classes once its constructor has run (observed with a trace
 * mod in the maintainer's NeoForge server, essais/mekanism/trace-v116: game/README.md, "The game's events"): each class
 * of its jar whose annotation names this mod and this side, in the order of FML's scan, initialized (Class.forName with
 * initialize true) and registered on the bus it names, the game's (NeoForge.EVENT_BUS) unless the mod's. The side is the
 * dedicated server's (FMLEnvironment.dist): a class for the client alone isn't. Its classes are the translation's table
 * of the jar's (the natives below, JarRust.subscriberTables): in the order observed for Mekanism's nine, the reverse of
 * their order in its jar.
 */
public final class HorizonSubscribers {
    private HorizonSubscribers() {}

    /**
     * The mod's @EventBusSubscriber classes registered (modId: the mod's id; modBus: its bus). One FML would stop the
     * game's loading on (its class's initializer throwing, its registration refused) is given to `refused`, and the
     * others are registered; so is one naming no mod, which isn't observed.
     */
    public static void register(String modId, IEventBus modBus, Consumer<RuntimeException> refused) {
        for (int i = 0, n = count(); i < n; i++) {
            int flags = flags(i);
            if ((flags & 2) == 0) continue;
            Class<?> c = type(i);
            if ((flags & 8) == 0) {
                refused.accept(new UnsupportedOperationException(c.getName() + ": an @EventBusSubscriber naming no mod, which isn't observed (horizon-port-neoforge)"));
                continue;
            }
            if (!modId.equals(modid(i))) continue;
            IEventBus bus = (flags & 4) != 0 ? modBus : net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
            try {
                initialize(i);
                bus.register(c);
            } catch (UnsupportedOperationException e) {
                refused.accept(e);
            } catch (ExceptionInInitializerError | NoClassDefFoundError e) {
                refused.accept(new UnsupportedOperationException(c.getName() + ": its class couldn't be initialized: " + e, e));
            }
        }
    }

    /** How many @EventBusSubscriber classes the jar has. */
    static native int count();

    /** The i-th, in the order of FML's scan. */
    static native Class<?> type(int i);

    /** 1: its annotation's sides hold the client; 2: the dedicated server; 4: it names the mod's bus; 8: it names a mod. */
    static native int flags(int i);

    /** The mod it names; null when none. */
    static native String modid(int i);

    /** Its class initialized, as Class.forName with initialize true does. */
    static native void initialize(int i);
}
