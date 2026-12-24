package net.neoforged.neoforge.event.level;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

/** The stand-in for NeoForge's BlockEvent: what happens to a block, where. */
public abstract class BlockEvent extends Event {
    private final LevelAccessor level;
    private final BlockPos pos;
    private final BlockState state;

    public BlockEvent(LevelAccessor level, BlockPos pos, BlockState state) {
        this.pos = pos;
        this.level = level;
        this.state = state;
    }

    public LevelAccessor getLevel() {
        return level;
    }

    public BlockPos getPos() {
        return pos;
    }

    public BlockState getState() {
        return state;
    }

    /** The stand-in for BlockEvent.BreakEvent: a player breaks a block (observed: not cancelled, whoever it is). */
    public static class BreakEvent extends BlockEvent implements ICancellableEvent {
        private final Player player;

        public BreakEvent(Level level, BlockPos pos, BlockState state, Player player) {
            super(level, pos, state);
            this.player = player;
        }

        public Player getPlayer() {
            return player;
        }
    }

    /** The stand-in for BlockEvent.BlockToolModificationEvent: a tool is about to make something of a block, or is asked what it would (observed: ToolStateProbe). */
    public static class BlockToolModificationEvent extends BlockEvent implements ICancellableEvent {
        private final net.minecraft.world.item.context.UseOnContext context;
        private final net.neoforged.neoforge.common.ItemAbility itemAbility;
        private final boolean simulate;
        private BlockState state;

        public BlockToolModificationEvent(BlockState originalState, net.minecraft.world.item.context.UseOnContext context, net.neoforged.neoforge.common.ItemAbility itemAbility, boolean simulate) {
            super(context.getLevel(), context.getClickedPos(), originalState);
            this.context = context;
            this.state = originalState;
            this.itemAbility = itemAbility;
            this.simulate = simulate;
        }

        public Player getPlayer() {
            return context.getPlayer();
        }

        public net.minecraft.world.item.ItemStack getHeldItemStack() {
            return context.getItemInHand();
        }

        public net.neoforged.neoforge.common.ItemAbility getItemAbility() {
            return itemAbility;
        }

        public boolean isSimulated() {
            return simulate;
        }

        public net.minecraft.world.item.context.UseOnContext getContext() {
            return context;
        }

        public void setFinalState(BlockState finalState) {
            this.state = finalState;
        }

        public BlockState getFinalState() {
            return state;
        }
    }
}
