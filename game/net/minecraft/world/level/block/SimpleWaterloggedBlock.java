package net.minecraft.world.level.block;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

/** The stand-in for the game's SimpleWaterloggedBlock: a block that holds water by its `waterlogged` property (observed: StorageProbe). */
public interface SimpleWaterloggedBlock extends BucketPickup, LiquidBlockContainer {
    @Override
    default boolean canPlaceLiquid(Player player, BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
        if (theirs()) return HorizonGameBlocks.takes(player, state, fluid);
        return fluid == Fluids.WATER;
    }

    @Override
    default boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluidState) {
        if (theirs()) return HorizonGameBlocks.placed(state, fluidState);
        if (state.getValue(BlockStateProperties.WATERLOGGED) || fluidState.getType() != Fluids.WATER) return false;
        if (!level.isClientSide()) {
            level.setBlock(pos, state.setValue(BlockStateProperties.WATERLOGGED, true), 3);
            level.scheduleTick(pos, fluidState.getType(), fluidState.getType().getTickDelay(level));
        }
        return true;
    }

    @Override
    default ItemStack pickupBlock(Player player, LevelAccessor level, BlockPos pos, BlockState state) {
        if (theirs()) return HorizonGameBlocks.taken(player, level, pos, state);
        if (!state.getValue(BlockStateProperties.WATERLOGGED)) return ItemStack.EMPTY;
        level.setBlock(pos, state.setValue(BlockStateProperties.WATERLOGGED, false), 3);
        if (!state.canSurvive(level, pos)) level.destroyBlock(pos, true);
        return new ItemStack(Items.WATER_BUCKET);
    }

    @Override
    default Optional<SoundEvent> getPickupSound() {
        return Fluids.WATER.getPickupSound();
    }

    /** Whether it is one of the game's own, whose water is Horizon's. */
    private boolean theirs() {
        return this instanceof Block block && block.horizonOther();
    }
}
