package net.minecraft.server.packs.resources;

/**
 * The stand-in for the game's PreparableReloadListener: what runs each time a server's data is read
 * (AddReloadListenerEvent). Its name is its class's simple one (observed: SetupProbe). Its reload, which reads the data
 * packs' files on other threads, isn't modelled: the bridge runs a ResourceManagerReloadListener's own method, and says
 * another kind isn't run.
 */
public interface PreparableReloadListener {
    default String getName() {
        return getClass().getSimpleName();
    }
}
