package com.mojang.serialization;

import java.util.function.Function;

/**
 * The stand-in for DataFixerUpper's MapEncoder (MIT): a value written as entries of a map, through a record builder.
 * Compressed maps aren't modelled (KeyCompressor). Its compositions in HorizonCodecs.
 */
public interface MapEncoder<A> extends Keyable {
    <T> RecordBuilder<T> encode(A input, DynamicOps<T> ops, RecordBuilder<T> prefix);

    default <T> RecordBuilder<T> compressedBuilder(DynamicOps<T> ops) {
        if (ops.compressMaps()) return makeCompressedBuilder(ops, compressor(ops));
        return ops.mapBuilder();
    }

    <T> KeyCompressor<T> compressor(DynamicOps<T> ops);

    default <B> MapEncoder<B> comap(Function<? super B, ? extends A> function) {
        return HorizonCodecs.mapComap(this, function);
    }

    /** Observed: an error of the function's goes to the builder, and nothing is written then. */
    default <B> MapEncoder<B> flatComap(Function<? super B, ? extends DataResult<? extends A>> function) {
        return HorizonCodecs.mapFlatComap(this, function);
    }

    default Encoder<A> encoder() {
        return HorizonCodecs.encoder(this);
    }

    default MapEncoder<A> withLifecycle(Lifecycle lifecycle) {
        return HorizonCodecs.mapEncoderLifecycle(this, lifecycle);
    }

    static <T> RecordBuilder<T> makeCompressedBuilder(DynamicOps<T> ops, KeyCompressor<T> compressor) {
        throw new UnsupportedOperationException("compressed maps aren't modelled (horizon-port-neoforge)");
    }

    abstract class Implementation<A> extends CompressorHolder implements MapEncoder<A> {
        public Implementation() {}
    }
}
