package net.minecraft.world.level.chunk;

/**
 * The stand-in for the game's ChunkAccess: a chunk of a level, its position, marked to be saved (a level's loaded
 * chunk, Level.getChunk). What it holds is Horizon's world's: its blocks, heights and the rest aren't asked of it here
 * (each refuses).
 */
public abstract class ChunkAccess implements net.minecraft.world.level.BlockGetter, net.minecraft.world.level.biome.BiomeManager.NoiseBiomeSource, LightChunk, StructureAccess, net.neoforged.neoforge.attachment.IAttachmentHolder {
    private final net.minecraft.world.level.ChunkPos pos;

    protected ChunkAccess() {
        this(null);
    }

    ChunkAccess(net.minecraft.world.level.ChunkPos pos) {
        this.pos = pos;
    }

    /** None: a chunk's attachments aren't modelled, nothing would save them, so none can be put. */
    @Override
    public boolean hasAttachments() {
        return false;
    }

    @Override
    public boolean hasData(net.neoforged.neoforge.attachment.AttachmentType<?> type) {
        return false;
    }

    @Override
    public <T> T getData(net.neoforged.neoforge.attachment.AttachmentType<T> type) {
        throw new UnsupportedOperationException("the data attached to a chunk isn't modelled: nothing would save it (horizon-port-neoforge)");
    }

    @Override
    public <T> T getExistingDataOrNull(net.neoforged.neoforge.attachment.AttachmentType<T> type) {
        return null;
    }

    @Override
    public <T> T setData(net.neoforged.neoforge.attachment.AttachmentType<T> type, T data) {
        throw new UnsupportedOperationException("the data attached to a chunk isn't modelled: nothing would save it (horizon-port-neoforge)");
    }

    @Override
    public <T> T removeData(net.neoforged.neoforge.attachment.AttachmentType<T> type) {
        return null;
    }

    public net.minecraft.world.level.ChunkPos getPos() {
        return pos;
    }

    /**
     * Marked to be saved (Mekanism's WorldUtils.markChunkDirty): saving a chunk is Horizon's world's, which saves its
     * block entities' data as the bridge writes it back, so there is nothing more to do here.
     */
    /** Whether there is only air from one height to the other: a loaded chunk's own say (LevelChunk). */
    public boolean isYSpaceEmpty(int startY, int endY) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.chunk.ChunkAccess.isYSpaceEmpty");
    }

    public void setUnsaved(boolean unsaved) {}

    /** Refused: whether the game would save it depends on its past (a new chunk is, observed), which isn't known here. */
    public boolean isUnsaved() {
        throw new UnsupportedOperationException("whether a chunk is to be saved isn't modelled: Horizon's world saves it (horizon-port-neoforge)");
    }

    /** Refused: no chunk is made here (a chunk's heights are its level's in the game). */
    public int getMinBuildHeight() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.chunk.ChunkAccess.getMinBuildHeight");
    }

    /** Refused, as getMinBuildHeight. */
    public int getHeight() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.chunk.ChunkAccess.getHeight");
    }
}
