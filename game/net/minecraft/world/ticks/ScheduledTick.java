package net.minecraft.world.ticks;

import java.util.Comparator;
import net.minecraft.core.BlockPos;

/** The stand-in for the game's ScheduledTick: what is to tick, where, when, and before which others. */
public record ScheduledTick<T>(T type, BlockPos pos, long triggerTick, TickPriority priority, long subTickOrder) {
    public static final Comparator<ScheduledTick<?>> INTRA_TICK_DRAIN_ORDER = (one, other) -> {
        int by = one.priority.compareTo(other.priority);
        return by != 0 ? by : Long.compare(one.subTickOrder, other.subTickOrder);
    };
    public static final Comparator<ScheduledTick<?>> DRAIN_ORDER = (one, other) -> {
        int by = Long.compare(one.triggerTick, other.triggerTick);
        return by != 0 ? by : INTRA_TICK_DRAIN_ORDER.compare(one, other);
    };

    public ScheduledTick {
        pos = pos.immutable();
    }

    public ScheduledTick(T type, BlockPos pos, long triggerTick, long subTickOrder) {
        this(type, pos, triggerTick, TickPriority.NORMAL, subTickOrder);
    }

    public static <T> ScheduledTick<T> probe(T type, BlockPos pos) {
        return new ScheduledTick<>(type, pos, 0L, TickPriority.NORMAL, 0L);
    }
}
