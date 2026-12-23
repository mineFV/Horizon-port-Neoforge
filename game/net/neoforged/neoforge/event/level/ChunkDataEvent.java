package net.neoforged.neoforge.event.level;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;

/** The stand-in for NeoForge's ChunkDataEvent: a chunk is read or written, with its data. Horizon's chunks have no such data for a mod: none is posted. */
public abstract class ChunkDataEvent extends ChunkEvent {
    private final CompoundTag data;

    public ChunkDataEvent(ChunkAccess chunk, LevelAccessor level, CompoundTag data) {
        super(chunk, level);
        this.data = data;
    }

    public CompoundTag getData() {
        return data;
    }

    /** The stand-in for ChunkDataEvent.Load. */
    public static class Load extends ChunkDataEvent {
        Load(ChunkAccess chunk, CompoundTag data) {
            super(chunk, null, data);
        }
    }

    /** The stand-in for ChunkDataEvent.Save. */
    public static class Save extends ChunkDataEvent {
        public Save(ChunkAccess chunk, LevelAccessor level, CompoundTag data) {
            super(chunk, level, data);
        }
    }
}
