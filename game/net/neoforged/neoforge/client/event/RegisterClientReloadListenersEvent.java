package net.neoforged.neoforge.client.event;

import java.util.List;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.neoforged.bus.api.Event;

/** The stand-in for NeoForge's RegisterClientReloadListenersEvent: what of the mod's is told that the client's files were read. */
public class RegisterClientReloadListenersEvent extends Event implements net.neoforged.fml.event.IModBusEvent {
    private final List<PreparableReloadListener> listeners;

    /** Not NeoForge's, which hands them to the client's own manager. */
    public RegisterClientReloadListenersEvent(List<PreparableReloadListener> listeners) {
        this.listeners = listeners;
    }

    public void registerReloadListener(PreparableReloadListener reloadListener) {
        listeners.add(reloadListener);
    }
}
