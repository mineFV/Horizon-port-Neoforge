package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** The stand-in for the game's BaseEntityBlock: a block with a block entity, which its events go to (observed: probe/ShownProbe). */
public abstract class BaseEntityBlock extends Block implements EntityBlock {
    protected BaseEntityBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        super.triggerEvent(state, level, pos, id, param);
        BlockEntity there = level.getBlockEntity(pos);
        return there != null && there.triggerEvent(id, param);
    }

    /** Drawn by its block entity, unless its class says otherwise. */
    @Override
    protected net.minecraft.world.level.block.RenderShape getRenderShape(net.minecraft.world.level.block.state.BlockState a0) {
        return net.minecraft.world.level.block.RenderShape.INVISIBLE;
    }
}
