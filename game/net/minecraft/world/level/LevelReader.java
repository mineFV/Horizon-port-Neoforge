package net.minecraft.world.level;

/**
 * The stand-in for the game's LevelReader: its supertypes, which side it is on, whether a chunk is loaded and the level's
 * heights (game/README.md, "What isn't here").
 */
public interface LevelReader extends net.minecraft.world.level.BlockAndTintGetter, net.minecraft.world.level.CollisionGetter, net.minecraft.world.level.SignalGetter, net.minecraft.world.level.biome.BiomeManager.NoiseBiomeSource, net.neoforged.neoforge.common.extensions.ILevelReaderExtension {
    boolean isClientSide();

    net.minecraft.world.level.chunk.ChunkAccess getChunk(int x, int z, net.minecraft.world.level.chunk.status.ChunkStatus status, boolean create);

    boolean hasChunk(int x, int z);

    /** Observed (VirtualsProbe): whether the chunks of all those blocks are loaded, some of them between its lowest and its highest. */
    default boolean hasChunksAt(net.minecraft.core.BlockPos from, net.minecraft.core.BlockPos to) {
        return hasChunksAt(from.getX(), from.getY(), from.getZ(), to.getX(), to.getY(), to.getZ());
    }

    default boolean hasChunksAt(int fromX, int fromY, int fromZ, int toX, int toY, int toZ) {
        return toY >= getMinBuildHeight() && fromY < getMinBuildHeight() + getHeight() && hasChunksAt(fromX, fromZ, toX, toZ);
    }

    default boolean hasChunksAt(int fromX, int fromZ, int toX, int toZ) {
        for (int x = fromX >> 4; x <= toX >> 4; x++) for (int z = fromZ >> 4; z <= toZ >> 4; z++) if (!hasChunk(x, z)) return false;
        return true;
    }

    net.minecraft.world.level.biome.BiomeManager getBiomeManager();

    int getSkyDarken();

    net.minecraft.world.level.dimension.DimensionType dimensionType();

    /**
     * The level's lowest block, asked of Horizon's world for the level it runs the block entity in (HorizonWorld:
     * "height", Horizon's own LevelHeightAccessor.getMinY). The game's reads the level's dimension type, not modelled.
     */
    default int getMinBuildHeight() {
        return HorizonWorld.minBuildHeight(this);
    }

    int getHeight(net.minecraft.world.level.levelgen.Heightmap.Types heightmapType, int x, int z);

    default net.minecraft.core.BlockPos getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types heightmapType, net.minecraft.core.BlockPos pos) {
        return new net.minecraft.core.BlockPos(pos.getX(), getHeight(heightmapType, pos.getX(), pos.getZ()), pos.getZ());
    }

    /** The level's height, as getMinBuildHeight (HorizonWorld: "height", Horizon's getHeight). */
    default int getHeight() {
        return HorizonWorld.height(this);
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
        return net.minecraft.world.level.biome.HorizonBiomes.at(this, pos);
    }

    /** Observed (essais' explore Lights): the same in each of the game's dimensions. */
    int getSeaLevel();

    /** Whether a block with a fluid is among those a box touches. */
    default boolean containsAnyLiquid(net.minecraft.world.phys.AABB bb) {
        for (net.minecraft.core.BlockPos pos : net.minecraft.core.BlockPos.betweenClosed(net.minecraft.util.Mth.floor(bb.minX), net.minecraft.util.Mth.floor(bb.minY), net.minecraft.util.Mth.floor(bb.minZ),
                net.minecraft.util.Mth.ceil(bb.maxX) - 1, net.minecraft.util.Mth.ceil(bb.maxY) - 1, net.minecraft.util.Mth.ceil(bb.maxZ) - 1)) {
            if (!getBlockState(pos).getFluidState().isEmpty()) return true;
        }
        return false;
    }

    default boolean isWaterAt(net.minecraft.core.BlockPos pos) {
        return getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER);
    }

    default int getMaxLocalRawBrightness(net.minecraft.core.BlockPos pos) {
        return getMaxLocalRawBrightness(pos, getSkyDarken());
    }

    /** Whole past the world's edge (observed). */
    default int getMaxLocalRawBrightness(net.minecraft.core.BlockPos pos, int amount) {
        boolean within = pos.getX() >= -30000000 && pos.getZ() >= -30000000 && pos.getX() < 30000000 && pos.getZ() < 30000000;
        return within ? getRawBrightness(pos, amount) : 15;
    }

    /** How bright it looks, from the dimension's own light to one (after Horizon's mobs/world.rs, `brightness`). */
    default float getLightLevelDependentMagicValue(net.minecraft.core.BlockPos pos) {
        float part = getMaxLocalRawBrightness(pos) / 15.0F, seen = part / (4.0F - 3.0F * part);
        return net.minecraft.util.Mth.lerp(dimensionType().ambientLight(), seen, 1.0F);
    }

    default float getPathfindingCostFromLightLevels(net.minecraft.core.BlockPos pos) {
        return getLightLevelDependentMagicValue(pos) - 0.5F;
    }
}
