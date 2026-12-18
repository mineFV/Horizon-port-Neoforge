package horizonneo.probe;

import java.util.function.BooleanSupplier;
import net.minecraft.world.TickRateManager;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The server's tick events as a listener sees them (ServerTickEvent.Pre and Post: whether the tick has time, asked of
 * their supplier at each call; their server, as given; not cancellable), and a tick rate manager just made, which runs
 * normally; NeoForge's logical sides (isClient, isServer).
 */
final class TickProbe {
    private TickProbe() {}

    static void run() {
        int[] asked = {0};
        BooleanSupplier alternating = () -> ++asked[0] % 2 == 1;
        ServerTickEvent.Pre pre = new ServerTickEvent.Pre(alternating, null);
        p("tick pre", () -> pre.hasTime() + " " + pre.hasTime() + " " + pre.hasTime() + " " + asked[0] + " " + pre.getServer() + " "
                + (pre instanceof ICancellableEvent) + " " + pre.getClass().getName() + " " + pre.getClass().getSuperclass().getName());
        ServerTickEvent.Post post = new ServerTickEvent.Post(() -> false, null);
        p("tick post", () -> post.hasTime() + " " + post.getServer() + " " + (post instanceof ICancellableEvent) + " " + post.getClass().getName());
        p("tick rate manager", () -> new TickRateManager().runsNormally());
        for (net.neoforged.fml.LogicalSide side : net.neoforged.fml.LogicalSide.values()) {
            p("logical side " + side, () -> side.isClient() + " " + side.isServer());
        }
    }

    static void p(String key, java.util.function.Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
