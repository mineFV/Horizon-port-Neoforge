package net.minecraft.network.protocol;

/**
 * The stand-in for the game's bundle of packets: the packets it is made with, copied in their order into an ArrayList of
 * its own (null among them kept, a null Iterable throwing NullPointerException), which subPackets gives, changes and all
 * (observed through ClientboundBundlePacket, the bundle a mod makes: IdProbe in a server). Its type isn't modelled.
 */
public abstract class BundlePacket implements net.minecraft.network.protocol.Packet {
    private final java.lang.Iterable packets;

    protected BundlePacket(java.lang.Iterable packets) {
        java.util.ArrayList<Object> copy = new java.util.ArrayList<>();
        for (Object packet : packets) copy.add(packet);
        this.packets = copy;
    }

    public final java.lang.Iterable subPackets() {
        return packets;
    }
}
