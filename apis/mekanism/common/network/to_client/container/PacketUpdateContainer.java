package mekanism.common.network.to_client.container;

/** Mekanism's (MIT): what a menu tells its client. Signatures only (apis/README.md). */
public abstract class PacketUpdateContainer implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
    public short windowId() {
        throw new UnsupportedOperationException();
    }

    public java.util.List<mekanism.common.network.to_client.container.property.PropertyData> data() {
        throw new UnsupportedOperationException();
    }
}
