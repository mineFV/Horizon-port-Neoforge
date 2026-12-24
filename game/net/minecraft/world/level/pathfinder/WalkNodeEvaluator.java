package net.minecraft.world.level.pathfinder;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The stand-in for the game's WalkNodeEvaluator: what a place is for one that walks, by the block there, the one under it and those around
 * (after Horizon's mobs/path.rs; each of the game's blocks observed: essais' explore Goals, HorizonPlaces).
 */
public class WalkNodeEvaluator extends NodeEvaluator {
    public static PathType getPathTypeStatic(Mob mob, BlockPos pos) {
        BlockGetter level = mob.level();
        PathType here = getPathTypeFromState(level, pos);
        if (here != PathType.OPEN || pos.getY() < level.getMinBuildHeight() + 1) return here;
        return switch (getPathTypeFromState(level, pos.below())) {
            case OPEN, WATER, LAVA, WALKABLE -> PathType.OPEN;
            case DAMAGE_FIRE -> PathType.DAMAGE_FIRE;
            case DAMAGE_OTHER -> PathType.DAMAGE_OTHER;
            case STICKY_HONEY -> PathType.STICKY_HONEY;
            case POWDER_SNOW -> PathType.DANGER_POWDER_SNOW;
            case DAMAGE_CAUTIOUS -> PathType.DAMAGE_CAUTIOUS;
            case TRAPDOOR -> PathType.DANGER_TRAPDOOR;
            default -> around(level, pos);
        };
    }

    /** What is dangerous beside it, else a place to walk. */
    private static PathType around(BlockGetter level, BlockPos pos) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0) continue;
                    switch (getPathTypeFromState(level, pos.offset(dx, dy, dz))) {
                        case DAMAGE_OTHER:
                            return PathType.DANGER_OTHER;
                        case DAMAGE_FIRE:
                        case LAVA:
                            return PathType.DANGER_FIRE;
                        case WATER:
                            return PathType.WATER_BORDER;
                        case DAMAGE_CAUTIOUS:
                            return PathType.DAMAGE_CAUTIOUS;
                        default:
                    }
                    // NeoForge's: the fluid of a block that stops one is minded too.
                    net.minecraft.world.level.material.FluidState fluid = level.getBlockState(pos.offset(dx, dy, dz)).getFluidState();
                    if (fluid.is(net.minecraft.tags.FluidTags.WATER)) return PathType.WATER_BORDER;
                }
            }
        }
        return PathType.WALKABLE;
    }

    protected static PathType getPathTypeFromState(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        PathType own = state.getBlock().getBlockPathType(state, level, pos, null);
        return own != null ? own : HorizonPlaces.of(state, level, pos);
    }
}
