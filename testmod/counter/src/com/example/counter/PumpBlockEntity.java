package com.example.counter;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

/**
 * Takes what is below it, as Mekanism's electric pump and digital miner do, one step each server tick: a fluid's source by
 * a bucket (what the bucket holds, the block left, whether the game's rule makes water endless; sculk told of it), else a
 * block that can be replaced by a pusher of the mod's (its neighbours told), else the block broken without its drops. What
 * it did and found is saved, a line a step ("did").
 */
public class PumpBlockEntity extends BlockEntity {
    private String did = "";

    public PumpBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PUMP.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, PumpBlockEntity pump) {
        BlockPos down = pos.below();
        BlockState there = level.getBlockState(down);
        FluidState fluid = there.getFluidState();
        StringBuilder said = new StringBuilder().append(there).append(": ").append(BuiltInRegistries.FLUID.getKey(fluid.getType())).append(' ').append(fluid.getAmount()).append(fluid.isSource() ? " source" : "")
                .append(there.isAir() ? " air" : "").append(there.liquid() ? " liquid" : "").append(level.getFluidState(down) == fluid ? "" : " another fluid");
        if (fluid.isSource() && there.getBlock() instanceof BucketPickup pickup) {
            ItemStack bucket = pickup.pickupBlock(null, level, down, there);
            said.append(", taken ").append(bucket);
            if (bucket.getItem() instanceof BucketItem full) said.append(" of ").append(BuiltInRegistries.FLUID.getKey(full.content));
            if (fluid.getType() == Fluids.WATER) said.append(level.getGameRules().getBoolean(GameRules.RULE_WATER_SOURCE_CONVERSION) ? " endless" : " finite");
            level.gameEvent(null, GameEvent.FLUID_PICKUP, down);
        } else if (there.canBeReplaced()) {
            said.append(", replaced ").append(level.setBlock(down, ModBlocks.PUSHER.get().defaultBlockState(), 3)).append(' ').append(level.setBlock(down, ModBlocks.PUSHER.get().defaultBlockState(), 3));
            level.updateNeighborsAt(down, ModBlocks.PUSHER.get());
            level.updateNeighborsAtExceptFromFacing(down, ModBlocks.PUSHER.get(), Direction.UP);
        } else {
            said.append(", hard ").append(there.getDestroySpeed(level, down)).append(" light ").append(there.getLightEmission()).append(", broken ").append(level.destroyBlock(down, false)).append(' ')
                    .append(level.destroyBlock(down, false));
        }
        pump.did += said.append(" -> ").append(level.getBlockState(down)).append('\n');
        pump.setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("did", did);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        did = tag.getString("did");
    }
}
