package net.minecraft.network.protocol.game;

/** The stand-in for the game's bundle of packets to a client (BundlePacket, observed): its type and handling aren't modelled. */
public class ClientboundBundlePacket extends net.minecraft.network.protocol.BundlePacket {
    public ClientboundBundlePacket(java.lang.Iterable packets) {
        super(packets);
    }
}
