package net.neoforged.neoforge.network.registration;

import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

/**
 * The stand-in for NeoForge's PayloadRegistrar: the mod's payloads for its server, each with what handles it (HorizonPayloads).
 * Those for its clients have no receiver (PacketDistributor); a payload isn't encoded: the mod's client and server are one program.
 */
public class PayloadRegistrar {
    public PayloadRegistrar(String version) {}

    public <T extends CustomPacketPayload> PayloadRegistrar playToClient(CustomPacketPayload.Type<T> type, StreamCodec<? super net.minecraft.network.RegistryFriendlyByteBuf, T> reader, IPayloadHandler<T> handler) {
        HorizonPayloads.register(type, handler);
        return this;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar playToServer(CustomPacketPayload.Type<T> type, StreamCodec<? super net.minecraft.network.RegistryFriendlyByteBuf, T> reader, IPayloadHandler<T> handler) {
        HorizonPayloads.register(type, handler);
        return this;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar playBidirectional(CustomPacketPayload.Type<T> type, StreamCodec<? super net.minecraft.network.RegistryFriendlyByteBuf, T> reader, IPayloadHandler<T> handler) {
        HorizonPayloads.register(type, handler);
        return this;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar configurationToClient(CustomPacketPayload.Type<T> type, StreamCodec<? super net.minecraft.network.FriendlyByteBuf, T> reader, IPayloadHandler<T> handler) {
        HorizonPayloads.register(type, handler);
        return this;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar configurationToServer(CustomPacketPayload.Type<T> type, StreamCodec<? super net.minecraft.network.FriendlyByteBuf, T> reader, IPayloadHandler<T> handler) {
        HorizonPayloads.register(type, handler);
        return this;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar configurationBidirectional(CustomPacketPayload.Type<T> type, StreamCodec<? super net.minecraft.network.FriendlyByteBuf, T> reader, IPayloadHandler<T> handler) {
        HorizonPayloads.register(type, handler);
        return this;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar commonToClient(CustomPacketPayload.Type<T> type, StreamCodec<? super net.minecraft.network.FriendlyByteBuf, T> reader, IPayloadHandler<T> handler) {
        HorizonPayloads.register(type, handler);
        return this;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar commonToServer(CustomPacketPayload.Type<T> type, StreamCodec<? super net.minecraft.network.FriendlyByteBuf, T> reader, IPayloadHandler<T> handler) {
        HorizonPayloads.register(type, handler);
        return this;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar commonBidirectional(CustomPacketPayload.Type<T> type, StreamCodec<? super net.minecraft.network.FriendlyByteBuf, T> reader, IPayloadHandler<T> handler) {
        HorizonPayloads.register(type, handler);
        return this;
    }

    public PayloadRegistrar executesOn(HandlerThread thread) {
        return this;
    }

    public PayloadRegistrar versioned(String version) {
        return this;
    }

    public PayloadRegistrar optional() {
        return this;
    }
}
