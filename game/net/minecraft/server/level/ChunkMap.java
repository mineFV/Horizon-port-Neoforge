package net.minecraft.server.level;

/**
 * The stand-in for the game's ChunkMap: a level's, with its players' map (as the mod's access transformer opens it),
 * which knows none (PlayerMap); its other members refusing.
 */
public class ChunkMap extends net.minecraft.world.level.chunk.storage.ChunkStorage implements net.minecraft.server.level.ChunkHolder.PlayerProvider, net.minecraft.server.level.GeneratingChunkMap {
    /** HorizonBridge's level's (ServerChunkCache): the game's own constructor takes the server's storage and loops. */
    ChunkMap() {
        super();
    }
    public final net.minecraft.server.level.PlayerMap playerMap = new PlayerMap();
    public boolean isChunkTracked(net.minecraft.server.level.ServerPlayer p0, int p1, int p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.level.ChunkMap.isChunkTracked");
    }
    public void close() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.level.ChunkMap.close");
    }
}
