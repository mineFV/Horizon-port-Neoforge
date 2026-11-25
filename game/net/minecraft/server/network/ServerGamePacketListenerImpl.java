package net.minecraft.server.network;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class ServerGamePacketListenerImpl extends net.minecraft.server.network.ServerCommonPacketListenerImpl implements net.minecraft.network.protocol.game.ServerGamePacketListener, net.minecraft.server.network.ServerPlayerConnection, net.minecraft.network.TickablePacketListener {
    protected ServerGamePacketListenerImpl() {
        super();
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.network.ServerGamePacketListenerImpl.<init>");
    }
    public int aboveGroundTickCount;
    public void teleport(double p0, double p1, double p2, float p3, float p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.network.ServerGamePacketListenerImpl.teleport");
    }
}
