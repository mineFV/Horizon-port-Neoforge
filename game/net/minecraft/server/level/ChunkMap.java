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
        return horizonTracks(p0.blockPosition().getX() >> 4, p0.blockPosition().getZ() >> 4, net.minecraft.world.level.HorizonWorld.viewDistance(), p1, p2);
    }

    /** Not the game's: whether one who sees so far, in chunks, is told of that one, from the one they are in (observed on every one around: VirtualsProbe). */
    public static boolean horizonTracks(int fromX, int fromZ, int view, int x, int z) {
        int a = Math.max(0, Math.abs(x - fromX) - 1), b = Math.max(0, Math.abs(z - fromZ) - 1);
        long most = Math.max(0, Math.max(a, b) - 1), least = Math.min(a, b);
        return most * most + least * least < (long) view * view;
    }
    public void close() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.level.ChunkMap.close");
    }
}
