package net.minecraft.server.network;

/** The stand-in for the game's ServerPlayerConnection: a player's, and what is sent there. */
public interface ServerPlayerConnection {
    net.minecraft.server.level.ServerPlayer getPlayer();

    void send(net.minecraft.network.protocol.Packet packet);
}
