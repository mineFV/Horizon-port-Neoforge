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
        if (player == null) {
            // Every one of them: those of other games by the network.
            if (net.minecraft.world.level.block.entity.HorizonAfar.guests > 0) for (Player each : net.minecraft.server.HorizonServer.start().getPlayerList().getPlayers()) if (own == null || own.horizonServers() != each) tell(each, payload);
        } else if (!net.minecraft.world.level.block.entity.HorizonAfar.playsHere(player)) {
            net.minecraft.world.level.HorizonAsk.ask("payloadto " + player.getUUID() + " " + written(payload));
            return;
        }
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

    private static final Map<CustomPacketPayload.Type<?>, net.minecraft.network.codec.StreamCodec<?, ?>> CODECS = new HashMap<>();
    private static final Map<String, CustomPacketPayload.Type<?>> TYPES = new HashMap<>();

    static void register(CustomPacketPayload.Type<?> type, net.minecraft.network.codec.StreamCodec<?, ?> codec, IPayloadHandler<?> handler) {
        HANDLERS.put(type, handler);
        CODECS.put(type, codec);
        TYPES.put(type.id().toString(), type);
    }

    /** One written for another game with this package: its type, then what its codec writes (HorizonWire). */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static String written(CustomPacketPayload payload) {
        net.minecraft.network.RegistryFriendlyByteBuf buffer = new net.minecraft.network.RegistryFriendlyByteBuf(null, net.minecraft.core.HorizonAccess.INSTANCE);
        ((net.minecraft.network.codec.StreamCodec) CODECS.get(payload.type())).encode(buffer, payload);
        return payload.type().id() + "\n" + io.netty.buffer.HorizonWire.write(buffer.horizonValues);
    }

    /** One another game wrote: of a client that plays on this server, or of the server this client is on; done now, in its receiver's turn. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void receive(String text, Player player, boolean toServer, java.util.function.Consumer<String> failed) {
        int line = text.indexOf('\n');
        String id = text.substring(0, Math.max(line, 0));
        if (id.startsWith("!") && !toServer) {
            try {
                net.minecraft.world.level.block.entity.HorizonAfar.receive(id, io.netty.buffer.HorizonWire.read(text.substring(line + 1)));
            } catch (RuntimeException e) {
                failed.accept("what the server says of its own (" + id + ") stopped: " + net.minecraft.HorizonRefused.why(e));
            }
            return;
        }
        CustomPacketPayload.Type<?> type = TYPES.get(id);
        if (type == null) {
            failed.accept("another game sent the payload " + id + ", which the mod has none of here");
            return;
        }
        try {
            net.minecraft.network.RegistryFriendlyByteBuf buffer = new net.minecraft.network.RegistryFriendlyByteBuf(null, net.minecraft.core.HorizonAccess.INSTANCE);
            buffer.horizonValues = io.netty.buffer.HorizonWire.read(text.substring(line + 1));
            CustomPacketPayload payload = (CustomPacketPayload) ((net.minecraft.network.codec.StreamCodec) CODECS.get(type)).decode(buffer);
            if (toServer) send(payload, player);
            else ((IPayloadHandler) HANDLERS.get(type)).handle(payload, new Context(player, PacketFlow.CLIENTBOUND));
        } catch (RuntimeException e) {
            failed.accept("the payload " + id + " another game sent stopped: " + net.minecraft.HorizonRefused.why(e));
        }
    }

    /** Whether this game's client is on a server of another's: what it sends goes there (HorizonBridge.clientOf). */
    public static boolean away;
    /** The level that client shows then, by the type any level has: what a server alone loads needs no class of a client's own to ask it. */
    public static net.minecraft.world.level.Level there;

    public static void send(CustomPacketPayload payload, Player player) {
        if (away) {
            net.minecraft.world.level.HorizonAsk.ask("payloadup " + written(payload));
            return;
        }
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
