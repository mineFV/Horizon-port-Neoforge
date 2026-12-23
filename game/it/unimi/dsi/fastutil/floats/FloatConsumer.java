package it.unimi.dsi.fastutil.floats;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;

/**
 * The stand-in for fastutil's FloatConsumer: a Consumer of floats, unboxing a Float given, and a DoubleConsumer that refuses a double no
 * float is (SafeMath.safeDoubleToFloat, read in fastutil, Apache 2.0, and observed: FastutilMoreProbe).
 */
@FunctionalInterface
public interface FloatConsumer extends Consumer<Float>, DoubleConsumer {
    void accept(float t);

    @Override
    default void accept(double t) {
        if (!Double.isNaN(t) && !Double.isInfinite(t)) {
            if (t < -3.4028234663852886E38 || 3.4028234663852886E38 < t) throw new IllegalArgumentException(t + " can't be represented as float (out of range)");
            if ((float) t != t) throw new IllegalArgumentException(t + " can't be represented as float (imprecise)");
        }
        accept((float) t);
    }

    @Override
    default void accept(Float t) {
        accept(t.floatValue());
    }

    default FloatConsumer andThen(FloatConsumer after) {
        Objects.requireNonNull(after);
        return t -> {
            accept(t);
            after.accept(t);
        };
    }

    @Override
    default FloatConsumer andThen(DoubleConsumer after) {
        return andThen(after instanceof FloatConsumer f ? f : after::accept);
    }

    @Override
    default Consumer<Float> andThen(Consumer<? super Float> after) {
        return Consumer.super.andThen(after);
    }
}
