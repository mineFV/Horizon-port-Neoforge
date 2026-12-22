package com.example.counter;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * A block with a block entity that ticks on the server, lit or not (its block entity switches it each second). When it is
 * placed, when a block beside it changes (then with the redstone that reaches it) and when it goes, it notes what it is told and
 * whether its block entity is found there, before and after the game's own part (CounterBlockEntity.GOINGS), as Mekanism's
 * blocks look their block entity up there.
 */
public class CounterBlock extends Block implements EntityBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public CounterBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CounterBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        CounterBlockEntity.told(pos, "placedBy:" + (placer == null ? "none" : placer.getUUID() + "," + placer.getName().getString() + "," + (placer instanceof Player)) + "," + stack.getCount() + ","
                + BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath() + "," + stack.has(ModComponents.START.get()) + "," + (level.getBlockEntity(pos) != null));
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        CounterBlockEntity.told(pos, "beside:" + BuiltInRegistries.BLOCK.getKey(neighborBlock).getPath() + "," + (neighborPos.getX() - pos.getX()) + "/" + (neighborPos.getY() - pos.getY()) + "/" + (neighborPos.getZ() - pos.getZ()) + "," + movedByPiston + ","
                + level.hasNeighborSignal(pos) + "," + level.getBestNeighborSignal(pos));
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        CounterBlockEntity.told(pos, "onRemove:" + BuiltInRegistries.BLOCK.getKey(newState.getBlock()).getPath() + "," + movedByPiston + "," + (level.getBlockEntity(pos) != null));
        super.onRemove(state, level, pos, newState, movedByPiston);
        CounterBlockEntity.told(pos, "after:" + (level.getBlockEntity(pos) != null));
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != ModBlockEntities.COUNTER.get()) return null;
        return (BlockEntityTicker<T>) (BlockEntityTicker<CounterBlockEntity>) CounterBlockEntity::serverTick;
    }
}
