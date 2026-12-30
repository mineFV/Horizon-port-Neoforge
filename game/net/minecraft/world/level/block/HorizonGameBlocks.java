package net.minecraft.world.level.block;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.HorizonWorld;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.HorizonNamedProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.registries.HorizonRegistries;

/**
 * Not the game's: the blocks of the game's (or of another content mod's), which a mod meets in the world, each made for its
 * id. Their states have the properties Horizon's game gives them ("states id": their names, values and default), named
 * and valued as the game's own where this model has the property (a direction, a number, whether something is so), by
 * their words else. What a state is besides is asked of Horizon ("stateinfo": whether it can be replaced, how hard it
 * is, its light), or told by the rules observed on every block of 1.21.1's (essais' explore BlockFluids): the fluid it
 * holds, whether it gives or takes one, that it is a liquid or air. Of the blocks Minecraft 26.3 has since, none holds
 * a fluid otherwise (looked at, their names and properties, 2026-12-22).
 */
public final class HorizonGameBlocks {
    private static final java.util.Map<String, SoundType> SOUNDS = new java.util.HashMap<>();

    /** A state's sounds, as Horizon has them ("blocksound": its loudness, its height, what it is broken, walked on, placed, hit and fallen on with). */
    public static SoundType sound(BlockState state) {
        String said = net.minecraft.world.level.HorizonAsk.ask("blocksound " + text(state));
        if (said == null) throw new IllegalStateException("no world says how " + state + " sounds");
        synchronized (SOUNDS) {
            return SOUNDS.computeIfAbsent(said, words -> {
                String[] w = words.split(" ");
                java.util.function.IntFunction<net.minecraft.sounds.SoundEvent> sound = i -> net.minecraft.sounds.SoundEvent.createVariableRangeEvent(net.minecraft.resources.ResourceLocation.parse(w[i]));
                return new SoundType(Float.intBitsToFloat(Integer.parseInt(w[0])), Float.intBitsToFloat(Integer.parseInt(w[1])), sound.apply(2), sound.apply(3), sound.apply(4), sound.apply(5), sound.apply(6));
            });
        }
    }

    /** What a map shows of one of the game's ("mapcolor": its number). */
    public static net.minecraft.world.level.material.MapColor mapColor(BlockState state) {
        String said = net.minecraft.world.level.HorizonAsk.ask("mapcolor " + text(state));
        if (said == null) throw new IllegalStateException("no world says how a map shows " + state);
        return net.minecraft.world.level.material.MapColor.byId(Integer.parseInt(said));
    }

    public static boolean theirs(Block block) {
        return block instanceof Theirs;
    }

    private HorizonGameBlocks() {}

    /** Those that hold water whatever their state, that give a bucket and that take a fluid, beside the waterlogged ones. */
    private static final Set<String> WATER = Set.of("minecraft:bubble_column", "minecraft:kelp", "minecraft:kelp_plant", "minecraft:seagrass", "minecraft:tall_seagrass");
    private static final Set<String> GIVES = Set.of("minecraft:water", "minecraft:lava", "minecraft:bubble_column", "minecraft:powder_snow");
    private static final Set<String> TAKES = Set.of("minecraft:kelp", "minecraft:kelp_plant", "minecraft:seagrass", "minecraft:tall_seagrass");
    private static final BooleanProperty WATERLOGGED = BooleanProperty.create("waterlogged");

    /** The game's blocks a fluid takes the place of, whatever the fluid and their state, though a block placed there doesn't (observed on every state of 1.21.1's: essais' explore FluidReplaces). */
    private static final String YIELDING = "acacia_button,acacia_sapling,activator_rail,allium,attached_melon_stem,attached_pumpkin_stem,azalea,azure_bluet,bamboo_button,beetroots,big_dripleaf," +
            "big_dripleaf_stem,birch_button,birch_sapling,black_candle,black_carpet,blue_candle,blue_carpet,blue_orchid,brain_coral,brain_coral_fan," +
            "brain_coral_wall_fan,brown_candle,brown_carpet,brown_mushroom,bubble_coral,bubble_coral_fan,bubble_coral_wall_fan,candle,carrots,cave_vines," +
            "cave_vines_plant,cherry_button,cherry_sapling,chorus_flower,chorus_plant,cocoa,comparator,cornflower,creeper_head,creeper_wall_head,crimson_button," +
            "crimson_fungus,cyan_candle,cyan_carpet,dandelion,dark_oak_button,dark_oak_sapling,detector_rail,dragon_head,dragon_wall_head,end_rod,fire_coral," +
            "fire_coral_fan,fire_coral_wall_fan,flower_pot,flowering_azalea,frogspawn,gray_candle,gray_carpet,green_candle,green_carpet,heavy_core,horn_coral," +
            "horn_coral_fan,horn_coral_wall_fan,jungle_button,jungle_sapling,kelp,kelp_plant,ladder,lever,light_blue_candle,light_blue_carpet,light_gray_candle," +
            "light_gray_carpet,lilac,lily_of_the_valley,lily_pad,lime_candle,lime_carpet,magenta_candle,magenta_carpet,mangrove_button,mangrove_propagule," +
            "melon_stem,moss_carpet,nether_portal,nether_wart,oak_button,oak_sapling,orange_candle,orange_carpet,orange_tulip,oxeye_daisy,peony,piglin_head," +
            "piglin_wall_head,pink_candle,pink_carpet,pink_petals,pink_tulip,pitcher_crop,pitcher_plant,player_head,player_wall_head,polished_blackstone_button," +
            "poppy,potatoes,potted_acacia_sapling,potted_allium,potted_azalea_bush,potted_azure_bluet,potted_bamboo,potted_birch_sapling,potted_blue_orchid," +
            "potted_brown_mushroom,potted_cactus,potted_cherry_sapling,potted_cornflower,potted_crimson_fungus,potted_crimson_roots,potted_dandelion," +
            "potted_dark_oak_sapling,potted_dead_bush,potted_fern,potted_flowering_azalea_bush,potted_jungle_sapling,potted_lily_of_the_valley," +
            "potted_mangrove_propagule,potted_oak_sapling,potted_orange_tulip,potted_oxeye_daisy,potted_pink_tulip,potted_poppy,potted_red_mushroom," +
            "potted_red_tulip,potted_spruce_sapling,potted_torchflower,potted_warped_fungus,potted_warped_roots,potted_white_tulip,potted_wither_rose,powder_snow," +
            "powered_rail,pumpkin_stem,purple_candle,purple_carpet,rail,red_candle,red_carpet,red_mushroom,red_tulip,redstone_torch,redstone_wall_torch," +
            "redstone_wire,repeater,rose_bush,scaffolding,sea_pickle,skeleton_skull,skeleton_wall_skull,small_dripleaf,soul_torch,soul_wall_torch,spore_blossom," +
            "spruce_button,spruce_sapling,stone_button,sugar_cane,sunflower,sweet_berry_bush,torch,torchflower,torchflower_crop,tripwire,tripwire_hook,tube_coral," +
            "tube_coral_fan,tube_coral_wall_fan,twisting_vines,twisting_vines_plant,wall_torch,warped_button,warped_fungus,weeping_vines,weeping_vines_plant,wheat," +
            "white_candle,white_carpet,white_tulip,wither_rose,wither_skeleton_skull,wither_skeleton_wall_skull,yellow_candle,yellow_carpet,zombie_head," +
            "zombie_wall_head";

    private static Set<String> yielding;

    /** What a piston does to the game's blocks, those it doesn't merely push (every one of 1.21.1's: essais' explore BlockNumbers): the ones it breaks, the ones it can't move, the ones it pushes and doesn't pull. */
    private static final String BROKEN = "acacia_button,acacia_door,acacia_leaves,acacia_pressure_plate,acacia_sapling,allium,amethyst_cluster,attached_melon_stem,attached_pumpkin_stem,azalea," +
            "azalea_leaves,azure_bluet,bamboo,bamboo_button,bamboo_door,bamboo_pressure_plate,bamboo_sapling,beetroots,bell,big_dripleaf,big_dripleaf_stem,birch_button," +
            "birch_door,birch_leaves,birch_pressure_plate,birch_sapling,black_bed,black_candle,black_candle_cake,black_shulker_box,blue_bed,blue_candle,blue_candle_cake," +
            "blue_orchid,blue_shulker_box,brain_coral,brain_coral_fan,brain_coral_wall_fan,brown_bed,brown_candle,brown_candle_cake,brown_mushroom,brown_shulker_box," +
            "bubble_column,bubble_coral,bubble_coral_fan,bubble_coral_wall_fan,budding_amethyst,cactus,cake,candle,candle_cake,carrots,carved_pumpkin,cave_vines," +
            "cave_vines_plant,cherry_button,cherry_door,cherry_leaves,cherry_pressure_plate,cherry_sapling,chorus_flower,chorus_plant,cobweb,cocoa,comparator,copper_door," +
            "cornflower,creeper_head,creeper_wall_head,crimson_button,crimson_door,crimson_fungus,crimson_pressure_plate,crimson_roots,cyan_bed,cyan_candle,cyan_candle_cake," +
            "cyan_shulker_box,dandelion,dark_oak_button,dark_oak_door,dark_oak_leaves,dark_oak_pressure_plate,dark_oak_sapling,dead_bush,decorated_pot,dragon_egg," +
            "dragon_head,dragon_wall_head,exposed_copper_door,fern,fire,fire_coral,fire_coral_fan,fire_coral_wall_fan,flower_pot,flowering_azalea,flowering_azalea_leaves," +
            "frogspawn,glow_lichen,gray_bed,gray_candle,gray_candle_cake,gray_shulker_box,green_bed,green_candle,green_candle_cake,green_shulker_box,hanging_roots," +
            "heavy_weighted_pressure_plate,horn_coral,horn_coral_fan,horn_coral_wall_fan,iron_door,jack_o_lantern,jungle_button,jungle_door,jungle_leaves," +
            "jungle_pressure_plate,jungle_sapling,kelp,kelp_plant,ladder,lantern,large_amethyst_bud,large_fern,lava,lever,light_blue_bed,light_blue_candle," +
            "light_blue_candle_cake,light_blue_shulker_box,light_gray_bed,light_gray_candle,light_gray_candle_cake,light_gray_shulker_box,light_weighted_pressure_plate,lilac," +
            "lily_of_the_valley,lily_pad,lime_bed,lime_candle,lime_candle_cake,lime_shulker_box,magenta_bed,magenta_candle,magenta_candle_cake,magenta_shulker_box," +
            "mangrove_button,mangrove_door,mangrove_leaves,mangrove_pressure_plate,mangrove_propagule,medium_amethyst_bud,melon,melon_stem,moss_block,moss_carpet," +
            "nether_sprouts,nether_wart,oak_button,oak_door,oak_leaves,oak_pressure_plate,oak_sapling,orange_bed,orange_candle,orange_candle_cake,orange_shulker_box," +
            "orange_tulip,oxeye_daisy,oxidized_copper_door,peony,piglin_head,piglin_wall_head,pink_bed,pink_candle,pink_candle_cake,pink_petals,pink_shulker_box,pink_tulip," +
            "pitcher_crop,pitcher_plant,player_head,player_wall_head,pointed_dripstone,polished_blackstone_button,polished_blackstone_pressure_plate,poppy,potatoes," +
            "potted_acacia_sapling,potted_allium,potted_azalea_bush,potted_azure_bluet,potted_bamboo,potted_birch_sapling,potted_blue_orchid,potted_brown_mushroom," +
            "potted_cactus,potted_cherry_sapling,potted_cornflower,potted_crimson_fungus,potted_crimson_roots,potted_dandelion,potted_dark_oak_sapling,potted_dead_bush," +
            "potted_fern,potted_flowering_azalea_bush,potted_jungle_sapling,potted_lily_of_the_valley,potted_mangrove_propagule,potted_oak_sapling,potted_orange_tulip," +
            "potted_oxeye_daisy,potted_pink_tulip,potted_poppy,potted_red_mushroom,potted_red_tulip,potted_spruce_sapling,potted_torchflower,potted_warped_fungus," +
            "potted_warped_roots,potted_white_tulip,potted_wither_rose,pumpkin,pumpkin_stem,purple_bed,purple_candle,purple_candle_cake,purple_shulker_box,red_bed," +
            "red_candle,red_candle_cake,red_mushroom,red_shulker_box,red_tulip,redstone_torch,redstone_wall_torch,redstone_wire,repeater,rose_bush,scaffolding,sculk_vein," +
            "sea_pickle,seagrass,short_grass,shulker_box,skeleton_skull,skeleton_wall_skull,small_amethyst_bud,small_dripleaf,snow,soul_fire,soul_lantern,soul_torch," +
            "soul_wall_torch,spore_blossom,spruce_button,spruce_door,spruce_leaves,spruce_pressure_plate,spruce_sapling,stone_button,stone_pressure_plate,structure_void," +
            "sugar_cane,sunflower,suspicious_gravel,suspicious_sand,sweet_berry_bush,tall_grass,tall_seagrass,torch,torchflower,torchflower_crop,tripwire,tripwire_hook," +
            "tube_coral,tube_coral_fan,tube_coral_wall_fan,turtle_egg,twisting_vines,twisting_vines_plant,vine,wall_torch,warped_button,warped_door,warped_fungus," +
            "warped_pressure_plate,warped_roots,water,waxed_copper_door,waxed_exposed_copper_door,waxed_oxidized_copper_door,waxed_weathered_copper_door,weathered_copper_door," +
            "weeping_vines,weeping_vines_plant,wheat,white_bed,white_candle,white_candle_cake,white_shulker_box,white_tulip,wither_rose,wither_skeleton_skull," +
            "wither_skeleton_wall_skull,yellow_bed,yellow_candle,yellow_candle_cake,yellow_shulker_box,zombie_head,zombie_wall_head";
    private static final Set<String> UNMOVED = Set.of("anvil", "barrier", "chipped_anvil", "damaged_anvil", "end_gateway", "end_portal", "grindstone", "lodestone", "moving_piston", "nether_portal", "piston", "piston_head", "sticky_piston");
    private static final Set<String> PUSHED = Set.of("black_glazed_terracotta", "blue_glazed_terracotta", "brown_glazed_terracotta", "cyan_glazed_terracotta", "gray_glazed_terracotta", "green_glazed_terracotta", "light_blue_glazed_terracotta", "light_gray_glazed_terracotta", "lime_glazed_terracotta", "magenta_glazed_terracotta", "orange_glazed_terracotta", "pink_glazed_terracotta", "purple_glazed_terracotta", "red_glazed_terracotta", "white_glazed_terracotta", "yellow_glazed_terracotta");

    private static Set<String> broken;

    /** What a piston does to a block of the game's; to one Minecraft has had since 1.21.1, or another mod's, isn't known. */
    public static synchronized net.minecraft.world.level.material.PushReaction pushed(Block block) {
        if (broken == null) broken = new java.util.HashSet<>(Arrays.asList(BROKEN.split(",")));
        net.minecraft.resources.ResourceLocation id = block.horizonId();
        if (!id.getNamespace().equals("minecraft") || !HorizonRegistries.gameBlock(id.toString())) throw new UnsupportedOperationException("what a piston does to " + id + " isn't known (horizon-port-neoforge)");
        String name = id.getPath();
        return broken.contains(name) ? net.minecraft.world.level.material.PushReaction.DESTROY : UNMOVED.contains(name) ? net.minecraft.world.level.material.PushReaction.BLOCK
                : PUSHED.contains(name) ? net.minecraft.world.level.material.PushReaction.PUSH_ONLY : net.minecraft.world.level.material.PushReaction.NORMAL;
    }

    /** The game's blocks that occlude without being drawn as whole opaque cubes, by how their names end: every one of 1.21.1's so named does (essais' explore Occlude). */
    private static final String[] PARTLY = {"_stairs", "_slab", "_wall", "_fence", "_fence_gate", "_carpet", "candle_cake", "_skull", "_head", "anvil", "chest", "sculk_sensor"};
    /** And the others, by their names. */
    private static final java.util.Set<String> PARTLY_NAMED = java.util.Set.of("bell", "big_dripleaf", "cactus", "cake", "comparator", "composter", "daylight_detector", "dirt_path", "enchanting_table",
            "end_portal_frame", "farmland", "grindstone", "heavy_core", "lectern", "piston", "powder_snow", "repeater", "sculk_shrieker", "snow", "sticky_piston", "stonecutter");

    /** Whether a block of the game's occludes (canOcclude): each that some state of draws as a whole opaque cube does (Horizon's is_solid_render), and those above; no other of 1.21.1's. */
    public static boolean occludes(BlockState state) {
        String id = String.valueOf(state.getBlock().horizonId()), name = id.substring(id.indexOf(':') + 1);
        if (id.startsWith("minecraft:")) {
            if (PARTLY_NAMED.contains(name)) return true;
            for (String end : PARTLY) if (name.endsWith(end)) return true;
        }
        return state.isSolidRender(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, net.minecraft.core.BlockPos.ZERO);
    }

    /** Whether a fluid takes the place of a block of the game's that a block doesn't replace. One Minecraft has had since 1.21.1, or another mod's, isn't known. */
    public static synchronized boolean fluidReplaces(Block block) {
        if (yielding == null) yielding = new java.util.HashSet<>(Arrays.asList(YIELDING.split(",")));
        net.minecraft.resources.ResourceLocation id = block.horizonId();
        if (!id.getNamespace().equals("minecraft") || !HorizonRegistries.gameBlock(id.toString())) {
            throw new UnsupportedOperationException("whether a fluid takes the place of " + id + " isn't known (horizon-port-neoforge)");
        }
        return yielding.contains(id.getPath());
    }

    /** The game's blocks that may be waterlogged, from the facts (HorizonRegistries.known): what one is has to be known before a world answers. */
    private static Set<String> waterlogged = Set.of();

    public static synchronized void waterlogged(Set<String> ids) {
        waterlogged = ids;
    }

    /** The properties of the block being made: its constructor asks for them before it has fields of its own. */
    private static List<Property<?>> making = List.of();

    /**
     * A block for an id, its states as Horizon says ("states"); when no world answers (the mod is loading), one state, and
     * the others once one does (restate).
     */
    public static synchronized Block make(String id) {
        String said = HorizonWorld.states(id);
        making = said == null ? List.of() : properties(said);
        try {
            boolean logged = said == null ? waterlogged.contains(id) : making.contains(WATERLOGGED);
            Block made = HorizonRegistries.horizonMade(id);
            if (made == null) made = id.equals("minecraft:tnt") ? new Tnt() : logged ? new Logged() : GIVES.contains(id) ? new Giving() : TAKES.contains(id) ? new Taking() : new Theirs();
            if (said != null) settle(made, said);
            made.horizonUnstated = said == null;
            if (said != null) HorizonRegistries.metBlock(id);
            return made;
        } finally {
            making = List.of();
        }
    }

    static void add(StateDefinition.Builder<Block, BlockState> builder) {
        for (Property<?> p : making) builder.add(p);
    }

    /** Its default state, Horizon's. */
    private static void settle(Block block, String said) {
        block.horizonStated = said;
        String text = said.substring(said.indexOf(';') + 1);
        BlockState state = find(block, text);
        if (state != null) block.registerDefaultState(state);
    }

    /** "name=value|value,name=...;default state": the properties. */
    private static List<Property<?>> properties(String said) {
        List<Property<?>> out = new ArrayList<>();
        String text = said.substring(0, said.indexOf(';'));
        if (text.isEmpty()) return out;
        for (String one : text.split(",")) {
            int eq = one.indexOf('=');
            out.add(property(one.substring(0, eq), Arrays.asList(one.substring(eq + 1).split("\\|"))));
        }
        return out;
    }

    private static Property<?> property(String name, List<String> values) {
        if (values.size() == 2 && values.contains("true") && values.contains("false")) return BooleanProperty.create(name);
        boolean numbers = true;
        for (String v : values) numbers &= number(v);
        if (numbers && values.size() > 1) {
            int least = Integer.parseInt(values.get(0)), most = least;
            for (String v : values) {
                least = Math.min(least, Integer.parseInt(v));
                most = Math.max(most, Integer.parseInt(v));
            }
            if (most - least + 1 == values.size()) return IntegerProperty.create(name, least, most);
        }
        for (Property<?> known : List.of(BlockStateProperties.DOUBLE_BLOCK_HALF, BlockStateProperties.BED_PART)) if (known.getName().equals(name) && names(known).equals(values)) return known;
        if (name.equals("facing")) {
            List<Direction> directions = new ArrayList<>();
            for (String v : values) for (Direction d : Direction.values()) if (d.getSerializedName().equals(v)) directions.add(d);
            if (directions.size() == values.size()) return DirectionProperty.create(name, directions);
        }
        return HorizonNamedProperty.create(name, values);
    }

    private static boolean number(String text) {
        for (int i = 0; i < text.length(); i++) if (text.charAt(i) < '0' || text.charAt(i) > '9') return false;
        return !text.isEmpty() && text.length() < 9;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static List<String> names(Property known) {
        List<String> out = new ArrayList<>();
        for (Object v : known.getPossibleValues()) out.add(known.getName((Comparable) v));
        return out;
    }

    /** The states met, by their texts. */
    private static final Map<String, BlockState> STATES = new HashMap<>();

    /**
     * The state of a text ("id" or "id[name=value,...]", as Horizon writes one), the same object each time: of the mod's own
     * block, or of one made for the id. A block whose states weren't known when it was made gets them now. One Horizon
     * writes otherwise than the block's own properties is its default state, as before.
     */
    public static synchronized BlockState state(String text) {
        BlockState met = STATES.get(text);
        if (met != null) return met;
        int bracket = text.indexOf('[');
        Block block = HorizonRegistries.block(bracket < 0 ? text : text.substring(0, bracket));
        BlockState state = find(block, text);
        if (state == null && block.horizonOther()) {
            restate(block);
            state = find(block, text);
        }
        if (state == null) return block.defaultBlockState();
        STATES.put(text, state);
        return state;
    }

    /**
     * The state one of the game's classes puts a block in as it is placed (Block.getStateForPlacement: which way a door opens, how a fence joins), for a mod's block of that class: Horizon's own says it, by
     * the game's block the mod's is declared like. Null: it doesn't go there. Refused where no world answers (a client's).
     */
    public static BlockState stands(Block block, net.minecraft.world.item.context.BlockPlaceContext context) {
        net.minecraft.core.BlockPos at = context.getClickedPos();
        net.minecraft.world.phys.Vec3 hit = context.getClickLocation();
        net.minecraft.world.entity.player.Player player = context.getPlayer();
        String told = HorizonWorld.ask(context.getLevel(), "stands " + block.horizonId() + " " + at.getX() + " " + at.getY() + " " + at.getZ() + " " + context.getClickedFace().ordinal() + " " + hit.x + " " + hit.y + " " + hit.z
                + " " + context.isInside() + " " + context.getRotation() + " " + (player == null ? 0 : player.getXRot()) + " " + context.isSecondaryUseActive() + " " + context.replacingClickedOnBlock()
                + " " + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(context.getItemInHand().getItem()));
        if (told == null || told.isEmpty()) throw net.minecraft.HorizonRefused.of(block.getClass().getName() + ".getStateForPlacement, as the game's class has it");
        return told.equals("-") ? null : state(told);
    }

    /** Whether one of the game's classes lets a block stay where it is (BlockBehaviour.canSurvive: a door on what bears it), for a mod's block of that class: Horizon's own says it, as `stands`. */
    public static boolean survives(BlockState state, net.minecraft.world.level.LevelReader level, net.minecraft.core.BlockPos pos) {
        String told = HorizonWorld.ask(level, "survives " + pos.getX() + " " + pos.getY() + " " + pos.getZ() + " " + text(state));
        if (told == null || told.isEmpty()) throw net.minecraft.HorizonRefused.of(state.getBlock().getClass().getName() + ".canSurvive, as the game's class has it");
        return told.equals("true");
    }

    /** The states of a block of the game's as Horizon says them now: one made while no world answered gets its own; as it was while none does. */
    static synchronized void restate(Block block) {
        String said = HorizonWorld.states(String.valueOf(block.horizonId()));
        // Made of that already, by another thread while the world was asked: its states stay the same objects.
        if (said == null || said.equals(block.horizonStated)) return;
        HorizonRegistries.metBlock(String.valueOf(block.horizonId()));
        making = properties(said);
        try {
            StateDefinition.Builder<Block, BlockState> builder = new StateDefinition.Builder<>(block);
            add(builder);
            block.horizonRestate(builder.horizonCreate(BlockState::new));
            settle(block, said);
        } finally {
            making = List.of();
        }
    }

    /** The block's state of exactly those values; null when it has none. */
    private static BlockState find(Block block, String text) {
        int bracket = text.indexOf('[');
        Map<String, String> given = new LinkedHashMap<>();
        if (bracket >= 0) {
            for (String pair : text.substring(bracket + 1, text.length() - 1).split(",")) {
                int eq = pair.indexOf('=');
                if (eq > 0) given.put(pair.substring(0, eq), pair.substring(eq + 1));
            }
        }
        for (BlockState state : block.getStateDefinition().horizonStates()) if (matches(state, given)) return state;
        return null;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static boolean matches(BlockState state, Map<String, String> given) {
        if (state.getValues().size() != given.size()) return false;
        for (Map.Entry<Property<?>, Comparable<?>> e : state.getValues().entrySet()) {
            Property p = e.getKey();
            if (!p.getName((Comparable) e.getValue()).equals(given.get(p.getName()))) return false;
        }
        return true;
    }

    private static final float[] PLAIN = {0.6F, 1.0F, 1.0F}, ICE = {0.98F, 1.0F, 1.0F}, BLUE_ICE = {0.989F, 1.0F, 1.0F}, SLIME = {0.8F, 1.0F, 1.0F}, SOUL_SAND = {0.6F, 0.4F, 1.0F}, HONEY = {0.6F, 0.4F, 0.5F};

    /** How one slides on one of the game's, how fast one walks there and how high one jumps (observed of all 1060: essais' explore BlockNumbers). */
    static float[] walked(Block block) {
        return switch (String.valueOf(block.horizonId())) {
            case "minecraft:ice", "minecraft:packed_ice", "minecraft:frosted_ice" -> ICE;
            case "minecraft:blue_ice" -> BLUE_ICE;
            case "minecraft:slime_block" -> SLIME;
            case "minecraft:soul_sand" -> SOUL_SAND;
            case "minecraft:honey_block" -> HONEY;
            default -> PLAIN;
        };
    }

    /** A state's text, as Horizon reads one. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static String text(BlockState state) {
        StringBuilder b = new StringBuilder(String.valueOf(state.getBlock().horizonId()));
        boolean first = true;
        for (Map.Entry<Property<?>, Comparable<?>> e : state.getValues().entrySet()) {
            Property p = e.getKey();
            b.append(first ? '[' : ',').append(p.getName()).append('=').append(p.getName((Comparable) e.getValue()));
            first = false;
        }
        return first ? b.toString() : b.append(']').toString();
    }

    /** Observed on every state of 1.21.1's: water's and lava's by their level, water where it is waterlogged or grows. */
    public static FluidState fluid(BlockState state) {
        String id = String.valueOf(state.getBlock().horizonId());
        if (id.equals("minecraft:water") || id.equals("minecraft:lava")) {
            FlowingFluid still = id.equals("minecraft:water") ? Fluids.WATER : Fluids.LAVA;
            Property<?> level = state.getBlock().getStateDefinition().getProperty("level");
            if (!(level instanceof IntegerProperty number)) throw new UnsupportedOperationException("the level of " + state + " isn't known (horizon-port-neoforge)");
            int down = state.getValue(number);
            if (down == 0) return still.getSource(false);
            return still.getFlowing(down >= 8 ? 8 : 8 - down, down >= 8);
        }
        if (WATER.contains(id) || state.hasProperty(WATERLOGGED) && state.getValue(WATERLOGGED)) return Fluids.WATER.getSource(false);
        return Fluids.EMPTY.defaultFluidState();
    }

    /** Observed: of the game's blocks these alone. */
    public static boolean liquid(BlockState state) {
        return Set.of("minecraft:water", "minecraft:lava", "minecraft:bubble_column").contains(String.valueOf(state.getBlock().horizonId()));
    }

    private static final Map<BlockState, String[]> SAID = new java.util.IdentityHashMap<>();

    /**
     * What Horizon says of a state of its game's: whether it can be replaced, how hard it is, its light; null when no world answers.
     * Asked with nothing held: a thread of the mod's own waits for the server's next tick there, which may ask the same.
     */
    public static String[] said(BlockState state) {
        synchronized (SAID) {
            String[] said = SAID.get(state);
            if (said != null) return said;
        }
        String text = HorizonWorld.stateInfo(text(state));
        if (text == null) return null;
        String[] said = text.split(" ");
        synchronized (SAID) {
            SAID.put(state, said);
        }
        return said;
    }

    // ---- what a bucket takes and gives ----

    /** The bucket of a block's fluid taken out of the world, the block without it left there; an empty stack when it has none to give (observed). */
    static ItemStack taken(Player player, LevelAccessor level, BlockPos pos, BlockState state) {
        String id = String.valueOf(state.getBlock().horizonId());
        BlockState air = HorizonRegistries.block("minecraft:air").defaultBlockState();
        if (id.equals("minecraft:powder_snow")) throw new UnsupportedOperationException("taking powder snow up isn't modelled (horizon-port-neoforge)");
        FluidState fluid = fluid(state);
        if (fluid.isEmpty() || !fluid.isSource()) return ItemStack.EMPTY;
        if (GIVES.contains(id)) {
            level.setBlock(pos, air, 11);
        } else {
            // A barrier gives its water to a creative player alone, and none is one here.
            if (id.equals("minecraft:barrier") && player == null) return ItemStack.EMPTY;
            level.setBlock(pos, state.setValue(WATERLOGGED, false), 3);
        }
        return new ItemStack(fluid.getType().getBucket());
    }

    /** Observed: water alone, whether it holds some already or not; a barrier's, a creative player's. */
    static boolean takes(Player player, BlockState state, Fluid fluid) {
        return state.hasProperty(WATERLOGGED) && fluid == Fluids.WATER && !(player == null && String.valueOf(state.getBlock().horizonId()).equals("minecraft:barrier"));
    }

    /**
     * Observed: false for one that doesn't take it or holds some already. TODO taking it: the game sets it waterlogged and
     * asks for the water's next step there, which no hook of Horizon's schedules from a block entity's tick.
     */
    static boolean placed(BlockState state, FluidState fluid) {
        if (!takes(null, state, fluid.getType()) || state.getValue(WATERLOGGED)) return false;
        throw new UnsupportedOperationException(fluid.getType() + " put into " + state + " isn't modelled: its next step can't be scheduled (horizon-port-neoforge)");
    }

    /** What one of the game's does when a block beside it changes is Horizon's to run. */
    public static void told(Block block, BlockState state, net.minecraft.world.level.Level level, BlockPos pos, Block neighborBlock, boolean movedByPiston) {
        if (level == null || String.valueOf(block.horizonId()).equals("minecraft:air")) return;
        if (movedByPiston) throw new UnsupportedOperationException(state + " told of a block a piston moved isn't modelled (horizon-port-neoforge)");
        HorizonWorld.neighbour(level, pos, neighborBlock);
    }

    /** One of the game's of no class a mod names. */
    static class Theirs extends Block {
        Theirs() {
            super(BlockBehaviour.Properties.of());
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            add(builder);
        }

        private boolean is(String id) {
            return id.equals(String.valueOf(horizonId()));
        }

        /** Told of a block beside it, as the level tells it (Level.neighborChanged): the state is the one there, which a mod has just read. */
        @Override
        protected void neighborChanged(BlockState state, net.minecraft.world.level.Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
            told(this, state, level, pos, neighborBlock, movedByPiston);
        }

        /** Observed on every state (essais' explore WeakChanges): a comparator alone hears a change through a solid block. */
        @Override
        public boolean getWeakChanges(BlockState state, net.minecraft.world.level.LevelReader level, BlockPos pos) {
            return is("minecraft:comparator");
        }

        /** Observed (essais' explore WeakChanges2): a comparator hears of one at its own height as of a block beside it that changed, wherever it is; the others don't. */
        @Override
        public void onNeighborChange(BlockState state, net.minecraft.world.level.LevelReader level, BlockPos pos, BlockPos neighbor) {
            if (!is("minecraft:comparator") || pos.getY() != neighbor.getY() || !(level instanceof net.minecraft.world.level.Level world)) return;
            neighborChanged(state, world, pos, world.getBlockState(neighbor).getBlock(), neighbor, false);
        }
    }

    /** One that may be waterlogged. */
    static final class Logged extends Theirs implements BucketPickup, LiquidBlockContainer {
        @Override
        public ItemStack pickupBlock(Player player, LevelAccessor level, BlockPos pos, BlockState state) {
            return taken(player, level, pos, state);
        }

        @Override
        public java.util.Optional<net.minecraft.sounds.SoundEvent> getPickupSound() {
            return Fluids.WATER.getPickupSound();
        }

        @Override
        public boolean canPlaceLiquid(Player player, BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
            return takes(player, state, fluid);
        }

        @Override
        public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluid) {
            return placed(state, fluid);
        }
    }

    /** One a bucket takes whole: water, lava, a bubble column, powder snow. */
    static final class Giving extends Theirs implements BucketPickup {
        @Override
        public ItemStack pickupBlock(Player player, LevelAccessor level, BlockPos pos, BlockState state) {
            return taken(player, level, pos, state);
        }

        @Override
        public java.util.Optional<net.minecraft.sounds.SoundEvent> getPickupSound() {
            if (String.valueOf(horizonId()).equals("minecraft:powder_snow")) throw new UnsupportedOperationException("powder snow's sound isn't modelled (horizon-port-neoforge)");
            return (String.valueOf(horizonId()).equals("minecraft:lava") ? Fluids.LAVA : Fluids.WATER).getPickupSound();
        }
    }

    static final class Tnt extends TntBlock {
        Tnt() {
            super(BlockBehaviour.Properties.of());
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            add(builder);
        }
    }

    /**
     * Whether what is placed there takes the place of a block of the game's (observed on every state of 1.21.1's, clicked on each face, with
     * its own item, another's and none: essais' explore Replace): when it is replaceable, and not by its own item. A vein of sculk always
     * is, snow only a layer deep. Those that pile up on themselves (slabs, candles, petals...) are the game's own to place: refused.
     */
    public static boolean replaced(BlockState state, ItemStack placed) {
        String id = String.valueOf(state.getBlock().horizonId());
        if (!placed.isEmpty() && placed.is(state.getBlock().asItem())) {
            if (id.endsWith("_slab") || id.endsWith("candle") || PILES.contains(id)) throw new UnsupportedOperationException("whether another " + id + " goes there with it isn't modelled (horizon-port-neoforge)");
            return false;
        }
        if (id.equals("minecraft:sculk_vein")) return true;
        if (id.equals("minecraft:snow")) return text(state).equals("minecraft:snow[layers=1]");
        return state.canBeReplaced();
    }

    private static final Set<String> PILES = Set.of("minecraft:glow_lichen", "minecraft:pink_petals", "minecraft:scaffolding", "minecraft:sculk_vein", "minecraft:sea_pickle", "minecraft:snow", "minecraft:turtle_egg",
            "minecraft:vine");

    /** One that grows in water: it takes no fluid (observed). */
    static final class Taking extends Theirs implements LiquidBlockContainer {
        @Override
        public boolean canPlaceLiquid(Player player, BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
            return false;
        }

        @Override
        public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluid) {
            return false;
        }
    }
}
