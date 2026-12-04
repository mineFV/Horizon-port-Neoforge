package com.mojang.serialization;

import java.util.function.Function;

/**
 * The stand-in for DataFixerUpper's MapDecoder (MIT): a value read from the entries of a map. Compressed maps aren't
 * modelled (KeyCompressor). Observed: a map decoder as a decoder reads a map (an error "Not a map" of stable lifecycle
 * else), and leaves the whole input. Its compositions in HorizonCodecs.
 */
public interface MapDecoder<A> extends Keyable {
    <T> DataResult<A> decode(DynamicOps<T> ops, MapLike<T> input);

    default <T> DataResult<A> compressedDecode(DynamicOps<T> ops, T input) {
        if (ops.compressMaps()) throw new UnsupportedOperationException("compressed maps aren't modelled (horizon-port-neoforge)");
        return ops.getMap(input).setLifecycle(Lifecycle.stable()).flatMap(map -> decode(ops, map));
    }

    <T> KeyCompressor<T> compressor(DynamicOps<T> ops);

    default Decoder<A> decoder() {
        return HorizonCodecs.decoder(this);
    }

    default <B> MapDecoder<B> flatMap(Function<? super A, ? extends DataResult<? extends B>> function) {
        return HorizonCodecs.mapFlatMap(this, function);
    }

    default <B> MapDecoder<B> map(Function<? super A, ? extends B> function) {
        return HorizonCodecs.mapMap(this, function);
    }

    default <E> MapDecoder<E> ap(MapDecoder<Function<? super A, ? extends E>> decoder) {
        return HorizonCodecs.mapAp(this, decoder);
    }

    default MapDecoder<A> withLifecycle(Lifecycle lifecycle) {
        return HorizonCodecs.mapDecoderLifecycle(this, lifecycle);
    }

    abstract class Implementation<A> extends CompressorHolder implements MapDecoder<A> {
        public Implementation() {}
    }
}
