package net.minecraft.network.protocol.common;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public record ClientboundCustomPayloadPacket(net.minecraft.network.protocol.common.custom.CustomPacketPayload payload) implements net.minecraft.network.protocol.Packet {
    public ClientboundCustomPayloadPacket {
        if (true) throw net.minecraft.HorizonRefused.of("net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket.<init>");
    }
}
