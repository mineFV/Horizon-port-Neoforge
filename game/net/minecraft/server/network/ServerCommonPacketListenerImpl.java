package net.minecraft.server.network;

/** The stand-in for the game's ServerCommonPacketListenerImpl: what a server tells a player's client: Horizon's clients have none of the mod's code, what it sends them goes nowhere (the maintainer's decision, 2026-11-19). */
public abstract class ServerCommonPacketListenerImpl implements net.minecraft.network.protocol.common.ServerCommonPacketListener {
    protected ServerCommonPacketListenerImpl() {}

    public void send(net.minecraft.network.protocol.Packet packet) {}
}
