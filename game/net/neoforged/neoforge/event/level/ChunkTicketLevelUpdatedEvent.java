package net.neoforged.neoforge.event.level;

/** The stand-in for NeoForge's ChunkTicketLevelUpdatedEvent: how far a chunk is kept changed. */
public class ChunkTicketLevelUpdatedEvent extends net.neoforged.bus.api.Event {
    private final net.minecraft.server.level.ServerLevel level;
    private final long chunkPos;
    private final int oldTicketLevel;
    private final int newTicketLevel;

    public ChunkTicketLevelUpdatedEvent(net.minecraft.server.level.ServerLevel level, long chunkPos, int oldTicketLevel, int newTicketLevel, net.minecraft.server.level.ChunkHolder chunkHolder) {
        this.level = level;
        this.chunkPos = chunkPos;
        this.oldTicketLevel = oldTicketLevel;
        this.newTicketLevel = newTicketLevel;
    }

    public net.minecraft.server.level.ServerLevel getLevel() {
        return level;
    }

    public long getChunkPos() {
        return chunkPos;
    }

    public int getOldTicketLevel() {
        return oldTicketLevel;
    }

    public int getNewTicketLevel() {
        return newTicketLevel;
    }
}
