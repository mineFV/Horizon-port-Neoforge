package net.minecraft.network.protocol.common;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public interface ClientCommonPacketListener extends net.minecraft.network.protocol.cookie.ClientCookiePacketListener, net.minecraft.network.ClientboundPacketListener, net.neoforged.neoforge.common.extensions.IClientCommonPacketListenerExtension {
}
