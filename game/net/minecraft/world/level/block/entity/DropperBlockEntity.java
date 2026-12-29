package net.minecraft.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

/** The stand-in for the game's DropperBlockEntity: a dispenser by another name. */
public class DropperBlockEntity extends DispenserBlockEntity {
    public DropperBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntityType.DROPPER, pos, state);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.dropper");
    }
}
