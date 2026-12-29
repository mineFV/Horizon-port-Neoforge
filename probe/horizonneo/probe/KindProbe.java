package horizonneo.probe;

import static horizonneo.probe.GameProbe.p;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.neoforged.neoforge.registries.DeferredBlock;

/** One of each kind of block the game has, made as a mod makes its own: which state it begins in, how it turns, what it answers of a state (2026-12-29). */
final class KindProbe {
    private KindProbe() {}

    private static final Map<String, DeferredBlock<Block>> MADE = new LinkedHashMap<>();
    private static final Map<String, String> ASKS = new LinkedHashMap<>();

    private static BlockBehaviour.Properties P() {
        return BlockBehaviour.Properties.of().strength(1.5F);
    }

    private static void k(String name, Supplier<Block> make, String asks) {
        MADE.put(name, BlockItemProbe.BLOCKS.register("kind_" + name, make));
        ASKS.put(name, asks);
    }

    /** Before the registry's event. */
    static void register() {
        // The kinds: written by essais' tools/kinds.py.
        k("air_block", () -> new net.minecraft.world.level.block.AirBlock(P()), "rotate mirror comparator source fluid render");
        k("snowy_dirt_block", () -> new net.minecraft.world.level.block.SnowyDirtBlock(P()) {}, "rotate mirror path comparator source fluid render");
        k("grass_block", () -> new net.minecraft.world.level.block.GrassBlock(P()), "rotate mirror path comparator source fluid render says:getType");
        k("sapling_block", () -> new net.minecraft.world.level.block.SaplingBlock(TreeGrower.OAK, P()), "rotate mirror comparator source fluid render");
        k("mangrove_propagule_block", () -> new net.minecraft.world.level.block.MangrovePropaguleBlock(TreeGrower.OAK, P()), "rotate mirror comparator source fluid render");
        k("colored_falling_block", () -> new net.minecraft.world.level.block.ColoredFallingBlock(new net.minecraft.util.ColorRGBA(5), P()), "rotate mirror path comparator source fluid render says:getDelayAfterPlace");
        k("brushable_block", () -> new net.minecraft.world.level.block.BrushableBlock(Blocks.STONE, net.minecraft.sounds.SoundEvents.WOOD_BREAK, net.minecraft.sounds.SoundEvents.WOOD_BREAK, P()), "rotate mirror path comparator source fluid render says:getTurnsInto");
        k("mangrove_roots_block", () -> new net.minecraft.world.level.block.MangroveRootsBlock(P()) {}, "rotate mirror path comparator source fluid render");
        k("leaves_block", () -> new net.minecraft.world.level.block.LeavesBlock(P()), "rotate mirror path comparator source fluid render");
        k("cherry_leaves_block", () -> new net.minecraft.world.level.block.CherryLeavesBlock(P()), "rotate mirror path comparator source fluid render");
        k("mangrove_leaves_block", () -> new net.minecraft.world.level.block.MangroveLeavesBlock(P()), "rotate mirror path comparator source fluid render");
        k("sponge_block", () -> new net.minecraft.world.level.block.SpongeBlock(P()), "rotate mirror path comparator source fluid render");
        k("wet_sponge_block", () -> new net.minecraft.world.level.block.WetSpongeBlock(P()) {}, "rotate mirror path comparator source fluid render");
        k("half_transparent_block", () -> new net.minecraft.world.level.block.HalfTransparentBlock(P()) {}, "rotate mirror path comparator source fluid render");
        k("transparent_block", () -> new net.minecraft.world.level.block.TransparentBlock(P()) {}, "rotate mirror path comparator source fluid render");
        k("note_block", () -> new net.minecraft.world.level.block.NoteBlock(P()), "rotate mirror path comparator source fluid render");
        k("bed_block", () -> new net.minecraft.world.level.block.BedBlock(DyeColor.RED, P()), "rotate mirror comparator source fluid render says:getColor");
        k("powered_rail_block", () -> new net.minecraft.world.level.block.PoweredRailBlock(P(), true), "comparator source render");
        k("detector_rail_block", () -> new net.minecraft.world.level.block.DetectorRailBlock(P()), "comparator source render");
        k("piston_base_block", () -> new net.minecraft.world.level.block.piston.PistonBaseBlock(true, P()), "rotate mirror comparator source fluid render");
        k("web_block", () -> new net.minecraft.world.level.block.WebBlock(P()), "rotate mirror path comparator source fluid render");
        k("tall_grass_block", () -> new net.minecraft.world.level.block.TallGrassBlock(P()), "rotate mirror comparator source fluid render");
        k("dead_bush_block", () -> new net.minecraft.world.level.block.DeadBushBlock(P()), "rotate mirror comparator source fluid render");
        k("seagrass_block", () -> new net.minecraft.world.level.block.SeagrassBlock(P()), "rotate mirror comparator source render");
        k("double_plant_block", () -> new net.minecraft.world.level.block.DoublePlantBlock(P()), "rotate mirror comparator source fluid render");
        k("tall_seagrass_block", () -> new net.minecraft.world.level.block.TallSeagrassBlock(P()), "rotate mirror comparator source render");
        k("piston_head_block", () -> new net.minecraft.world.level.block.piston.PistonHeadBlock(P()), "rotate mirror comparator source fluid render");
        k("moving_piston_block", () -> new net.minecraft.world.level.block.piston.MovingPistonBlock(P()), "rotate mirror comparator source fluid");
        k("chiseled_book_shelf_block", () -> new net.minecraft.world.level.block.ChiseledBookShelfBlock(P()), "rotate mirror path comparator source fluid render");
        k("torch_block", () -> new net.minecraft.world.level.block.TorchBlock(ParticleTypes.FLAME, P()) {}, "rotate mirror comparator source fluid render");
        k("wall_torch_block", () -> new net.minecraft.world.level.block.WallTorchBlock(ParticleTypes.FLAME, P()) {}, "rotate mirror comparator source fluid render");
        k("fire_block", () -> new net.minecraft.world.level.block.FireBlock(P()), "rotate mirror comparator source fluid render");
        k("soul_fire_block", () -> new net.minecraft.world.level.block.SoulFireBlock(P()), "rotate mirror path comparator source fluid render");
        k("spawner_block", () -> new net.minecraft.world.level.block.SpawnerBlock(P()), "rotate mirror path comparator source fluid render");
        k("stair_block", () -> new net.minecraft.world.level.block.StairBlock(Blocks.STONE.defaultBlockState(), P()) {}, "rotate comparator source fluid render");
        k("red_stone_wire_block", () -> new net.minecraft.world.level.block.RedStoneWireBlock(P()), "rotate mirror comparator source fluid render");
        k("crafting_table_block", () -> new net.minecraft.world.level.block.CraftingTableBlock(P()) {}, "rotate mirror path comparator source fluid render");
        k("crop_block", () -> new net.minecraft.world.level.block.CropBlock(P()), "rotate mirror comparator source fluid render says:getAgeProperty,getMaxAge");
        k("farm_block", () -> new net.minecraft.world.level.block.FarmBlock(P()), "rotate mirror comparator source fluid render");
        k("furnace_block", () -> new net.minecraft.world.level.block.FurnaceBlock(P()) {}, "rotate mirror path comparator source fluid render");
        k("standing_sign_block", () -> new net.minecraft.world.level.block.StandingSignBlock(WoodType.BIRCH, P()), "rotate mirror comparator source says:type");
        k("door_block", () -> new net.minecraft.world.level.block.DoorBlock(BlockSetType.IRON, P()), "rotate comparator source fluid render says:type");
        k("ladder_block", () -> new net.minecraft.world.level.block.LadderBlock(P()) {}, "rotate mirror comparator source fluid render");
        k("rail_block", () -> new net.minecraft.world.level.block.RailBlock(P()), "comparator source render");
        k("wall_sign_block", () -> new net.minecraft.world.level.block.WallSignBlock(WoodType.BIRCH, P()), "rotate mirror comparator source says:type");
        k("ceiling_hanging_sign_block", () -> new net.minecraft.world.level.block.CeilingHangingSignBlock(WoodType.BIRCH, P()), "rotate mirror comparator source says:type");
        k("wall_hanging_sign_block", () -> new net.minecraft.world.level.block.WallHangingSignBlock(WoodType.BIRCH, P()), "rotate mirror comparator source says:type");
        k("lever_block", () -> new net.minecraft.world.level.block.LeverBlock(P()) {}, "rotate mirror comparator source fluid render");
        k("pressure_plate_block", () -> new net.minecraft.world.level.block.PressurePlateBlock(BlockSetType.IRON, P()) {}, "rotate mirror comparator source fluid render says:getPressedTime");
        k("red_stone_ore_block", () -> new net.minecraft.world.level.block.RedStoneOreBlock(P()), "rotate mirror path comparator source fluid render");
        k("redstone_torch_block", () -> new net.minecraft.world.level.block.RedstoneTorchBlock(P()) {}, "rotate mirror comparator source fluid render");
        k("redstone_wall_torch_block", () -> new net.minecraft.world.level.block.RedstoneWallTorchBlock(P()) {}, "rotate mirror comparator source fluid render says:getDescriptionId");
        k("button_block", () -> new net.minecraft.world.level.block.ButtonBlock(BlockSetType.IRON, 3, P()) {}, "rotate mirror comparator source fluid render");
        k("snow_layer_block", () -> new net.minecraft.world.level.block.SnowLayerBlock(P()) {}, "rotate mirror comparator source fluid render");
        k("ice_block", () -> new net.minecraft.world.level.block.IceBlock(P()), "rotate mirror path comparator source fluid render");
        k("cactus_block", () -> new net.minecraft.world.level.block.CactusBlock(P()), "rotate mirror comparator source fluid render");
        k("sugar_cane_block", () -> new net.minecraft.world.level.block.SugarCaneBlock(P()), "rotate mirror comparator source fluid render");
        k("jukebox_block", () -> new net.minecraft.world.level.block.JukeboxBlock(P()) {}, "rotate mirror path comparator source fluid render");
        k("fence_block", () -> new net.minecraft.world.level.block.FenceBlock(P()), "rotate mirror comparator source render");
        k("netherrack_block", () -> new net.minecraft.world.level.block.NetherrackBlock(P()), "rotate mirror path comparator source fluid render says:getType");
        k("soul_sand_block", () -> new net.minecraft.world.level.block.SoulSandBlock(P()), "rotate mirror comparator source fluid render");
        k("nether_portal_block", () -> new net.minecraft.world.level.block.NetherPortalBlock(P()), "rotate mirror comparator source fluid render");
        k("carved_pumpkin_block", () -> new net.minecraft.world.level.block.CarvedPumpkinBlock(P()) {}, "rotate mirror path comparator source fluid render");
        k("equipable_carved_pumpkin_block", () -> new net.minecraft.world.level.block.EquipableCarvedPumpkinBlock(P()) {}, "rotate mirror path comparator source fluid render says:getEquipmentSlot");
        k("cake_block", () -> new net.minecraft.world.level.block.CakeBlock(P()) {}, "rotate mirror comparator source fluid render");
        k("repeater_block", () -> new net.minecraft.world.level.block.RepeaterBlock(P()) {}, "rotate mirror comparator source fluid render says:sideInputDiodesOnly");
        k("stained_glass_block", () -> new net.minecraft.world.level.block.StainedGlassBlock(DyeColor.RED, P()), "rotate mirror path comparator source fluid render says:getColor");
        k("trap_door_block", () -> new net.minecraft.world.level.block.TrapDoorBlock(BlockSetType.IRON, P()), "rotate mirror comparator source fluid render says:getType");
        k("infested_block", () -> new net.minecraft.world.level.block.InfestedBlock(Blocks.STONE, P()), "rotate mirror path comparator source fluid render says:getHostBlock");
        k("huge_mushroom_block", () -> new net.minecraft.world.level.block.HugeMushroomBlock(P()), "rotate mirror path comparator source fluid render");
        k("iron_bars_block", () -> new net.minecraft.world.level.block.IronBarsBlock(P()) {}, "rotate mirror comparator source render");
        k("chain_block", () -> new net.minecraft.world.level.block.ChainBlock(P()), "mirror comparator source fluid render");
        k("pumpkin_block", () -> new net.minecraft.world.level.block.PumpkinBlock(P()), "rotate mirror path comparator source fluid render");
        k("vine_block", () -> new net.minecraft.world.level.block.VineBlock(P()), "rotate mirror comparator source fluid render");
        k("glow_lichen_block", () -> new net.minecraft.world.level.block.GlowLichenBlock(P()), "rotate mirror comparator source fluid render");
        k("fence_gate_block", () -> new net.minecraft.world.level.block.FenceGateBlock(P(), net.minecraft.sounds.SoundEvents.WOOD_BREAK, net.minecraft.sounds.SoundEvents.WOOD_BREAK), "rotate mirror comparator source fluid render");
        k("mycelium_block", () -> new net.minecraft.world.level.block.MyceliumBlock(P()), "rotate mirror path comparator source fluid render");
        k("waterlily_block", () -> new net.minecraft.world.level.block.WaterlilyBlock(P()) {}, "rotate mirror comparator source fluid render");
        k("nether_wart_block", () -> new net.minecraft.world.level.block.NetherWartBlock(P()), "rotate mirror comparator source fluid render");
        k("enchanting_table_block", () -> new net.minecraft.world.level.block.EnchantingTableBlock(P()), "rotate mirror comparator source fluid render");
        k("brewing_stand_block", () -> new net.minecraft.world.level.block.BrewingStandBlock(P()), "rotate mirror comparator source fluid render");
        k("cauldron_block", () -> new net.minecraft.world.level.block.CauldronBlock(P()), "rotate mirror comparator source fluid render");
        k("lava_cauldron_block", () -> new net.minecraft.world.level.block.LavaCauldronBlock(P()), "rotate mirror comparator source fluid render");
        k("end_portal_block", () -> new net.minecraft.world.level.block.EndPortalBlock(P()) {}, "rotate mirror comparator source fluid");
        k("end_portal_frame_block", () -> new net.minecraft.world.level.block.EndPortalFrameBlock(P()), "rotate mirror comparator source fluid render");
        k("dragon_egg_block", () -> new net.minecraft.world.level.block.DragonEggBlock(P()), "rotate mirror comparator source fluid render says:getDelayAfterPlace");
        k("redstone_lamp_block", () -> new net.minecraft.world.level.block.RedstoneLampBlock(P()), "rotate mirror path comparator source fluid render");
        k("cocoa_block", () -> new net.minecraft.world.level.block.CocoaBlock(P()), "rotate mirror comparator source fluid render");
        k("ender_chest_block", () -> new net.minecraft.world.level.block.EnderChestBlock(P()) {}, "rotate mirror comparator source fluid render");
        k("trip_wire_hook_block", () -> new net.minecraft.world.level.block.TripWireHookBlock(P()), "rotate mirror comparator source fluid render");
        k("trip_wire_block", () -> new net.minecraft.world.level.block.TripWireBlock(Blocks.STONE, P()), "rotate mirror comparator source fluid render");
        k("command_block", () -> new net.minecraft.world.level.block.CommandBlock(true, P()), "rotate mirror path comparator source fluid render");
        k("beacon_block", () -> new net.minecraft.world.level.block.BeaconBlock(P()), "rotate mirror path comparator source fluid render says:getColor");
        k("wall_block", () -> new net.minecraft.world.level.block.WallBlock(P()), "rotate mirror comparator source fluid render");
        k("flower_pot_block", () -> new net.minecraft.world.level.block.FlowerPotBlock(Blocks.STONE, P()), "rotate mirror comparator source fluid render says:getPotted");
        k("carrot_block", () -> new net.minecraft.world.level.block.CarrotBlock(P()), "rotate mirror comparator source fluid render says:getAgeProperty,getMaxAge");
        k("potato_block", () -> new net.minecraft.world.level.block.PotatoBlock(P()), "rotate mirror comparator source fluid render says:getAgeProperty,getMaxAge");
        k("wither_skull_block", () -> new net.minecraft.world.level.block.WitherSkullBlock(P()) {}, "rotate mirror comparator source fluid says:getEquipmentSlot,getType");
        k("wither_wall_skull_block", () -> new net.minecraft.world.level.block.WitherWallSkullBlock(P()) {}, "rotate mirror comparator source fluid says:getEquipmentSlot,getType");
        k("player_head_block", () -> new net.minecraft.world.level.block.PlayerHeadBlock(P()) {}, "rotate mirror comparator source fluid says:getEquipmentSlot,getType");
        k("player_wall_head_block", () -> new net.minecraft.world.level.block.PlayerWallHeadBlock(P()) {}, "rotate mirror comparator source fluid says:getEquipmentSlot,getType");
        k("piglin_wall_skull_block", () -> new net.minecraft.world.level.block.PiglinWallSkullBlock(P()), "rotate mirror comparator source fluid says:getEquipmentSlot,getType");
        k("anvil_block", () -> new net.minecraft.world.level.block.AnvilBlock(P()), "rotate mirror comparator source fluid render says:getDelayAfterPlace");
        k("trapped_chest_block", () -> new net.minecraft.world.level.block.TrappedChestBlock(P()), "rotate comparator source fluid render");
        k("weighted_pressure_plate_block", () -> new net.minecraft.world.level.block.WeightedPressurePlateBlock(3, BlockSetType.IRON, P()) {}, "rotate mirror comparator source fluid render says:getPressedTime");
        k("comparator_block", () -> new net.minecraft.world.level.block.ComparatorBlock(P()), "rotate mirror comparator source fluid render says:sideInputDiodesOnly");
        k("daylight_detector_block", () -> new net.minecraft.world.level.block.DaylightDetectorBlock(P()), "rotate mirror comparator source fluid render");
        k("powered_block", () -> new net.minecraft.world.level.block.PoweredBlock(P()), "rotate mirror path comparator source fluid render");
        k("hopper_block", () -> new net.minecraft.world.level.block.HopperBlock(P()), "rotate mirror comparator source fluid render");
        k("dropper_block", () -> new net.minecraft.world.level.block.DropperBlock(P()), "path source fluid");
        k("stained_glass_pane_block", () -> new net.minecraft.world.level.block.StainedGlassPaneBlock(DyeColor.RED, P()), "rotate mirror comparator source render says:getColor");
        k("slime_block", () -> new net.minecraft.world.level.block.SlimeBlock(P()), "rotate mirror path comparator source fluid render");
        k("barrier_block", () -> new net.minecraft.world.level.block.BarrierBlock(P()) {}, "rotate mirror path comparator source fluid render");
        k("light_block", () -> new net.minecraft.world.level.block.LightBlock(P()), "rotate mirror comparator source fluid render");
        k("slab_block", () -> new net.minecraft.world.level.block.SlabBlock(P()), "rotate mirror comparator source fluid render");
        k("hay_block", () -> new net.minecraft.world.level.block.HayBlock(P()), "mirror path comparator source fluid render");
        k("carpet_block", () -> new net.minecraft.world.level.block.CarpetBlock(P()), "rotate mirror comparator source fluid render");
        k("wool_carpet_block", () -> new net.minecraft.world.level.block.WoolCarpetBlock(DyeColor.RED, P()) {}, "rotate mirror comparator source fluid render says:getColor,getEquipmentSlot");
        k("tall_flower_block", () -> new net.minecraft.world.level.block.TallFlowerBlock(P()), "rotate mirror comparator source fluid render");
        k("banner_block", () -> new net.minecraft.world.level.block.BannerBlock(DyeColor.RED, P()), "rotate mirror comparator source fluid says:getColor");
        k("wall_banner_block", () -> new net.minecraft.world.level.block.WallBannerBlock(DyeColor.RED, P()), "rotate mirror comparator source fluid says:getColor");
        k("end_rod_block", () -> new net.minecraft.world.level.block.EndRodBlock(P()) {}, "rotate mirror comparator source fluid render");
        k("chorus_plant_block", () -> new net.minecraft.world.level.block.ChorusPlantBlock(P()), "rotate mirror comparator source fluid render");
        k("chorus_flower_block", () -> new net.minecraft.world.level.block.ChorusFlowerBlock(Blocks.STONE, P()), "rotate mirror path comparator source fluid render");
        k("torchflower_crop_block", () -> new net.minecraft.world.level.block.TorchflowerCropBlock(P()), "rotate mirror comparator source fluid render says:getAgeProperty,getMaxAge");
        k("pitcher_crop_block", () -> new net.minecraft.world.level.block.PitcherCropBlock(P()), "rotate mirror comparator source fluid render");
        k("beetroot_block", () -> new net.minecraft.world.level.block.BeetrootBlock(P()), "rotate mirror comparator source fluid render says:getAgeProperty,getMaxAge");
        k("dirt_path_block", () -> new net.minecraft.world.level.block.DirtPathBlock(P()) {}, "rotate mirror comparator source fluid render");
        k("end_gateway_block", () -> new net.minecraft.world.level.block.EndGatewayBlock(P()) {}, "rotate mirror path comparator source fluid");
        k("frosted_ice_block", () -> new net.minecraft.world.level.block.FrostedIceBlock(P()), "rotate mirror path comparator source fluid render");
        k("magma_block", () -> new net.minecraft.world.level.block.MagmaBlock(P()), "rotate mirror path comparator source fluid render");
        k("structure_void_block", () -> new net.minecraft.world.level.block.StructureVoidBlock(P()) {}, "rotate mirror comparator source fluid render");
        k("observer_block", () -> new net.minecraft.world.level.block.ObserverBlock(P()), "rotate mirror path comparator source fluid render");
        k("shulker_box_block", () -> new net.minecraft.world.level.block.ShulkerBoxBlock(DyeColor.RED, P()), "rotate mirror comparator source fluid render says:getColor");
        k("glazed_terracotta_block", () -> new net.minecraft.world.level.block.GlazedTerracottaBlock(P()), "rotate mirror path comparator source fluid render");
        k("concrete_powder_block", () -> new net.minecraft.world.level.block.ConcretePowderBlock(Blocks.STONE, P()), "rotate mirror path comparator source fluid render says:getDelayAfterPlace");
        k("kelp_block", () -> new net.minecraft.world.level.block.KelpBlock(P()) {}, "rotate mirror comparator source render says:getHeadBlock");
        k("kelp_plant_block", () -> new net.minecraft.world.level.block.KelpPlantBlock(P()) {}, "rotate mirror comparator source render says:getBodyBlock");
        k("turtle_egg_block", () -> new net.minecraft.world.level.block.TurtleEggBlock(P()), "rotate mirror comparator source fluid render");
        k("sniffer_egg_block", () -> new net.minecraft.world.level.block.SnifferEggBlock(P()), "rotate mirror comparator source fluid render");
        k("coral_block", () -> new net.minecraft.world.level.block.CoralBlock(Blocks.STONE, P()), "rotate mirror path comparator source fluid render");
        k("base_coral_plant_block", () -> new net.minecraft.world.level.block.BaseCoralPlantBlock(P()) {}, "rotate mirror comparator source fluid render");
        k("coral_plant_block", () -> new net.minecraft.world.level.block.CoralPlantBlock(Blocks.STONE, P()) {}, "rotate mirror comparator source fluid render");
        k("base_coral_fan_block", () -> new net.minecraft.world.level.block.BaseCoralFanBlock(P()) {}, "rotate mirror comparator source fluid render");
        k("coral_fan_block", () -> new net.minecraft.world.level.block.CoralFanBlock(Blocks.STONE, P()) {}, "rotate mirror comparator source fluid render");
        k("base_coral_wall_fan_block", () -> new net.minecraft.world.level.block.BaseCoralWallFanBlock(P()) {}, "rotate mirror comparator source fluid render");
        k("coral_wall_fan_block", () -> new net.minecraft.world.level.block.CoralWallFanBlock(Blocks.STONE, P()) {}, "rotate mirror comparator source fluid render");
        k("sea_pickle_block", () -> new net.minecraft.world.level.block.SeaPickleBlock(P()) {}, "rotate mirror comparator source fluid render");
        k("conduit_block", () -> new net.minecraft.world.level.block.ConduitBlock(P()), "rotate mirror comparator source fluid render");
        k("bamboo_sapling_block", () -> new net.minecraft.world.level.block.BambooSaplingBlock(P()), "rotate mirror comparator source fluid render");
        k("bamboo_stalk_block", () -> new net.minecraft.world.level.block.BambooStalkBlock(P()), "rotate mirror comparator source fluid render");
        k("bubble_column_block", () -> new net.minecraft.world.level.block.BubbleColumnBlock(P()), "rotate mirror comparator source render says:getPickupSound");
        k("scaffolding_block", () -> new net.minecraft.world.level.block.ScaffoldingBlock(P()) {}, "rotate mirror comparator source fluid render");
        k("loom_block", () -> new net.minecraft.world.level.block.LoomBlock(P()) {}, "rotate mirror path comparator source fluid render");
        k("barrel_block", () -> new net.minecraft.world.level.block.BarrelBlock(P()), "rotate mirror path comparator source fluid render");
        k("smoker_block", () -> new net.minecraft.world.level.block.SmokerBlock(P()) {}, "rotate mirror path comparator source fluid render");
        k("blast_furnace_block", () -> new net.minecraft.world.level.block.BlastFurnaceBlock(P()) {}, "rotate mirror path comparator source fluid render");
        k("cartography_table_block", () -> new net.minecraft.world.level.block.CartographyTableBlock(P()) {}, "rotate mirror path comparator source fluid render");
        k("fletching_table_block", () -> new net.minecraft.world.level.block.FletchingTableBlock(P()) {}, "rotate mirror path comparator source fluid render");
        k("grindstone_block", () -> new net.minecraft.world.level.block.GrindstoneBlock(P()) {}, "rotate mirror comparator source fluid render");
        k("lectern_block", () -> new net.minecraft.world.level.block.LecternBlock(P()) {}, "rotate mirror comparator source fluid render");
        k("smithing_table_block", () -> new net.minecraft.world.level.block.SmithingTableBlock(P()) {}, "rotate mirror path comparator source fluid render");
        k("stonecutter_block", () -> new net.minecraft.world.level.block.StonecutterBlock(P()), "rotate mirror comparator source fluid render");
        k("bell_block", () -> new net.minecraft.world.level.block.BellBlock(P()), "rotate mirror comparator source fluid render");
        k("lantern_block", () -> new net.minecraft.world.level.block.LanternBlock(P()), "rotate mirror comparator source fluid render");
        k("campfire_block", () -> new net.minecraft.world.level.block.CampfireBlock(true, 3, P()), "rotate mirror comparator source fluid render");
        k("sweet_berry_bush_block", () -> new net.minecraft.world.level.block.SweetBerryBushBlock(P()), "rotate mirror comparator source fluid render");
        k("nylium_block", () -> new net.minecraft.world.level.block.NyliumBlock(P()) {}, "rotate mirror path comparator source fluid render says:getType");
        k("roots_block", () -> new net.minecraft.world.level.block.RootsBlock(P()) {}, "rotate mirror comparator source fluid render");
        k("nether_sprouts_block", () -> new net.minecraft.world.level.block.NetherSproutsBlock(P()), "rotate mirror comparator source fluid render");
        k("weeping_vines_block", () -> new net.minecraft.world.level.block.WeepingVinesBlock(P()), "rotate mirror comparator source fluid render says:getHeadBlock");
        k("weeping_vines_plant_block", () -> new net.minecraft.world.level.block.WeepingVinesPlantBlock(P()), "rotate mirror comparator source fluid render says:getBodyBlock");
        k("twisting_vines_block", () -> new net.minecraft.world.level.block.TwistingVinesBlock(P()), "rotate mirror comparator source fluid render says:getHeadBlock");
        k("twisting_vines_plant_block", () -> new net.minecraft.world.level.block.TwistingVinesPlantBlock(P()), "rotate mirror comparator source fluid render says:getBodyBlock");
        k("structure_block", () -> new net.minecraft.world.level.block.StructureBlock(P()) {}, "rotate mirror path comparator source fluid render");
        k("jigsaw_block", () -> new net.minecraft.world.level.block.JigsawBlock(P()) {}, "path comparator source fluid render");
        k("composter_block", () -> new net.minecraft.world.level.block.ComposterBlock(P()), "rotate mirror comparator source fluid render");
        k("target_block", () -> new net.minecraft.world.level.block.TargetBlock(P()), "rotate mirror path comparator source fluid render");
        k("beehive_block", () -> new net.minecraft.world.level.block.BeehiveBlock(P()), "rotate mirror path comparator source fluid render");
        k("honey_block", () -> new net.minecraft.world.level.block.HoneyBlock(P()), "rotate mirror comparator source fluid render");
        k("crying_obsidian_block", () -> new net.minecraft.world.level.block.CryingObsidianBlock(P()), "rotate mirror path comparator source fluid render");
        k("respawn_anchor_block", () -> new net.minecraft.world.level.block.RespawnAnchorBlock(P()), "rotate mirror path comparator source fluid render");
        k("candle_block", () -> new net.minecraft.world.level.block.CandleBlock(P()), "rotate mirror comparator source fluid render");
        k("candle_cake_block", () -> new net.minecraft.world.level.block.CandleCakeBlock(Blocks.CANDLE, P()) {}, "rotate mirror comparator source fluid render");
        k("amethyst_block", () -> new net.minecraft.world.level.block.AmethystBlock(P()), "rotate mirror path comparator source fluid render");
        k("budding_amethyst_block", () -> new net.minecraft.world.level.block.BuddingAmethystBlock(P()), "rotate mirror path comparator source fluid render");
        k("amethyst_cluster_block", () -> new net.minecraft.world.level.block.AmethystClusterBlock(2.0F, 2.0F, P()), "rotate mirror comparator source fluid render");
        k("tinted_glass_block", () -> new net.minecraft.world.level.block.TintedGlassBlock(P()), "rotate mirror path comparator source fluid render");
        k("powder_snow_block", () -> new net.minecraft.world.level.block.PowderSnowBlock(P()), "rotate mirror comparator source fluid render");
        k("sculk_sensor_block", () -> new net.minecraft.world.level.block.SculkSensorBlock(P()), "rotate mirror comparator source fluid render says:getActiveTicks");
        k("calibrated_sculk_sensor_block", () -> new net.minecraft.world.level.block.CalibratedSculkSensorBlock(P()), "rotate mirror comparator source fluid render says:getActiveTicks");
        k("sculk_block", () -> new net.minecraft.world.level.block.SculkBlock(P()), "rotate mirror path comparator source fluid render says:canChangeBlockStateOnSpread");
        k("sculk_vein_block", () -> new net.minecraft.world.level.block.SculkVeinBlock(P()), "rotate mirror comparator source fluid render");
        k("sculk_catalyst_block", () -> new net.minecraft.world.level.block.SculkCatalystBlock(P()), "rotate mirror path comparator source fluid render");
        k("sculk_shrieker_block", () -> new net.minecraft.world.level.block.SculkShriekerBlock(P()), "rotate mirror comparator source fluid render");
        k("weathering_copper_full_block", () -> new net.minecraft.world.level.block.WeatheringCopperFullBlock(WeatheringCopper.WeatherState.EXPOSED, P()), "rotate mirror path comparator source fluid render says:getAge");
        k("weathering_copper_stair_block", () -> new net.minecraft.world.level.block.WeatheringCopperStairBlock(WeatheringCopper.WeatherState.EXPOSED, Blocks.STONE.defaultBlockState(), P()), "rotate comparator source fluid render says:getAge");
        k("weathering_copper_slab_block", () -> new net.minecraft.world.level.block.WeatheringCopperSlabBlock(WeatheringCopper.WeatherState.EXPOSED, P()), "rotate mirror comparator source fluid render says:getAge");
        k("weathering_copper_door_block", () -> new net.minecraft.world.level.block.WeatheringCopperDoorBlock(BlockSetType.IRON, WeatheringCopper.WeatherState.EXPOSED, P()) {}, "rotate comparator source fluid render says:getAge,type");
        k("weathering_copper_trap_door_block", () -> new net.minecraft.world.level.block.WeatheringCopperTrapDoorBlock(BlockSetType.IRON, WeatheringCopper.WeatherState.EXPOSED, P()) {}, "rotate mirror comparator source fluid render says:getAge,getType");
        k("waterlogged_transparent_block", () -> new net.minecraft.world.level.block.WaterloggedTransparentBlock(P()) {}, "rotate mirror path comparator source fluid render");
        k("weathering_copper_grate_block", () -> new net.minecraft.world.level.block.WeatheringCopperGrateBlock(WeatheringCopper.WeatherState.EXPOSED, P()) {}, "rotate mirror path comparator source fluid render says:getAge");
        k("copper_bulb_block", () -> new net.minecraft.world.level.block.CopperBulbBlock(P()), "rotate mirror path comparator source fluid render");
        k("weathering_copper_bulb_block", () -> new net.minecraft.world.level.block.WeatheringCopperBulbBlock(WeatheringCopper.WeatherState.EXPOSED, P()), "rotate mirror path comparator source fluid render says:getAge");
        k("lightning_rod_block", () -> new net.minecraft.world.level.block.LightningRodBlock(P()), "rotate mirror comparator source fluid render");
        k("pointed_dripstone_block", () -> new net.minecraft.world.level.block.PointedDripstoneBlock(P()), "rotate mirror comparator source fluid render says:getMaxHorizontalOffset");
        k("cave_vines_block", () -> new net.minecraft.world.level.block.CaveVinesBlock(P()), "rotate mirror comparator source fluid render says:getHeadBlock");
        k("cave_vines_plant_block", () -> new net.minecraft.world.level.block.CaveVinesPlantBlock(P()), "rotate mirror comparator source fluid render says:getBodyBlock");
        k("spore_blossom_block", () -> new net.minecraft.world.level.block.SporeBlossomBlock(P()), "rotate mirror comparator source fluid render");
        k("azalea_block", () -> new net.minecraft.world.level.block.AzaleaBlock(P()) {}, "rotate mirror comparator source fluid render");
        k("pink_petals_block", () -> new net.minecraft.world.level.block.PinkPetalsBlock(P()) {}, "rotate mirror comparator source fluid render");
        k("moss_block", () -> new net.minecraft.world.level.block.MossBlock(P()), "rotate mirror path comparator source fluid render says:getType");
        k("big_dripleaf_block", () -> new net.minecraft.world.level.block.BigDripleafBlock(P()), "rotate mirror comparator source fluid render");
        k("big_dripleaf_stem_block", () -> new net.minecraft.world.level.block.BigDripleafStemBlock(P()) {}, "rotate mirror comparator source fluid render");
        k("small_dripleaf_block", () -> new net.minecraft.world.level.block.SmallDripleafBlock(P()), "rotate mirror comparator source fluid render says:getMaxVerticalOffset");
        k("hanging_roots_block", () -> new net.minecraft.world.level.block.HangingRootsBlock(P()) {}, "rotate mirror comparator source fluid render");
        k("rooted_dirt_block", () -> new net.minecraft.world.level.block.RootedDirtBlock(P()), "rotate mirror path comparator source fluid render");
        k("mud_block", () -> new net.minecraft.world.level.block.MudBlock(P()), "rotate mirror comparator source fluid render");
        k("infested_rotated_pillar_block", () -> new net.minecraft.world.level.block.InfestedRotatedPillarBlock(Blocks.STONE, P()), "rotate mirror path comparator source fluid render says:getHostBlock");
        k("frogspawn_block", () -> new net.minecraft.world.level.block.FrogspawnBlock(P()), "rotate mirror comparator source fluid render");
        k("decorated_pot_block", () -> new net.minecraft.world.level.block.DecoratedPotBlock(P()) {}, "rotate mirror comparator source fluid");
        k("crafter_block", () -> new net.minecraft.world.level.block.CrafterBlock(P()), "path comparator source fluid render");
        k("trial_spawner_block", () -> new net.minecraft.world.level.block.TrialSpawnerBlock(P()), "rotate mirror path comparator source fluid render");
        k("vault_block", () -> new net.minecraft.world.level.block.VaultBlock(P()), "rotate mirror path comparator source fluid render");
        k("heavy_core_block", () -> new net.minecraft.world.level.block.HeavyCoreBlock(P()), "rotate mirror comparator source fluid render");
        // Those are all.
    }

    static void run() {
        // Of the stand-ins none is registered before the questions begin (InServer is NeoForge's): they take one at any time.
        if (MADE.isEmpty()) register();
        MADE.forEach((name, made) -> {
            p("kind " + name, () -> {
                BlockState state = made.get().defaultBlockState();
                StringBuilder all = new StringBuilder(text(state)).append(' ').append(made.get().getStateDefinition().getPossibleStates().size());
                for (Property<?> property : made.get().getStateDefinition().getProperties()) all.append(' ').append(property.getName()).append(property.getPossibleValues());
                return all;
            });
            for (String ask : ASKS.get(name).split(" ")) {
                if (ask.startsWith("says:")) {
                    for (String of : ask.substring(5).split(",")) p("kind " + name + " " + of, () -> said(made.get(), of));
                    continue;
                }
                p("kind " + name + " " + ask, () -> {
                    List<BlockState> states = made.get().getStateDefinition().getPossibleStates();
                    StringBuilder all = new StringBuilder();
                    for (int i = 0; i < states.size(); i += Math.max(1, states.size() / 40)) all.append(asked(states.get(i), ask)).append(';');
                    return all;
                });
            }
        });
        p("kinds of blocks' sets", () -> {
            BlockSetType own = new BlockSetType("own"), oak = BlockSetType.OAK;
            WoodType wood = new WoodType("own", own), birch = WoodType.BIRCH;
            return own.name() + " " + (own.doorClose() == oak.doorClose()) + (own.soundType() == oak.soundType()) + " " + own.pressurePlateSensitivity() + own.canOpenByHand() + own.canOpenByWindCharge() + own.canButtonBeActivatedByArrows() + own.buttonClickOn().getLocation() + own.trapdoorOpen().getLocation()
                    + " " + wood.fenceGateOpen().getLocation() + wood.fenceGateClose().getLocation() + (wood.soundType() == birch.soundType()) + (wood.hangingSignSoundType() == birch.hangingSignSoundType()) + BlockSetType.values().count() + WoodType.values().count();
        });
        for (net.minecraft.world.item.Tiers tier : net.minecraft.world.item.Tiers.values()) {
            p("a tier " + tier, () -> tier.getUses() + " " + tier.getSpeed() + " " + tier.getAttackDamageBonus() + " " + tier.getEnchantmentValue() + " " + tier.getIncorrectBlocksForDrops());
        }
        for (Mirror mirror : Mirror.values()) {
            p("sixteen in a mirror " + mirror, () -> {
                StringBuilder all = new StringBuilder();
                for (int count : new int[] {16, 4, 8}) for (int i = 0; i < count; i++) all.append(mirror.mirror(i, count)).append(' ');
                return all;
            });
        }
        p("directions by plane", () -> {
            StringBuilder all = new StringBuilder();
            for (net.minecraft.core.Direction.Plane plane : net.minecraft.core.Direction.Plane.values()) {
                for (net.minecraft.core.Direction d : plane) all.append(d.getName()).append(plane.test(d)).append(' ');
                net.minecraft.util.RandomSource random = net.minecraft.util.RandomSource.create(5);
                all.append(plane.length()).append(plane.stream().toList()).append(plane.test(null)).append(plane.getRandomDirection(random)).append(plane.getRandomDirection(random)).append(plane.getRandomDirection(random));
            }
            return all;
        });
    }

    /** What a method of its without parameters answers. */
    private static Object said(Object of, String method) {
        for (Class<?> c = of.getClass(); c != null; c = c.getSuperclass()) {
            for (java.lang.reflect.Method m : c.getDeclaredMethods()) {
                if (!m.getName().equals(method) || m.getParameterCount() != 0 || m.isBridge() || java.lang.reflect.Modifier.isAbstract(m.getModifiers())) continue;
                try {
                    m.setAccessible(true);
                    Object v = m.invoke(of);
                    if (v instanceof java.util.Optional<?> o) v = o.orElse(null);
                    return v instanceof BlockSetType t ? t.name() : v instanceof WoodType t ? t.name() : v instanceof net.minecraft.sounds.SoundEvent e ? e.getLocation() : v instanceof Property<?> x ? x.getName() + x.getPossibleValues() : v;
                } catch (java.lang.reflect.InvocationTargetException e) {
                    throw e.getCause() instanceof RuntimeException r ? r : new IllegalStateException(e.getCause());
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException(e);
                }
            }
        }
        return "none";
    }

    private static String text(BlockState state) {
        return state.toString().replaceFirst("Block\\{[^}]*\\}", "");
    }

    private static String asked(BlockState state, String ask) {
        StringBuilder all = new StringBuilder();
        switch (ask) {
            case "rotate" -> {
                for (Rotation r : Rotation.values()) all.append(text(state.rotate(r)));
            }
            case "mirror" -> {
                for (Mirror m : Mirror.values()) all.append(text(state.mirror(m)));
            }
            case "path" -> {
                for (PathComputationType t : PathComputationType.values()) all.append(state.isPathfindable(t));
            }
            case "comparator" -> all.append(state.hasAnalogOutputSignal());
            case "source" -> all.append(state.isSignalSource());
            case "fluid" -> all.append(state.getFluidState().isEmpty()).append(state.getFluidState().isSource());
            case "render" -> all.append(state.getRenderShape());
            case "shape" -> all.append(state.getShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, net.minecraft.core.BlockPos.ZERO).toAabbs());
            default -> all.append('?');
        }
        return all.toString();
    }
}
