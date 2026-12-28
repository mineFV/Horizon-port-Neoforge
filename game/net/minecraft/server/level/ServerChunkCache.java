package net.minecraft.server.level;

/**
 * The stand-in for the game's ServerChunkCache: a server level's (ServerLevel.getChunkSource), with its chunk map
 * (ChunkMap); its other members refusing.
 */
public class ServerChunkCache extends net.minecraft.world.level.chunk.ChunkSource implements net.neoforged.neoforge.common.extensions.IServerChunkCacheExtension {
    /** HorizonBridge's level's (ServerLevel): the game's own constructor takes the server's storage and loops. */
    ServerChunkCache(ServerLevel level) {
        super();
        this.level = level;
        chunkMap.playerMap.horizonLevel = level;
    }
    private final ServerLevel level;
    public final net.minecraft.server.level.ChunkMap chunkMap = new ChunkMap();
    /** Kept loaded for as long as the ticket's type says (HorizonTickets.region). */
    public <T> void addRegionTicket(TicketType<T> type, net.minecraft.world.level.ChunkPos pos, int distance, T value) {
        net.neoforged.neoforge.common.world.chunk.HorizonTickets.region(level, type, pos, distance, value);
    }
    /** Who rides what is Horizon's to tell its clients; any other packet isn't sent. */
    public void broadcast(net.minecraft.world.entity.Entity entity, net.minecraft.network.protocol.Packet<?> packet) {
        if (!(packet instanceof net.minecraft.network.protocol.game.ClientboundSetPassengersPacket)) throw net.minecraft.HorizonRefused.of("net.minecraft.server.level.ServerChunkCache.broadcast, " + packet);
    }
    /** The chunk, once it is there (observed: essais' explore Potions); one that would have to be loaded for it is Horizon's to load: none, here. */
    public java.util.concurrent.CompletableFuture<ChunkResult<net.minecraft.world.level.chunk.ChunkAccess>> getChunkFuture(int x, int z, net.minecraft.world.level.chunk.status.ChunkStatus chunkStatus,
            boolean requireChunk) {
        net.minecraft.world.level.chunk.LevelChunk there = getChunkNow(x, z);
        return java.util.concurrent.CompletableFuture.completedFuture(there == null ? ChunkResult.error("Unloaded chunk " + new net.minecraft.world.level.ChunkPos(x, z)) : ChunkResult.of(there));
    }
    public net.minecraft.world.level.chunk.LevelChunk getChunkNow(int p0, int p1) {
        return (net.minecraft.world.level.chunk.LevelChunk) level.getChunk(p0, p1, net.minecraft.world.level.chunk.status.ChunkStatus.FULL, false);
    }
    public net.minecraft.world.level.chunk.ChunkGenerator getGenerator() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.level.ServerChunkCache.getGenerator");
    }
    public int getLoadedChunksCount() {
        String said = net.minecraft.world.level.HorizonWorld.ask(level, "loadedchunks");
        if (said == null) throw new UnsupportedOperationException("no world says how many chunks are loaded (horizon-port-neoforge)");
        return Integer.parseInt(said);
    }
    /** Horizon unloads the chunks nothing keeps at each of its ticks: none waits for this one. */
    public void tick(java.util.function.BooleanSupplier hasTimeLeft, boolean tickChunks) {}
    public void close() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.level.ServerChunkCache.close");
    }
}
