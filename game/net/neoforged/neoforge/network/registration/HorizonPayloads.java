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

    /** Those for a client that the client of the player who plays here is given, by their types' ids (clients): in a world played alone it has the server's own objects, so what one that
     * brings those up to date would do is done, and would undo what the server did since. */
    private static final java.util.Set<String> CLIENTS = new java.util.HashSet<>();
    private static final List<CustomPacketPayload> TOLD = new ArrayList<>();

    /** The mod's payloads that change only what a client keeps for itself. */
    public static void clients(String... ids) {
        synchronized (TOLD) {
            CLIENTS.addAll(java.util.Arrays.asList(ids));
        }
    }

    /** What is done with one as it is sent, in the server's own turn, by its type's id. */
    private static final Map<String, java.util.function.BiConsumer<CustomPacketPayload, Player>> AT_ONCE = new HashMap<>();

    /** For a payload of which the client keeps a part for itself, and the rest is the server's own objects here: what does that part, for the player who plays here, as it is sent. */
    public static void atOnce(String id, java.util.function.BiConsumer<CustomPacketPayload, Player> what) {
        synchronized (TOLD) {
            AT_ONCE.put(id, what);
        }
    }

    /** For the client of the player who plays here; not when it is no one's, or not one it is given. */
    public static void tell(net.minecraft.world.entity.player.Player player, CustomPacketPayload payload) {
        net.minecraft.client.player.LocalPlayer own = net.minecraft.client.Minecraft.getInstance().player;
        if (own == null || player != null && own.horizonServers() != player) return;
        java.util.function.BiConsumer<CustomPacketPayload, Player> now;
        synchronized (TOLD) {
            now = AT_ONCE.get(payload.type().id().toString());
        }
        if (now != null) {
            now.accept(payload, own.horizonServers());
            return;
        }
        synchronized (TOLD) {
            if (CLIENTS.contains(payload.type().id().toString()) && TOLD.size() < 4096) TOLD.add(payload);
        }
    }

    /** What the client was sent since its last frame, handled as those of the server are. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void handleTold(java.util.function.Consumer<String> failed) {
        List<CustomPacketPayload> all;
        synchronized (TOLD) {
            if (TOLD.isEmpty()) return;
            all = new ArrayList<>(TOLD);
            TOLD.clear();
        }
        for (CustomPacketPayload payload : all) {
            IPayloadHandler handler = HANDLERS.get(payload.type());
            if (handler == null) continue;
            try {
                handler.handle(payload, new Context(net.minecraft.client.Minecraft.getInstance().player, PacketFlow.CLIENTBOUND));
            } catch (RuntimeException e) {
                failed.accept("the payload " + payload.type().id() + " stopped in its client's handler: " + net.minecraft.HorizonRefused.why(e));
            }
        }
    }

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
            net.minecraft.world.inventory.AbstractContainerMenu menu = next.player.containerMenu;
            net.minecraft.world.item.ItemStack carried = menu == null ? null : menu.getCarried().copy();
            try {
                // What they have is there for the slots of their menu to show.
                next.player.getInventory();
                handler.handle(next.payload, new Context(next.player, PacketFlow.SERVERBOUND));
                if (menu != null && next.player.containerMenu == menu && next.player instanceof net.minecraft.server.level.ServerPlayer server
                        && !net.minecraft.world.item.ItemStack.matches(carried, menu.getCarried())) server.horizonCarries = true;
            } catch (RuntimeException e) {
                failed.accept("the payload " + next.payload.type().id() + " stopped in its handler: " + e);
            }
        }
    }

    /** Either side: its work is done as it is given. */
    private record Context(Player player, PacketFlow flow) implements IPayloadContext {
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
        public void handle(CustomPacketPayload payload) {
            if (flow == PacketFlow.SERVERBOUND) send(payload, player);
            else tell(null, payload);
        }
    }
}
