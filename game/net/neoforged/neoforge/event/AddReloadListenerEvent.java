package net.neoforged.neoforge.event;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.packs.resources.PreparableReloadListener;

/**
 * The stand-in for NeoForge's AddReloadListenerEvent, on NeoForge.EVENT_BUS each time the server's data is read, with
 * what it is read into: a mod adds what is to run then. Observed (essais' explore Reloads and Setup): the recipe manager
 * there is a new one, empty until the listeners run; the listeners run in the order they were added, once the event is
 * over (HorizonBridge.dataLoaded runs them); a null one is taken. getListeners gives wrappers of NeoForge's own there:
 * left out.
 */
public class AddReloadListenerEvent extends net.neoforged.bus.api.Event {
    private final List<PreparableReloadListener> listeners = new ArrayList<>();
    private final ReloadableServerResources serverResources;
    private final RegistryAccess registryAccess;

    public AddReloadListenerEvent(ReloadableServerResources serverResources, RegistryAccess registryAccess) {
        this.serverResources = serverResources;
        this.registryAccess = registryAccess;
    }

    public void addListener(PreparableReloadListener listener) {
        listeners.add(listener);
    }

    /** The listeners added, in their order. Not NeoForge's API. */
    public List<PreparableReloadListener> horizonListeners() {
        return listeners;
    }

    public ReloadableServerResources getServerResources() {
        return serverResources;
    }

    public RegistryAccess getRegistryAccess() {
        return registryAccess;
    }
}
