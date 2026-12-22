package net.minecraft.world.level;

/**
 * The stand-in for the game's LevelReader: its supertypes, which side it is on, whether a chunk is loaded and the level's
 * heights (game/README.md, "What isn't here").
 */
public interface LevelReader extends net.minecraft.world.level.BlockAndTintGetter, net.minecraft.world.level.CollisionGetter, net.minecraft.world.level.SignalGetter, net.minecraft.world.level.biome.BiomeManager.NoiseBiomeSource, net.neoforged.neoforge.common.extensions.ILevelReaderExtension {
    boolean isClientSide();

    net.minecraft.world.level.chunk.ChunkAccess getChunk(int x, int z, net.minecraft.world.level.chunk.status.ChunkStatus status, boolean create);

    boolean hasChunk(int x, int z);

    net.minecraft.world.level.biome.BiomeManager getBiomeManager();

    int getSkyDarken();

    net.minecraft.world.level.dimension.DimensionType dimensionType();

    /**
     * The level's lowest block, asked of Horizon's world for the level it runs the block entity in (HorizonWorld:
     * "height", Horizon's own LevelHeightAccessor.getMinY). The game's reads the level's dimension type, not modelled.
     */
    default int getMinBuildHeight() {
        return HorizonWorld.minBuildHeight();
    }

    /** The level's height, as getMinBuildHeight (HorizonWorld: "height", Horizon's getHeight). */
    default int getHeight() {
        return HorizonWorld.height();
    }

    /** Observed (GameBlocksProbe): whether the state there is air. */
    default boolean isEmptyBlock(net.minecraft.core.BlockPos pos) {
        return getBlockState(pos).isAir();
    }

    /** The registries of what it reads (a level's: HorizonAccess). */
    net.minecraft.core.RegistryAccess registryAccess();

    /**
     * The biome at a position: Horizon's world's (HorizonBiomes: "biome x y z", the id LevelReader.getBiome selects with
     * the level's biome zoom, and its climate), its registry's holder.
     */
    default net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> getBiome(net.minecraft.core.BlockPos pos) {
        return net.minecraft.world.level.biome.HorizonBiomes.at(pos);
    }
}
