package net.minecraft.network.protocol.common;

/**
 * The stand-in for the game's packet of a custom payload: a record of the payload it is made with, null too (observed,
 * IdProbe), which a mod makes before it sends it to the players it finds (Mekanism's networks, PacketUtils). Its type
 * and handling, the network's, aren't modelled.
 */
public record ClientboundCustomPayloadPacket(net.minecraft.network.protocol.common.custom.CustomPacketPayload payload) implements net.minecraft.network.protocol.Packet {
}
