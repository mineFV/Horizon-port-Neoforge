package net.minecraft.world.level.levelgen.placement;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;

/** The stand-in for the game's PlacementFilter: whether a feature goes somewhere. */
public abstract class PlacementFilter extends PlacementModifier {
    protected abstract boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos pos);
}
