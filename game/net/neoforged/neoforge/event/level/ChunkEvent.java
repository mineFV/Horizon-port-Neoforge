package net.neoforged.neoforge.event.level;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;

/** The stand-in for NeoForge's ChunkEvent: a chunk comes or goes. */
public abstract class ChunkEvent extends LevelEvent {
    private final ChunkAccess chunk;

    public ChunkEvent(ChunkAccess chunk, LevelAccessor level) {
        super(level);
        this.chunk = chunk;
    }

    public ChunkAccess getChunk() {
        return chunk;
    }

    /** The stand-in for ChunkEvent.Load. */
    public static class Load extends ChunkEvent {
        private final boolean newChunk;

        public Load(ChunkAccess chunk, boolean newChunk) {
            super(chunk, ((net.minecraft.world.level.chunk.LevelChunk) chunk).getLevel());
            this.newChunk = newChunk;
        }

        public boolean isNewChunk() {
            return newChunk;
        }
    }

    /** The stand-in for ChunkEvent.Unload. */
    public static class Unload extends ChunkEvent {
        public Unload(ChunkAccess chunk) {
            super(chunk, ((net.minecraft.world.level.chunk.LevelChunk) chunk).getLevel());
        }
    }
}
