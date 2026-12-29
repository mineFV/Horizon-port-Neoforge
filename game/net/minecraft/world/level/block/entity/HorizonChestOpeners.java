package net.minecraft.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Not the game's: who has a chest open, which opens its lid and is heard. */
final class HorizonChestOpeners extends ContainerOpenersCounter {
    private final ChestBlockEntity chest;

    HorizonChestOpeners(ChestBlockEntity chest) {
        this.chest = chest;
    }

    @Override
    protected void onOpen(Level level, BlockPos pos, BlockState state) {
        chest.horizonOpened(level, pos, state, SoundEvents.CHEST_OPEN);
    }

    @Override
    protected void onClose(Level level, BlockPos pos, BlockState state) {
        chest.horizonOpened(level, pos, state, SoundEvents.CHEST_CLOSE);
    }

    @Override
    protected void openerCountChanged(Level level, BlockPos pos, BlockState state, int count, int openCount) {
        chest.signalOpenCount(level, pos, state, count, openCount);
    }

    @Override
    protected boolean isOwnContainer(Player player) {
        return chest.horizonOpenBy(player);
    }
}
