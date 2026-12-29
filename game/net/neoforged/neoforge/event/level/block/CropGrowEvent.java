package net.neoforged.neoforge.event.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.level.BlockEvent;

/** The stand-in for NeoForge's CropGrowEvent: a plant is about to grow, or has. */
public abstract class CropGrowEvent extends BlockEvent {
    public CropGrowEvent(Level level, BlockPos pos, BlockState state) {
        super(level, pos, state);
    }

    /** Whether it does is asked. */
    public static class Pre extends CropGrowEvent {
        private Result result = Result.DEFAULT;

        public Pre(Level level, BlockPos pos, BlockState state) {
            super(level, pos, state);
        }

        public void setResult(Result result) {
            this.result = result;
        }

        public Result getResult() {
            return result;
        }

        /** The stand-in for CropGrowEvent.Pre.Result. */
        public enum Result { GROW, DEFAULT, DO_NOT_GROW }
    }

    /** It did: from which state, to which. */
    public static class Post extends CropGrowEvent {
        private final BlockState originalState;

        public Post(Level level, BlockPos pos, BlockState original, BlockState state) {
            super(level, pos, state);
            this.originalState = original;
        }

        public BlockState getOriginalState() {
            return originalState;
        }

        @Override
        public BlockState getState() {
            return super.getState();
        }
    }
}
