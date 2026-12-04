package horizonneo.probe;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.ItemInteractionResult;

/**
 * What an interaction comes to, as GameProbe observes the rest (see there): every sound category's name, ordinal and
 * lookup by name; every way using an item on a block can end, the InteractionResult it stands for and whether it
 * consumes the action; and what each of InteractionResultHolder's factories holds.
 */
final class InteractionProbe {
    private InteractionProbe() {}

    static void run() {
        p("sound sources", () -> {
            StringBuilder b = new StringBuilder();
            for (SoundSource s : SoundSource.values()) b.append(s.ordinal()).append(':').append(s.name()).append('=').append(s.getName()).append(' ').append(SoundSource.valueOf(s.name()) == s).append("; ");
            return b;
        });
        p("item interaction results", () -> {
            StringBuilder b = new StringBuilder();
            for (ItemInteractionResult r : ItemInteractionResult.values()) b.append(r.ordinal()).append(':').append(r).append(" -> ").append(r.result()).append(' ').append(r.consumesAction()).append("; ");
            return b.append(ItemInteractionResult.sidedSuccess(true)).append(' ').append(ItemInteractionResult.sidedSuccess(false));
        });
        p("result holders", () -> {
            StringBuilder b = new StringBuilder();
            Object given = new Object();
            InteractionResultHolder<?>[] all = {InteractionResultHolder.success(given), InteractionResultHolder.consume(given), InteractionResultHolder.pass(given),
                InteractionResultHolder.fail(given), InteractionResultHolder.sidedSuccess(given, true), InteractionResultHolder.sidedSuccess(given, false),
                new InteractionResultHolder<>(InteractionResult.CONSUME_PARTIAL, given), InteractionResultHolder.pass(null)};
            for (InteractionResultHolder<?> h : all) b.append(h.getResult()).append(' ').append(h.getObject() == given).append(' ').append(h.getObject() == null).append("; ");
            return b;
        });
    }

    private static void p(String key, java.util.function.Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
