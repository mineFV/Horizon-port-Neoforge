package net.neoforged.neoforge.common.extensions;

import net.minecraft.network.protocol.PacketFlow;
import net.neoforged.fml.LogicalSide;

/** The stand-in for NeoForge's IPacketFlowExtension: which side a packet goes to (observed, ClientProbe). */
public interface IPacketFlowExtension {
    default PacketFlow self() {
        return (PacketFlow) this;
    }

    default boolean isClientbound() {
        return self() == PacketFlow.CLIENTBOUND;
    }

    default boolean isServerbound() {
        return self() == PacketFlow.SERVERBOUND;
    }

    default LogicalSide getReceptionSide() {
        return isServerbound() ? LogicalSide.SERVER : LogicalSide.CLIENT;
    }
}
