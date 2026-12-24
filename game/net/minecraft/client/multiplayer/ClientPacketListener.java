package net.minecraft.client.multiplayer;

/** The stand-in for the game's ClientPacketListener: the connection of a client's own player (ClientCommonPacketListenerImpl). */
public class ClientPacketListener extends ClientCommonPacketListenerImpl implements net.minecraft.network.protocol.game.ClientGamePacketListener,
        net.minecraft.network.TickablePacketListener {
    /** Not the game's constructor: a client's own player's. */
    public ClientPacketListener() {
        super(true);
    }
}
