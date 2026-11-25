package net.minecraft.network.protocol;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class BundlePacket implements net.minecraft.network.protocol.Packet {
    protected BundlePacket(java.lang.Iterable p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.network.protocol.BundlePacket.<init>");
    }
}
