package net.minecraft.server.network;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class ServerCommonPacketListenerImpl implements net.minecraft.network.protocol.common.ServerCommonPacketListener {
    protected ServerCommonPacketListenerImpl() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.network.ServerCommonPacketListenerImpl.<init>");
    }
    public void send(net.minecraft.network.protocol.Packet p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.network.ServerCommonPacketListenerImpl.send");
    }
}
