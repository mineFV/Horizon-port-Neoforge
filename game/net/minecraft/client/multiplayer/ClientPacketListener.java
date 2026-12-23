package net.minecraft.client.multiplayer;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class ClientPacketListener extends net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl implements net.minecraft.network.protocol.game.ClientGamePacketListener, net.minecraft.network.TickablePacketListener {
    protected ClientPacketListener() {
        super();
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.multiplayer.ClientPacketListener.<init>");
    }
}
