package com.mojang.serialization;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.codecs.PrimitiveCodec;
import com.mojang.serialization.codecs.UnboundedMapCodec;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/**
 * The stand-in for DataFixerUpper's Codec (MIT): an encoder and a decoder. Codecs are built as DataFixerUpper builds
 * them (fields, lists, maps, records of their getters and constructor, alternatives, dispatches), with the game's texts,
 * and encode and decode as it does: each composition observed through the game's NbtOps (`standins`, CodecRunProbe),
 * results, errors, partial values and lifecycles; dispatched maps through the game's DataComponentPatch.CODEC
 * (StackCodecProbe). Not modelled: Dynamic, pairs, xor, compound lists, simple maps, recursive codecs by name, sized
 * strings, and a field's lifecycles (optionalFieldOf with them is the same as without).
 */
public interface Codec<A> extends Encoder<A>, Decoder<A> {
    PrimitiveCodec<Boolean> BOOL = new HorizonCodecs.Primitive<>("Bool", 0);
    PrimitiveCodec<Byte> BYTE = new HorizonCodecs.Primitive<>("Byte", 1);
    PrimitiveCodec<Short> SHORT = new HorizonCodecs.Primitive<>("Short", 2);
    PrimitiveCodec<Integer> INT = new HorizonCodecs.Primitive<>("Int", 3);
    PrimitiveCodec<Long> LONG = new HorizonCodecs.Primitive<>("Long", 4);
    PrimitiveCodec<Float> FLOAT = new HorizonCodecs.Primitive<>("Float", 5);
    PrimitiveCodec<Double> DOUBLE = new HorizonCodecs.Primitive<>("Double", 6);
    PrimitiveCodec<String> STRING = new HorizonCodecs.Primitive<>("String", 7);
    PrimitiveCodec<java.nio.ByteBuffer> BYTE_BUFFER = new HorizonCodecs.Primitive<>("ByteBuffer", 8);
    PrimitiveCodec<java.util.stream.IntStream> INT_STREAM = new HorizonCodecs.Primitive<>("IntStream", 9);
    PrimitiveCodec<java.util.stream.LongStream> LONG_STREAM = new HorizonCodecs.Primitive<>("LongStream", 10);
    MapCodec<com.mojang.datafixers.util.Unit> EMPTY = MapCodec.of(Encoder.empty(), Decoder.unit(com.mojang.datafixers.util.Unit.INSTANCE));

    @Override
    default Codec<A> withLifecycle(Lifecycle lifecycle) {
        return HorizonCodecs.codecLifecycle(this, lifecycle);
    }

    default Codec<A> stable() {
        return withLifecycle(Lifecycle.stable());
    }

    default Codec<A> deprecated(int since) {
        return withLifecycle(Lifecycle.deprecated(since));
    }

    static <A> Codec<A> of(Encoder<A> encoder, Decoder<A> decoder) {
        return of(encoder, decoder, "Codec[" + encoder + " " + decoder + "]");
    }

    static <A> Codec<A> of(Encoder<A> encoder, Decoder<A> decoder, String name) {
        return HorizonCodecs.codecOf(encoder, decoder, name);
    }

    static <A> MapCodec<A> of(MapEncoder<A> encoder, MapDecoder<A> decoder) {
        return MapCodec.of(encoder, decoder);
    }

    static <A> MapCodec<A> of(MapEncoder<A> encoder, MapDecoder<A> decoder, Supplier<String> name) {
        return MapCodec.of(encoder, decoder, name);
    }

    static <F, S> Codec<Either<F, S>> either(Codec<F> first, Codec<S> second) {
        return new HorizonCodecs.EitherCodec<>(first, second);
    }

    /** Observed: the primary's value, else the alternative's; written by the primary. */
    static <T> Codec<T> withAlternative(Codec<T> primary, Codec<? extends T> alternative) {
        return Codec.<T, T>either(primary, (Codec<T>) alternative).xmap(Either::unwrap, Either::left);
    }

    static <T, U> Codec<T> withAlternative(Codec<T> primary, Codec<U> alternative, Function<U, T> converter) {
        return either(primary, alternative).xmap(e -> e.map(v -> v, converter), Either::left);
    }

    static <F, S> MapCodec<Either<F, S>> mapEither(MapCodec<F> first, MapCodec<S> second) {
        return new HorizonCodecs.EitherMapCodec<>(first, second);
    }

    /** A string of some lengths: DataFixerUpper's (MIT), observed (TextCodecProbe). */
    static Codec<String> string(int min, int max) {
        return STRING.validate(s -> {
            int length = s.length();
            if (length < min) return DataResult.error(() -> "String \"" + s + "\" is too short: " + length + ", expected range [" + min + "-" + max + "]");
            if (length > max) return DataResult.error(() -> "String \"" + s + "\" is too long: " + length + ", expected range [" + min + "-" + max + "]");
            return DataResult.success(s);
        });
    }

    static Codec<String> sizeLimitedString(int max) {
        return string(0, max);
    }

    static <E> Codec<List<E>> list(Codec<E> element) {
        return list(element, 0, Integer.MAX_VALUE);
    }

    static <E> Codec<List<E>> list(Codec<E> element, int min, int max) {
        return new HorizonCodecs.ListCodec<>(element, min, max);
    }

    static <K, V> UnboundedMapCodec<K, V> unboundedMap(Codec<K> key, Codec<V> element) {
        return new UnboundedMapCodec<>(key, element);
    }

    static <K, V> Codec<java.util.Map<K, V>> dispatchedMap(Codec<K> keyCodec, Function<K, Codec<? extends V>> valueCodecFunction) {
        return new com.mojang.serialization.codecs.DispatchedMapCodec<>(keyCodec, valueCodecFunction);
    }

    /** Observed: a name the function doesn't know, or a value it gives none for, is an error naming it. */
    static <E> Codec<E> stringResolver(Function<E, String> toString, Function<String, E> fromString) {
        return STRING.flatXmap(name -> {
            E value = fromString.apply(name);
            return value != null ? DataResult.success(value) : DataResult.error(() -> "Unknown element name:" + name);
        }, e -> {
            String name = toString.apply(e);
            return name != null ? DataResult.success(name) : DataResult.error(() -> "Element with unknown name: " + e);
        });
    }

    static <F> MapCodec<Optional<F>> optionalField(String name, Codec<F> codec, boolean lenient) {
        return new HorizonCodecs.OptionalField<>(name, codec, lenient);
    }

    static <A> Codec<A> lazyInitialized(Supplier<Codec<A>> maker) {
        return new HorizonCodecs.Lazy<>(maker);
    }

    default Codec<List<A>> listOf() {
        return list(this);
    }

    default Codec<List<A>> listOf(int min, int max) {
        return list(this, min, max);
    }

    default Codec<List<A>> sizeLimitedListOf(int max) {
        return listOf(0, max);
    }

    default <S> Codec<S> xmap(Function<? super A, ? extends S> to, Function<? super S, ? extends A> from) {
        return Codec.of(comap(from), map(to), this + "[xmapped]");
    }

    default <S> Codec<S> comapFlatMap(Function<? super A, ? extends DataResult<? extends S>> to, Function<? super S, ? extends A> from) {
        return Codec.of(comap(from), flatMap(to), this + "[comapFlatMapped]");
    }

    default <S> Codec<S> flatComapMap(Function<? super A, ? extends S> to, Function<? super S, ? extends DataResult<? extends A>> from) {
        return Codec.of(flatComap(from), map(to), this + "[flatComapMapped]");
    }

    default <S> Codec<S> flatXmap(Function<? super A, ? extends DataResult<? extends S>> to, Function<? super S, ? extends DataResult<? extends A>> from) {
        return Codec.of(flatComap(from), flatMap(to), this + "[flatXmapped]");
    }

    /** Observed: its text "Field[" name ": " the codec's "]", its keys the name twice (its encoder's and decoder's). */
    @Override
    default MapCodec<A> fieldOf(String name) {
        return MapCodec.of(new HorizonCodecs.FieldEncoder<>(name, this), new HorizonCodecs.FieldDecoder<>(name, this), () -> "Field[" + name + ": " + this + "]");
    }

    default MapCodec<Optional<A>> optionalFieldOf(String name) {
        return optionalField(name, this, false);
    }

    /** Observed: the fallback when the field isn't there; not written when the value is the fallback. */
    default MapCodec<A> optionalFieldOf(String name, A fallback) {
        return optionalField(name, this, false).xmap(o -> o.orElse(fallback), a -> Objects.equals(a, fallback) ? Optional.empty() : Optional.of(a));
    }

    default MapCodec<A> optionalFieldOf(String name, A fallback, Lifecycle lifecycle) {
        return optionalFieldOf(name, fallback);
    }

    default MapCodec<Optional<A>> lenientOptionalFieldOf(String name) {
        return optionalField(name, this, true);
    }

    /** Observed: as optionalFieldOf, a value that can't be read the fallback too. */
    default MapCodec<A> lenientOptionalFieldOf(String name, A fallback) {
        return optionalField(name, this, true).xmap(o -> o.orElse(fallback), a -> Objects.equals(a, fallback) ? Optional.empty() : Optional.of(a));
    }

    default MapCodec<A> lenientOptionalFieldOf(String name, A fallback, Lifecycle lifecycle) {
        return lenientOptionalFieldOf(name, fallback);
    }

    interface ResultFunction<A> {
        <T> DataResult<Pair<A, T>> apply(DynamicOps<T> ops, T input, DataResult<Pair<A, T>> a);

        <T> DataResult<T> coApply(DynamicOps<T> ops, A input, DataResult<T> t);
    }

    default Codec<A> mapResult(ResultFunction<A> function) {
        return HorizonCodecs.codecResult(this, function);
    }

    default Codec<A> orElse(Consumer<String> onError, A value) {
        return orElse(HorizonCodecs.heard(onError), value);
    }

    /**
     * Observed: the value when decoding fails (onError only sees an error's message if something asks for it, which
     * decoding then doesn't); an encoding's error goes through onError.
     */
    default Codec<A> orElse(UnaryOperator<String> onError, A value) {
        return mapResult(HorizonCodecs.orElse(onError, () -> value, false));
    }

    default Codec<A> orElseGet(Consumer<String> onError, Supplier<? extends A> value) {
        return orElseGet(HorizonCodecs.heard(onError), value);
    }

    default Codec<A> orElseGet(UnaryOperator<String> onError, Supplier<? extends A> value) {
        return mapResult(HorizonCodecs.orElse(onError, value, true));
    }

    default Codec<A> orElse(A value) {
        return mapResult(HorizonCodecs.orElse(null, () -> value, false));
    }

    default Codec<A> orElseGet(Supplier<? extends A> value) {
        return mapResult(HorizonCodecs.orElse(null, value, true));
    }

    /** Observed: its text "Codec[" the codec " " the codec "[promotePartial]]"; only decoding promotes. */
    @Override
    default Codec<A> promotePartial(Consumer<String> onError) {
        return Codec.of(this, HorizonCodecs.promoted(this, onError));
    }

    static <A> Codec<A> unit(A value) {
        return MapCodec.unit(value).codec();
    }

    static <A> Codec<A> unit(Supplier<A> value) {
        return MapCodec.unit(value).codec();
    }

    default <E> Codec<E> dispatch(Function<? super E, ? extends A> type, Function<? super A, ? extends MapCodec<? extends E>> codec) {
        return dispatch("type", type, codec);
    }

    default <E> Codec<E> dispatch(String typeKey, Function<? super E, ? extends A> type, Function<? super A, ? extends MapCodec<? extends E>> codec) {
        return partialDispatch(typeKey, type.andThen(DataResult::success), codec.andThen(DataResult::success));
    }

    default <E> Codec<E> dispatchStable(Function<? super E, ? extends A> type, Function<? super A, ? extends MapCodec<? extends E>> codec) {
        return partialDispatch("type", e -> DataResult.success(type.apply(e), Lifecycle.stable()), a -> DataResult.success(codec.apply(a), Lifecycle.stable()));
    }

    default <E> Codec<E> partialDispatch(String typeKey, Function<? super E, ? extends DataResult<? extends A>> type,
            Function<? super A, ? extends DataResult<? extends MapCodec<? extends E>>> codec) {
        return new HorizonCodecs.KeyDispatch<>(typeKey, this, type, codec).codec();
    }

    default <E> MapCodec<E> dispatchMap(Function<? super E, ? extends A> type, Function<? super A, ? extends MapCodec<? extends E>> codec) {
        return dispatchMap("type", type, codec);
    }

    default <E> MapCodec<E> dispatchMap(String typeKey, Function<? super E, ? extends A> type, Function<? super A, ? extends MapCodec<? extends E>> codec) {
        return new HorizonCodecs.KeyDispatch<>(typeKey, this, type.andThen(DataResult::success), codec.andThen(DataResult::success));
    }

    default Codec<A> validate(Function<A, DataResult<A>> check) {
        return flatXmap(check, check);
    }

    /** Observed: a value from min to max (by compareTo) is a success, any other an error naming the range. */
    static <N extends Number & Comparable<N>> Function<N, DataResult<N>> checkRange(N min, N max) {
        return value -> value.compareTo(min) >= 0 && value.compareTo(max) <= 0 ? DataResult.success(value)
                : DataResult.error(() -> "Value " + value + " outside of range [" + min + ":" + max + "]");
    }

    static Codec<Integer> intRange(int min, int max) {
        Function<Integer, DataResult<Integer>> check = checkRange(min, max);
        return INT.flatXmap(check, check);
    }

    static Codec<Float> floatRange(float min, float max) {
        Function<Float, DataResult<Float>> check = checkRange(min, max);
        return FLOAT.flatXmap(check, check);
    }

    static Codec<Double> doubleRange(double min, double max) {
        Function<Double, DataResult<Double>> check = checkRange(min, max);
        return DOUBLE.flatXmap(check, check);
    }
}
