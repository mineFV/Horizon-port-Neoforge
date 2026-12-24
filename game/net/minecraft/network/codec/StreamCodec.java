package net.minecraft.network.codec;

import java.util.function.Function;

/**
 * The stand-in for the game's StreamCodec: a codec of the network, built as the game builds them; its buffers
 * hold values, not bytes (HorizonStreamCodecs).
 */
public interface StreamCodec<B, V> extends StreamDecoder<B, V>, StreamEncoder<B, V> {
    static <B, V> StreamCodec<B, V> of(StreamEncoder<B, V> encoder, StreamDecoder<B, V> decoder) {
        return new HorizonStreamCodecs.Made<>(encoder, decoder);
    }

    static <B, V> StreamCodec<B, V> ofMember(StreamMemberEncoder<B, V> encoder, StreamDecoder<B, V> decoder) {
        return new HorizonStreamCodecs.Made<>((buffer, value) -> encoder.encode(value, buffer), decoder);
    }

    static <B, V> StreamCodec<B, V> unit(V value) {
        return new HorizonStreamCodecs.Made<>((buffer, given) -> {
            if (!given.equals(value)) throw new IllegalStateException("Can't encode '" + given + "', expected '" + value + "'");
        }, buffer -> value);
    }

    default <O> StreamCodec<B, O> apply(CodecOperation<B, V, O> operation) {
        return operation.apply(this);
    }

    default <O> StreamCodec<B, O> map(Function<? super V, ? extends O> to, Function<? super O, ? extends V> from) {
        return new HorizonStreamCodecs.Made<>((buffer, value) -> encode(buffer, from.apply(value)), buffer -> to.apply(decode(buffer)));
    }

    default <U> StreamCodec<B, U> dispatch(Function<? super U, ? extends V> type, Function<? super V, ? extends StreamCodec<? super B, ? extends U>> codec) {
        return new HorizonStreamCodecs.Made<>((buffer, value) -> {
            V kind = type.apply(value);
            StreamCodec<B, U> of = HorizonStreamCodecs.<B, U>of(codec.apply(kind));
            encode(buffer, kind);
            of.encode(buffer, value);
        }, buffer -> HorizonStreamCodecs.<B, U>of(codec.apply(decode(buffer))).decode(buffer));
    }

    @SuppressWarnings("unchecked")
    default <S extends B> StreamCodec<S, V> cast() {
        return (StreamCodec<S, V>) this;
    }

    static <B, C, T1> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1, java.util.function.Function<T1, C> make) {
        return new HorizonStreamCodecs.Made<>((buffer, value) -> {
            c1.encode(buffer, g1.apply(value));
        }, buffer -> {
            T1 v1 = c1.decode(buffer);
            return make.apply(v1);
        });
    }

    static <B, C, T1, T2> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1, StreamCodec<? super B, T2> c2, Function<C, T2> g2, java.util.function.BiFunction<T1, T2, C> make) {
        return new HorizonStreamCodecs.Made<>((buffer, value) -> {
            c1.encode(buffer, g1.apply(value));
            c2.encode(buffer, g2.apply(value));
        }, buffer -> {
            T1 v1 = c1.decode(buffer);
            T2 v2 = c2.decode(buffer);
            return make.apply(v1, v2);
        });
    }

    static <B, C, T1, T2, T3> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1, StreamCodec<? super B, T2> c2, Function<C, T2> g2, StreamCodec<? super B, T3> c3, Function<C, T3> g3, com.mojang.datafixers.util.Function3<T1, T2, T3, C> make) {
        return new HorizonStreamCodecs.Made<>((buffer, value) -> {
            c1.encode(buffer, g1.apply(value));
            c2.encode(buffer, g2.apply(value));
            c3.encode(buffer, g3.apply(value));
        }, buffer -> {
            T1 v1 = c1.decode(buffer);
            T2 v2 = c2.decode(buffer);
            T3 v3 = c3.decode(buffer);
            return make.apply(v1, v2, v3);
        });
    }

    static <B, C, T1, T2, T3, T4> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1, StreamCodec<? super B, T2> c2, Function<C, T2> g2, StreamCodec<? super B, T3> c3, Function<C, T3> g3, StreamCodec<? super B, T4> c4, Function<C, T4> g4, com.mojang.datafixers.util.Function4<T1, T2, T3, T4, C> make) {
        return new HorizonStreamCodecs.Made<>((buffer, value) -> {
            c1.encode(buffer, g1.apply(value));
            c2.encode(buffer, g2.apply(value));
            c3.encode(buffer, g3.apply(value));
            c4.encode(buffer, g4.apply(value));
        }, buffer -> {
            T1 v1 = c1.decode(buffer);
            T2 v2 = c2.decode(buffer);
            T3 v3 = c3.decode(buffer);
            T4 v4 = c4.decode(buffer);
            return make.apply(v1, v2, v3, v4);
        });
    }

    static <B, C, T1, T2, T3, T4, T5> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1, StreamCodec<? super B, T2> c2, Function<C, T2> g2, StreamCodec<? super B, T3> c3, Function<C, T3> g3, StreamCodec<? super B, T4> c4, Function<C, T4> g4, StreamCodec<? super B, T5> c5, Function<C, T5> g5, com.mojang.datafixers.util.Function5<T1, T2, T3, T4, T5, C> make) {
        return new HorizonStreamCodecs.Made<>((buffer, value) -> {
            c1.encode(buffer, g1.apply(value));
            c2.encode(buffer, g2.apply(value));
            c3.encode(buffer, g3.apply(value));
            c4.encode(buffer, g4.apply(value));
            c5.encode(buffer, g5.apply(value));
        }, buffer -> {
            T1 v1 = c1.decode(buffer);
            T2 v2 = c2.decode(buffer);
            T3 v3 = c3.decode(buffer);
            T4 v4 = c4.decode(buffer);
            T5 v5 = c5.decode(buffer);
            return make.apply(v1, v2, v3, v4, v5);
        });
    }

    static <B, C, T1, T2, T3, T4, T5, T6> StreamCodec<B, C> composite(StreamCodec<? super B, T1> c1, Function<C, T1> g1, StreamCodec<? super B, T2> c2, Function<C, T2> g2, StreamCodec<? super B, T3> c3, Function<C, T3> g3, StreamCodec<? super B, T4> c4, Function<C, T4> g4, StreamCodec<? super B, T5> c5, Function<C, T5> g5, StreamCodec<? super B, T6> c6, Function<C, T6> g6, com.mojang.datafixers.util.Function6<T1, T2, T3, T4, T5, T6, C> make) {
        return new HorizonStreamCodecs.Made<>((buffer, value) -> {
            c1.encode(buffer, g1.apply(value));
            c2.encode(buffer, g2.apply(value));
            c3.encode(buffer, g3.apply(value));
            c4.encode(buffer, g4.apply(value));
            c5.encode(buffer, g5.apply(value));
            c6.encode(buffer, g6.apply(value));
        }, buffer -> {
            T1 v1 = c1.decode(buffer);
            T2 v2 = c2.decode(buffer);
            T3 v3 = c3.decode(buffer);
            T4 v4 = c4.decode(buffer);
            T5 v5 = c5.decode(buffer);
            T6 v6 = c6.decode(buffer);
            return make.apply(v1, v2, v3, v4, v5, v6);
        });
    }

    @FunctionalInterface
    interface CodecOperation<B, S, T> {
        StreamCodec<B, T> apply(StreamCodec<B, S> codec);
    }
}
