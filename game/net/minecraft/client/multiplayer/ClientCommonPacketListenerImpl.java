package net.minecraft.client.multiplayer;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class ClientCommonPacketListenerImpl implements net.minecraft.network.protocol.common.ClientCommonPacketListener {
    protected ClientCommonPacketListenerImpl() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl.<init>");
    }
    public void send(net.minecraft.network.protocol.Packet p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl.send");
    }
}
