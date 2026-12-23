package net.minecraft.network.protocol;

/** The stand-in for the game's PacketFlow: which way a packet goes. */
public enum PacketFlow implements net.neoforged.neoforge.common.extensions.IPacketFlowExtension {
    SERVERBOUND("serverbound"), CLIENTBOUND("clientbound");

    private final String id;

    PacketFlow(String id) {
        this.id = id;
    }

    public PacketFlow getOpposite() {
        return this == CLIENTBOUND ? SERVERBOUND : CLIENTBOUND;
    }

    public String id() {
        return id;
    }
}
