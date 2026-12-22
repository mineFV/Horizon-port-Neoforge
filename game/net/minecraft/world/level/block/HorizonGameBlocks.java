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
    private HorizonGameBlocks() {}

    /** Those that hold water whatever their state, that give a bucket and that take a fluid, beside the waterlogged ones. */
    private static final Set<String> WATER = Set.of("minecraft:bubble_column", "minecraft:kelp", "minecraft:kelp_plant", "minecraft:seagrass", "minecraft:tall_seagrass");
    private static final Set<String> GIVES = Set.of("minecraft:water", "minecraft:lava", "minecraft:bubble_column", "minecraft:powder_snow");
    private static final Set<String> TAKES = Set.of("minecraft:kelp", "minecraft:kelp_plant", "minecraft:seagrass", "minecraft:tall_seagrass");
    private static final BooleanProperty WATERLOGGED = BooleanProperty.create("waterlogged");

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
            Block made = logged ? new Logged() : GIVES.contains(id) ? new Giving() : TAKES.contains(id) ? new Taking() : new Block(BlockBehaviour.Properties.of()) {
                @Override
                protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
                    add(builder);
                }
            };
            if (said != null) settle(made, said);
            made.horizonUnstated = said == null;
            if (said != null) HorizonRegistries.metBlock(id);
            return made;
        } finally {
            making = List.of();
        }
    }

    private static void add(StateDefinition.Builder<Block, BlockState> builder) {
        for (Property<?> p : making) builder.add(p);
    }

    /** Its default state, Horizon's. */
    private static void settle(Block block, String said) {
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

    /** The states of a block of the game's as Horizon says them now: one made while no world answered gets its own; as it was while none does. */
    static synchronized void restate(Block block) {
        String said = HorizonWorld.states(String.valueOf(block.horizonId()));
        if (said == null) return;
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

    /** What Horizon says of a state of its game's: whether it can be replaced, how hard it is, its light; null when no world answers. */
    public static synchronized String[] said(BlockState state) {
        String[] said = SAID.get(state);
        if (said == null) {
            String text = HorizonWorld.stateInfo(text(state));
            if (text == null) return null;
            said = text.split(" ");
            SAID.put(state, said);
        }
        return said;
    }

    // ---- what a bucket takes and gives ----

    /** The bucket of a block's fluid taken out of the world, the block without it left there; an empty stack when it has none to give (observed). */
    private static ItemStack taken(Player player, LevelAccessor level, BlockPos pos, BlockState state) {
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
    private static boolean takes(Player player, BlockState state, Fluid fluid) {
        return state.hasProperty(WATERLOGGED) && fluid == Fluids.WATER && !(player == null && String.valueOf(state.getBlock().horizonId()).equals("minecraft:barrier"));
    }

    /**
     * Observed: false for one that doesn't take it or holds some already. TODO taking it: the game sets it waterlogged and
     * asks for the water's next step there, which no hook of Horizon's schedules from a block entity's tick.
     */
    private static boolean placed(BlockState state, FluidState fluid) {
        if (!takes(null, state, fluid.getType()) || state.getValue(WATERLOGGED)) return false;
        throw new UnsupportedOperationException(fluid.getType() + " put into " + state + " isn't modelled: its next step can't be scheduled (horizon-port-neoforge)");
    }

    /** One that may be waterlogged. */
    static final class Logged extends Block implements BucketPickup, LiquidBlockContainer {
        Logged() {
            super(BlockBehaviour.Properties.of());
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            add(builder);
        }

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
    static final class Giving extends Block implements BucketPickup {
        Giving() {
            super(BlockBehaviour.Properties.of());
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            add(builder);
        }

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

    /** One that grows in water: it takes no fluid (observed). */
    static final class Taking extends Block implements LiquidBlockContainer {
        Taking() {
            super(BlockBehaviour.Properties.of());
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            add(builder);
        }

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
