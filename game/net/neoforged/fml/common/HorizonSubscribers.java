package net.neoforged.fml.common;

import java.util.function.Consumer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;

/**
 * Not FML's: what FML does with a mod's @EventBusSubscriber classes once its constructor has run (observed with a trace
 * mod in the maintainer's NeoForge server, essais/mekanism/trace-v116: game/README.md, "The game's events"): each class
 * of its jar whose annotation names this mod and this side, in the order of FML's scan, initialized (Class.forName with
 * initialize true) and its methods registered, each on the bus of its event (HorizonEventBus.subscribe). The side is the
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
            try {
                initialize(i);
                net.neoforged.bus.api.HorizonEventBus.subscribe(c, modBus, net.neoforged.neoforge.common.NeoForge.EVENT_BUS);
            } catch (UnsupportedOperationException e) {
                refused.accept(e);
            } catch (ExceptionInInitializerError | NoClassDefFoundError e) {
                refused.accept(new UnsupportedOperationException(c.getName() + ": its class couldn't be initialized: " + net.minecraft.HorizonRefused.why(e), e));
            }
        }
    }

    /**
     * An event of the client's on the mod's bus: what its constructor added, then its @EventBusSubscriber classes for the client alone, as FML registers these once it has run. This side
     * registers none of them on the bus (the side is the dedicated server's), and what the mod's own screens need of them is asked so (HorizonScreens: which screen each menu type has).
     */
    public static void client(String modId, IEventBus modBus, net.neoforged.bus.api.Event event) {
        modBus.post(event);
        for (int i = 0, n = count(); i < n; i++) {
            int flags = flags(i);
            if ((flags & 11) != 9 || !modId.equals(modid(i))) continue;
            initialize(i);
            net.neoforged.bus.api.HorizonEventBus.call(type(i), event);
        }
    }

    /** How many @Mod classes the jar has for a client alone (`dist = Dist.CLIENT`), in the order their mods are loaded. */
    public static native int clientMods();

    /** The mod the i-th of them is of (its annotation's value). */
    public static native String clientModId(int i);

    /** The i-th of them made, its class initialized first, its constructor given what it asks for of the mod's bus, its container and the side. */
    public static native void clientMod(int i, IEventBus bus, ModContainer container);

    /** How many @EventBusSubscriber classes the jar has. */
    static native int count();

    /** The i-th, in the order of FML's scan. */
    static native Class<?> type(int i);

    /** 1: its annotation's sides hold the client; 2: the dedicated server; 8: it names a mod. */
    static native int flags(int i);

    /** The mod it names; null when none. */
    static native String modid(int i);

    /** Its class initialized, as Class.forName with initialize true does. */
    static native void initialize(int i);
}
