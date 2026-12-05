package net.minecraft.world.level.chunk;

/**
 * The stand-in for the game's ChunkAccess: its supertypes alone (game/README.md, "What isn't here"). No chunk is
 * made: a level's getChunk gives null where the game does (Level), and refuses where it would give one.
 */
public abstract class ChunkAccess implements net.minecraft.world.level.BlockGetter, net.minecraft.world.level.biome.BiomeManager.NoiseBiomeSource, LightChunk, StructureAccess, net.neoforged.neoforge.attachment.IAttachmentHolder {
    protected ChunkAccess() {}

    /** Refused: no chunk is made here (a chunk's heights are its level's in the game). */
    public int getMinBuildHeight() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.chunk.ChunkAccess.getMinBuildHeight");
    }

    /** Refused, as getMinBuildHeight. */
    public int getHeight() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.chunk.ChunkAccess.getHeight");
    }
}
