package net.minecraft.tags;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;

/** The stand-in for the game's BiomeTags: each of its tags by its id (all of them, observed: essais' explore Constants). What a mod doesn't name isn't written with it (Library.named). */
public class BiomeTags {
    public static final TagKey<net.minecraft.world.level.biome.Biome> IS_DEEP_OCEAN = named("is_deep_ocean");
    public static final TagKey<net.minecraft.world.level.biome.Biome> IS_OCEAN = named("is_ocean");
    public static final TagKey<net.minecraft.world.level.biome.Biome> IS_BEACH = named("is_beach");
    public static final TagKey<net.minecraft.world.level.biome.Biome> IS_RIVER = named("is_river");
    public static final TagKey<net.minecraft.world.level.biome.Biome> IS_MOUNTAIN = named("is_mountain");
    public static final TagKey<net.minecraft.world.level.biome.Biome> IS_BADLANDS = named("is_badlands");
    public static final TagKey<net.minecraft.world.level.biome.Biome> IS_HILL = named("is_hill");
    public static final TagKey<net.minecraft.world.level.biome.Biome> IS_TAIGA = named("is_taiga");
    public static final TagKey<net.minecraft.world.level.biome.Biome> IS_JUNGLE = named("is_jungle");
    public static final TagKey<net.minecraft.world.level.biome.Biome> IS_FOREST = named("is_forest");
    public static final TagKey<net.minecraft.world.level.biome.Biome> IS_SAVANNA = named("is_savanna");
    public static final TagKey<net.minecraft.world.level.biome.Biome> IS_OVERWORLD = named("is_overworld");
    public static final TagKey<net.minecraft.world.level.biome.Biome> IS_NETHER = named("is_nether");
    public static final TagKey<net.minecraft.world.level.biome.Biome> IS_END = named("is_end");
    public static final TagKey<net.minecraft.world.level.biome.Biome> STRONGHOLD_BIASED_TO = named("stronghold_biased_to");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_BURIED_TREASURE = named("has_structure/buried_treasure");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_DESERT_PYRAMID = named("has_structure/desert_pyramid");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_IGLOO = named("has_structure/igloo");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_JUNGLE_TEMPLE = named("has_structure/jungle_temple");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_MINESHAFT = named("has_structure/mineshaft");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_MINESHAFT_MESA = named("has_structure/mineshaft_mesa");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_OCEAN_MONUMENT = named("has_structure/ocean_monument");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_OCEAN_RUIN_COLD = named("has_structure/ocean_ruin_cold");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_OCEAN_RUIN_WARM = named("has_structure/ocean_ruin_warm");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_PILLAGER_OUTPOST = named("has_structure/pillager_outpost");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_RUINED_PORTAL_DESERT = named("has_structure/ruined_portal_desert");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_RUINED_PORTAL_JUNGLE = named("has_structure/ruined_portal_jungle");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_RUINED_PORTAL_OCEAN = named("has_structure/ruined_portal_ocean");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_RUINED_PORTAL_SWAMP = named("has_structure/ruined_portal_swamp");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_RUINED_PORTAL_MOUNTAIN = named("has_structure/ruined_portal_mountain");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_RUINED_PORTAL_STANDARD = named("has_structure/ruined_portal_standard");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_SHIPWRECK_BEACHED = named("has_structure/shipwreck_beached");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_SHIPWRECK = named("has_structure/shipwreck");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_STRONGHOLD = named("has_structure/stronghold");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_TRIAL_CHAMBERS = named("has_structure/trial_chambers");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_SWAMP_HUT = named("has_structure/swamp_hut");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_VILLAGE_DESERT = named("has_structure/village_desert");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_VILLAGE_PLAINS = named("has_structure/village_plains");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_VILLAGE_SAVANNA = named("has_structure/village_savanna");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_VILLAGE_SNOWY = named("has_structure/village_snowy");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_VILLAGE_TAIGA = named("has_structure/village_taiga");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_TRAIL_RUINS = named("has_structure/trail_ruins");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_WOODLAND_MANSION = named("has_structure/woodland_mansion");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_NETHER_FORTRESS = named("has_structure/nether_fortress");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_NETHER_FOSSIL = named("has_structure/nether_fossil");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_BASTION_REMNANT = named("has_structure/bastion_remnant");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_ANCIENT_CITY = named("has_structure/ancient_city");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_RUINED_PORTAL_NETHER = named("has_structure/ruined_portal_nether");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_END_CITY = named("has_structure/end_city");
    public static final TagKey<net.minecraft.world.level.biome.Biome> REQUIRED_OCEAN_MONUMENT_SURROUNDING = named("required_ocean_monument_surrounding");
    public static final TagKey<net.minecraft.world.level.biome.Biome> MINESHAFT_BLOCKING = named("mineshaft_blocking");
    public static final TagKey<net.minecraft.world.level.biome.Biome> PLAYS_UNDERWATER_MUSIC = named("plays_underwater_music");
    public static final TagKey<net.minecraft.world.level.biome.Biome> HAS_CLOSER_WATER_FOG = named("has_closer_water_fog");
    public static final TagKey<net.minecraft.world.level.biome.Biome> WATER_ON_MAP_OUTLINES = named("water_on_map_outlines");
    public static final TagKey<net.minecraft.world.level.biome.Biome> PRODUCES_CORALS_FROM_BONEMEAL = named("produces_corals_from_bonemeal");
    public static final TagKey<net.minecraft.world.level.biome.Biome> INCREASED_FIRE_BURNOUT = named("increased_fire_burnout");
    public static final TagKey<net.minecraft.world.level.biome.Biome> SNOW_GOLEM_MELTS = named("snow_golem_melts");
    public static final TagKey<net.minecraft.world.level.biome.Biome> WITHOUT_ZOMBIE_SIEGES = named("without_zombie_sieges");
    public static final TagKey<net.minecraft.world.level.biome.Biome> WITHOUT_PATROL_SPAWNS = named("without_patrol_spawns");
    public static final TagKey<net.minecraft.world.level.biome.Biome> WITHOUT_WANDERING_TRADER_SPAWNS = named("without_wandering_trader_spawns");
    public static final TagKey<net.minecraft.world.level.biome.Biome> SPAWNS_COLD_VARIANT_FROGS = named("spawns_cold_variant_frogs");
    public static final TagKey<net.minecraft.world.level.biome.Biome> SPAWNS_WARM_VARIANT_FROGS = named("spawns_warm_variant_frogs");
    public static final TagKey<net.minecraft.world.level.biome.Biome> SPAWNS_GOLD_RABBITS = named("spawns_gold_rabbits");
    public static final TagKey<net.minecraft.world.level.biome.Biome> SPAWNS_WHITE_RABBITS = named("spawns_white_rabbits");
    public static final TagKey<net.minecraft.world.level.biome.Biome> REDUCED_WATER_AMBIENT_SPAWNS = named("reduce_water_ambient_spawns");
    public static final TagKey<net.minecraft.world.level.biome.Biome> ALLOWS_TROPICAL_FISH_SPAWNS_AT_ANY_HEIGHT = named("allows_tropical_fish_spawns_at_any_height");
    public static final TagKey<net.minecraft.world.level.biome.Biome> POLAR_BEARS_SPAWN_ON_ALTERNATE_BLOCKS = named("polar_bears_spawn_on_alternate_blocks");
    public static final TagKey<net.minecraft.world.level.biome.Biome> MORE_FREQUENT_DROWNED_SPAWNS = named("more_frequent_drowned_spawns");
    public static final TagKey<net.minecraft.world.level.biome.Biome> ALLOWS_SURFACE_SLIME_SPAWNS = named("allows_surface_slime_spawns");
    public static final TagKey<net.minecraft.world.level.biome.Biome> SPAWNS_SNOW_FOXES = named("spawns_snow_foxes");

    private static TagKey<net.minecraft.world.level.biome.Biome> named(String id) {
        return TagKey.create(Registries.BIOME, ResourceLocation.withDefaultNamespace(id));
    }
}
