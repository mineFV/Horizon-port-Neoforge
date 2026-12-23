package net.neoforged.neoforge.network.handling;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;

/** The stand-in for NeoForge's IPayloadContext: what a payload's handler is given (HorizonPayloads). */
public interface IPayloadContext {
    Player player();

    default void reply(CustomPacketPayload payload) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.network.handling.IPayloadContext.reply");
    }

    default void disconnect(net.minecraft.network.chat.Component reason) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.network.handling.IPayloadContext.disconnect");
    }

    CompletableFuture<Void> enqueueWork(Runnable task);

    <T> CompletableFuture<T> enqueueWork(Supplier<T> task);

    PacketFlow flow();

    void handle(CustomPacketPayload payload);
}
