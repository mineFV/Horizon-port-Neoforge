package net.minecraft.world.level.pathfinder;

import net.minecraft.core.BlockPos;

/** The stand-in for the game's Path: that there is a way there, which Horizon finds again as the mob takes it; its steps aren't known here. */
public class Path {
    private final BlockPos target;

    /** Not the game's (PathNavigation.createPath). */
    public Path(BlockPos target) {
        this.target = target;
    }

    public BlockPos getTarget() {
        return target;
    }

    /** The game's says how many steps it has: not known here. */
    @Override
    public String toString() {
        throw new UnsupportedOperationException("the steps of a mob's way aren't modelled (horizon-port-neoforge)");
    }
}
