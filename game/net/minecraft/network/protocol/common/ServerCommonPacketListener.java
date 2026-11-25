package net.minecraft.network.protocol.common;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public interface ServerCommonPacketListener extends net.minecraft.network.protocol.cookie.ServerCookiePacketListener, net.minecraft.network.protocol.game.ServerPacketListener, net.neoforged.neoforge.common.extensions.IServerCommonPacketListenerExtension {
}
