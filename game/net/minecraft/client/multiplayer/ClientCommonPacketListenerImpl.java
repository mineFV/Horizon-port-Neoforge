package net.minecraft.client.multiplayer;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundRenameItemPacket;

/** The stand-in for the game's ClientCommonPacketListenerImpl: a client's connection, by which nothing goes: its server is the same program. */
public abstract class ClientCommonPacketListenerImpl implements net.minecraft.network.protocol.common.ClientCommonPacketListener {
    protected ClientCommonPacketListenerImpl() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl.<init>");
    }

    /** Not the game's: the one of a client's own player. */
    protected ClientCommonPacketListenerImpl(boolean horizon) {}

    /** What is written over an anvil is known to its menu already, which is its server's; any other isn't sent. */
    public void send(Packet<?> packet) {
        if (!(packet instanceof ServerboundRenameItemPacket)) throw net.minecraft.HorizonRefused.of("net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl.send, " + packet);
    }
}
