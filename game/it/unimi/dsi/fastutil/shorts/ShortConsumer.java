package it.unimi.dsi.fastutil.shorts;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/** The stand-in for fastutil's ShortConsumer: ByteConsumer's (see there) of shorts (observed, FastutilMoreProbe). */
@FunctionalInterface
public interface ShortConsumer extends Consumer<Short>, IntConsumer {
    void accept(short t);

    @Override
    default void accept(int t) {
        if (t < -32768 || 32767 < t) {
            throw new IllegalArgumentException(t + " can't be represented as short (out of range)");
        }
        accept((short) t);
    }

    @Override
    default void accept(Short t) {
        accept(t.shortValue());
    }

    default ShortConsumer andThen(ShortConsumer after) {
        Objects.requireNonNull(after);
        return t -> {
            accept(t);
            after.accept(t);
        };
    }

    @Override
    default ShortConsumer andThen(IntConsumer after) {
        return andThen(after instanceof ShortConsumer ? (ShortConsumer) after : after::accept);
    }

    @Override
    default Consumer<Short> andThen(Consumer<? super Short> after) {
        return Consumer.super.andThen(after);
    }
}
