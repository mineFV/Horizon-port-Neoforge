package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.neoforged.neoforge.common.util.TriState;

/** The stand-in for the game's BushBlock: a plant, which stands on soil and goes when that does (after Horizon's block_survival.rs, MIT; compared: probe/PlantProbe). */
public abstract class BushBlock extends Block {
    protected BushBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    protected abstract com.mojang.serialization.MapCodec<? extends BushBlock> codec();

    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(BlockTags.DIRT) || state.is(Blocks.FARMLAND);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
        if (horizonOther()) return super.updateShape(state, facing, facingState, level, currentPos, facingPos);
        return state.canSurvive(level, currentPos) ? super.updateShape(state, facing, facingState, level, currentPos, facingPos) : Blocks.AIR.defaultBlockState();
    }

    /** The soil says first whether it bears it. */
    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (horizonOther()) return super.canSurvive(state, level, pos);
        BlockPos under = pos.below();
        BlockState soil = level.getBlockState(under);
        TriState bears = soil.canSustainPlant(level, under, Direction.UP, state);
        return bears.isDefault() ? mayPlaceOn(soil, level, under) : bears.isTrue();
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        if (horizonOther()) return super.propagatesSkylightDown(state, level, pos);
        return state.getFluidState().isEmpty();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
        if (horizonOther()) return super.isPathfindable(state, pathComputationType);
        return pathComputationType == PathComputationType.AIR && !hasCollision || super.isPathfindable(state, pathComputationType);
    }
}
