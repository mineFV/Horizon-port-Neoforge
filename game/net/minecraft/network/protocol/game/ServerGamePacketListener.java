package net.minecraft.network.protocol.game;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public interface ServerGamePacketListener extends net.minecraft.network.protocol.ping.ServerPingPacketListener, net.minecraft.network.protocol.common.ServerCommonPacketListener, net.neoforged.neoforge.common.extensions.IServerGamePacketListenerExtension {
}
