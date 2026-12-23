package net.neoforged.neoforge.network.registration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

/**
 * Not NeoForge's: the payloads the mod's client sends its server, handed over as they are (a player playing alone: the game doesn't
 * encode them either) and handled in the server's next turn, in the order they were sent, for the player who sent them.
 */
public final class HorizonPayloads {
    private HorizonPayloads() {}

    private static final Map<CustomPacketPayload.Type<?>, IPayloadHandler<?>> HANDLERS = new HashMap<>();

    private record Sent(CustomPacketPayload payload, Player player) {}

    private static final List<Sent> SENT = new ArrayList<>();

    static void register(CustomPacketPayload.Type<?> type, IPayloadHandler<?> handler) {
        HANDLERS.put(type, handler);
    }

    public static void send(CustomPacketPayload payload, Player player) {
        synchronized (SENT) {
            SENT.add(new Sent(payload, player));
        }
    }

    /** What was sent since the last turn, handled; one whose handler fails is said by `failed`, the others are handled. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void handleAll(java.util.function.Consumer<String> failed) {
        while (true) {
            Sent next;
            synchronized (SENT) {
                if (SENT.isEmpty()) return;
                next = SENT.remove(0);
            }
            IPayloadHandler handler = HANDLERS.get(next.payload.type());
            if (handler == null) {
                failed.accept("the payload " + next.payload.type().id() + " has no handler on its server");
                continue;
            }
            try {
                handler.handle(next.payload, new Context(next.player));
            } catch (RuntimeException e) {
                failed.accept("the payload " + next.payload.type().id() + " stopped in its handler: " + e);
            }
        }
    }

    /** The server's side: its work is done as it is given. */
    private record Context(Player player) implements IPayloadContext {
        @Override
        public CompletableFuture<Void> enqueueWork(Runnable task) {
            task.run();
            return CompletableFuture.completedFuture(null);
        }

        @Override
        public <T> CompletableFuture<T> enqueueWork(Supplier<T> task) {
            return CompletableFuture.completedFuture(task.get());
        }

        @Override
        public PacketFlow flow() {
            return PacketFlow.SERVERBOUND;
        }

        @Override
        public void handle(CustomPacketPayload payload) {
            send(payload, player);
        }
    }
}
