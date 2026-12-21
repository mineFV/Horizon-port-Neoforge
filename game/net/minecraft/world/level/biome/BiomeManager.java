package net.minecraft.world.level.biome;

/**
 * The stand-in for the game's BiomeManager: a level's (Level.getBiomeManager), whose biome at a position is the one the
 * level gives (LevelReader.getBiome: Horizon's, HorizonBiomes.at), as observed in a server (BiomeProbe, "biome
 * manager": the same holder at 7 000 positions). Its noise biomes aren't modelled.
 */
public class BiomeManager {
    /** The one a level of Horizon's world has (HorizonBiomes.MANAGER). */
    BiomeManager() {}

    /** The biome at a position, as the level gives it. */
    public net.minecraft.core.Holder<Biome> getBiome(net.minecraft.core.BlockPos pos) {
        return HorizonBiomes.at(pos);
    }

    /** Its supertypes alone. */
    public interface NoiseBiomeSource {
    }
}
