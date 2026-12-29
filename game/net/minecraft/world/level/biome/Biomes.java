package net.minecraft.world.level.biome;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

/** The stand-in for the game's Biomes: the keys of those a mod names. */
public abstract class Biomes {
    public static final ResourceKey<Biome> PLAINS = ResourceKey.create(Registries.BIOME, ResourceLocation.withDefaultNamespace("plains"));
    // The others (observed: essais' explore Constants2), those a mod reads alone going with its translation (Library.named).
    public static final ResourceKey<Biome> THE_VOID = named("the_void");
    public static final ResourceKey<Biome> SUNFLOWER_PLAINS = named("sunflower_plains");
    public static final ResourceKey<Biome> SNOWY_PLAINS = named("snowy_plains");
    public static final ResourceKey<Biome> ICE_SPIKES = named("ice_spikes");
    public static final ResourceKey<Biome> DESERT = named("desert");
    public static final ResourceKey<Biome> SWAMP = named("swamp");
    public static final ResourceKey<Biome> MANGROVE_SWAMP = named("mangrove_swamp");
    public static final ResourceKey<Biome> FOREST = named("forest");
    public static final ResourceKey<Biome> FLOWER_FOREST = named("flower_forest");
    public static final ResourceKey<Biome> BIRCH_FOREST = named("birch_forest");
    public static final ResourceKey<Biome> DARK_FOREST = named("dark_forest");
    public static final ResourceKey<Biome> OLD_GROWTH_BIRCH_FOREST = named("old_growth_birch_forest");
    public static final ResourceKey<Biome> OLD_GROWTH_PINE_TAIGA = named("old_growth_pine_taiga");
    public static final ResourceKey<Biome> OLD_GROWTH_SPRUCE_TAIGA = named("old_growth_spruce_taiga");
    public static final ResourceKey<Biome> TAIGA = named("taiga");
    public static final ResourceKey<Biome> SNOWY_TAIGA = named("snowy_taiga");
    public static final ResourceKey<Biome> SAVANNA = named("savanna");
    public static final ResourceKey<Biome> SAVANNA_PLATEAU = named("savanna_plateau");
    public static final ResourceKey<Biome> WINDSWEPT_HILLS = named("windswept_hills");
    public static final ResourceKey<Biome> WINDSWEPT_GRAVELLY_HILLS = named("windswept_gravelly_hills");
    public static final ResourceKey<Biome> WINDSWEPT_FOREST = named("windswept_forest");
    public static final ResourceKey<Biome> WINDSWEPT_SAVANNA = named("windswept_savanna");
    public static final ResourceKey<Biome> JUNGLE = named("jungle");
    public static final ResourceKey<Biome> SPARSE_JUNGLE = named("sparse_jungle");
    public static final ResourceKey<Biome> BAMBOO_JUNGLE = named("bamboo_jungle");
    public static final ResourceKey<Biome> BADLANDS = named("badlands");
    public static final ResourceKey<Biome> ERODED_BADLANDS = named("eroded_badlands");
    public static final ResourceKey<Biome> WOODED_BADLANDS = named("wooded_badlands");
    public static final ResourceKey<Biome> MEADOW = named("meadow");
    public static final ResourceKey<Biome> CHERRY_GROVE = named("cherry_grove");
    public static final ResourceKey<Biome> GROVE = named("grove");
    public static final ResourceKey<Biome> SNOWY_SLOPES = named("snowy_slopes");
    public static final ResourceKey<Biome> FROZEN_PEAKS = named("frozen_peaks");
    public static final ResourceKey<Biome> JAGGED_PEAKS = named("jagged_peaks");
    public static final ResourceKey<Biome> STONY_PEAKS = named("stony_peaks");
    public static final ResourceKey<Biome> RIVER = named("river");
    public static final ResourceKey<Biome> FROZEN_RIVER = named("frozen_river");
    public static final ResourceKey<Biome> BEACH = named("beach");
    public static final ResourceKey<Biome> SNOWY_BEACH = named("snowy_beach");
    public static final ResourceKey<Biome> STONY_SHORE = named("stony_shore");
    public static final ResourceKey<Biome> WARM_OCEAN = named("warm_ocean");
    public static final ResourceKey<Biome> LUKEWARM_OCEAN = named("lukewarm_ocean");
    public static final ResourceKey<Biome> DEEP_LUKEWARM_OCEAN = named("deep_lukewarm_ocean");
    public static final ResourceKey<Biome> OCEAN = named("ocean");
    public static final ResourceKey<Biome> DEEP_OCEAN = named("deep_ocean");
    public static final ResourceKey<Biome> COLD_OCEAN = named("cold_ocean");
    public static final ResourceKey<Biome> DEEP_COLD_OCEAN = named("deep_cold_ocean");
    public static final ResourceKey<Biome> FROZEN_OCEAN = named("frozen_ocean");
    public static final ResourceKey<Biome> DEEP_FROZEN_OCEAN = named("deep_frozen_ocean");
    public static final ResourceKey<Biome> MUSHROOM_FIELDS = named("mushroom_fields");
    public static final ResourceKey<Biome> DRIPSTONE_CAVES = named("dripstone_caves");
    public static final ResourceKey<Biome> LUSH_CAVES = named("lush_caves");
    public static final ResourceKey<Biome> DEEP_DARK = named("deep_dark");
    public static final ResourceKey<Biome> NETHER_WASTES = named("nether_wastes");
    public static final ResourceKey<Biome> WARPED_FOREST = named("warped_forest");
    public static final ResourceKey<Biome> CRIMSON_FOREST = named("crimson_forest");
    public static final ResourceKey<Biome> SOUL_SAND_VALLEY = named("soul_sand_valley");
    public static final ResourceKey<Biome> BASALT_DELTAS = named("basalt_deltas");
    public static final ResourceKey<Biome> THE_END = named("the_end");
    public static final ResourceKey<Biome> END_HIGHLANDS = named("end_highlands");
    public static final ResourceKey<Biome> END_MIDLANDS = named("end_midlands");
    public static final ResourceKey<Biome> SMALL_END_ISLANDS = named("small_end_islands");
    public static final ResourceKey<Biome> END_BARRENS = named("end_barrens");

    private static ResourceKey<Biome> named(String id) {
        return ResourceKey.create(Registries.BIOME, ResourceLocation.withDefaultNamespace(id));
    }
}
