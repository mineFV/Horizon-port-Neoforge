package horizonneo.probe;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ChestLidController;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A container's openers counter made as Mekanism's personal chest and barrel make theirs: what it counts once made; a chest's
 * lid, as the personal chest ticks it, opened and shut.
 */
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
        p("chest lid", () -> {
            StringBuilder b = new StringBuilder();
            ChestLidController lid = new ChestLidController();
            b.append(lid.getOpenness(0.5F)).append(' ');
            lid.tickLid();
            b.append(lid.getOpenness(1.0F)).append(" |");
            boolean[] wanted = {true, true, true, true, true, true, true, true, true, true, true, true, true, false, false, false, true, true, false, false,
                false, false, false, false, false, false, false, false, false, false, false, false, false, false};
            for (boolean open : wanted) {
                lid.shouldBeOpen(open);
                lid.tickLid();
                b.append(' ').append(open ? 'o' : 'c');
                for (float a : new float[] {0.0F, 0.25F, 0.5F, 1.0F}) {
                    float v = lid.getOpenness(a);
                    b.append(' ').append(v).append('/').append(Integer.toHexString(Float.floatToRawIntBits(v)));
                }
            }
            lid.shouldBeOpen(true);
            lid.tickLid();
            lid.tickLid();
            b.append(" |");
            for (float a : new float[] {-1.0F, 2.0F, -0.0F, Float.NaN, Float.POSITIVE_INFINITY, 1.0E-30F}) {
                b.append(' ').append(lid.getOpenness(a));
            }
            lid.shouldBeOpen(false);
            lid.shouldBeOpen(true);
            lid.tickLid();
            return b.append(' ').append(lid.getOpenness(1.0F));
        });
    }

    private static void p(String what, Supplier<Object> answer) {
        GameProbe.p(what, answer);
    }
}
