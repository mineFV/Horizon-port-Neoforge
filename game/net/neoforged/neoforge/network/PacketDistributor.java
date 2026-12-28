package net.neoforged.neoforge.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.network.registration.HorizonPayloads;

/**
 * The stand-in for NeoForge's PacketDistributor: sending the mod's payloads. What the mod's own screens and keys send its server (a button pressed) is
 * handled by it in its next turn, for the player whose client it is (HorizonPayloads, HorizonScreens); sent by no client, it is refused. Of those the
 * server sends, the client of the player who plays here is handed the ones that change only what a client keeps for itself (HorizonPayloads.clients): it has the
 * server's own objects for the rest. Another player's game is sent them all.
 */
public final class PacketDistributor {
    private PacketDistributor() {}

    private static UnsupportedOperationException refused(CustomPacketPayload payload) {
        return new UnsupportedOperationException("sending the payload " + (payload == null ? null : payload.type().id()) + " isn't modelled (horizon-port-neoforge)");
    }

    public static void sendToServer(CustomPacketPayload payload, CustomPacketPayload... payloads) {
        Player player = net.minecraft.client.gui.screens.HorizonScreens.player();
        // A key's, or what the client does by itself: its own player's.
        if (player == null && net.minecraft.client.Minecraft.getInstance().player != null) player = net.minecraft.client.Minecraft.getInstance().player.horizonServers();
        if (player == null) throw refused(payload);
        HorizonPayloads.send(payload, player);
        for (CustomPacketPayload other : payloads) HorizonPayloads.send(other, player);
    }

    private static void tell(Player player, CustomPacketPayload payload, CustomPacketPayload... payloads) {
        HorizonPayloads.tell(player, payload);
        for (CustomPacketPayload other : payloads) HorizonPayloads.tell(player, other);
    }

    /** Each player on the server that is told of it. */
    private static void tell(java.util.function.Predicate<Player> whom, CustomPacketPayload payload, CustomPacketPayload... payloads) {
        for (ServerPlayer player : java.util.List.copyOf(net.minecraft.server.HorizonServer.start().getPlayerList().getPlayers())) if (whom.test(player)) tell(player, payload, payloads);
    }

    /** Whether they are told of what is in that chunk. */
    private static boolean tracks(Player player, int x, int z) {
        return net.minecraft.server.level.ChunkMap.horizonTracks(player.blockPosition().getX() >> 4, player.blockPosition().getZ() >> 4, net.minecraft.world.level.HorizonWorld.viewDistance(), x, z);
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload, CustomPacketPayload... payloads) {
        tell(player, payload, payloads);
    }

    public static void sendToPlayersInDimension(ServerLevel level, CustomPacketPayload payload, CustomPacketPayload... payloads) {
        tell(player -> player.level() == level, payload, payloads);
    }

    public static void sendToPlayersNear(ServerLevel level, ServerPlayer excluded, double x, double y, double z, double radius, CustomPacketPayload payload, CustomPacketPayload... payloads) {
        tell(player -> player != excluded && player.level() == level && player.distanceToSqr(x, y, z) < radius * radius, payload, payloads);
    }

    public static void sendToPlayersTrackingChunk(ServerLevel level, ChunkPos chunkPos, CustomPacketPayload payload, CustomPacketPayload... payloads) {
        tell(player -> player.level() == level && tracks(player, chunkPos.x, chunkPos.z), payload, payloads);
    }

    public static void sendToAllPlayers(CustomPacketPayload payload, CustomPacketPayload... payloads) {
        tell(player -> true, payload, payloads);
    }

    public static void sendToPlayersTrackingEntity(Entity entity, CustomPacketPayload payload, CustomPacketPayload... payloads) {
        tell(player -> player != entity && player.level() == entity.level() && tracks(player, entity.blockPosition().getX() >> 4, entity.blockPosition().getZ() >> 4), payload, payloads);
    }

    public static void sendToPlayersTrackingEntityAndSelf(Entity entity, CustomPacketPayload payload, CustomPacketPayload... payloads) {
        tell(player -> player == entity || player.level() == entity.level() && tracks(player, entity.blockPosition().getX() >> 4, entity.blockPosition().getZ() >> 4), payload, payloads);
    }
}
