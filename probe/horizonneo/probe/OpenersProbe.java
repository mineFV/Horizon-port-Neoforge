package horizonneo.probe;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.state.BlockState;

/** A container's openers counter made as Mekanism's personal chest and barrel make theirs: what it counts once made. */
final class OpenersProbe {
    private OpenersProbe() {}

    static void run() {
        p("openers made", () -> {
            ContainerOpenersCounter c = new ContainerOpenersCounter() {
                @Override
                protected void onOpen(Level level, BlockPos pos, BlockState state) {}

                @Override
                protected void onClose(Level level, BlockPos pos, BlockState state) {}

                @Override
                protected void openerCountChanged(Level level, BlockPos pos, BlockState state, int count, int openCount) {}

                @Override
                protected boolean isOwnContainer(Player player) {
                    return false;
                }
            };
            return c.getOpenerCount() + " " + c.getOpenerCount() + " " + ContainerOpenersCounter.class.getName();
        });
    }

    private static void p(String what, Supplier<Object> answer) {
        GameProbe.p(what, answer);
    }
}
