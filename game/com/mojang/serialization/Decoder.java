package com.mojang.serialization;

import com.mojang.datafixers.util.Pair;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * The stand-in for DataFixerUpper's Decoder (MIT): a value read by ops from an input, with what is left of it. Its
 * compositions as DataFixerUpper makes them (HorizonCodecs), observed (`standins`, CodecRunProbe). Dynamic and the
 * terminal, boxed and simple decoders aren't modelled.
 */
public interface Decoder<A> {
    <T> DataResult<Pair<A, T>> decode(DynamicOps<T> ops, T input);

    default <T> DataResult<A> parse(DynamicOps<T> ops, T input) {
        return decode(ops, input).map(Pair::getFirst);
    }

    default MapDecoder<A> fieldOf(String name) {
        return new HorizonCodecs.FieldDecoder<>(name, this);
    }

    default <B> Decoder<B> flatMap(Function<? super A, ? extends DataResult<? extends B>> function) {
        return HorizonCodecs.flatMap(this, function);
    }

    default <B> Decoder<B> map(Function<? super A, ? extends B> function) {
        return HorizonCodecs.map(this, function);
    }

    /** Observed: an error's partial value taken as a success, the error's message given to onError then. */
    default Decoder<A> promotePartial(Consumer<String> onError) {
        return HorizonCodecs.promoted(this, onError);
    }

    default Decoder<A> withLifecycle(Lifecycle lifecycle) {
        return HorizonCodecs.decoderLifecycle(this, lifecycle);
    }

    /** Observed: the value each time, no key read, its text "UnitDecoder[" the value "]". */
    static <A> MapDecoder<A> unit(A instance) {
        return unit(() -> instance);
    }

    static <A> MapDecoder<A> unit(Supplier<A> instance) {
        return HorizonCodecs.unitDecoder(instance);
    }

    static <A> Decoder<A> error(String error) {
        return HorizonCodecs.errorDecoder(error);
    }
}
