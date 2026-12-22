package com.mojang.serialization;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

/**
 * The stand-in for DataFixerUpper's MapCodec (MIT): fields of a map, built and run as DataFixerUpper does (HorizonCodecs,
 * RecordCodecBuilder), observed through the game's NbtOps (`standins`, CodecRunProbe). Not modelled: assumeMapUnsafe
 * and MapCodec.dependent.
 */
public abstract class MapCodec<A> extends CompressorHolder implements MapDecoder<A>, MapEncoder<A> {
    public MapCodec() {}

    public final <O> RecordCodecBuilder<O, A> forGetter(Function<O, A> getter) {
        return RecordCodecBuilder.of(getter, this);
    }

    /** Observed: its text "MapCodec[" the encoder's " " the decoder's "]". */
    public static <A> MapCodec<A> of(MapEncoder<A> encoder, MapDecoder<A> decoder) {
        return of(encoder, decoder, () -> "MapCodec[" + encoder + " " + decoder + "]");
    }

    /** Observed: its keys the encoder's, then the decoder's. */
    public static <A> MapCodec<A> of(MapEncoder<A> encoder, MapDecoder<A> decoder, Supplier<String> name) {
        return HorizonCodecs.mapCodecOf(encoder, decoder, name);
    }

    /** Observed (IngredientProbe): one that may name itself, made at its first use, its text its name. */
    public static <A> MapCodec<A> recursive(String name, Function<Codec<A>, MapCodec<A>> wrapped) {
        return new HorizonCodecs.RecursiveMap<>(name, wrapped);
    }

    public MapCodec<A> fieldOf(String name) {
        return codec().fieldOf(name);
    }

    @Override
    public MapCodec<A> withLifecycle(Lifecycle lifecycle) {
        return HorizonCodecs.mapCodecLifecycle(this, lifecycle);
    }

    public Codec<A> codec() {
        return new MapCodecCodec<>(this);
    }

    public MapCodec<A> stable() {
        return withLifecycle(Lifecycle.stable());
    }

    public MapCodec<A> deprecated(int since) {
        return withLifecycle(Lifecycle.deprecated(since));
    }

    public <S> MapCodec<S> xmap(Function<? super A, ? extends S> to, Function<? super S, ? extends A> from) {
        return MapCodec.of(comap(from), map(to), () -> this + "[xmapped]");
    }

    public <S> MapCodec<S> flatXmap(Function<? super A, ? extends DataResult<? extends S>> to, Function<? super S, ? extends DataResult<? extends A>> from) {
        return Codec.of(flatComap(from), flatMap(to), () -> this + "[flatXmapped]");
    }

    public MapCodec<A> validate(Function<A, DataResult<A>> check) {
        return flatXmap(check, check);
    }

    @Override
    public abstract <T> Stream<T> keys(DynamicOps<T> ops);

    public interface ResultFunction<A> {
        <T> DataResult<A> apply(DynamicOps<T> ops, MapLike<T> input, DataResult<A> a);

        <T> RecordBuilder<T> coApply(DynamicOps<T> ops, A input, RecordBuilder<T> t);
    }

    /** Observed: its text the codec's, "[mapResult " the function's "]". */
    public MapCodec<A> mapResult(ResultFunction<A> function) {
        return HorizonCodecs.mapCodecResult(this, function);
    }

    public MapCodec<A> orElse(Consumer<String> onError, A value) {
        return orElse(HorizonCodecs.heard(onError), value);
    }

    public MapCodec<A> orElse(UnaryOperator<String> onError, A value) {
        return mapResult(HorizonCodecs.mapOrElse(onError, () -> value, false));
    }

    public MapCodec<A> orElseGet(Consumer<String> onError, Supplier<? extends A> value) {
        return orElseGet(HorizonCodecs.heard(onError), value);
    }

    public MapCodec<A> orElseGet(UnaryOperator<String> onError, Supplier<? extends A> value) {
        return mapResult(HorizonCodecs.mapOrElse(onError, value, true));
    }

    /** Observed: the value when decoding fails; its text "OrElse[" the value "]" after "[mapResult ". */
    public MapCodec<A> orElse(A value) {
        return mapResult(HorizonCodecs.mapOrElse(null, () -> value, false));
    }

    public MapCodec<A> orElseGet(Supplier<? extends A> value) {
        return mapResult(HorizonCodecs.mapOrElse(null, value, true));
    }

    /** Observed: an error's partial value the supplier's; its text "SetPartial[" the supplier "]" after "[mapResult ". */
    public MapCodec<A> setPartial(Supplier<A> value) {
        return mapResult(HorizonCodecs.mapSetPartial(value));
    }

    public static <A> MapCodec<A> unit(A value) {
        return unit(() -> value);
    }

    public static <A> MapCodec<A> unit(Supplier<A> value) {
        return MapCodec.of(Encoder.empty(), Decoder.unit(value));
    }

    /** A map codec as a codec: reads a map (else "Not a map", stable), leaves the whole input; its text the map codec's. */
    public record MapCodecCodec<A>(MapCodec<A> codec) implements Codec<A> {
        @Override
        public <T> DataResult<Pair<A, T>> decode(DynamicOps<T> ops, T input) {
            return codec.compressedDecode(ops, input).map(r -> Pair.of(r, input));
        }

        @Override
        public <T> DataResult<T> encode(A input, DynamicOps<T> ops, T prefix) {
            return codec.encode(input, ops, codec.compressedBuilder(ops)).build(prefix);
        }

        @Override
        public String toString() {
            return codec.toString();
        }
    }
}
