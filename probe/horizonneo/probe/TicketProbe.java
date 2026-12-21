package horizonneo.probe;

import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.world.chunk.LoadingValidationCallback;
import net.neoforged.neoforge.common.world.chunk.TicketController;

/** NeoForge's TicketController as a mod makes one (Mekanism's chunk loaders, in their class initializers): a record. */
final class TicketProbe {
    private TicketProbe() {}

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }

    /** A validation callback of the probe's, its text fixed. */
    static final class Callback implements LoadingValidationCallback {
        @Override
        public void validateTickets(net.minecraft.server.level.ServerLevel level, net.neoforged.neoforge.common.world.chunk.TicketHelper helper) {}

        @Override
        public String toString() {
            return "callback";
        }
    }

    static void run() {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("horizonprobe", "loader");
        Callback callback = new Callback();
        p("ticket controller", () -> {
            TicketController a = new TicketController(id, callback), b = new TicketController(id, callback), c = new TicketController(id);
            TicketController d = new TicketController(id, null), e = new TicketController(ResourceLocation.fromNamespaceAndPath("horizonprobe", "other"), callback);
            StringBuilder s = new StringBuilder().append(a).append(' ').append(c).append(' ').append(a.id() == id).append(a.callback() == callback).append(c.callback()).append(' ');
            s.append(a.equals(b)).append(c.equals(d)).append(a.equals(c)).append(a.equals(e)).append(a.equals(null)).append(' ');
            s.append(a.hashCode() == b.hashCode()).append(c.hashCode() == d.hashCode()).append(' ').append(c.hashCode() == id.hashCode() * 31).append(c.hashCode() == id.hashCode());
            s.append(' ').append(a.hashCode() == id.hashCode() * 31 + callback.hashCode());
            return s;
        });
        p("ticket controller null", () -> {
            StringBuilder s = new StringBuilder();
            java.util.List<Supplier<Object>> made = java.util.List.of(() -> new TicketController(null, null), () -> new TicketController(null, callback), () -> new TicketController(null));
            for (Supplier<Object> make : made) {
                try {
                    s.append(make.get());
                } catch (RuntimeException e) {
                    s.append("throws ").append(e.getClass().getName()).append(": ").append(e.getMessage());
                }
                s.append(" | ");
            }
            return s;
        });
    }
}
