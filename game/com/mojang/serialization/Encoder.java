package com.mojang.serialization;

import java.util.function.Function;

/**
 * The stand-in for DataFixerUpper's Encoder (MIT): a value written by ops onto a prefix. Its compositions as
 * DataFixerUpper makes them (HorizonCodecs), observed (`standins`, CodecRunProbe).
 */
public interface Encoder<A> {
    <T> DataResult<T> encode(A input, DynamicOps<T> ops, T prefix);

    default <T> DataResult<T> encodeStart(DynamicOps<T> ops, A input) {
        return encode(input, ops, ops.empty());
    }

    default MapEncoder<A> fieldOf(String name) {
        return new HorizonCodecs.FieldEncoder<>(name, this);
    }

    default <B> Encoder<B> comap(Function<? super B, ? extends A> function) {
        return HorizonCodecs.comap(this, function);
    }

    default <B> Encoder<B> flatComap(Function<? super B, ? extends DataResult<? extends A>> function) {
        return HorizonCodecs.flatComap(this, function);
    }

    default Encoder<A> withLifecycle(Lifecycle lifecycle) {
        return HorizonCodecs.encoderLifecycle(this, lifecycle);
    }

    /** Observed: writes nothing, has no key, its text "EmptyEncoder". */
    static <A> MapEncoder<A> empty() {
        return HorizonCodecs.emptyEncoder();
    }

    static <A> Encoder<A> error(String error) {
        return HorizonCodecs.errorEncoder(error);
    }
}
