package net.minecraft.world.level.block;

import java.util.HashMap;
import java.util.Map;

/** Not the game's: of which of the game's classes each of its own blocks is, for a mod that tests it or takes it for one. */
public final class HorizonBlockKinds {
    private HorizonBlockKinds() {}

    /** Each class, then its own by their ids, with what they are made of (observed: essais' explore KindsOf, tools/kinds_of.py). */
    private static final String SAID =
            "AirBlock air void_air cave_air;" +
            "GrassBlock grass_block;" +
            "SnowyDirtBlock podzol;" +
            "SaplingBlock oak_sapling spruce_sapling birch_sapling jungle_sapling acacia_sapling cherry_sapling dark_oak_sapling;" +
            "MangrovePropaguleBlock mangrove_propagule;" +
            "LiquidBlock water=water lava=lava;" +
            "ColoredFallingBlock sand red_sand gravel;" +
            "BrushableBlock suspicious_sand=sand suspicious_gravel=gravel;" +
            "DropExperienceBlock gold_ore deepslate_gold_ore iron_ore deepslate_iron_ore coal_ore deepslate_coal_ore nether_gold_ore lapis_ore deepslate_lapis_ore diamond_ore deepslate_diamond_ore emerald_ore " +
            "deepslate_emerald_ore nether_quartz_ore copper_ore deepslate_copper_ore;" +
            "RotatedPillarBlock oak_log spruce_log birch_log jungle_log acacia_log cherry_log dark_oak_log mangrove_log muddy_mangrove_roots bamboo_block stripped_spruce_log stripped_birch_log stripped_jungle_log " +
            "stripped_acacia_log stripped_cherry_log stripped_dark_oak_log stripped_oak_log stripped_mangrove_log stripped_bamboo_block oak_wood spruce_wood birch_wood jungle_wood acacia_wood cherry_wood " +
            "dark_oak_wood mangrove_wood stripped_oak_wood stripped_spruce_wood stripped_birch_wood stripped_jungle_wood stripped_acacia_wood stripped_cherry_wood stripped_dark_oak_wood stripped_mangrove_wood " +
            "basalt polished_basalt quartz_pillar purpur_pillar bone_block warped_stem stripped_warped_stem warped_hyphae stripped_warped_hyphae crimson_stem stripped_crimson_stem crimson_hyphae " +
            "stripped_crimson_hyphae deepslate ochre_froglight verdant_froglight pearlescent_froglight;" +
            "MangroveRootsBlock mangrove_roots;" +
            "LeavesBlock oak_leaves spruce_leaves birch_leaves jungle_leaves acacia_leaves dark_oak_leaves azalea_leaves flowering_azalea_leaves;" +
            "CherryLeavesBlock cherry_leaves;" +
            "MangroveLeavesBlock mangrove_leaves;" +
            "SpongeBlock sponge;" +
            "WetSpongeBlock wet_sponge;" +
            "TransparentBlock glass;" +
            "DispenserBlock dispenser;" +
            "NoteBlock note_block;" +
            "BedBlock white_bed=WHITE orange_bed=ORANGE magenta_bed=MAGENTA light_blue_bed=LIGHT_BLUE yellow_bed=YELLOW lime_bed=LIME pink_bed=PINK gray_bed=GRAY light_gray_bed=LIGHT_GRAY cyan_bed=CYAN " +
            "purple_bed=PURPLE blue_bed=BLUE brown_bed=BROWN green_bed=GREEN red_bed=RED black_bed=BLACK;" +
            "PoweredRailBlock powered_rail activator_rail;" +
            "DetectorRailBlock detector_rail;" +
            "PistonBaseBlock sticky_piston piston;" +
            "WebBlock cobweb;" +
            "TallGrassBlock short_grass fern;" +
            "DeadBushBlock dead_bush;" +
            "SeagrassBlock seagrass;" +
            "TallSeagrassBlock tall_seagrass;" +
            "PistonHeadBlock piston_head;" +
            "MovingPistonBlock moving_piston;" +
            "FlowerBlock dandelion torchflower poppy blue_orchid allium azure_bluet red_tulip orange_tulip white_tulip pink_tulip oxeye_daisy cornflower lily_of_the_valley;" +
            "WitherRoseBlock wither_rose;" +
            "MushroomBlock brown_mushroom red_mushroom;" +
            "TntBlock tnt;" +
            "ChiseledBookShelfBlock chiseled_bookshelf;" +
            "TorchBlock torch soul_torch;" +
            "WallTorchBlock wall_torch soul_wall_torch;" +
            "FireBlock fire;" +
            "SoulFireBlock soul_fire;" +
            "SpawnerBlock spawner;" +
            "StairBlock oak_stairs cobblestone_stairs brick_stairs stone_brick_stairs mud_brick_stairs nether_brick_stairs sandstone_stairs spruce_stairs birch_stairs jungle_stairs quartz_stairs acacia_stairs " +
            "cherry_stairs dark_oak_stairs mangrove_stairs bamboo_stairs bamboo_mosaic_stairs prismarine_stairs prismarine_brick_stairs dark_prismarine_stairs red_sandstone_stairs purpur_stairs " +
            "polished_granite_stairs smooth_red_sandstone_stairs mossy_stone_brick_stairs polished_diorite_stairs mossy_cobblestone_stairs end_stone_brick_stairs stone_stairs smooth_sandstone_stairs " +
            "smooth_quartz_stairs granite_stairs andesite_stairs red_nether_brick_stairs polished_andesite_stairs diorite_stairs crimson_stairs warped_stairs blackstone_stairs polished_blackstone_brick_stairs " +
            "polished_blackstone_stairs tuff_stairs polished_tuff_stairs tuff_brick_stairs waxed_oxidized_cut_copper_stairs waxed_weathered_cut_copper_stairs waxed_exposed_cut_copper_stairs " +
            "waxed_cut_copper_stairs cobbled_deepslate_stairs polished_deepslate_stairs deepslate_tile_stairs deepslate_brick_stairs;" +
            "ChestBlock chest;" +
            "RedStoneWireBlock redstone_wire;" +
            "CraftingTableBlock crafting_table;" +
            "CropBlock wheat;" +
            "FarmBlock farmland;" +
            "FurnaceBlock furnace;" +
            "StandingSignBlock oak_sign=oak spruce_sign=spruce birch_sign=birch acacia_sign=acacia cherry_sign=cherry jungle_sign=jungle dark_oak_sign=dark_oak mangrove_sign=mangrove bamboo_sign=bamboo " +
            "crimson_sign=crimson warped_sign=warped;" +
            "DoorBlock oak_door=oak iron_door=iron spruce_door=spruce birch_door=birch jungle_door=jungle acacia_door=acacia cherry_door=cherry dark_oak_door=dark_oak mangrove_door=mangrove bamboo_door=bamboo " +
            "crimson_door=crimson warped_door=warped waxed_copper_door=copper waxed_exposed_copper_door=copper waxed_oxidized_copper_door=copper waxed_weathered_copper_door=copper;" +
            "LadderBlock ladder;" +
            "RailBlock rail;" +
            "WallSignBlock oak_wall_sign=oak spruce_wall_sign=spruce birch_wall_sign=birch acacia_wall_sign=acacia cherry_wall_sign=cherry jungle_wall_sign=jungle dark_oak_wall_sign=dark_oak " +
            "mangrove_wall_sign=mangrove bamboo_wall_sign=bamboo crimson_wall_sign=crimson warped_wall_sign=warped;" +
            "CeilingHangingSignBlock oak_hanging_sign=oak spruce_hanging_sign=spruce birch_hanging_sign=birch acacia_hanging_sign=acacia cherry_hanging_sign=cherry jungle_hanging_sign=jungle " +
            "dark_oak_hanging_sign=dark_oak crimson_hanging_sign=crimson warped_hanging_sign=warped mangrove_hanging_sign=mangrove bamboo_hanging_sign=bamboo;" +
            "WallHangingSignBlock oak_wall_hanging_sign=oak spruce_wall_hanging_sign=spruce birch_wall_hanging_sign=birch acacia_wall_hanging_sign=acacia cherry_wall_hanging_sign=cherry " +
            "jungle_wall_hanging_sign=jungle dark_oak_wall_hanging_sign=dark_oak mangrove_wall_hanging_sign=mangrove crimson_wall_hanging_sign=crimson warped_wall_hanging_sign=warped " +
            "bamboo_wall_hanging_sign=bamboo;" +
            "LeverBlock lever;" +
            "PressurePlateBlock stone_pressure_plate oak_pressure_plate spruce_pressure_plate birch_pressure_plate jungle_pressure_plate acacia_pressure_plate cherry_pressure_plate dark_oak_pressure_plate " +
            "mangrove_pressure_plate bamboo_pressure_plate crimson_pressure_plate warped_pressure_plate polished_blackstone_pressure_plate;" +
            "RedStoneOreBlock redstone_ore deepslate_redstone_ore;" +
            "RedstoneTorchBlock redstone_torch;" +
            "RedstoneWallTorchBlock redstone_wall_torch;" +
            "ButtonBlock stone_button oak_button spruce_button birch_button jungle_button acacia_button cherry_button dark_oak_button mangrove_button bamboo_button crimson_button warped_button " +
            "polished_blackstone_button;" +
            "SnowLayerBlock snow;" +
            "IceBlock ice;" +
            "CactusBlock cactus;" +
            "SugarCaneBlock sugar_cane;" +
            "JukeboxBlock jukebox;" +
            "FenceBlock oak_fence nether_brick_fence spruce_fence birch_fence jungle_fence acacia_fence cherry_fence dark_oak_fence mangrove_fence bamboo_fence crimson_fence warped_fence;" +
            "NetherrackBlock netherrack;" +
            "SoulSandBlock soul_sand;" +
            "NetherPortalBlock nether_portal;" +
            "EquipableCarvedPumpkinBlock carved_pumpkin;" +
            "CarvedPumpkinBlock jack_o_lantern;" +
            "CakeBlock cake;" +
            "RepeaterBlock repeater;" +
            "StainedGlassBlock white_stained_glass=WHITE orange_stained_glass=ORANGE magenta_stained_glass=MAGENTA light_blue_stained_glass=LIGHT_BLUE yellow_stained_glass=YELLOW lime_stained_glass=LIME " +
            "pink_stained_glass=PINK gray_stained_glass=GRAY light_gray_stained_glass=LIGHT_GRAY cyan_stained_glass=CYAN purple_stained_glass=PURPLE blue_stained_glass=BLUE brown_stained_glass=BROWN " +
            "green_stained_glass=GREEN red_stained_glass=RED black_stained_glass=BLACK;" +
            "TrapDoorBlock oak_trapdoor=oak spruce_trapdoor=spruce birch_trapdoor=birch jungle_trapdoor=jungle acacia_trapdoor=acacia cherry_trapdoor=cherry dark_oak_trapdoor=dark_oak mangrove_trapdoor=mangrove " +
            "bamboo_trapdoor=bamboo iron_trapdoor=iron crimson_trapdoor=crimson warped_trapdoor=warped waxed_copper_trapdoor=copper waxed_exposed_copper_trapdoor=copper waxed_oxidized_copper_trapdoor=copper " +
            "waxed_weathered_copper_trapdoor=copper;" +
            "InfestedBlock infested_stone=stone infested_cobblestone=cobblestone infested_stone_bricks=stone_bricks infested_mossy_stone_bricks=mossy_stone_bricks " +
            "infested_cracked_stone_bricks=cracked_stone_bricks infested_chiseled_stone_bricks=chiseled_stone_bricks;" +
            "HugeMushroomBlock brown_mushroom_block red_mushroom_block mushroom_stem;" +
            "IronBarsBlock iron_bars glass_pane;" +
            "ChainBlock chain;" +
            "PumpkinBlock pumpkin;" +
            "AttachedStemBlock attached_pumpkin_stem attached_melon_stem;" +
            "StemBlock pumpkin_stem melon_stem;" +
            "VineBlock vine;" +
            "GlowLichenBlock glow_lichen;" +
            "FenceGateBlock oak_fence_gate spruce_fence_gate birch_fence_gate jungle_fence_gate acacia_fence_gate cherry_fence_gate dark_oak_fence_gate mangrove_fence_gate bamboo_fence_gate crimson_fence_gate " +
            "warped_fence_gate;" +
            "MyceliumBlock mycelium;" +
            "WaterlilyBlock lily_pad;" +
            "NetherWartBlock nether_wart;" +
            "EnchantingTableBlock enchanting_table;" +
            "BrewingStandBlock brewing_stand;" +
            "CauldronBlock cauldron;" +
            "LayeredCauldronBlock water_cauldron powder_snow_cauldron;" +
            "LavaCauldronBlock lava_cauldron;" +
            "EndPortalBlock end_portal;" +
            "EndPortalFrameBlock end_portal_frame;" +
            "DragonEggBlock dragon_egg;" +
            "RedstoneLampBlock redstone_lamp;" +
            "CocoaBlock cocoa;" +
            "EnderChestBlock ender_chest;" +
            "TripWireHookBlock tripwire_hook;" +
            "TripWireBlock tripwire;" +
            "CommandBlock command_block repeating_command_block chain_command_block;" +
            "BeaconBlock beacon;" +
            "WallBlock cobblestone_wall mossy_cobblestone_wall brick_wall prismarine_wall red_sandstone_wall mossy_stone_brick_wall granite_wall stone_brick_wall mud_brick_wall nether_brick_wall andesite_wall " +
            "red_nether_brick_wall sandstone_wall end_stone_brick_wall diorite_wall blackstone_wall polished_blackstone_brick_wall polished_blackstone_wall tuff_wall polished_tuff_wall tuff_brick_wall " +
            "cobbled_deepslate_wall polished_deepslate_wall deepslate_tile_wall deepslate_brick_wall;" +
            "FlowerPotBlock flower_pot=air potted_torchflower=torchflower potted_oak_sapling=oak_sapling potted_spruce_sapling=spruce_sapling potted_birch_sapling=birch_sapling " +
            "potted_jungle_sapling=jungle_sapling potted_acacia_sapling=acacia_sapling potted_cherry_sapling=cherry_sapling potted_dark_oak_sapling=dark_oak_sapling potted_mangrove_propagule=mangrove_propagule " +
            "potted_fern=fern potted_dandelion=dandelion potted_poppy=poppy potted_blue_orchid=blue_orchid potted_allium=allium potted_azure_bluet=azure_bluet potted_red_tulip=red_tulip " +
            "potted_orange_tulip=orange_tulip potted_white_tulip=white_tulip potted_pink_tulip=pink_tulip potted_oxeye_daisy=oxeye_daisy potted_cornflower=cornflower potted_lily_of_the_valley=lily_of_the_valley " +
            "potted_wither_rose=wither_rose potted_red_mushroom=red_mushroom potted_brown_mushroom=brown_mushroom potted_dead_bush=dead_bush potted_cactus=cactus potted_bamboo=bamboo " +
            "potted_crimson_fungus=crimson_fungus potted_warped_fungus=warped_fungus potted_crimson_roots=crimson_roots potted_warped_roots=warped_roots potted_azalea_bush=azalea " +
            "potted_flowering_azalea_bush=flowering_azalea;" +
            "CarrotBlock carrots;" +
            "PotatoBlock potatoes;" +
            "SkullBlock skeleton_skull=SKELETON zombie_head=ZOMBIE creeper_head=CREEPER dragon_head=DRAGON piglin_head=PIGLIN;" +
            "WallSkullBlock skeleton_wall_skull=SKELETON zombie_wall_head=ZOMBIE creeper_wall_head=CREEPER dragon_wall_head=DRAGON;" +
            "WitherSkullBlock wither_skeleton_skull;" +
            "WitherWallSkullBlock wither_skeleton_wall_skull;" +
            "PlayerHeadBlock player_head;" +
            "PlayerWallHeadBlock player_wall_head;" +
            "PiglinWallSkullBlock piglin_wall_head;" +
            "AnvilBlock anvil chipped_anvil damaged_anvil;" +
            "TrappedChestBlock trapped_chest;" +
            "WeightedPressurePlateBlock light_weighted_pressure_plate heavy_weighted_pressure_plate;" +
            "ComparatorBlock comparator;" +
            "DaylightDetectorBlock daylight_detector;" +
            "PoweredBlock redstone_block;" +
            "HopperBlock hopper;" +
            "DropperBlock dropper;" +
            "StainedGlassPaneBlock white_stained_glass_pane=WHITE orange_stained_glass_pane=ORANGE magenta_stained_glass_pane=MAGENTA light_blue_stained_glass_pane=LIGHT_BLUE yellow_stained_glass_pane=YELLOW " +
            "lime_stained_glass_pane=LIME pink_stained_glass_pane=PINK gray_stained_glass_pane=GRAY light_gray_stained_glass_pane=LIGHT_GRAY cyan_stained_glass_pane=CYAN purple_stained_glass_pane=PURPLE " +
            "blue_stained_glass_pane=BLUE brown_stained_glass_pane=BROWN green_stained_glass_pane=GREEN red_stained_glass_pane=RED black_stained_glass_pane=BLACK;" +
            "SlimeBlock slime_block;" +
            "BarrierBlock barrier;" +
            "LightBlock light;" +
            "SlabBlock prismarine_slab prismarine_brick_slab dark_prismarine_slab oak_slab spruce_slab birch_slab jungle_slab acacia_slab cherry_slab dark_oak_slab mangrove_slab bamboo_slab bamboo_mosaic_slab " +
            "stone_slab smooth_stone_slab sandstone_slab cut_sandstone_slab petrified_oak_slab cobblestone_slab brick_slab stone_brick_slab mud_brick_slab nether_brick_slab quartz_slab red_sandstone_slab " +
            "cut_red_sandstone_slab purpur_slab polished_granite_slab smooth_red_sandstone_slab mossy_stone_brick_slab polished_diorite_slab mossy_cobblestone_slab end_stone_brick_slab smooth_sandstone_slab " +
            "smooth_quartz_slab granite_slab andesite_slab red_nether_brick_slab polished_andesite_slab diorite_slab crimson_slab warped_slab blackstone_slab polished_blackstone_brick_slab " +
            "polished_blackstone_slab tuff_slab polished_tuff_slab tuff_brick_slab waxed_oxidized_cut_copper_slab waxed_weathered_cut_copper_slab waxed_exposed_cut_copper_slab waxed_cut_copper_slab " +
            "cobbled_deepslate_slab polished_deepslate_slab deepslate_tile_slab deepslate_brick_slab;" +
            "HayBlock hay_block;" +
            "WoolCarpetBlock white_carpet=WHITE orange_carpet=ORANGE magenta_carpet=MAGENTA light_blue_carpet=LIGHT_BLUE yellow_carpet=YELLOW lime_carpet=LIME pink_carpet=PINK gray_carpet=GRAY " +
            "light_gray_carpet=LIGHT_GRAY cyan_carpet=CYAN purple_carpet=PURPLE blue_carpet=BLUE brown_carpet=BROWN green_carpet=GREEN red_carpet=RED black_carpet=BLACK;" +
            "TallFlowerBlock sunflower lilac rose_bush peony;" +
            "DoublePlantBlock tall_grass large_fern pitcher_plant;" +
            "BannerBlock white_banner=WHITE orange_banner=ORANGE magenta_banner=MAGENTA light_blue_banner=LIGHT_BLUE yellow_banner=YELLOW lime_banner=LIME pink_banner=PINK gray_banner=GRAY " +
            "light_gray_banner=LIGHT_GRAY cyan_banner=CYAN purple_banner=PURPLE blue_banner=BLUE brown_banner=BROWN green_banner=GREEN red_banner=RED black_banner=BLACK;" +
            "WallBannerBlock white_wall_banner=WHITE orange_wall_banner=ORANGE magenta_wall_banner=MAGENTA light_blue_wall_banner=LIGHT_BLUE yellow_wall_banner=YELLOW lime_wall_banner=LIME pink_wall_banner=PINK " +
            "gray_wall_banner=GRAY light_gray_wall_banner=LIGHT_GRAY cyan_wall_banner=CYAN purple_wall_banner=PURPLE blue_wall_banner=BLUE brown_wall_banner=BROWN green_wall_banner=GREEN red_wall_banner=RED " +
            "black_wall_banner=BLACK;" +
            "EndRodBlock end_rod;" +
            "ChorusPlantBlock chorus_plant;" +
            "ChorusFlowerBlock chorus_flower;" +
            "TorchflowerCropBlock torchflower_crop;" +
            "PitcherCropBlock pitcher_crop;" +
            "BeetrootBlock beetroots;" +
            "DirtPathBlock dirt_path;" +
            "EndGatewayBlock end_gateway;" +
            "FrostedIceBlock frosted_ice;" +
            "MagmaBlock magma_block;" +
            "StructureVoidBlock structure_void;" +
            "ObserverBlock observer;" +
            "ShulkerBoxBlock shulker_box=null white_shulker_box=WHITE orange_shulker_box=ORANGE magenta_shulker_box=MAGENTA light_blue_shulker_box=LIGHT_BLUE yellow_shulker_box=YELLOW lime_shulker_box=LIME " +
            "pink_shulker_box=PINK gray_shulker_box=GRAY light_gray_shulker_box=LIGHT_GRAY cyan_shulker_box=CYAN purple_shulker_box=PURPLE blue_shulker_box=BLUE brown_shulker_box=BROWN green_shulker_box=GREEN " +
            "red_shulker_box=RED black_shulker_box=BLACK;" +
            "GlazedTerracottaBlock white_glazed_terracotta orange_glazed_terracotta magenta_glazed_terracotta light_blue_glazed_terracotta yellow_glazed_terracotta lime_glazed_terracotta pink_glazed_terracotta " +
            "gray_glazed_terracotta light_gray_glazed_terracotta cyan_glazed_terracotta purple_glazed_terracotta blue_glazed_terracotta brown_glazed_terracotta green_glazed_terracotta red_glazed_terracotta " +
            "black_glazed_terracotta;" +
            "ConcretePowderBlock white_concrete_powder orange_concrete_powder magenta_concrete_powder light_blue_concrete_powder yellow_concrete_powder lime_concrete_powder pink_concrete_powder " +
            "gray_concrete_powder light_gray_concrete_powder cyan_concrete_powder purple_concrete_powder blue_concrete_powder brown_concrete_powder green_concrete_powder red_concrete_powder black_concrete_powder;" +
            "KelpBlock kelp;" +
            "KelpPlantBlock kelp_plant;" +
            "TurtleEggBlock turtle_egg;" +
            "SnifferEggBlock sniffer_egg;" +
            "CoralBlock tube_coral_block brain_coral_block bubble_coral_block fire_coral_block horn_coral_block;" +
            "BaseCoralPlantBlock dead_tube_coral dead_brain_coral dead_bubble_coral dead_fire_coral dead_horn_coral;" +
            "CoralPlantBlock tube_coral brain_coral bubble_coral fire_coral horn_coral;" +
            "BaseCoralFanBlock dead_tube_coral_fan dead_brain_coral_fan dead_bubble_coral_fan dead_fire_coral_fan dead_horn_coral_fan;" +
            "CoralFanBlock tube_coral_fan brain_coral_fan bubble_coral_fan fire_coral_fan horn_coral_fan;" +
            "BaseCoralWallFanBlock dead_tube_coral_wall_fan dead_brain_coral_wall_fan dead_bubble_coral_wall_fan dead_fire_coral_wall_fan dead_horn_coral_wall_fan;" +
            "CoralWallFanBlock tube_coral_wall_fan brain_coral_wall_fan bubble_coral_wall_fan fire_coral_wall_fan horn_coral_wall_fan;" +
            "SeaPickleBlock sea_pickle;" +
            "HalfTransparentBlock blue_ice;" +
            "ConduitBlock conduit;" +
            "BambooSaplingBlock bamboo_sapling;" +
            "BambooStalkBlock bamboo;" +
            "BubbleColumnBlock bubble_column;" +
            "ScaffoldingBlock scaffolding;" +
            "LoomBlock loom;" +
            "BarrelBlock barrel;" +
            "SmokerBlock smoker;" +
            "BlastFurnaceBlock blast_furnace;" +
            "CartographyTableBlock cartography_table;" +
            "FletchingTableBlock fletching_table;" +
            "GrindstoneBlock grindstone;" +
            "LecternBlock lectern;" +
            "SmithingTableBlock smithing_table;" +
            "StonecutterBlock stonecutter;" +
            "BellBlock bell;" +
            "LanternBlock lantern soul_lantern;" +
            "CampfireBlock campfire soul_campfire;" +
            "SweetBerryBushBlock sweet_berry_bush;" +
            "NyliumBlock warped_nylium crimson_nylium;" +
            "FungusBlock warped_fungus crimson_fungus;" +
            "RootsBlock warped_roots crimson_roots;" +
            "NetherSproutsBlock nether_sprouts;" +
            "WeepingVinesBlock weeping_vines;" +
            "WeepingVinesPlantBlock weeping_vines_plant;" +
            "TwistingVinesBlock twisting_vines;" +
            "TwistingVinesPlantBlock twisting_vines_plant;" +
            "StructureBlock structure_block;" +
            "JigsawBlock jigsaw;" +
            "ComposterBlock composter;" +
            "TargetBlock target;" +
            "BeehiveBlock bee_nest beehive;" +
            "HoneyBlock honey_block;" +
            "CryingObsidianBlock crying_obsidian;" +
            "RespawnAnchorBlock respawn_anchor;" +
            "CandleBlock candle white_candle orange_candle magenta_candle light_blue_candle yellow_candle lime_candle pink_candle gray_candle light_gray_candle cyan_candle purple_candle blue_candle brown_candle " +
            "green_candle red_candle black_candle;" +
            "CandleCakeBlock candle_cake white_candle_cake orange_candle_cake magenta_candle_cake light_blue_candle_cake yellow_candle_cake lime_candle_cake pink_candle_cake gray_candle_cake " +
            "light_gray_candle_cake cyan_candle_cake purple_candle_cake blue_candle_cake brown_candle_cake green_candle_cake red_candle_cake black_candle_cake;" +
            "AmethystBlock amethyst_block;" +
            "BuddingAmethystBlock budding_amethyst;" +
            "AmethystClusterBlock amethyst_cluster large_amethyst_bud medium_amethyst_bud small_amethyst_bud;" +
            "TintedGlassBlock tinted_glass;" +
            "PowderSnowBlock powder_snow;" +
            "SculkSensorBlock sculk_sensor;" +
            "CalibratedSculkSensorBlock calibrated_sculk_sensor;" +
            "SculkBlock sculk;" +
            "SculkVeinBlock sculk_vein;" +
            "SculkCatalystBlock sculk_catalyst;" +
            "SculkShriekerBlock sculk_shrieker;" +
            "WeatheringCopperFullBlock copper_block=UNAFFECTED exposed_copper=EXPOSED weathered_copper=WEATHERED oxidized_copper=OXIDIZED oxidized_cut_copper=OXIDIZED weathered_cut_copper=WEATHERED " +
            "exposed_cut_copper=EXPOSED cut_copper=UNAFFECTED oxidized_chiseled_copper=OXIDIZED weathered_chiseled_copper=WEATHERED exposed_chiseled_copper=EXPOSED chiseled_copper=UNAFFECTED;" +
            "WeatheringCopperStairBlock oxidized_cut_copper_stairs=OXIDIZED weathered_cut_copper_stairs=WEATHERED exposed_cut_copper_stairs=EXPOSED cut_copper_stairs=UNAFFECTED;" +
            "WeatheringCopperSlabBlock oxidized_cut_copper_slab=OXIDIZED weathered_cut_copper_slab=WEATHERED exposed_cut_copper_slab=EXPOSED cut_copper_slab=UNAFFECTED;" +
            "WeatheringCopperDoorBlock copper_door=copper,UNAFFECTED exposed_copper_door=copper,EXPOSED oxidized_copper_door=copper,OXIDIZED weathered_copper_door=copper,WEATHERED;" +
            "WeatheringCopperTrapDoorBlock copper_trapdoor=copper,UNAFFECTED exposed_copper_trapdoor=copper,EXPOSED oxidized_copper_trapdoor=copper,OXIDIZED weathered_copper_trapdoor=copper,WEATHERED;" +
            "WeatheringCopperGrateBlock copper_grate=UNAFFECTED exposed_copper_grate=EXPOSED weathered_copper_grate=WEATHERED oxidized_copper_grate=OXIDIZED;" +
            "WaterloggedTransparentBlock waxed_copper_grate waxed_exposed_copper_grate waxed_weathered_copper_grate waxed_oxidized_copper_grate;" +
            "WeatheringCopperBulbBlock copper_bulb=UNAFFECTED exposed_copper_bulb=EXPOSED weathered_copper_bulb=WEATHERED oxidized_copper_bulb=OXIDIZED;" +
            "CopperBulbBlock waxed_copper_bulb waxed_exposed_copper_bulb waxed_weathered_copper_bulb waxed_oxidized_copper_bulb;" +
            "LightningRodBlock lightning_rod;" +
            "PointedDripstoneBlock pointed_dripstone;" +
            "CaveVinesBlock cave_vines;" +
            "CaveVinesPlantBlock cave_vines_plant;" +
            "SporeBlossomBlock spore_blossom;" +
            "AzaleaBlock azalea flowering_azalea;" +
            "CarpetBlock moss_carpet;" +
            "PinkPetalsBlock pink_petals;" +
            "MossBlock moss_block;" +
            "BigDripleafBlock big_dripleaf;" +
            "BigDripleafStemBlock big_dripleaf_stem;" +
            "SmallDripleafBlock small_dripleaf;" +
            "HangingRootsBlock hanging_roots;" +
            "RootedDirtBlock rooted_dirt;" +
            "MudBlock mud;" +
            "InfestedRotatedPillarBlock infested_deepslate=deepslate;" +
            "FrogspawnBlock frogspawn;" +
            "DecoratedPotBlock decorated_pot;" +
            "CrafterBlock crafter;" +
            "TrialSpawnerBlock trial_spawner;" +
            "VaultBlock vault;" +
            "HeavyCoreBlock heavy_core;";
    private static final Map<String, String> KINDS = new HashMap<>();

    static {
        for (String line : SAID.split(";")) {
            String[] w = line.split(" ");
            for (int i = 1; i < w.length; i++) {
                int at = w[i].indexOf('=');
                KINDS.put("minecraft:" + (at < 0 ? w[i] : w[i].substring(0, at)), at < 0 ? w[0] : w[0] + "=" + w[i].substring(at + 1));
            }
        }
    }

    /** The game's of an id, of its own class; null when it is a plain one, or of a class nothing of the mod's tells from another (Library.kinds). */
    public static Block make(String id) {
        String said = KINDS.get(id);
        if (said == null) return null;
        int at = said.indexOf('=');
        String given = at < 0 ? "" : said.substring(at + 1);
        return switch (at < 0 ? said : said.substring(0, at)) {
            case "AirBlock" -> kindAirBlock();
            case "GrassBlock" -> kindGrassBlock();
            case "SnowyDirtBlock" -> kindSnowyDirtBlock();
            case "SaplingBlock" -> kindSaplingBlock();
            case "MangrovePropaguleBlock" -> kindMangrovePropaguleBlock();
            case "LiquidBlock" -> kindLiquidBlock(given);
            case "ColoredFallingBlock" -> kindColoredFallingBlock();
            case "BrushableBlock" -> kindBrushableBlock(given);
            case "DropExperienceBlock" -> kindDropExperienceBlock();
            case "RotatedPillarBlock" -> kindRotatedPillarBlock();
            case "MangroveRootsBlock" -> kindMangroveRootsBlock();
            case "LeavesBlock" -> kindLeavesBlock();
            case "CherryLeavesBlock" -> kindCherryLeavesBlock();
            case "MangroveLeavesBlock" -> kindMangroveLeavesBlock();
            case "SpongeBlock" -> kindSpongeBlock();
            case "WetSpongeBlock" -> kindWetSpongeBlock();
            case "TransparentBlock" -> kindTransparentBlock();
            case "DispenserBlock" -> kindDispenserBlock();
            case "NoteBlock" -> kindNoteBlock();
            case "BedBlock" -> kindBedBlock(given);
            case "PoweredRailBlock" -> kindPoweredRailBlock();
            case "DetectorRailBlock" -> kindDetectorRailBlock();
            case "PistonBaseBlock" -> kindPistonBaseBlock();
            case "WebBlock" -> kindWebBlock();
            case "TallGrassBlock" -> kindTallGrassBlock();
            case "DeadBushBlock" -> kindDeadBushBlock();
            case "SeagrassBlock" -> kindSeagrassBlock();
            case "TallSeagrassBlock" -> kindTallSeagrassBlock();
            case "PistonHeadBlock" -> kindPistonHeadBlock();
            case "MovingPistonBlock" -> kindMovingPistonBlock();
            case "FlowerBlock" -> kindFlowerBlock();
            case "WitherRoseBlock" -> kindWitherRoseBlock();
            case "MushroomBlock" -> kindMushroomBlock();
            case "TntBlock" -> kindTntBlock();
            case "ChiseledBookShelfBlock" -> kindChiseledBookShelfBlock();
            case "TorchBlock" -> kindTorchBlock();
            case "WallTorchBlock" -> kindWallTorchBlock();
            case "FireBlock" -> kindFireBlock();
            case "SoulFireBlock" -> kindSoulFireBlock();
            case "SpawnerBlock" -> kindSpawnerBlock();
            case "StairBlock" -> kindStairBlock();
            case "ChestBlock" -> kindChestBlock();
            case "RedStoneWireBlock" -> kindRedStoneWireBlock();
            case "CraftingTableBlock" -> kindCraftingTableBlock();
            case "CropBlock" -> kindCropBlock();
            case "FarmBlock" -> kindFarmBlock();
            case "FurnaceBlock" -> kindFurnaceBlock();
            case "StandingSignBlock" -> kindStandingSignBlock(given);
            case "DoorBlock" -> kindDoorBlock(given);
            case "LadderBlock" -> kindLadderBlock();
            case "RailBlock" -> kindRailBlock();
            case "WallSignBlock" -> kindWallSignBlock(given);
            case "CeilingHangingSignBlock" -> kindCeilingHangingSignBlock(given);
            case "WallHangingSignBlock" -> kindWallHangingSignBlock(given);
            case "LeverBlock" -> kindLeverBlock();
            case "PressurePlateBlock" -> kindPressurePlateBlock();
            case "RedStoneOreBlock" -> kindRedStoneOreBlock();
            case "RedstoneTorchBlock" -> kindRedstoneTorchBlock();
            case "RedstoneWallTorchBlock" -> kindRedstoneWallTorchBlock();
            case "ButtonBlock" -> kindButtonBlock();
            case "SnowLayerBlock" -> kindSnowLayerBlock();
            case "IceBlock" -> kindIceBlock();
            case "CactusBlock" -> kindCactusBlock();
            case "SugarCaneBlock" -> kindSugarCaneBlock();
            case "JukeboxBlock" -> kindJukeboxBlock();
            case "FenceBlock" -> kindFenceBlock();
            case "NetherrackBlock" -> kindNetherrackBlock();
            case "SoulSandBlock" -> kindSoulSandBlock();
            case "NetherPortalBlock" -> kindNetherPortalBlock();
            case "EquipableCarvedPumpkinBlock" -> kindEquipableCarvedPumpkinBlock();
            case "CarvedPumpkinBlock" -> kindCarvedPumpkinBlock();
            case "CakeBlock" -> kindCakeBlock();
            case "RepeaterBlock" -> kindRepeaterBlock();
            case "StainedGlassBlock" -> kindStainedGlassBlock(given);
            case "TrapDoorBlock" -> kindTrapDoorBlock(given);
            case "InfestedBlock" -> kindInfestedBlock(given);
            case "HugeMushroomBlock" -> kindHugeMushroomBlock();
            case "IronBarsBlock" -> kindIronBarsBlock();
            case "ChainBlock" -> kindChainBlock();
            case "PumpkinBlock" -> kindPumpkinBlock();
            case "AttachedStemBlock" -> kindAttachedStemBlock();
            case "StemBlock" -> kindStemBlock();
            case "VineBlock" -> kindVineBlock();
            case "GlowLichenBlock" -> kindGlowLichenBlock();
            case "FenceGateBlock" -> kindFenceGateBlock();
            case "MyceliumBlock" -> kindMyceliumBlock();
            case "WaterlilyBlock" -> kindWaterlilyBlock();
            case "NetherWartBlock" -> kindNetherWartBlock();
            case "EnchantingTableBlock" -> kindEnchantingTableBlock();
            case "BrewingStandBlock" -> kindBrewingStandBlock();
            case "CauldronBlock" -> kindCauldronBlock();
            case "LayeredCauldronBlock" -> kindLayeredCauldronBlock();
            case "LavaCauldronBlock" -> kindLavaCauldronBlock();
            case "EndPortalBlock" -> kindEndPortalBlock();
            case "EndPortalFrameBlock" -> kindEndPortalFrameBlock();
            case "DragonEggBlock" -> kindDragonEggBlock();
            case "RedstoneLampBlock" -> kindRedstoneLampBlock();
            case "CocoaBlock" -> kindCocoaBlock();
            case "EnderChestBlock" -> kindEnderChestBlock();
            case "TripWireHookBlock" -> kindTripWireHookBlock();
            case "TripWireBlock" -> kindTripWireBlock();
            case "CommandBlock" -> kindCommandBlock();
            case "BeaconBlock" -> kindBeaconBlock();
            case "WallBlock" -> kindWallBlock();
            case "FlowerPotBlock" -> kindFlowerPotBlock(given);
            case "CarrotBlock" -> kindCarrotBlock();
            case "PotatoBlock" -> kindPotatoBlock();
            case "SkullBlock" -> kindSkullBlock(given);
            case "WallSkullBlock" -> kindWallSkullBlock(given);
            case "WitherSkullBlock" -> kindWitherSkullBlock();
            case "WitherWallSkullBlock" -> kindWitherWallSkullBlock();
            case "PlayerHeadBlock" -> kindPlayerHeadBlock();
            case "PlayerWallHeadBlock" -> kindPlayerWallHeadBlock();
            case "PiglinWallSkullBlock" -> kindPiglinWallSkullBlock();
            case "AnvilBlock" -> kindAnvilBlock();
            case "TrappedChestBlock" -> kindTrappedChestBlock();
            case "WeightedPressurePlateBlock" -> kindWeightedPressurePlateBlock();
            case "ComparatorBlock" -> kindComparatorBlock();
            case "DaylightDetectorBlock" -> kindDaylightDetectorBlock();
            case "PoweredBlock" -> kindPoweredBlock();
            case "HopperBlock" -> kindHopperBlock();
            case "DropperBlock" -> kindDropperBlock();
            case "StainedGlassPaneBlock" -> kindStainedGlassPaneBlock(given);
            case "SlimeBlock" -> kindSlimeBlock();
            case "BarrierBlock" -> kindBarrierBlock();
            case "LightBlock" -> kindLightBlock();
            case "SlabBlock" -> kindSlabBlock();
            case "HayBlock" -> kindHayBlock();
            case "WoolCarpetBlock" -> kindWoolCarpetBlock(given);
            case "TallFlowerBlock" -> kindTallFlowerBlock();
            case "DoublePlantBlock" -> kindDoublePlantBlock();
            case "BannerBlock" -> kindBannerBlock(given);
            case "WallBannerBlock" -> kindWallBannerBlock(given);
            case "EndRodBlock" -> kindEndRodBlock();
            case "ChorusPlantBlock" -> kindChorusPlantBlock();
            case "ChorusFlowerBlock" -> kindChorusFlowerBlock();
            case "TorchflowerCropBlock" -> kindTorchflowerCropBlock();
            case "PitcherCropBlock" -> kindPitcherCropBlock();
            case "BeetrootBlock" -> kindBeetrootBlock();
            case "DirtPathBlock" -> kindDirtPathBlock();
            case "EndGatewayBlock" -> kindEndGatewayBlock();
            case "FrostedIceBlock" -> kindFrostedIceBlock();
            case "MagmaBlock" -> kindMagmaBlock();
            case "StructureVoidBlock" -> kindStructureVoidBlock();
            case "ObserverBlock" -> kindObserverBlock();
            case "ShulkerBoxBlock" -> kindShulkerBoxBlock(given);
            case "GlazedTerracottaBlock" -> kindGlazedTerracottaBlock();
            case "ConcretePowderBlock" -> kindConcretePowderBlock();
            case "KelpBlock" -> kindKelpBlock();
            case "KelpPlantBlock" -> kindKelpPlantBlock();
            case "TurtleEggBlock" -> kindTurtleEggBlock();
            case "SnifferEggBlock" -> kindSnifferEggBlock();
            case "CoralBlock" -> kindCoralBlock();
            case "BaseCoralPlantBlock" -> kindBaseCoralPlantBlock();
            case "CoralPlantBlock" -> kindCoralPlantBlock();
            case "BaseCoralFanBlock" -> kindBaseCoralFanBlock();
            case "CoralFanBlock" -> kindCoralFanBlock();
            case "BaseCoralWallFanBlock" -> kindBaseCoralWallFanBlock();
            case "CoralWallFanBlock" -> kindCoralWallFanBlock();
            case "SeaPickleBlock" -> kindSeaPickleBlock();
            case "HalfTransparentBlock" -> kindHalfTransparentBlock();
            case "ConduitBlock" -> kindConduitBlock();
            case "BambooSaplingBlock" -> kindBambooSaplingBlock();
            case "BambooStalkBlock" -> kindBambooStalkBlock();
            case "BubbleColumnBlock" -> kindBubbleColumnBlock();
            case "ScaffoldingBlock" -> kindScaffoldingBlock();
            case "LoomBlock" -> kindLoomBlock();
            case "BarrelBlock" -> kindBarrelBlock();
            case "SmokerBlock" -> kindSmokerBlock();
            case "BlastFurnaceBlock" -> kindBlastFurnaceBlock();
            case "CartographyTableBlock" -> kindCartographyTableBlock();
            case "FletchingTableBlock" -> kindFletchingTableBlock();
            case "GrindstoneBlock" -> kindGrindstoneBlock();
            case "LecternBlock" -> kindLecternBlock();
            case "SmithingTableBlock" -> kindSmithingTableBlock();
            case "StonecutterBlock" -> kindStonecutterBlock();
            case "BellBlock" -> kindBellBlock();
            case "LanternBlock" -> kindLanternBlock();
            case "CampfireBlock" -> kindCampfireBlock();
            case "SweetBerryBushBlock" -> kindSweetBerryBushBlock();
            case "NyliumBlock" -> kindNyliumBlock();
            case "FungusBlock" -> kindFungusBlock();
            case "RootsBlock" -> kindRootsBlock();
            case "NetherSproutsBlock" -> kindNetherSproutsBlock();
            case "WeepingVinesBlock" -> kindWeepingVinesBlock();
            case "WeepingVinesPlantBlock" -> kindWeepingVinesPlantBlock();
            case "TwistingVinesBlock" -> kindTwistingVinesBlock();
            case "TwistingVinesPlantBlock" -> kindTwistingVinesPlantBlock();
            case "StructureBlock" -> kindStructureBlock();
            case "JigsawBlock" -> kindJigsawBlock();
            case "ComposterBlock" -> kindComposterBlock();
            case "TargetBlock" -> kindTargetBlock();
            case "BeehiveBlock" -> kindBeehiveBlock();
            case "HoneyBlock" -> kindHoneyBlock();
            case "CryingObsidianBlock" -> kindCryingObsidianBlock();
            case "RespawnAnchorBlock" -> kindRespawnAnchorBlock();
            case "CandleBlock" -> kindCandleBlock();
            case "CandleCakeBlock" -> kindCandleCakeBlock();
            case "AmethystBlock" -> kindAmethystBlock();
            case "BuddingAmethystBlock" -> kindBuddingAmethystBlock();
            case "AmethystClusterBlock" -> kindAmethystClusterBlock();
            case "TintedGlassBlock" -> kindTintedGlassBlock();
            case "PowderSnowBlock" -> kindPowderSnowBlock();
            case "SculkSensorBlock" -> kindSculkSensorBlock();
            case "CalibratedSculkSensorBlock" -> kindCalibratedSculkSensorBlock();
            case "SculkBlock" -> kindSculkBlock();
            case "SculkVeinBlock" -> kindSculkVeinBlock();
            case "SculkCatalystBlock" -> kindSculkCatalystBlock();
            case "SculkShriekerBlock" -> kindSculkShriekerBlock();
            case "WeatheringCopperFullBlock" -> kindWeatheringCopperFullBlock(given);
            case "WeatheringCopperStairBlock" -> kindWeatheringCopperStairBlock(given);
            case "WeatheringCopperSlabBlock" -> kindWeatheringCopperSlabBlock(given);
            case "WeatheringCopperDoorBlock" -> kindWeatheringCopperDoorBlock(given);
            case "WeatheringCopperTrapDoorBlock" -> kindWeatheringCopperTrapDoorBlock(given);
            case "WeatheringCopperGrateBlock" -> kindWeatheringCopperGrateBlock(given);
            case "WaterloggedTransparentBlock" -> kindWaterloggedTransparentBlock();
            case "WeatheringCopperBulbBlock" -> kindWeatheringCopperBulbBlock(given);
            case "CopperBulbBlock" -> kindCopperBulbBlock();
            case "LightningRodBlock" -> kindLightningRodBlock();
            case "PointedDripstoneBlock" -> kindPointedDripstoneBlock();
            case "CaveVinesBlock" -> kindCaveVinesBlock();
            case "CaveVinesPlantBlock" -> kindCaveVinesPlantBlock();
            case "SporeBlossomBlock" -> kindSporeBlossomBlock();
            case "AzaleaBlock" -> kindAzaleaBlock();
            case "CarpetBlock" -> kindCarpetBlock();
            case "PinkPetalsBlock" -> kindPinkPetalsBlock();
            case "MossBlock" -> kindMossBlock();
            case "BigDripleafBlock" -> kindBigDripleafBlock();
            case "BigDripleafStemBlock" -> kindBigDripleafStemBlock();
            case "SmallDripleafBlock" -> kindSmallDripleafBlock();
            case "HangingRootsBlock" -> kindHangingRootsBlock();
            case "RootedDirtBlock" -> kindRootedDirtBlock();
            case "MudBlock" -> kindMudBlock();
            case "InfestedRotatedPillarBlock" -> kindInfestedRotatedPillarBlock(given);
            case "FrogspawnBlock" -> kindFrogspawnBlock();
            case "DecoratedPotBlock" -> kindDecoratedPotBlock();
            case "CrafterBlock" -> kindCrafterBlock();
            case "TrialSpawnerBlock" -> kindTrialSpawnerBlock();
            case "VaultBlock" -> kindVaultBlock();
            case "HeavyCoreBlock" -> kindHeavyCoreBlock();
            default -> null;
        };
    }

    private static String word(String given, int number) {
        return given.split(",")[number];
    }

    private static net.minecraft.world.item.DyeColor color(String name) {
        for (net.minecraft.world.item.DyeColor color : net.minecraft.world.item.DyeColor.values()) if (color.name().equals(name)) return color;
        // A shulker box without one.
        return null;
    }

    private static net.minecraft.world.level.block.state.properties.BlockSetType set(String name) {
        return net.minecraft.world.level.block.state.properties.BlockSetType.horizonOf(name);
    }

    private static net.minecraft.world.level.block.state.properties.WoodType wood(String name) {
        return net.minecraft.world.level.block.state.properties.WoodType.horizonOf(name);
    }

    private static WeatheringCopper.WeatherState age(String name) {
        for (WeatheringCopper.WeatherState age : WeatheringCopper.WeatherState.values()) if (age.name().equals(name)) return age;
        throw new IllegalArgumentException(name);
    }

    private static SkullBlock.Type skull(String name) {
        for (SkullBlock.Types type : SkullBlock.Types.values()) if (type.name().equals(name)) return type;
        throw new IllegalArgumentException(name);
    }

    private static Block block(String id) {
        return net.neoforged.neoforge.registries.HorizonRegistries.block("minecraft:" + id);
    }

    private static Block kindAirBlock() {
        return new net.minecraft.world.level.block.AirBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindGrassBlock() {
        return new net.minecraft.world.level.block.GrassBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindSnowyDirtBlock() {
        return new net.minecraft.world.level.block.SnowyDirtBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindSaplingBlock() {
        return new net.minecraft.world.level.block.SaplingBlock((net.minecraft.world.level.block.grower.TreeGrower) null, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindMangrovePropaguleBlock() {
        return new net.minecraft.world.level.block.MangrovePropaguleBlock((net.minecraft.world.level.block.grower.TreeGrower) null, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindLiquidBlock(String given) {
        return new net.minecraft.world.level.block.LiquidBlock((net.minecraft.world.level.material.FlowingFluid) net.neoforged.neoforge.registries.HorizonRegistries.fluid("minecraft:" + word(given, 0)), net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindColoredFallingBlock() {
        return new net.minecraft.world.level.block.ColoredFallingBlock((net.minecraft.util.ColorRGBA) null, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindBrushableBlock(String given) {
        return new net.minecraft.world.level.block.BrushableBlock(block(word(given, 0)), (net.minecraft.sounds.SoundEvent) null, (net.minecraft.sounds.SoundEvent) null, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindDropExperienceBlock() {
        return new net.minecraft.world.level.block.DropExperienceBlock((net.minecraft.util.valueproviders.IntProvider) null, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindRotatedPillarBlock() {
        return new net.minecraft.world.level.block.RotatedPillarBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindMangroveRootsBlock() {
        return new net.minecraft.world.level.block.MangroveRootsBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindLeavesBlock() {
        return new net.minecraft.world.level.block.LeavesBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindCherryLeavesBlock() {
        return new net.minecraft.world.level.block.CherryLeavesBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindMangroveLeavesBlock() {
        return new net.minecraft.world.level.block.MangroveLeavesBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindSpongeBlock() {
        return new net.minecraft.world.level.block.SpongeBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindWetSpongeBlock() {
        return new net.minecraft.world.level.block.WetSpongeBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindTransparentBlock() {
        return new net.minecraft.world.level.block.TransparentBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindDispenserBlock() {
        return new net.minecraft.world.level.block.DispenserBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindNoteBlock() {
        return new net.minecraft.world.level.block.NoteBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindBedBlock(String given) {
        return new net.minecraft.world.level.block.BedBlock(color(word(given, 0)), net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindPoweredRailBlock() {
        return new net.minecraft.world.level.block.PoweredRailBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindDetectorRailBlock() {
        return new net.minecraft.world.level.block.DetectorRailBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindPistonBaseBlock() {
        return new net.minecraft.world.level.block.piston.PistonBaseBlock(false, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindWebBlock() {
        return new net.minecraft.world.level.block.WebBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindTallGrassBlock() {
        return new net.minecraft.world.level.block.TallGrassBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindDeadBushBlock() {
        return new net.minecraft.world.level.block.DeadBushBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindSeagrassBlock() {
        return new net.minecraft.world.level.block.SeagrassBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindTallSeagrassBlock() {
        return new net.minecraft.world.level.block.TallSeagrassBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindPistonHeadBlock() {
        return new net.minecraft.world.level.block.piston.PistonHeadBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindMovingPistonBlock() {
        return new net.minecraft.world.level.block.piston.MovingPistonBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindFlowerBlock() {
        return new net.minecraft.world.level.block.FlowerBlock((net.minecraft.world.item.component.SuspiciousStewEffects) null, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindWitherRoseBlock() {
        return new net.minecraft.world.level.block.WitherRoseBlock((net.minecraft.world.item.component.SuspiciousStewEffects) null, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindMushroomBlock() {
        return new net.minecraft.world.level.block.MushroomBlock((net.minecraft.resources.ResourceKey) null, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindTntBlock() {
        return new net.minecraft.world.level.block.TntBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindChiseledBookShelfBlock() {
        return new net.minecraft.world.level.block.ChiseledBookShelfBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindTorchBlock() {
        return new net.minecraft.world.level.block.TorchBlock((net.minecraft.core.particles.SimpleParticleType) null, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindWallTorchBlock() {
        return new net.minecraft.world.level.block.WallTorchBlock((net.minecraft.core.particles.SimpleParticleType) null, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindFireBlock() {
        return new net.minecraft.world.level.block.FireBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindSoulFireBlock() {
        return new net.minecraft.world.level.block.SoulFireBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindSpawnerBlock() {
        return new net.minecraft.world.level.block.SpawnerBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindStairBlock() {
        return new net.minecraft.world.level.block.StairBlock(net.neoforged.neoforge.registries.HorizonRegistries.block("minecraft:air").defaultBlockState(), net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindChestBlock() {
        return new net.minecraft.world.level.block.ChestBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of(), (java.util.function.Supplier) null);
    }

    private static Block kindRedStoneWireBlock() {
        return new net.minecraft.world.level.block.RedStoneWireBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindCraftingTableBlock() {
        return new net.minecraft.world.level.block.CraftingTableBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindCropBlock() {
        return new net.minecraft.world.level.block.CropBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindFarmBlock() {
        return new net.minecraft.world.level.block.FarmBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindFurnaceBlock() {
        return new net.minecraft.world.level.block.FurnaceBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindStandingSignBlock(String given) {
        return new net.minecraft.world.level.block.StandingSignBlock(wood(word(given, 0)), net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindDoorBlock(String given) {
        return new net.minecraft.world.level.block.DoorBlock(set(word(given, 0)), net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindLadderBlock() {
        return new net.minecraft.world.level.block.LadderBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindRailBlock() {
        return new net.minecraft.world.level.block.RailBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindWallSignBlock(String given) {
        return new net.minecraft.world.level.block.WallSignBlock(wood(word(given, 0)), net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindCeilingHangingSignBlock(String given) {
        return new net.minecraft.world.level.block.CeilingHangingSignBlock(wood(word(given, 0)), net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindWallHangingSignBlock(String given) {
        return new net.minecraft.world.level.block.WallHangingSignBlock(wood(word(given, 0)), net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindLeverBlock() {
        return new net.minecraft.world.level.block.LeverBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindPressurePlateBlock() {
        return new net.minecraft.world.level.block.PressurePlateBlock((net.minecraft.world.level.block.state.properties.BlockSetType) null, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindRedStoneOreBlock() {
        return new net.minecraft.world.level.block.RedStoneOreBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindRedstoneTorchBlock() {
        return new net.minecraft.world.level.block.RedstoneTorchBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindRedstoneWallTorchBlock() {
        return new net.minecraft.world.level.block.RedstoneWallTorchBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindButtonBlock() {
        return new net.minecraft.world.level.block.ButtonBlock((net.minecraft.world.level.block.state.properties.BlockSetType) null, 0, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindSnowLayerBlock() {
        return new net.minecraft.world.level.block.SnowLayerBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindIceBlock() {
        return new net.minecraft.world.level.block.IceBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindCactusBlock() {
        return new net.minecraft.world.level.block.CactusBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindSugarCaneBlock() {
        return new net.minecraft.world.level.block.SugarCaneBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindJukeboxBlock() {
        return new net.minecraft.world.level.block.JukeboxBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindFenceBlock() {
        return new net.minecraft.world.level.block.FenceBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindNetherrackBlock() {
        return new net.minecraft.world.level.block.NetherrackBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindSoulSandBlock() {
        return new net.minecraft.world.level.block.SoulSandBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindNetherPortalBlock() {
        return new net.minecraft.world.level.block.NetherPortalBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindEquipableCarvedPumpkinBlock() {
        return new net.minecraft.world.level.block.EquipableCarvedPumpkinBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindCarvedPumpkinBlock() {
        return new net.minecraft.world.level.block.CarvedPumpkinBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindCakeBlock() {
        return new net.minecraft.world.level.block.CakeBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindRepeaterBlock() {
        return new net.minecraft.world.level.block.RepeaterBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindStainedGlassBlock(String given) {
        return new net.minecraft.world.level.block.StainedGlassBlock(color(word(given, 0)), net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindTrapDoorBlock(String given) {
        return new net.minecraft.world.level.block.TrapDoorBlock(set(word(given, 0)), net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindInfestedBlock(String given) {
        return new net.minecraft.world.level.block.InfestedBlock(block(word(given, 0)), net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindHugeMushroomBlock() {
        return new net.minecraft.world.level.block.HugeMushroomBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindIronBarsBlock() {
        return new net.minecraft.world.level.block.IronBarsBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindChainBlock() {
        return new net.minecraft.world.level.block.ChainBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindPumpkinBlock() {
        return new net.minecraft.world.level.block.PumpkinBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindAttachedStemBlock() {
        return new net.minecraft.world.level.block.AttachedStemBlock((net.minecraft.resources.ResourceKey) null, (net.minecraft.resources.ResourceKey) null, (net.minecraft.resources.ResourceKey) null, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindStemBlock() {
        return new net.minecraft.world.level.block.StemBlock((net.minecraft.resources.ResourceKey) null, (net.minecraft.resources.ResourceKey) null, (net.minecraft.resources.ResourceKey) null, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindVineBlock() {
        return new net.minecraft.world.level.block.VineBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindGlowLichenBlock() {
        return new net.minecraft.world.level.block.GlowLichenBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindFenceGateBlock() {
        return new net.minecraft.world.level.block.FenceGateBlock((net.minecraft.world.level.block.state.properties.WoodType) null, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindMyceliumBlock() {
        return new net.minecraft.world.level.block.MyceliumBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindWaterlilyBlock() {
        return new net.minecraft.world.level.block.WaterlilyBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindNetherWartBlock() {
        return new net.minecraft.world.level.block.NetherWartBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindEnchantingTableBlock() {
        return new net.minecraft.world.level.block.EnchantingTableBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindBrewingStandBlock() {
        return new net.minecraft.world.level.block.BrewingStandBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindCauldronBlock() {
        return new net.minecraft.world.level.block.CauldronBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindLayeredCauldronBlock() {
        return new net.minecraft.world.level.block.LayeredCauldronBlock((net.minecraft.world.level.biome.Biome.Precipitation) null, (net.minecraft.core.cauldron.CauldronInteraction.InteractionMap) null, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindLavaCauldronBlock() {
        return new net.minecraft.world.level.block.LavaCauldronBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindEndPortalBlock() {
        return new net.minecraft.world.level.block.EndPortalBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindEndPortalFrameBlock() {
        return new net.minecraft.world.level.block.EndPortalFrameBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindDragonEggBlock() {
        return new net.minecraft.world.level.block.DragonEggBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindRedstoneLampBlock() {
        return new net.minecraft.world.level.block.RedstoneLampBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindCocoaBlock() {
        return new net.minecraft.world.level.block.CocoaBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindEnderChestBlock() {
        return new net.minecraft.world.level.block.EnderChestBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindTripWireHookBlock() {
        return new net.minecraft.world.level.block.TripWireHookBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindTripWireBlock() {
        return new net.minecraft.world.level.block.TripWireBlock((net.minecraft.world.level.block.Block) null, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindCommandBlock() {
        return new net.minecraft.world.level.block.CommandBlock(false, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindBeaconBlock() {
        return new net.minecraft.world.level.block.BeaconBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindWallBlock() {
        return new net.minecraft.world.level.block.WallBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindFlowerPotBlock(String given) {
        return new net.minecraft.world.level.block.FlowerPotBlock(block(word(given, 0)), net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindCarrotBlock() {
        return new net.minecraft.world.level.block.CarrotBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindPotatoBlock() {
        return new net.minecraft.world.level.block.PotatoBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindSkullBlock(String given) {
        return new net.minecraft.world.level.block.SkullBlock(skull(word(given, 0)), net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindWallSkullBlock(String given) {
        return new net.minecraft.world.level.block.WallSkullBlock(skull(word(given, 0)), net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindWitherSkullBlock() {
        return new net.minecraft.world.level.block.WitherSkullBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindWitherWallSkullBlock() {
        return new net.minecraft.world.level.block.WitherWallSkullBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindPlayerHeadBlock() {
        return new net.minecraft.world.level.block.PlayerHeadBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindPlayerWallHeadBlock() {
        return new net.minecraft.world.level.block.PlayerWallHeadBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindPiglinWallSkullBlock() {
        return new net.minecraft.world.level.block.PiglinWallSkullBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindAnvilBlock() {
        return new net.minecraft.world.level.block.AnvilBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindTrappedChestBlock() {
        return new net.minecraft.world.level.block.TrappedChestBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindWeightedPressurePlateBlock() {
        return new net.minecraft.world.level.block.WeightedPressurePlateBlock(0, (net.minecraft.world.level.block.state.properties.BlockSetType) null, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindComparatorBlock() {
        return new net.minecraft.world.level.block.ComparatorBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindDaylightDetectorBlock() {
        return new net.minecraft.world.level.block.DaylightDetectorBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindPoweredBlock() {
        return new net.minecraft.world.level.block.PoweredBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindHopperBlock() {
        return new net.minecraft.world.level.block.HopperBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindDropperBlock() {
        return new net.minecraft.world.level.block.DropperBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindStainedGlassPaneBlock(String given) {
        return new net.minecraft.world.level.block.StainedGlassPaneBlock(color(word(given, 0)), net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindSlimeBlock() {
        return new net.minecraft.world.level.block.SlimeBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindBarrierBlock() {
        return new net.minecraft.world.level.block.BarrierBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindLightBlock() {
        return new net.minecraft.world.level.block.LightBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindSlabBlock() {
        return new net.minecraft.world.level.block.SlabBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindHayBlock() {
        return new net.minecraft.world.level.block.HayBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindWoolCarpetBlock(String given) {
        return new net.minecraft.world.level.block.WoolCarpetBlock(color(word(given, 0)), net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindTallFlowerBlock() {
        return new net.minecraft.world.level.block.TallFlowerBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindDoublePlantBlock() {
        return new net.minecraft.world.level.block.DoublePlantBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindBannerBlock(String given) {
        return new net.minecraft.world.level.block.BannerBlock(color(word(given, 0)), net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindWallBannerBlock(String given) {
        return new net.minecraft.world.level.block.WallBannerBlock(color(word(given, 0)), net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindEndRodBlock() {
        return new net.minecraft.world.level.block.EndRodBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindChorusPlantBlock() {
        return new net.minecraft.world.level.block.ChorusPlantBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindChorusFlowerBlock() {
        return new net.minecraft.world.level.block.ChorusFlowerBlock((net.minecraft.world.level.block.Block) null, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindTorchflowerCropBlock() {
        return new net.minecraft.world.level.block.TorchflowerCropBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindPitcherCropBlock() {
        return new net.minecraft.world.level.block.PitcherCropBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindBeetrootBlock() {
        return new net.minecraft.world.level.block.BeetrootBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindDirtPathBlock() {
        return new net.minecraft.world.level.block.DirtPathBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindEndGatewayBlock() {
        return new net.minecraft.world.level.block.EndGatewayBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindFrostedIceBlock() {
        return new net.minecraft.world.level.block.FrostedIceBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindMagmaBlock() {
        return new net.minecraft.world.level.block.MagmaBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindStructureVoidBlock() {
        return new net.minecraft.world.level.block.StructureVoidBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindObserverBlock() {
        return new net.minecraft.world.level.block.ObserverBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindShulkerBoxBlock(String given) {
        return new net.minecraft.world.level.block.ShulkerBoxBlock(color(word(given, 0)), net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindGlazedTerracottaBlock() {
        return new net.minecraft.world.level.block.GlazedTerracottaBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindConcretePowderBlock() {
        return new net.minecraft.world.level.block.ConcretePowderBlock((net.minecraft.world.level.block.Block) null, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindKelpBlock() {
        return new net.minecraft.world.level.block.KelpBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindKelpPlantBlock() {
        return new net.minecraft.world.level.block.KelpPlantBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindTurtleEggBlock() {
        return new net.minecraft.world.level.block.TurtleEggBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindSnifferEggBlock() {
        return new net.minecraft.world.level.block.SnifferEggBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindCoralBlock() {
        return new net.minecraft.world.level.block.CoralBlock((net.minecraft.world.level.block.Block) null, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindBaseCoralPlantBlock() {
        return new net.minecraft.world.level.block.BaseCoralPlantBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindCoralPlantBlock() {
        return new net.minecraft.world.level.block.CoralPlantBlock((net.minecraft.world.level.block.Block) null, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindBaseCoralFanBlock() {
        return new net.minecraft.world.level.block.BaseCoralFanBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindCoralFanBlock() {
        return new net.minecraft.world.level.block.CoralFanBlock((net.minecraft.world.level.block.Block) null, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindBaseCoralWallFanBlock() {
        return new net.minecraft.world.level.block.BaseCoralWallFanBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindCoralWallFanBlock() {
        return new net.minecraft.world.level.block.CoralWallFanBlock((net.minecraft.world.level.block.Block) null, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindSeaPickleBlock() {
        return new net.minecraft.world.level.block.SeaPickleBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindHalfTransparentBlock() {
        return new net.minecraft.world.level.block.HalfTransparentBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindConduitBlock() {
        return new net.minecraft.world.level.block.ConduitBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindBambooSaplingBlock() {
        return new net.minecraft.world.level.block.BambooSaplingBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindBambooStalkBlock() {
        return new net.minecraft.world.level.block.BambooStalkBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindBubbleColumnBlock() {
        return new net.minecraft.world.level.block.BubbleColumnBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindScaffoldingBlock() {
        return new net.minecraft.world.level.block.ScaffoldingBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindLoomBlock() {
        return new net.minecraft.world.level.block.LoomBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindBarrelBlock() {
        return new net.minecraft.world.level.block.BarrelBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindSmokerBlock() {
        return new net.minecraft.world.level.block.SmokerBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindBlastFurnaceBlock() {
        return new net.minecraft.world.level.block.BlastFurnaceBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindCartographyTableBlock() {
        return new net.minecraft.world.level.block.CartographyTableBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindFletchingTableBlock() {
        return new net.minecraft.world.level.block.FletchingTableBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindGrindstoneBlock() {
        return new net.minecraft.world.level.block.GrindstoneBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindLecternBlock() {
        return new net.minecraft.world.level.block.LecternBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindSmithingTableBlock() {
        return new net.minecraft.world.level.block.SmithingTableBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindStonecutterBlock() {
        return new net.minecraft.world.level.block.StonecutterBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindBellBlock() {
        return new net.minecraft.world.level.block.BellBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindLanternBlock() {
        return new net.minecraft.world.level.block.LanternBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindCampfireBlock() {
        return new net.minecraft.world.level.block.CampfireBlock(false, 0, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindSweetBerryBushBlock() {
        return new net.minecraft.world.level.block.SweetBerryBushBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindNyliumBlock() {
        return new net.minecraft.world.level.block.NyliumBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindFungusBlock() {
        return new net.minecraft.world.level.block.FungusBlock((net.minecraft.resources.ResourceKey) null, (net.minecraft.world.level.block.Block) null, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindRootsBlock() {
        return new net.minecraft.world.level.block.RootsBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindNetherSproutsBlock() {
        return new net.minecraft.world.level.block.NetherSproutsBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindWeepingVinesBlock() {
        return new net.minecraft.world.level.block.WeepingVinesBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindWeepingVinesPlantBlock() {
        return new net.minecraft.world.level.block.WeepingVinesPlantBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindTwistingVinesBlock() {
        return new net.minecraft.world.level.block.TwistingVinesBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindTwistingVinesPlantBlock() {
        return new net.minecraft.world.level.block.TwistingVinesPlantBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindStructureBlock() {
        return new net.minecraft.world.level.block.StructureBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindJigsawBlock() {
        return new net.minecraft.world.level.block.JigsawBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindComposterBlock() {
        return new net.minecraft.world.level.block.ComposterBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindTargetBlock() {
        return new net.minecraft.world.level.block.TargetBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindBeehiveBlock() {
        return new net.minecraft.world.level.block.BeehiveBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindHoneyBlock() {
        return new net.minecraft.world.level.block.HoneyBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindCryingObsidianBlock() {
        return new net.minecraft.world.level.block.CryingObsidianBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindRespawnAnchorBlock() {
        return new net.minecraft.world.level.block.RespawnAnchorBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindCandleBlock() {
        return new net.minecraft.world.level.block.CandleBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindCandleCakeBlock() {
        return new net.minecraft.world.level.block.CandleCakeBlock((net.minecraft.world.level.block.Block) null, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindAmethystBlock() {
        return new net.minecraft.world.level.block.AmethystBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindBuddingAmethystBlock() {
        return new net.minecraft.world.level.block.BuddingAmethystBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindAmethystClusterBlock() {
        return new net.minecraft.world.level.block.AmethystClusterBlock(0.0F, 0.0F, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindTintedGlassBlock() {
        return new net.minecraft.world.level.block.TintedGlassBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindPowderSnowBlock() {
        return new net.minecraft.world.level.block.PowderSnowBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindSculkSensorBlock() {
        return new net.minecraft.world.level.block.SculkSensorBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindCalibratedSculkSensorBlock() {
        return new net.minecraft.world.level.block.CalibratedSculkSensorBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindSculkBlock() {
        return new net.minecraft.world.level.block.SculkBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindSculkVeinBlock() {
        return new net.minecraft.world.level.block.SculkVeinBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindSculkCatalystBlock() {
        return new net.minecraft.world.level.block.SculkCatalystBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindSculkShriekerBlock() {
        return new net.minecraft.world.level.block.SculkShriekerBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindWeatheringCopperFullBlock(String given) {
        return new net.minecraft.world.level.block.WeatheringCopperFullBlock(age(word(given, 0)), net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindWeatheringCopperStairBlock(String given) {
        return new net.minecraft.world.level.block.WeatheringCopperStairBlock(age(word(given, 0)), net.neoforged.neoforge.registries.HorizonRegistries.block("minecraft:air").defaultBlockState(), net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindWeatheringCopperSlabBlock(String given) {
        return new net.minecraft.world.level.block.WeatheringCopperSlabBlock(age(word(given, 0)), net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindWeatheringCopperDoorBlock(String given) {
        return new net.minecraft.world.level.block.WeatheringCopperDoorBlock(set(word(given, 0)), age(word(given, 1)), net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindWeatheringCopperTrapDoorBlock(String given) {
        return new net.minecraft.world.level.block.WeatheringCopperTrapDoorBlock(set(word(given, 0)), age(word(given, 1)), net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindWeatheringCopperGrateBlock(String given) {
        return new net.minecraft.world.level.block.WeatheringCopperGrateBlock(age(word(given, 0)), net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindWaterloggedTransparentBlock() {
        return new net.minecraft.world.level.block.WaterloggedTransparentBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindWeatheringCopperBulbBlock(String given) {
        return new net.minecraft.world.level.block.WeatheringCopperBulbBlock(age(word(given, 0)), net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindCopperBulbBlock() {
        return new net.minecraft.world.level.block.CopperBulbBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindLightningRodBlock() {
        return new net.minecraft.world.level.block.LightningRodBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindPointedDripstoneBlock() {
        return new net.minecraft.world.level.block.PointedDripstoneBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindCaveVinesBlock() {
        return new net.minecraft.world.level.block.CaveVinesBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindCaveVinesPlantBlock() {
        return new net.minecraft.world.level.block.CaveVinesPlantBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindSporeBlossomBlock() {
        return new net.minecraft.world.level.block.SporeBlossomBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindAzaleaBlock() {
        return new net.minecraft.world.level.block.AzaleaBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindCarpetBlock() {
        return new net.minecraft.world.level.block.CarpetBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindPinkPetalsBlock() {
        return new net.minecraft.world.level.block.PinkPetalsBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindMossBlock() {
        return new net.minecraft.world.level.block.MossBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindBigDripleafBlock() {
        return new net.minecraft.world.level.block.BigDripleafBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindBigDripleafStemBlock() {
        return new net.minecraft.world.level.block.BigDripleafStemBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindSmallDripleafBlock() {
        return new net.minecraft.world.level.block.SmallDripleafBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindHangingRootsBlock() {
        return new net.minecraft.world.level.block.HangingRootsBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindRootedDirtBlock() {
        return new net.minecraft.world.level.block.RootedDirtBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindMudBlock() {
        return new net.minecraft.world.level.block.MudBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindInfestedRotatedPillarBlock(String given) {
        return new net.minecraft.world.level.block.InfestedRotatedPillarBlock(block(word(given, 0)), net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindFrogspawnBlock() {
        return new net.minecraft.world.level.block.FrogspawnBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindDecoratedPotBlock() {
        return new net.minecraft.world.level.block.DecoratedPotBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindCrafterBlock() {
        return new net.minecraft.world.level.block.CrafterBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindTrialSpawnerBlock() {
        return new net.minecraft.world.level.block.TrialSpawnerBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindVaultBlock() {
        return new net.minecraft.world.level.block.VaultBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    private static Block kindHeavyCoreBlock() {
        return new net.minecraft.world.level.block.HeavyCoreBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }
}
