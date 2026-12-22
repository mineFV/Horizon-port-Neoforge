package net.minecraft.server.level;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;

/** The stand-in for the game's ServerLevel: the level a server's block entities tick in (HorizonBridge makes it). */
public class ServerLevel extends Level implements WorldGenLevel {
    /** HorizonBridge's: the game's own constructor takes the server, which isn't modelled. */
    public ServerLevel() {
        super();
    }

    private final ServerChunkCache chunkSource = new ServerChunkCache();

    /** The level's chunk cache, one for the level, with its chunk map (whose players are none: PlayerMap). */
    public ServerChunkCache getChunkSource() {
        return chunkSource;
    }

    /** The server it is of: Horizon's (HorizonServer), the one there is, before its first tick too, as in the game. */
    @Override
    public net.minecraft.server.MinecraftServer getServer() {
        return net.minecraft.server.HorizonServer.start();
    }

    /** Its server's (observed: the same object). */
    @Override
    public net.minecraft.world.item.crafting.RecipeManager getRecipeManager() {
        return getServer().getRecipeManager();
    }

    /** None: players aren't modelled (as the server's list, PlayerList). */
    public java.util.List<ServerPlayer> players() {
        return java.util.List.of();
    }

    /** Not modelled: what closing a level does is the game's. */
    @Override
    public native void close();

    /**
     * Observed (`dump`'s exporter): "ServerLevel[" and the level's name "]". The name is the server's default one,
     * "world": the name of the world Horizon runs isn't read (game/README.md).
     */
    @Override
    public String toString() {
        return "ServerLevel[world]";
    }

    /** The capability listeners registered at each position, in their order. */
    private final java.util.Map<net.minecraft.core.BlockPos, java.util.List<net.neoforged.neoforge.capabilities.ICapabilityInvalidationListener>> capabilityListeners = new java.util.HashMap<>();

    /**
     * Observed: a listener told of each invalidation at its position until it says it no longer listens. NeoForge keeps
     * them by weak reference (a listener nothing else holds goes with the collector); here they stay until they say so.
     */
    public synchronized void registerCapabilityListener(net.minecraft.core.BlockPos pos, net.neoforged.neoforge.capabilities.ICapabilityInvalidationListener listener) {
        capabilityListeners.computeIfAbsent(pos.immutable(), k -> new java.util.ArrayList<>()).add(listener);
    }

    /** Observed: each listener at the position told, in its order, those that no longer listen let go. */
    @Override
    public void invalidateCapabilities(net.minecraft.core.BlockPos pos) {
        java.util.List<net.neoforged.neoforge.capabilities.ICapabilityInvalidationListener> at;
        synchronized (this) {
            at = capabilityListeners.get(pos);
            if (at == null) return;
            at = new java.util.ArrayList<>(at);
        }
        for (net.neoforged.neoforge.capabilities.ICapabilityInvalidationListener l : at) {
            if (!l.onInvalidate()) {
                synchronized (this) {
                    java.util.List<net.neoforged.neoforge.capabilities.ICapabilityInvalidationListener> now = capabilityListeners.get(pos);
                    if (now != null) {
                        now.remove(l);
                        if (now.isEmpty()) capabilityListeners.remove(pos);
                    }
                }
            }
        }
    }

    /** Every position of the chunk with listeners, as invalidateCapabilities(BlockPos) does each. */
    @Override
    public void invalidateCapabilities(net.minecraft.world.level.ChunkPos chunk) {
        java.util.List<net.minecraft.core.BlockPos> at = new java.util.ArrayList<>();
        synchronized (this) {
            for (net.minecraft.core.BlockPos p : capabilityListeners.keySet()) if (p.getX() >> 4 == chunk.x && p.getZ() >> 4 == chunk.z) at.add(p);
        }
        for (net.minecraft.core.BlockPos p : at) invalidateCapabilities(p);
    }
}
