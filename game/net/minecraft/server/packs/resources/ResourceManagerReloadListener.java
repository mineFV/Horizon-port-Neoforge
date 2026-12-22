package net.minecraft.server.packs.resources;

/**
 * The stand-in for the game's ResourceManagerReloadListener: one whose method runs on the server's thread once the data
 * is read (observed: essais' explore Reloads). The bridge calls it (HorizonBridge.dataLoaded).
 */
public interface ResourceManagerReloadListener extends PreparableReloadListener {
    void onResourceManagerReload(ResourceManager resourceManager);
}
