package net.minecraft.util;

import java.util.concurrent.TimeUnit;
import java.util.function.LongSupplier;

/** The stand-in for the game's TimeSource: a clock. */
@FunctionalInterface
public interface TimeSource {
    long get(TimeUnit unit);

    interface NanoTimeSource extends TimeSource, LongSupplier {
        @Override
        default long get(TimeUnit unit) {
            return unit.convert(getAsLong(), TimeUnit.NANOSECONDS);
        }
    }
}
