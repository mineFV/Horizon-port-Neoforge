package net.minecraft.server.level;

/**
 * The stand-in for the game's ServerChunkCache: a server level's (ServerLevel.getChunkSource), with its chunk map
 * (ChunkMap); its other members refusing.
 */
public class ServerChunkCache extends net.minecraft.world.level.chunk.ChunkSource implements net.neoforged.neoforge.common.extensions.IServerChunkCacheExtension {
    /** HorizonBridge's level's (ServerLevel): the game's own constructor takes the server's storage and loops. */
    ServerChunkCache() {
        super();
    }
    public final net.minecraft.server.level.ChunkMap chunkMap = new ChunkMap();
    public void addRegionTicket(net.minecraft.server.level.TicketType p0, net.minecraft.world.level.ChunkPos p1, int p2, java.lang.Object p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.level.ServerChunkCache.addRegionTicket");
    }
    public void broadcast(net.minecraft.world.entity.Entity p0, net.minecraft.network.protocol.Packet p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.level.ServerChunkCache.broadcast");
    }
    public java.util.concurrent.CompletableFuture getChunkFuture(int p0, int p1, net.minecraft.world.level.chunk.status.ChunkStatus p2, boolean p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.level.ServerChunkCache.getChunkFuture");
    }
    public net.minecraft.world.level.chunk.LevelChunk getChunkNow(int p0, int p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.level.ServerChunkCache.getChunkNow");
    }
    public net.minecraft.world.level.chunk.ChunkGenerator getGenerator() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.level.ServerChunkCache.getGenerator");
    }
    public int getLoadedChunksCount() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.level.ServerChunkCache.getLoadedChunksCount");
    }
    public void tick(java.util.function.BooleanSupplier p0, boolean p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.level.ServerChunkCache.tick");
    }
    public void close() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.level.ServerChunkCache.close");
    }
}
