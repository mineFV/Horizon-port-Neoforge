package net.minecraft.world.level.block.state.properties;

/**
 * The stand-in for the game's BlockStateProperties: FACING's
 * order is the one NeoForge's error message gives (`dump`'s exporter, texts.missing_property); HORIZONTAL_FACING's is
 * checked the same way (texts.horizontal_facing).
 */
public class BlockStateProperties {
    public static final BooleanProperty ENABLED = BooleanProperty.create("enabled");
    public static final BooleanProperty FALLING = BooleanProperty.create("falling");
    public static final BooleanProperty LIT = BooleanProperty.create("lit");
    public static final BooleanProperty POWERED = BooleanProperty.create("powered");
    public static final BooleanProperty OPEN = BooleanProperty.create("open");
    // Each enum's constants given in their order, as create(name, class) takes them: asking a class for its constants
    // (getEnumConstants) would need every enum's values() in the translation, and this class is initialized everywhere.
    public static final EnumProperty<net.minecraft.core.Direction.Axis> AXIS = EnumProperty.create("axis", net.minecraft.core.Direction.Axis.class, net.minecraft.core.Direction.Axis.X,
            net.minecraft.core.Direction.Axis.Y, net.minecraft.core.Direction.Axis.Z);
    public static final EnumProperty<DoubleBlockHalf> DOUBLE_BLOCK_HALF = EnumProperty.create("half", DoubleBlockHalf.class, DoubleBlockHalf.UPPER, DoubleBlockHalf.LOWER);
    public static final EnumProperty<BedPart> BED_PART = EnumProperty.create("part", BedPart.class, BedPart.HEAD, BedPart.FOOT);
    /** A flowing fluid's level (observed: FluidProbe). */
    public static final IntegerProperty LEVEL_FLOWING = IntegerProperty.create("level", 1, 8);
    /** A fluid's block's, or a light's. */
    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, 15);
    public static final DirectionProperty FACING = DirectionProperty.create("facing",
            net.minecraft.core.Direction.NORTH, net.minecraft.core.Direction.EAST, net.minecraft.core.Direction.SOUTH, net.minecraft.core.Direction.WEST,
            net.minecraft.core.Direction.UP, net.minecraft.core.Direction.DOWN);
    /** Observed (texts.horizontal_facing): the horizontal directions in Direction's order, north, south, west, east. */
    public static final DirectionProperty HORIZONTAL_FACING = DirectionProperty.create("facing", d -> d.getAxis().isHorizontal());

    public static final BooleanProperty WATERLOGGED = BooleanProperty.create("waterlogged");
    /** Observed (probe/PlacingProbe): how full a cauldron is. */
    public static final IntegerProperty LEVEL_CAULDRON = IntegerProperty.create("level", 1, 3);

    // The others (observed: essais' explore Properties). Those with a name alone, or a name and two numbers, go with a translation where something reads them (Library.named).
    public static final BooleanProperty ATTACHED = named("attached");
    public static final BooleanProperty BOTTOM = named("bottom");
    public static final BooleanProperty CONDITIONAL = named("conditional");
    public static final BooleanProperty DISARMED = named("disarmed");
    public static final BooleanProperty DRAG = named("drag");
    public static final BooleanProperty EXTENDED = named("extended");
    public static final BooleanProperty EYE = named("eye");
    public static final BooleanProperty HANGING = named("hanging");
    public static final BooleanProperty HAS_BOTTLE_0 = named("has_bottle_0");
    public static final BooleanProperty HAS_BOTTLE_1 = named("has_bottle_1");
    public static final BooleanProperty HAS_BOTTLE_2 = named("has_bottle_2");
    public static final BooleanProperty HAS_RECORD = named("has_record");
    public static final BooleanProperty HAS_BOOK = named("has_book");
    public static final BooleanProperty INVERTED = named("inverted");
    public static final BooleanProperty IN_WALL = named("in_wall");
    public static final BooleanProperty LOCKED = named("locked");
    public static final BooleanProperty OCCUPIED = named("occupied");
    public static final BooleanProperty PERSISTENT = named("persistent");
    public static final BooleanProperty SHORT = named("short");
    public static final BooleanProperty SIGNAL_FIRE = named("signal_fire");
    public static final BooleanProperty SNOWY = named("snowy");
    public static final BooleanProperty TRIGGERED = named("triggered");
    public static final BooleanProperty UNSTABLE = named("unstable");
    public static final BooleanProperty BERRIES = named("berries");
    public static final BooleanProperty BLOOM = named("bloom");
    public static final BooleanProperty SHRIEKING = named("shrieking");
    public static final BooleanProperty CAN_SUMMON = named("can_summon");
    public static final EnumProperty<net.minecraft.core.Direction.Axis> HORIZONTAL_AXIS = EnumProperty.create("axis", net.minecraft.core.Direction.Axis.class, net.minecraft.core.Direction.Axis.X, net.minecraft.core.Direction.Axis.Z);
    public static final BooleanProperty UP = named("up");
    public static final BooleanProperty DOWN = named("down");
    public static final BooleanProperty NORTH = named("north");
    public static final BooleanProperty EAST = named("east");
    public static final BooleanProperty SOUTH = named("south");
    public static final BooleanProperty WEST = named("west");
    public static final DirectionProperty FACING_HOPPER = DirectionProperty.create("facing", net.minecraft.core.Direction.DOWN, net.minecraft.core.Direction.NORTH, net.minecraft.core.Direction.SOUTH, net.minecraft.core.Direction.WEST, net.minecraft.core.Direction.EAST);
    public static final IntegerProperty FLOWER_AMOUNT = namedNumber("flower_amount 1 4");
    public static final EnumProperty<net.minecraft.core.FrontAndTop> ORIENTATION = EnumProperty.create("orientation", net.minecraft.core.FrontAndTop.class, net.minecraft.core.FrontAndTop.DOWN_EAST, net.minecraft.core.FrontAndTop.DOWN_NORTH, net.minecraft.core.FrontAndTop.DOWN_SOUTH, net.minecraft.core.FrontAndTop.DOWN_WEST, net.minecraft.core.FrontAndTop.UP_EAST, net.minecraft.core.FrontAndTop.UP_NORTH, net.minecraft.core.FrontAndTop.UP_SOUTH, net.minecraft.core.FrontAndTop.UP_WEST, net.minecraft.core.FrontAndTop.WEST_UP, net.minecraft.core.FrontAndTop.EAST_UP, net.minecraft.core.FrontAndTop.NORTH_UP, net.minecraft.core.FrontAndTop.SOUTH_UP);
    public static final EnumProperty<AttachFace> ATTACH_FACE = EnumProperty.create("face", AttachFace.class, AttachFace.FLOOR, AttachFace.WALL, AttachFace.CEILING);
    public static final EnumProperty<BellAttachType> BELL_ATTACHMENT = EnumProperty.create("attachment", BellAttachType.class, BellAttachType.FLOOR, BellAttachType.CEILING, BellAttachType.SINGLE_WALL, BellAttachType.DOUBLE_WALL);
    public static final EnumProperty<WallSide> EAST_WALL = EnumProperty.create("east", WallSide.class, WallSide.NONE, WallSide.LOW, WallSide.TALL);
    public static final EnumProperty<WallSide> NORTH_WALL = EnumProperty.create("north", WallSide.class, WallSide.NONE, WallSide.LOW, WallSide.TALL);
    public static final EnumProperty<WallSide> SOUTH_WALL = EnumProperty.create("south", WallSide.class, WallSide.NONE, WallSide.LOW, WallSide.TALL);
    public static final EnumProperty<WallSide> WEST_WALL = EnumProperty.create("west", WallSide.class, WallSide.NONE, WallSide.LOW, WallSide.TALL);
    public static final EnumProperty<RedstoneSide> EAST_REDSTONE = EnumProperty.create("east", RedstoneSide.class, RedstoneSide.UP, RedstoneSide.SIDE, RedstoneSide.NONE);
    public static final EnumProperty<RedstoneSide> NORTH_REDSTONE = EnumProperty.create("north", RedstoneSide.class, RedstoneSide.UP, RedstoneSide.SIDE, RedstoneSide.NONE);
    public static final EnumProperty<RedstoneSide> SOUTH_REDSTONE = EnumProperty.create("south", RedstoneSide.class, RedstoneSide.UP, RedstoneSide.SIDE, RedstoneSide.NONE);
    public static final EnumProperty<RedstoneSide> WEST_REDSTONE = EnumProperty.create("west", RedstoneSide.class, RedstoneSide.UP, RedstoneSide.SIDE, RedstoneSide.NONE);
    public static final EnumProperty<Half> HALF = EnumProperty.create("half", Half.class, Half.TOP, Half.BOTTOM);
    public static final EnumProperty<RailShape> RAIL_SHAPE = EnumProperty.create("shape", RailShape.class, RailShape.NORTH_SOUTH, RailShape.EAST_WEST, RailShape.ASCENDING_EAST, RailShape.ASCENDING_WEST, RailShape.ASCENDING_NORTH, RailShape.ASCENDING_SOUTH, RailShape.SOUTH_EAST, RailShape.SOUTH_WEST, RailShape.NORTH_WEST, RailShape.NORTH_EAST);
    public static final EnumProperty<RailShape> RAIL_SHAPE_STRAIGHT = EnumProperty.create("shape", RailShape.class, RailShape.NORTH_SOUTH, RailShape.EAST_WEST, RailShape.ASCENDING_EAST, RailShape.ASCENDING_WEST, RailShape.ASCENDING_NORTH, RailShape.ASCENDING_SOUTH);
    public static final IntegerProperty AGE_1 = namedNumber("age 0 1");
    public static final IntegerProperty AGE_2 = namedNumber("age 0 2");
    public static final IntegerProperty AGE_3 = namedNumber("age 0 3");
    public static final IntegerProperty AGE_4 = namedNumber("age 0 4");
    public static final IntegerProperty AGE_5 = namedNumber("age 0 5");
    public static final IntegerProperty AGE_7 = namedNumber("age 0 7");
    public static final IntegerProperty AGE_15 = namedNumber("age 0 15");
    public static final IntegerProperty AGE_25 = namedNumber("age 0 25");
    public static final IntegerProperty BITES = namedNumber("bites 0 6");
    public static final IntegerProperty CANDLES = namedNumber("candles 1 4");
    public static final IntegerProperty DELAY = namedNumber("delay 1 4");
    public static final IntegerProperty DISTANCE = namedNumber("distance 1 7");
    public static final IntegerProperty EGGS = namedNumber("eggs 1 4");
    public static final IntegerProperty HATCH = namedNumber("hatch 0 2");
    public static final IntegerProperty LAYERS = namedNumber("layers 1 8");
    public static final IntegerProperty LEVEL_COMPOSTER = namedNumber("level 0 8");
    public static final IntegerProperty LEVEL_HONEY = namedNumber("honey_level 0 5");
    public static final IntegerProperty MOISTURE = namedNumber("moisture 0 7");
    public static final IntegerProperty NOTE = namedNumber("note 0 24");
    public static final IntegerProperty PICKLES = namedNumber("pickles 1 4");
    public static final IntegerProperty POWER = namedNumber("power 0 15");
    public static final IntegerProperty STAGE = namedNumber("stage 0 1");
    public static final IntegerProperty STABILITY_DISTANCE = namedNumber("distance 0 7");
    public static final IntegerProperty RESPAWN_ANCHOR_CHARGES = namedNumber("charges 0 4");
    public static final IntegerProperty ROTATION_16 = namedNumber("rotation 0 15");
    public static final EnumProperty<ChestType> CHEST_TYPE = EnumProperty.create("type", ChestType.class, ChestType.SINGLE, ChestType.LEFT, ChestType.RIGHT);
    public static final EnumProperty<ComparatorMode> MODE_COMPARATOR = EnumProperty.create("mode", ComparatorMode.class, ComparatorMode.COMPARE, ComparatorMode.SUBTRACT);
    public static final EnumProperty<DoorHingeSide> DOOR_HINGE = EnumProperty.create("hinge", DoorHingeSide.class, DoorHingeSide.LEFT, DoorHingeSide.RIGHT);
    public static final EnumProperty<NoteBlockInstrument> NOTEBLOCK_INSTRUMENT = EnumProperty.create("instrument", NoteBlockInstrument.class, NoteBlockInstrument.HARP, NoteBlockInstrument.BASEDRUM, NoteBlockInstrument.SNARE, NoteBlockInstrument.HAT, NoteBlockInstrument.BASS, NoteBlockInstrument.FLUTE, NoteBlockInstrument.BELL, NoteBlockInstrument.GUITAR, NoteBlockInstrument.CHIME, NoteBlockInstrument.XYLOPHONE, NoteBlockInstrument.IRON_XYLOPHONE, NoteBlockInstrument.COW_BELL, NoteBlockInstrument.DIDGERIDOO, NoteBlockInstrument.BIT, NoteBlockInstrument.BANJO, NoteBlockInstrument.PLING, NoteBlockInstrument.ZOMBIE, NoteBlockInstrument.SKELETON, NoteBlockInstrument.CREEPER, NoteBlockInstrument.DRAGON, NoteBlockInstrument.WITHER_SKELETON, NoteBlockInstrument.PIGLIN, NoteBlockInstrument.CUSTOM_HEAD);
    public static final EnumProperty<PistonType> PISTON_TYPE = EnumProperty.create("type", PistonType.class, PistonType.DEFAULT, PistonType.STICKY);
    public static final EnumProperty<SlabType> SLAB_TYPE = EnumProperty.create("type", SlabType.class, SlabType.TOP, SlabType.BOTTOM, SlabType.DOUBLE);
    public static final EnumProperty<StairsShape> STAIRS_SHAPE = EnumProperty.create("shape", StairsShape.class, StairsShape.STRAIGHT, StairsShape.INNER_LEFT, StairsShape.INNER_RIGHT, StairsShape.OUTER_LEFT, StairsShape.OUTER_RIGHT);
    public static final EnumProperty<StructureMode> STRUCTUREBLOCK_MODE = EnumProperty.create("mode", StructureMode.class, StructureMode.SAVE, StructureMode.LOAD, StructureMode.CORNER, StructureMode.DATA);
    public static final EnumProperty<BambooLeaves> BAMBOO_LEAVES = EnumProperty.create("leaves", BambooLeaves.class, BambooLeaves.NONE, BambooLeaves.SMALL, BambooLeaves.LARGE);
    public static final EnumProperty<Tilt> TILT = EnumProperty.create("tilt", Tilt.class, Tilt.NONE, Tilt.UNSTABLE, Tilt.PARTIAL, Tilt.FULL);
    public static final DirectionProperty VERTICAL_DIRECTION = DirectionProperty.create("vertical_direction", net.minecraft.core.Direction.UP, net.minecraft.core.Direction.DOWN);
    public static final EnumProperty<DripstoneThickness> DRIPSTONE_THICKNESS = EnumProperty.create("thickness", DripstoneThickness.class, DripstoneThickness.TIP_MERGE, DripstoneThickness.TIP, DripstoneThickness.FRUSTUM, DripstoneThickness.MIDDLE, DripstoneThickness.BASE);
    public static final EnumProperty<SculkSensorPhase> SCULK_SENSOR_PHASE = EnumProperty.create("sculk_sensor_phase", SculkSensorPhase.class, SculkSensorPhase.INACTIVE, SculkSensorPhase.ACTIVE, SculkSensorPhase.COOLDOWN);
    public static final BooleanProperty CHISELED_BOOKSHELF_SLOT_0_OCCUPIED = named("slot_0_occupied");
    public static final BooleanProperty CHISELED_BOOKSHELF_SLOT_1_OCCUPIED = named("slot_1_occupied");
    public static final BooleanProperty CHISELED_BOOKSHELF_SLOT_2_OCCUPIED = named("slot_2_occupied");
    public static final BooleanProperty CHISELED_BOOKSHELF_SLOT_3_OCCUPIED = named("slot_3_occupied");
    public static final BooleanProperty CHISELED_BOOKSHELF_SLOT_4_OCCUPIED = named("slot_4_occupied");
    public static final BooleanProperty CHISELED_BOOKSHELF_SLOT_5_OCCUPIED = named("slot_5_occupied");
    public static final IntegerProperty DUSTED = namedNumber("dusted 0 3");
    public static final BooleanProperty CRACKED = named("cracked");
    public static final BooleanProperty CRAFTING = named("crafting");
    public static final EnumProperty<net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState> TRIAL_SPAWNER_STATE = EnumProperty.create("trial_spawner_state", net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState.class, net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState.INACTIVE, net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState.WAITING_FOR_PLAYERS, net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState.ACTIVE, net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState.WAITING_FOR_REWARD_EJECTION, net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState.EJECTING_REWARD, net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState.COOLDOWN);
    public static final EnumProperty<net.minecraft.world.level.block.entity.vault.VaultState> VAULT_STATE = EnumProperty.create("vault_state", net.minecraft.world.level.block.entity.vault.VaultState.class, net.minecraft.world.level.block.entity.vault.VaultState.INACTIVE, net.minecraft.world.level.block.entity.vault.VaultState.ACTIVE, net.minecraft.world.level.block.entity.vault.VaultState.UNLOCKING, net.minecraft.world.level.block.entity.vault.VaultState.EJECTING);
    public static final BooleanProperty OMINOUS = named("ominous");

    private BlockStateProperties() {}

    private static BooleanProperty named(String name) {
        return BooleanProperty.create(name);
    }

    private static IntegerProperty namedNumber(String nameAndEnds) {
        String[] of = nameAndEnds.split(" ");
        return IntegerProperty.create(of[0], Integer.parseInt(of[1]), Integer.parseInt(of[2]));
    }
}
