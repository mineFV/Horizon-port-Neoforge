package net.minecraft.world.level.pathfinder;

import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Not the game's: what each block is to one that walks (observed on each state of 1.21.1's blocks: essais' explore Goals). Those that stop it
 * though they don't fill their place are listed; what isn't is by its shape and its fluid.
 */
final class HorizonPlaces {
    private HorizonPlaces() {}

    private static final Set<String> STOP = Set.of("anvil", "bamboo", "bell", "brewing_stand", "cake", "candle_cake", "cauldron", "chain", "chest", "chipped_anvil", "chorus_plant", "composter", "conduit",
            "damaged_anvil", "decorated_pot", "dirt_path", "dragon_egg", "enchanting_table", "end_portal_frame", "end_rod", "ender_chest", "farmland", "flower_pot", "grindstone", "heavy_core", "hopper", "iron_bars",
            "lantern", "lectern", "lightning_rod", "moving_piston", "mud", "piston", "piston_head", "powder_snow_cauldron", "sculk_sensor", "calibrated_sculk_sensor", "sea_pickle",
            "soul_lantern", "soul_sand", "sniffer_egg", "sticky_piston", "stonecutter", "trapped_chest", "water_cauldron");
    private static final String[] STOP_ENDS = {"_bed", "_candle_cake", "_head", "_skull", "_slab", "_stairs", "_wall_hanging_sign", "glass_pane", "shulker_box"};

    static PathType of(BlockState state, BlockGetter level, BlockPos pos) {
        if (state.isAir()) return PathType.OPEN;
        net.minecraft.resources.ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (id.getNamespace().equals("minecraft")) {
            PathType known = ofTheGame(state, id.getPath());
            if (known != null) return known;
        } else if (!state.isPathfindable(PathComputationType.LAND)) {
            return PathType.BLOCKED;
        }
        if (state.getFluidState().is(net.minecraft.tags.FluidTags.LAVA)) return PathType.LAVA;
        if (state.isCollisionShapeFullBlock(level, pos)) return PathType.BLOCKED;
        return state.getFluidState().is(net.minecraft.tags.FluidTags.WATER) ? PathType.WATER : PathType.OPEN;
    }

    /** Whether it is fire to one that walks. */
    static boolean burns(BlockState state) {
        net.minecraft.resources.ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return !state.isAir() && id.getNamespace().equals("minecraft") && ofTheGame(state, id.getPath()) == PathType.DAMAGE_FIRE;
    }

    private static boolean says(BlockState state, String property, String... values) {
        for (net.minecraft.world.level.block.state.properties.Property<?> p : state.getProperties()) if (p.getName().equals(property)) return Set.of(values).contains(String.valueOf(state.getValue(p)));
        return false;
    }

    private static PathType ofTheGame(BlockState state, String name) {
        switch (name) {
            case "cocoa":
                return PathType.COCOA;
            case "wither_rose":
            case "pointed_dripstone":
                return PathType.DAMAGE_CAUTIOUS;
            case "fire":
            case "soul_fire":
            case "lava_cauldron":
            case "magma_block":
                return PathType.DAMAGE_FIRE;
            case "campfire":
            case "soul_campfire":
                return says(state, "lit", "true") ? PathType.DAMAGE_FIRE : PathType.BLOCKED;
            case "sweet_berry_bush":
            case "cactus":
                return PathType.DAMAGE_OTHER;
            case "snow":
                return says(state, "layers", "1", "2", "3", "4") ? null : PathType.BLOCKED;
            case "honey_block":
                return PathType.STICKY_HONEY;
            case "powder_snow":
                return PathType.POWDER_SNOW;
            case "big_dripleaf":
            case "lily_pad":
                return PathType.TRAPDOOR;
            case "rail":
            case "powered_rail":
            case "detector_rail":
            case "activator_rail":
                return PathType.RAIL;
            default:
        }
        if (name.endsWith("_trapdoor")) return PathType.TRAPDOOR;
        if (name.endsWith("_door")) return says(state, "open", "true") ? PathType.DOOR_OPEN : name.equals("iron_door") ? PathType.DOOR_IRON_CLOSED : PathType.DOOR_WOOD_CLOSED;
        if (name.endsWith("_leaves")) return PathType.LEAVES;
        if (name.endsWith("_fence_gate")) return says(state, "open", "true") ? null : PathType.FENCE;
        if (name.endsWith("_fence") || name.endsWith("_wall")) return PathType.FENCE;
        if (STOP.contains(name) || name.startsWith("potted_")) return PathType.BLOCKED;
        for (String end : STOP_ENDS) if (name.endsWith(end)) return PathType.BLOCKED;
        return null;
    }
}
