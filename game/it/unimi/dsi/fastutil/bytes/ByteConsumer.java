package it.unimi.dsi.fastutil.bytes;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/**
 * The stand-in for fastutil's ByteConsumer: a Consumer of bytes, unboxing a Byte given, and an IntConsumer that refuses
 * an int out of a byte's range with fastutil's own message (SafeMath.safeIntToByte, read in fastutil, Apache 2.0, and
 * observed: ValueProbe). Mekanism reads a transmitter's saved bytes through one (NBTUtils.setByteIfPresent).
 */
@FunctionalInterface
public interface ByteConsumer extends Consumer<Byte>, IntConsumer {
    void accept(byte t);

    @Override
    default void accept(int t) {
        if (t < -128 || 127 < t) {
            throw new IllegalArgumentException(t + " can't be represented as byte (out of range)");
        }
        accept((byte) t);
    }

    @Override
    default void accept(Byte t) {
        accept(t.byteValue());
    }

    default ByteConsumer andThen(ByteConsumer after) {
        Objects.requireNonNull(after);
        return t -> {
            accept(t);
            after.accept(t);
        };
    }

    @Override
    default ByteConsumer andThen(IntConsumer after) {
        return andThen(after instanceof ByteConsumer ? (ByteConsumer) after : after::accept);
    }

    @Override
    default Consumer<Byte> andThen(Consumer<? super Byte> after) {
        return Consumer.super.andThen(after);
    }
}
