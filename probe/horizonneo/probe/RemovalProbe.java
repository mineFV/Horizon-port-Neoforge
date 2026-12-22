package horizonneo.probe;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A block entity that goes: what a state tells its block (onRemove), what the game's own part of that does where no
 * level is needed, and what being removed, no longer removed and unloaded with its chunk do to the block entity. The
 * whole order in a level is observed apart (essais' explore Removals, Unloads and CounterGoings), and the bridge's test
 * gives it again.
 */
final class RemovalProbe {
    private RemovalProbe() {}

    /** What the blocks and block entities here were told, in order. */
    static final List<String> SEEN = new ArrayList<>();

    /** A block with a block entity; `tells`: it notes what its onRemove is given in place of the game's part. */
    static final class Going extends Block implements EntityBlock {
        private final boolean tells;

        Going(Properties properties, boolean tells) {
            super(properties);
            this.tells = tells;
        }

        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new Gone(pos, state);
        }

        @Override
        protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
            if (!tells) {
                super.onRemove(state, level, pos, newState, movedByPiston);
                return;
            }
            SEEN.add((state == defaultBlockState()) + " " + level + " " + pos + " " + newState + " " + movedByPiston);
        }
    }

    /** A block entity that notes when its capabilities are invalidated, and whether it is removed then. */
    static final class Gone extends BlockEntity {
        Gone(BlockPos pos, BlockState state) {
            super(BlockItemProbe.GONE.get(), pos, state);
        }

        @Override
        public void invalidateCapabilities() {
            SEEN.add("invalidated " + isRemoved());
        }
    }

    static void run() {
        BlockPos at = new BlockPos(1, 2, 3);
        GameProbe.p("block removed", () -> {
            SEEN.clear();
            BlockState told = BlockItemProbe.TOLD_GONE.get().defaultBlockState();
            told.onRemove(null, at, BlockItemProbe.WITH.get().defaultBlockState(), true);
            told.onRemove(null, at.above(), told, false);
            return SEEN;
        });
        GameProbe.p("block removed game", () -> {
            BlockState with = BlockItemProbe.WITH.get().defaultBlockState(), going = BlockItemProbe.GOING.get().defaultBlockState();
            // No block entity, or another state of the same block: nothing asked of the level, which there is none of here.
            with.onRemove(null, at, going, false);
            going.onRemove(null, at, going, true);
            String other;
            try {
                going.onRemove(null, at, with, false);
                other = "nothing";
            } catch (RuntimeException e) {
                other = e.getClass().getName();
            }
            return with.hasBlockEntity() + " " + going.hasBlockEntity() + " " + other;
        });
        GameProbe.p("block entity removed", () -> {
            SEEN.clear();
            Gone gone = new Gone(at, BlockItemProbe.GOING.get().defaultBlockState());
            StringBuilder b = new StringBuilder().append(gone.isRemoved());
            gone.setRemoved();
            b.append(' ').append(gone.isRemoved()).append(' ').append(SEEN);
            gone.setRemoved();
            b.append(' ').append(gone.isRemoved()).append(' ').append(SEEN);
            gone.clearRemoved();
            b.append(' ').append(gone.isRemoved()).append(' ').append(SEEN);
            gone.onChunkUnloaded();
            gone.onLoad();
            return b.append(' ').append(gone.isRemoved()).append(' ').append(SEEN);
        });
        // One whose capabilities are the game's to invalidate, in no level.
        GameProbe.p("block entity removed game", () -> {
            BlockItemProbe.Saved saved = new BlockItemProbe.Saved(at, BlockItemProbe.WITH.get().defaultBlockState());
            saved.setRemoved();
            boolean removed = saved.isRemoved();
            saved.clearRemoved();
            return removed + " " + saved.isRemoved();
        });
    }
}
