package net.minecraft.world.level.block;

import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

/**
 * Not the game's: what each of its blocks becomes by a tool's doing (IBlockExtension.getToolModifiedState), observed in a server on every
 * state of every block of 1.21.1's with each such ability (essais' explore Tools; ToolStateProbe). One the game has since has its like by
 * its name: a log for which there is a stripped one.
 */
public final class HorizonToolStates {
    private HorizonToolStates() {}

    private static final Set<String> FLATTENED = Set.of("coarse_dirt", "dirt", "grass_block", "mycelium", "podzol", "rooted_dirt");
    private static final Set<String> TILLED = Set.of("dirt", "dirt_path", "grass_block");
    private static final Set<String> GROWING = Set.of("cave_vines", "kelp", "twisting_vines", "weeping_vines");

    private static Block game(String path) {
        ResourceLocation id = ResourceLocation.withDefaultNamespace(path);
        return BuiltInRegistries.BLOCK.getOptional(id).orElse(null);
    }

    /** That block's state with the values this one has of the properties they share. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static BlockState as(String path, BlockState from) {
        Block block = game(path);
        if (block == null) return null;
        BlockState made = block.defaultBlockState();
        for (Property<?> p : from.getProperties()) {
            Property<?> same = made.getBlock().getStateDefinition().getProperty(p.getName());
            if (same == null) continue;
            java.util.Optional<?> value = same.getValue(((Property) p).getName(from.getValue(p)));
            if (value.isPresent()) made = made.setValue((Property) same, (Comparable) value.get());
        }
        return made;
    }

    private static boolean is(BlockState state, String property) {
        return state.getBlock().getStateDefinition().getProperty(property) instanceof BooleanProperty b && state.getValue(b);
    }

    private static BlockState with(BlockState state, String property, boolean value) {
        return state.setValue((BooleanProperty) state.getBlock().getStateDefinition().getProperty(property), value);
    }

    public static BlockState of(BlockState state, UseOnContext context, ItemAbility ability, boolean simulate) {
        ItemStack held = context.getItemInHand();
        if (!held.canPerformAction(ability)) return null;
        ResourceLocation id = state.getBlock().horizonId();
        if (id == null || !id.getNamespace().equals("minecraft")) return null;
        String path = id.getPath();
        if (ability == ItemAbilities.AXE_STRIP) return path.startsWith("stripped_") ? null : as("stripped_" + path, state);
        if (ability == ItemAbilities.AXE_WAX_OFF) return path.startsWith("waxed_") ? as(path.substring(6), state) : null;
        if (ability == ItemAbilities.AXE_SCRAPE) {
            if (path.startsWith("exposed_")) return as(path.equals("exposed_copper") ? "copper_block" : path.substring(8), state);
            if (path.startsWith("weathered_")) return as("exposed_" + path.substring(10), state);
            return path.startsWith("oxidized_") ? as("weathered_" + path.substring(9), state) : null;
        }
        if (ability == ItemAbilities.SHOVEL_FLATTEN) return FLATTENED.contains(path) ? game("dirt_path").defaultBlockState() : null;
        if (ability == ItemAbilities.SHOVEL_DOUSE) return path.endsWith("campfire") && is(state, "lit") ? with(state, "lit", false) : null;
        if (ability == ItemAbilities.FIRESTARTER_LIGHT) {
            boolean lights = path.endsWith("campfire") || path.endsWith("candle") || path.endsWith("candle_cake");
            return lights && !is(state, "lit") && !is(state, "waterlogged") ? with(state, "lit", true) : null;
        }
        if (ability == ItemAbilities.SHEARS_TRIM) {
            if (!GROWING.contains(path) || !(state.getBlock().getStateDefinition().getProperty("age") instanceof IntegerProperty age) || state.getValue(age) >= 25) return null;
            return state.setValue(age, 25);
        }
        if (ability == ItemAbilities.HOE_TILL) {
            if (path.equals("rooted_dirt")) {
                if (!simulate && !context.getLevel().isClientSide) {
                    Block.popResourceFromFace(context.getLevel(), context.getClickedPos(), context.getClickedFace(), new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace("hanging_roots"))));
                }
                return game("dirt").defaultBlockState();
            }
            BlockPos above = context.getClickedPos().above();
            if ((TILLED.contains(path) || path.equals("coarse_dirt")) && context.getLevel().getBlockState(above).isAir()) return game(path.equals("coarse_dirt") ? "dirt" : "farmland").defaultBlockState();
        }
        return null;
    }
}
