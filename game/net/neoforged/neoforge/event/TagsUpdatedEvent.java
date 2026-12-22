package net.neoforged.neoforge.event;

import net.minecraft.core.RegistryAccess;

/**
 * The stand-in for NeoForge's TagsUpdatedEvent, on NeoForge.EVENT_BUS once the tags are bound: the bridge fires it when
 * Horizon's data was read (HorizonBridge.dataLoaded), as a server's own load. Observed (SetupProbe): its cause, and that
 * data both sides share is updated but by a client's packet from the server it runs itself.
 */
public class TagsUpdatedEvent extends net.neoforged.bus.api.Event {
    public enum UpdateCause {
        SERVER_DATA_LOAD,
        CLIENT_PACKET_RECEIVED
    }

    private final RegistryAccess registryAccess;
    private final UpdateCause updateCause;
    private final boolean integratedServer;

    public TagsUpdatedEvent(RegistryAccess registryAccess, boolean fromClientPacket, boolean isIntegratedServerConnection) {
        this.registryAccess = registryAccess;
        this.updateCause = fromClientPacket ? UpdateCause.CLIENT_PACKET_RECEIVED : UpdateCause.SERVER_DATA_LOAD;
        this.integratedServer = isIntegratedServerConnection;
    }

    public RegistryAccess getRegistryAccess() {
        return registryAccess;
    }

    public UpdateCause getUpdateCause() {
        return updateCause;
    }

    public boolean shouldUpdateStaticData() {
        return updateCause == UpdateCause.SERVER_DATA_LOAD || !integratedServer;
    }
}
