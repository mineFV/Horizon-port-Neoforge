package com.mojang.serialization;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.codecs.PrimitiveCodec;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

/**
 * Not the game's: the codecs this model makes, run as DataFixerUpper (MIT) runs its own, each observed through the game's
 * NbtOps (`standins`, CodecRunProbe): their results, errors' messages, partial values, lifecycles, keys and texts. The
 * game's own codecs that no one here has written yet (BlockState.CODEC...) are named only, and refuse to run.
 */
public final class HorizonCodecs {
    private HorizonCodecs() {}

    /** A codec of the game's (BlockState.CODEC...): its name; running it refuses. Not the game's API. */
    public static <A> Codec<A> game(String name) {
        return new Game<>(name);
    }

    /** A map codec of the game's (GlobalPos.MAP_CODEC...): its name; running it refuses. Not the game's API. */
    public static <A> MapCodec<A> gameMap(String name) {
        return new GameMap<>(name);
    }

    /** Whether each element is a number to the ops (DynamicOps' lists of numbers). */
    static <T> boolean numbers(DynamicOps<T> ops, List<T> list) {
        for (T element : list) {
            if (ops.getNumberValue(element).result().isEmpty()) return false;
        }
        return true;
    }

    /** An error's message given to a consumer, then kept (orElse's onError). */
    static UnaryOperator<String> heard(Consumer<String> onError) {
        return message -> {
            onError.accept(message);
            return message;
        };
    }

    /** A decoder whose errors' partial values are successes (promotePartial). */
    static <A> Decoder<A> promoted(Decoder<A> decoder, Consumer<String> onError) {
        return new Decoder<A>() {
            @Override
            public <T> DataResult<Pair<A, T>> decode(DynamicOps<T> ops, T input) {
                return decoder.decode(ops, input).promotePartial(onError);
            }

            @Override
            public String toString() {
                return decoder + "[promotePartial]";
            }
        };
    }

    private static UnsupportedOperationException refused(String name) {
        return new UnsupportedOperationException("the game's codec " + name + " isn't modelled (horizon-port-neoforge)");
    }

    static final class Game<A> implements Codec<A> {
        private final String name;

        Game(String name) {
            this.name = name;
        }

        @Override
        public <T> DataResult<T> encode(A input, DynamicOps<T> ops, T prefix) {
            throw refused(name);
        }

        @Override
        public <T> DataResult<Pair<A, T>> decode(DynamicOps<T> ops, T input) {
            throw refused(name);
        }

        @Override
        public String toString() {
            return name;
        }
    }

    static final class GameMap<A> extends MapCodec<A> {
        private final String name;

        GameMap(String name) {
            this.name = name;
        }

        @Override
        public <T> Stream<T> keys(DynamicOps<T> ops) {
            throw refused(name);
        }

        @Override
        public <T> DataResult<A> decode(DynamicOps<T> ops, MapLike<T> input) {
            throw refused(name);
        }

        @Override
        public <T> RecordBuilder<T> encode(A input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
            throw refused(name);
        }

        @Override
        public String toString() {
            return name;
        }
    }

    /** A primitive codec: its text is its name (observed); what it reads and writes, by kind. */
    public static final class Primitive<A> implements PrimitiveCodec<A> {
        private final String name;
        private final int kind;

        Primitive(String name, int kind) {
            this.name = name;
            this.kind = kind;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> DataResult<A> read(DynamicOps<T> ops, T input) {
            Object r = switch (kind) {
                case 0 -> ops.getBooleanValue(input);
                case 1 -> ops.getNumberValue(input).map(Number::byteValue);
                case 2 -> ops.getNumberValue(input).map(Number::shortValue);
                case 3 -> ops.getNumberValue(input).map(Number::intValue);
                case 4 -> ops.getNumberValue(input).map(Number::longValue);
                case 5 -> ops.getNumberValue(input).map(Number::floatValue);
                case 6 -> ops.getNumberValue(input).map(Number::doubleValue);
                case 7 -> ops.getStringValue(input);
                case 8 -> ops.getByteBuffer(input);
                case 9 -> ops.getIntStream(input);
                default -> ops.getLongStream(input);
            };
            return (DataResult<A>) r;
        }

        @Override
        public <T> T write(DynamicOps<T> ops, A value) {
            return switch (kind) {
                case 0 -> ops.createBoolean((Boolean) value);
                case 1 -> ops.createByte((Byte) value);
                case 2 -> ops.createShort((Short) value);
                case 3 -> ops.createInt((Integer) value);
                case 4 -> ops.createLong((Long) value);
                case 5 -> ops.createFloat((Float) value);
                case 6 -> ops.createDouble((Double) value);
                case 7 -> ops.createString((String) value);
                case 8 -> ops.createByteList((java.nio.ByteBuffer) value);
                case 9 -> ops.createIntList((java.util.stream.IntStream) value);
                default -> ops.createLongList((java.util.stream.LongStream) value);
            };
        }

        @Override
        public String toString() {
            return name;
        }
    }

    /** A field's writing: the value under its name. */
    static final class FieldEncoder<A> extends MapEncoder.Implementation<A> {
        private final String name;
        private final Encoder<A> elementCodec;

        FieldEncoder(String name, Encoder<A> elementCodec) {
            this.name = name;
            this.elementCodec = elementCodec;
        }

        @Override
        public <T> RecordBuilder<T> encode(A input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
            return prefix.add(name, elementCodec.encodeStart(ops, input));
        }

        @Override
        public <T> Stream<T> keys(DynamicOps<T> ops) {
            return Stream.of(ops.createString(name));
        }

        @Override
        public String toString() {
            return "FieldEncoder[" + name + " " + elementCodec + "]";
        }
    }

    /** A field's reading. Observed: "No key " the name " in " the map, when it isn't there. */
    static final class FieldDecoder<A> extends MapDecoder.Implementation<A> {
        private final String name;
        private final Decoder<A> elementCodec;

        FieldDecoder(String name, Decoder<A> elementCodec) {
            this.name = name;
            this.elementCodec = elementCodec;
        }

        @Override
        public <T> DataResult<A> decode(DynamicOps<T> ops, MapLike<T> input) {
            T value = input.get(name);
            if (value == null) return DataResult.error(() -> "No key " + name + " in " + input);
            return elementCodec.parse(ops, value);
        }

        @Override
        public <T> Stream<T> keys(DynamicOps<T> ops) {
            return Stream.of(ops.createString(name));
        }

        @Override
        public String toString() {
            return "FieldDecoder[" + name + " " + elementCodec + "]";
        }
    }

    /**
     * An optional field. Observed: empty when it isn't there; a value that can't be read an error whose partial value
     * is empty (lenient: empty); written only when there is a value; one key.
     */
    static final class OptionalField<A> extends MapCodec<Optional<A>> {
        private final String name;
        private final Codec<A> elementCodec;
        private final boolean lenient;

        OptionalField(String name, Codec<A> elementCodec, boolean lenient) {
            this.name = name;
            this.elementCodec = elementCodec;
            this.lenient = lenient;
        }

        @Override
        public <T> DataResult<Optional<A>> decode(DynamicOps<T> ops, MapLike<T> input) {
            T value = input.get(name);
            if (value == null) return DataResult.success(Optional.empty());
            DataResult<A> parsed = elementCodec.parse(ops, value);
            if (parsed.isError() && lenient) return DataResult.success(Optional.empty());
            return parsed.map(Optional::of).setPartial(parsed.resultOrPartial());
        }

        @Override
        public <T> RecordBuilder<T> encode(Optional<A> input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
            if (input.isPresent()) return prefix.add(name, elementCodec.encodeStart(ops, input.get()));
            return prefix;
        }

        @Override
        public <T> Stream<T> keys(DynamicOps<T> ops) {
            return Stream.of(ops.createString(name));
        }

        @Override
        public String toString() {
            return "OptionalFieldCodec[" + name + ": " + elementCodec + "]";
        }
    }

    /**
     * A list. Observed: written by the ops' list builder; read element by element, those that can't be read left out
     * (and given back as what is left), errors' messages joined the last first; a size outside [min, max] an error
     * naming it (reading: what was read past max left out, its partial value the rest).
     */
    static final class ListCodec<E> implements Codec<List<E>> {
        private final Codec<E> elementCodec;
        private final int minSize;
        private final int maxSize;

        ListCodec(Codec<E> elementCodec, int minSize, int maxSize) {
            this.elementCodec = elementCodec;
            this.minSize = minSize;
            this.maxSize = maxSize;
        }

        private <R> DataResult<R> tooShort(int size) {
            return DataResult.error(() -> "List is too short: " + size + ", expected range [" + minSize + "-" + maxSize + "]");
        }

        private <R> DataResult<R> tooLong(int size) {
            return DataResult.error(() -> "List is too long: " + size + ", expected range [" + minSize + "-" + maxSize + "]");
        }

        @Override
        public <T> DataResult<T> encode(List<E> input, DynamicOps<T> ops, T prefix) {
            if (input.size() < minSize) return tooShort(input.size());
            if (input.size() > maxSize) return tooLong(input.size());
            ListBuilder<T> builder = ops.listBuilder();
            for (E element : input) builder.add(elementCodec.encodeStart(ops, element));
            return builder.build(prefix);
        }

        @Override
        public <T> DataResult<Pair<List<E>, T>> decode(DynamicOps<T> ops, T input) {
            return ops.getList(input).setLifecycle(Lifecycle.stable()).flatMap(stream -> {
                List<E> elements = new ArrayList<>();
                List<T> failed = new ArrayList<>();
                DataResult<Unit>[] result = new DataResult[] {DataResult.success(Unit.INSTANCE, Lifecycle.stable())};
                int[] total = {0};
                stream.accept(value -> {
                    total[0]++;
                    if (elements.size() >= maxSize) {
                        failed.add(value);
                        return;
                    }
                    DataResult<Pair<E, T>> elementResult = elementCodec.decode(ops, value);
                    if (elementResult.isError()) failed.add(value);
                    elementResult.resultOrPartial().ifPresent(pair -> elements.add(pair.getFirst()));
                    result[0] = result[0].apply2stable((r, element) -> r, elementResult);
                });
                if (elements.size() < minSize) return tooShort(elements.size());
                T errors = ops.createList(failed.stream());
                Pair<List<E>, T> pair = Pair.of(List.copyOf(elements), errors);
                DataResult<Unit> outcome = total[0] > maxSize ? tooLong(total[0]) : result[0];
                return outcome.map(ignored -> pair).setPartial(pair);
            });
        }

        @Override
        public String toString() {
            return "ListCodec[" + elementCodec + "]";
        }
    }

    /**
     * Either of two codecs. Observed: the first's value, else the second's, else whichever has a partial value, else
     * an error naming both; written by the side the value is.
     */
    record EitherCodec<F, S>(Codec<F> first, Codec<S> second) implements Codec<Either<F, S>> {
        @Override
        public <T> DataResult<Pair<Either<F, S>, T>> decode(DynamicOps<T> ops, T input) {
            DataResult<Pair<Either<F, S>, T>> firstRead = first.decode(ops, input).map(vo -> vo.mapFirst(Either::left));
            if (firstRead.isSuccess()) return firstRead;
            DataResult<Pair<Either<F, S>, T>> secondRead = second.decode(ops, input).map(vo -> vo.mapFirst(Either::right));
            if (secondRead.isSuccess()) return secondRead;
            if (firstRead.hasResultOrPartial()) return firstRead;
            if (secondRead.hasResultOrPartial()) return secondRead;
            return DataResult.error(() -> "Failed to parse either. First: " + firstRead.error().orElseThrow().message() + "; Second: " + secondRead.error().orElseThrow().message());
        }

        @Override
        public <T> DataResult<T> encode(Either<F, S> input, DynamicOps<T> ops, T prefix) {
            return input.map(value1 -> first.encode(value1, ops, prefix), value2 -> second.encode(value2, ops, prefix));
        }

        @Override
        public String toString() {
            return "EitherCodec[first=" + first + ", second=" + second + "]";
        }
    }

    /** Either of two map codecs. Observed: the first's, else the second's, else both errors, the second's first. */
    static final class EitherMapCodec<F, S> extends MapCodec<Either<F, S>> {
        private final MapCodec<F> first;
        private final MapCodec<S> second;

        EitherMapCodec(MapCodec<F> first, MapCodec<S> second) {
            this.first = first;
            this.second = second;
        }

        @Override
        public <T> DataResult<Either<F, S>> decode(DynamicOps<T> ops, MapLike<T> input) {
            DataResult<Either<F, S>> firstRead = first.decode(ops, input).map(Either::left);
            if (firstRead.isSuccess()) return firstRead;
            DataResult<Either<F, S>> secondRead = second.decode(ops, input).map(Either::right);
            if (secondRead.isSuccess()) return secondRead;
            return firstRead.apply2((x, y) -> y, secondRead);
        }

        @Override
        public <T> RecordBuilder<T> encode(Either<F, S> input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
            return input.map(value1 -> first.encode(value1, ops, prefix), value2 -> second.encode(value2, ops, prefix));
        }

        @Override
        public <T> Stream<T> keys(DynamicOps<T> ops) {
            return Stream.concat(first.keys(ops), second.keys(ops));
        }

        @Override
        public String toString() {
            return "EitherMapCodec[" + first + ", " + second + "]";
        }
    }

    /**
     * NeoForge's xor of two map codecs (NeoForgeExtraCodecs.xor). Observed (ExtraCodecProbe): exactly one of them read;
     * both read, an error naming both values whose partial value is the first's; neither, both errors, the second's
     * first; written by the side the value is.
     */
    public static final class XorMap<F, S> extends MapCodec<Either<F, S>> {
        private final MapCodec<F> first;
        private final MapCodec<S> second;

        public XorMap(MapCodec<F> first, MapCodec<S> second) {
            this.first = first;
            this.second = second;
        }

        @Override
        public <T> DataResult<Either<F, S>> decode(DynamicOps<T> ops, MapLike<T> input) {
            DataResult<Either<F, S>> firstRead = first.decode(ops, input).map(Either::left);
            DataResult<Either<F, S>> secondRead = second.decode(ops, input).map(Either::right);
            if (firstRead.isSuccess() && secondRead.isSuccess()) {
                Either<F, S> one = firstRead.result().get(), other = secondRead.result().get();
                return DataResult.error(() -> "Both alternatives read successfully, cannot pick the correct one; first: " + one + " second: " + other, one);
            }
            if (firstRead.isSuccess()) return firstRead;
            if (secondRead.isSuccess()) return secondRead;
            return firstRead.apply2((x, y) -> y, secondRead);
        }

        @Override
        public <T> RecordBuilder<T> encode(Either<F, S> input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
            return input.map(value1 -> first.encode(value1, ops, prefix), value2 -> second.encode(value2, ops, prefix));
        }

        @Override
        public <T> Stream<T> keys(DynamicOps<T> ops) {
            return Stream.concat(first.keys(ops), second.keys(ops)).distinct();
        }

        @Override
        public String toString() {
            return "XorMapCodec[" + first + ", " + second + "]";
        }
    }

    /**
     * NeoForge's alternative of two map codecs (NeoForgeExtraCodecs.withAlternative). Observed (ExtraCodecProbe): what
     * the first reads, else what the second does, errors and partial values its own; written by the first, by the
     * second where the first can't.
     */
    public static final class AlternativeMap<A> extends MapCodec<A> {
        private final MapCodec<A> first;
        private final MapCodec<A> second;

        public AlternativeMap(MapCodec<A> first, MapCodec<A> second) {
            this.first = first;
            this.second = second;
        }

        @Override
        public <T> DataResult<A> decode(DynamicOps<T> ops, MapLike<T> input) {
            DataResult<A> read = first.decode(ops, input);
            return read.isSuccess() ? read : second.decode(ops, input);
        }

        @Override
        public <T> RecordBuilder<T> encode(A input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
            boolean written = first.encode(input, ops, ops.mapBuilder()).build(ops.empty()).isSuccess();
            return (written ? first : second).encode(input, ops, prefix);
        }

        @Override
        public <T> Stream<T> keys(DynamicOps<T> ops) {
            return Stream.concat(first.keys(ops), second.keys(ops)).distinct();
        }

        @Override
        public String toString() {
            return "AlternativeMapCodec[" + first + ", " + second + "]";
        }
    }

    /**
     * NeoForge's dispatch or else a map codec (NeoForgeExtraCodecs.dispatchMapOrElse). Observed (ExtraCodecProbe): the
     * dispatch where the map has its key ("type"), whatever it holds, the other where it hasn't (a null's missing);
     * written by the side the value is.
     */
    public static final class DispatchOrElse<E, B> extends MapCodec<Either<E, B>> {
        private final MapCodec<E> dispatch;
        private final MapCodec<B> orElse;

        public DispatchOrElse(MapCodec<E> dispatch, MapCodec<B> orElse) {
            this.dispatch = dispatch;
            this.orElse = orElse;
        }

        @Override
        public <T> DataResult<Either<E, B>> decode(DynamicOps<T> ops, MapLike<T> input) {
            if (input.get("type") != null) return dispatch.decode(ops, input).map(Either::left);
            return orElse.decode(ops, input).map(Either::right);
        }

        @Override
        public <T> RecordBuilder<T> encode(Either<E, B> input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
            return input.map(value1 -> dispatch.encode(value1, ops, prefix), value2 -> orElse.encode(value2, ops, prefix));
        }

        @Override
        public <T> Stream<T> keys(DynamicOps<T> ops) {
            return Stream.concat(dispatch.keys(ops), orElse.keys(ops)).distinct();
        }

        @Override
        public String toString() {
            return "DispatchOrElse[" + dispatch + ", " + orElse + "]";
        }
    }

    /**
     * A dispatch: a key's codec gives the type, the type gives the map codec of the rest. Observed: its keys the type's
     * key and "value"; a missing type an error naming the key and the map; written with the type last.
     */
    public static final class KeyDispatch<K, V> extends MapCodec<V> {
        private final String typeKey;
        private final Codec<K> keyCodec;
        private final Function<? super V, ? extends DataResult<? extends K>> type;
        private final Function<? super K, ? extends DataResult<? extends MapCodec<? extends V>>> codec;

        KeyDispatch(String typeKey, Codec<K> keyCodec, Function<? super V, ? extends DataResult<? extends K>> type,
                Function<? super K, ? extends DataResult<? extends MapCodec<? extends V>>> codec) {
            this.typeKey = typeKey;
            this.keyCodec = keyCodec;
            this.type = type;
            this.codec = codec;
        }

        @Override
        public <T> DataResult<V> decode(DynamicOps<T> ops, MapLike<T> input) {
            T elementName = input.get(typeKey);
            if (elementName == null) return DataResult.error(() -> "Input does not contain a key [" + typeKey + "]: " + input);
            return keyCodec.decode(ops, elementName).flatMap(t -> {
                DataResult<? extends MapCodec<? extends V>> res = codec.apply(t.getFirst());
                return res.flatMap(elementDecoder -> elementDecoder.decode(ops, input).map(v -> (V) v));
            });
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> RecordBuilder<T> encode(V input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
            DataResult<MapEncoder<V>> encoderResult = type.apply(input).flatMap(k -> codec.apply(k).map(c -> (MapEncoder<V>) c));
            RecordBuilder<T> builder = prefix.withErrorsFrom(encoderResult);
            if (encoderResult.isError()) return builder;
            MapEncoder<V> elementEncoder = encoderResult.result().get();
            return elementEncoder.encode(input, ops, builder).add(typeKey, type.apply(input).flatMap(t -> keyCodec.encodeStart(ops, t)));
        }

        @Override
        public <T> Stream<T> keys(DynamicOps<T> ops) {
            return Stream.of(typeKey, "value").map(ops::createString);
        }

        @Override
        public String toString() {
            return "KeyDispatchCodec[" + keyCodec + " " + type + " " + codec + "]";
        }
    }

    /** A codec made later, by a supplier, once: its text "RecursiveCodec[" the supplier's "]" (observed). */
    public static final class Lazy<A> implements Codec<A> {
        private final Supplier<Codec<A>> maker;
        private Codec<A> made;

        Lazy(Supplier<Codec<A>> maker) {
            this.maker = maker;
        }

        synchronized Codec<A> get() {
            if (made == null) made = maker.get();
            return made;
        }

        @Override
        public <T> DataResult<Pair<A, T>> decode(DynamicOps<T> ops, T input) {
            return get().decode(ops, input);
        }

        @Override
        public <T> DataResult<T> encode(A input, DynamicOps<T> ops, T prefix) {
            return get().encode(input, ops, prefix);
        }

        @Override
        public String toString() {
            return "RecursiveCodec[" + maker + "]";
        }
    }

    /** A map codec that may name itself, made once, at its first use: its text its name (MapCodec.recursive). */
    public static final class RecursiveMap<A> extends MapCodec<A> {
        private final String name;
        private final Function<Codec<A>, MapCodec<A>> wrapped;
        private MapCodec<A> made;

        RecursiveMap(String name, Function<Codec<A>, MapCodec<A>> wrapped) {
            this.name = name;
            this.wrapped = wrapped;
        }

        synchronized MapCodec<A> get() {
            if (made == null) made = wrapped.apply(codec());
            return made;
        }

        @Override
        public <T> RecordBuilder<T> encode(A input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
            return get().encode(input, ops, prefix);
        }

        @Override
        public <T> DataResult<A> decode(DynamicOps<T> ops, MapLike<T> input) {
            return get().decode(ops, input);
        }

        @Override
        public <T> Stream<T> keys(DynamicOps<T> ops) {
            return get().keys(ops);
        }

        @Override
        public String toString() {
            return "RecursiveMapCodec[" + name + "]";
        }
    }

    /** The game's ExtraCodecs.optionalEmptyMap (see there): here, as the game's own anonymous class has a number of its own. */
    public static final class OptionalEmptyMap<A> implements Codec<Optional<A>> {
        private final Codec<A> codec;

        public OptionalEmptyMap(Codec<A> codec) {
            this.codec = codec;
        }

        @Override
        public <T> DataResult<Pair<Optional<A>, T>> decode(DynamicOps<T> ops, T input) {
            Optional<MapLike<T>> map = ops.getMap(input).result();
            if (map.isPresent() && map.get().entries().findFirst().isEmpty()) return DataResult.success(Pair.of(Optional.empty(), input));
            return codec.decode(ops, input).map(read -> read.mapFirst(Optional::of));
        }

        @Override
        public <T> DataResult<T> encode(Optional<A> input, DynamicOps<T> ops, T prefix) {
            return input.isEmpty() ? DataResult.success(ops.emptyMap()) : codec.encode(input.get(), ops, prefix);
        }
    }

    // The compositions of encoders, decoders and codecs (as DataFixerUpper makes them, each observed): here, as the
    // game's own anonymous classes have other numbers and kinds than these would have in the stand-ins.

    static <A, B> Encoder<B> comap(Encoder<A> self, Function<? super B, ? extends A> function) {
        return new Encoder<B>() {
            @Override
            public <T> DataResult<T> encode(B input, DynamicOps<T> ops, T prefix) {
                return self.encode(function.apply(input), ops, prefix);
            }

            @Override
            public String toString() {
                return self + "[comapped]";
            }
        };
    }

    static <A, B> Encoder<B> flatComap(Encoder<A> self, Function<? super B, ? extends DataResult<? extends A>> function) {
        return new Encoder<B>() {
            @Override
            public <T> DataResult<T> encode(B input, DynamicOps<T> ops, T prefix) {
                return function.apply(input).flatMap(a -> self.encode(a, ops, prefix));
            }

            @Override
            public String toString() {
                return self + "[flatComapped]";
            }
        };
    }

    static <A> Encoder<A> encoderLifecycle(Encoder<A> self, Lifecycle lifecycle) {
        return new Encoder<A>() {
            @Override
            public <T> DataResult<T> encode(A input, DynamicOps<T> ops, T prefix) {
                return self.encode(input, ops, prefix).setLifecycle(lifecycle);
            }

            @Override
            public String toString() {
                return self.toString();
            }
        };
    }

    static <A> MapEncoder<A> emptyEncoder() {
        return new MapEncoder.Implementation<A>() {
            @Override
            public <T> RecordBuilder<T> encode(A input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
                return prefix;
            }

            @Override
            public <T> Stream<T> keys(DynamicOps<T> ops) {
                return Stream.empty();
            }

            @Override
            public String toString() {
                return "EmptyEncoder";
            }
        };
    }

    static <A> Encoder<A> errorEncoder(String error) {
        return new Encoder<A>() {
            @Override
            public <T> DataResult<T> encode(A input, DynamicOps<T> ops, T prefix) {
                return DataResult.error(() -> error + " " + input);
            }

            @Override
            public String toString() {
                return "ErrorEncoder[" + error + "]";
            }
        };
    }

    static <A, B> Decoder<B> flatMap(Decoder<A> self, Function<? super A, ? extends DataResult<? extends B>> function) {
        return new Decoder<B>() {
            @Override
            public <T> DataResult<Pair<B, T>> decode(DynamicOps<T> ops, T input) {
                return self.decode(ops, input).flatMap(p -> function.apply(p.getFirst()).map(r -> Pair.of((B) r, p.getSecond())));
            }

            @Override
            public String toString() {
                return self + "[flatMapped]";
            }
        };
    }

    static <A, B> Decoder<B> map(Decoder<A> self, Function<? super A, ? extends B> function) {
        return new Decoder<B>() {
            @Override
            public <T> DataResult<Pair<B, T>> decode(DynamicOps<T> ops, T input) {
                return self.decode(ops, input).map(p -> p.mapFirst(function));
            }

            @Override
            public String toString() {
                return self + "[mapped]";
            }
        };
    }

    static <A> Decoder<A> decoderLifecycle(Decoder<A> self, Lifecycle lifecycle) {
        return new Decoder<A>() {
            @Override
            public <T> DataResult<Pair<A, T>> decode(DynamicOps<T> ops, T input) {
                return self.decode(ops, input).setLifecycle(lifecycle);
            }

            @Override
            public String toString() {
                return self.toString();
            }
        };
    }

    static <A> MapDecoder<A> unitDecoder(Supplier<A> instance) {
        return new MapDecoder.Implementation<A>() {
            @Override
            public <T> DataResult<A> decode(DynamicOps<T> ops, MapLike<T> input) {
                return DataResult.success(instance.get());
            }

            @Override
            public <T> Stream<T> keys(DynamicOps<T> ops) {
                return Stream.empty();
            }

            @Override
            public String toString() {
                return "UnitDecoder[" + instance.get() + "]";
            }
        };
    }

    static <A> Decoder<A> errorDecoder(String error) {
        return new Decoder<A>() {
            @Override
            public <T> DataResult<Pair<A, T>> decode(DynamicOps<T> ops, T input) {
                return DataResult.error(() -> error);
            }

            @Override
            public String toString() {
                return "ErrorDecoder[" + error + "]";
            }
        };
    }

    static <A, B> MapEncoder<B> mapComap(MapEncoder<A> self, Function<? super B, ? extends A> function) {
        return new MapEncoder.Implementation<B>() {
            @Override
            public <T> RecordBuilder<T> encode(B input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
                return self.encode(function.apply(input), ops, prefix);
            }

            @Override
            public <T> Stream<T> keys(DynamicOps<T> ops) {
                return self.keys(ops);
            }

            @Override
            public String toString() {
                return self + "[comapped]";
            }
        };
    }

    static <A, B> MapEncoder<B> mapFlatComap(MapEncoder<A> self, Function<? super B, ? extends DataResult<? extends A>> function) {
        return new MapEncoder.Implementation<B>() {
            @Override
            public <T> RecordBuilder<T> encode(B input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
                DataResult<? extends A> aResult = function.apply(input);
                RecordBuilder<T> builder = prefix.withErrorsFrom(aResult);
                return aResult.map(r -> self.encode(r, ops, builder)).result().orElse(builder);
            }

            @Override
            public <T> Stream<T> keys(DynamicOps<T> ops) {
                return self.keys(ops);
            }

            @Override
            public String toString() {
                return self + "[flatComapped]";
            }
        };
    }

    static <A> Encoder<A> encoder(MapEncoder<A> self) {
        return new Encoder<A>() {
            @Override
            public <T> DataResult<T> encode(A input, DynamicOps<T> ops, T prefix) {
                return self.encode(input, ops, self.compressedBuilder(ops)).build(prefix);
            }

            @Override
            public String toString() {
                return self.toString();
            }
        };
    }

    static <A> MapEncoder<A> mapEncoderLifecycle(MapEncoder<A> self, Lifecycle lifecycle) {
        return new MapEncoder.Implementation<A>() {
            @Override
            public <T> Stream<T> keys(DynamicOps<T> ops) {
                return self.keys(ops);
            }

            @Override
            public <T> RecordBuilder<T> encode(A input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
                return self.encode(input, ops, prefix).setLifecycle(lifecycle);
            }

            @Override
            public String toString() {
                return self.toString();
            }
        };
    }

    static <A> Decoder<A> decoder(MapDecoder<A> self) {
        return new Decoder<A>() {
            @Override
            public <T> DataResult<Pair<A, T>> decode(DynamicOps<T> ops, T input) {
                return self.compressedDecode(ops, input).map(r -> Pair.of(r, input));
            }

            @Override
            public String toString() {
                return self.toString();
            }
        };
    }

    static <A, B> MapDecoder<B> mapFlatMap(MapDecoder<A> self, Function<? super A, ? extends DataResult<? extends B>> function) {
        return new MapDecoder.Implementation<B>() {
            @Override
            public <T> Stream<T> keys(DynamicOps<T> ops) {
                return self.keys(ops);
            }

            @Override
            public <T> DataResult<B> decode(DynamicOps<T> ops, MapLike<T> input) {
                return self.decode(ops, input).flatMap(b -> function.apply(b).map(r -> (B) r));
            }

            @Override
            public String toString() {
                return self + "[flatMapped]";
            }
        };
    }

    static <A, B> MapDecoder<B> mapMap(MapDecoder<A> self, Function<? super A, ? extends B> function) {
        return new MapDecoder.Implementation<B>() {
            @Override
            public <T> DataResult<B> decode(DynamicOps<T> ops, MapLike<T> input) {
                return self.decode(ops, input).map(function);
            }

            @Override
            public <T> Stream<T> keys(DynamicOps<T> ops) {
                return self.keys(ops);
            }

            @Override
            public String toString() {
                return self + "[mapped]";
            }
        };
    }

    static <A, E> MapDecoder<E> mapAp(MapDecoder<A> self, MapDecoder<Function<? super A, ? extends E>> decoder) {
        return new MapDecoder.Implementation<E>() {
            @Override
            public <T> DataResult<E> decode(DynamicOps<T> ops, MapLike<T> input) {
                return self.decode(ops, input).flatMap(f -> decoder.decode(ops, input).map(e -> e.apply(f)));
            }

            @Override
            public <T> Stream<T> keys(DynamicOps<T> ops) {
                return Stream.concat(self.keys(ops), decoder.keys(ops));
            }

            @Override
            public String toString() {
                return decoder + " * " + self;
            }
        };
    }

    static <A> MapDecoder<A> mapDecoderLifecycle(MapDecoder<A> self, Lifecycle lifecycle) {
        return new MapDecoder.Implementation<A>() {
            @Override
            public <T> Stream<T> keys(DynamicOps<T> ops) {
                return self.keys(ops);
            }

            @Override
            public <T> DataResult<A> decode(DynamicOps<T> ops, MapLike<T> input) {
                return self.decode(ops, input).setLifecycle(lifecycle);
            }

            @Override
            public String toString() {
                return self.toString();
            }
        };
    }

    static <T> MapLike<T> forMap(java.util.Map<T, T> map, DynamicOps<T> ops) {
        return new MapLike<T>() {
            @Override
            public T get(T key) {
                return map.get(key);
            }

            @Override
            public T get(String key) {
                return get(ops.createString(key));
            }

            @Override
            public Stream<Pair<T, T>> entries() {
                return map.entrySet().stream().map(e -> Pair.of(e.getKey(), e.getValue()));
            }

            @Override
            public String toString() {
                return "MapLike[" + map + "]";
            }
        };
    }

    static Keyable forStrings(Supplier<Stream<String>> keys) {
        return new Keyable() {
            @Override
            public <T> Stream<T> keys(DynamicOps<T> ops) {
                return keys.get().map(ops::createString);
            }
        };
    }

    static <A> Codec<A> codecLifecycle(Codec<A> self, Lifecycle lifecycle) {
        return new Codec<A>() {
            @Override
            public <T> DataResult<T> encode(A input, DynamicOps<T> ops, T prefix) {
                return self.encode(input, ops, prefix).setLifecycle(lifecycle);
            }

            @Override
            public <T> DataResult<Pair<A, T>> decode(DynamicOps<T> ops, T input) {
                return self.decode(ops, input).setLifecycle(lifecycle);
            }

            @Override
            public String toString() {
                return self.toString();
            }
        };
    }

    static <A> Codec<A> codecOf(Encoder<A> encoder, Decoder<A> decoder, String name) {
        return new Codec<A>() {
            @Override
            public <T> DataResult<Pair<A, T>> decode(DynamicOps<T> ops, T input) {
                return decoder.decode(ops, input);
            }

            @Override
            public <T> DataResult<T> encode(A input, DynamicOps<T> ops, T prefix) {
                return encoder.encode(input, ops, prefix);
            }

            @Override
            public String toString() {
                return name;
            }
        };
    }

    static <A> Codec<A> codecResult(Codec<A> self, Codec.ResultFunction<A> function) {
        return new Codec<A>() {
            @Override
            public <T> DataResult<T> encode(A input, DynamicOps<T> ops, T prefix) {
                return function.coApply(ops, input, self.encode(input, ops, prefix));
            }

            @Override
            public <T> DataResult<Pair<A, T>> decode(DynamicOps<T> ops, T input) {
                return function.apply(ops, input, self.decode(ops, input));
            }

            @Override
            public String toString() {
                return self + "[mapResult " + function + "]";
            }
        };
    }

    /**
     * The game's codec whose results take a lifecycle of the value's own (a registry's entry's; a registry's codecs).
     * Observed (RegistryCodecProbe): what is read, once read, has the value's, an error keeps its own; the text's
     * "WithLifecycle[" and the two functions "]".
     */
    public static <A> Codec<A> withLifecycle(Codec<A> self, Function<A, Lifecycle> read, Function<A, Lifecycle> written) {
        return self.mapResult(new Codec.ResultFunction<A>() {
            @Override
            public <T> DataResult<Pair<A, T>> apply(DynamicOps<T> ops, T input, DataResult<Pair<A, T>> a) {
                return a.result().map(value -> a.setLifecycle(read.apply(value.getFirst()))).orElse(a);
            }

            @Override
            public <T> DataResult<T> coApply(DynamicOps<T> ops, A input, DataResult<T> t) {
                return t.setLifecycle(written.apply(input));
            }

            @Override
            public String toString() {
                return "WithLifecycle[" + read + " " + written + "]";
            }
        });
    }

    /**
     * orElse and orElseGet: the value when decoding fails; onError (when given) only sees an error's message if
     * something asks for it, which decoding then doesn't; an encoding's error goes through it. Observed: their texts
     * "OrElse[" or "OrElseGet[", onError's text and a space when given, the value "]".
     */
    static <A> Codec.ResultFunction<A> orElse(UnaryOperator<String> onError, Supplier<? extends A> value, boolean get) {
        return new Codec.ResultFunction<A>() {
            @Override
            public <T> DataResult<Pair<A, T>> apply(DynamicOps<T> ops, T input, DataResult<Pair<A, T>> a) {
                DataResult<Pair<A, T>> heard = onError == null ? a : a.mapError(onError);
                return DataResult.success(heard.result().orElseGet(() -> Pair.of(value.get(), input)));
            }

            @Override
            public <T> DataResult<T> coApply(DynamicOps<T> ops, A input, DataResult<T> t) {
                return onError == null ? t : t.mapError(onError);
            }

            @Override
            public String toString() {
                return (get ? "OrElseGet[" : "OrElse[") + (onError == null ? "" : onError + " ") + value.get() + "]";
            }
        };
    }

    static <A> MapCodec<A> mapCodecOf(MapEncoder<A> encoder, MapDecoder<A> decoder, Supplier<String> name) {
        return new MapCodec<A>() {
            @Override
            public <T> Stream<T> keys(DynamicOps<T> ops) {
                return Stream.concat(encoder.keys(ops), decoder.keys(ops));
            }

            @Override
            public <T> DataResult<A> decode(DynamicOps<T> ops, MapLike<T> input) {
                return decoder.decode(ops, input);
            }

            @Override
            public <T> RecordBuilder<T> encode(A input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
                return encoder.encode(input, ops, prefix);
            }

            @Override
            public String toString() {
                return name.get();
            }
        };
    }

    static <A> MapCodec<A> mapCodecLifecycle(MapCodec<A> self, Lifecycle lifecycle) {
        return new MapCodec<A>() {
            @Override
            public <T> Stream<T> keys(DynamicOps<T> ops) {
                return self.keys(ops);
            }

            @Override
            public <T> DataResult<A> decode(DynamicOps<T> ops, MapLike<T> input) {
                return self.decode(ops, input).setLifecycle(lifecycle);
            }

            @Override
            public <T> RecordBuilder<T> encode(A input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
                return self.encode(input, ops, prefix).setLifecycle(lifecycle);
            }

            @Override
            public String toString() {
                return self.toString();
            }
        };
    }

    static <A> MapCodec<A> mapCodecResult(MapCodec<A> self, MapCodec.ResultFunction<A> function) {
        return new MapCodec<A>() {
            @Override
            public <T> Stream<T> keys(DynamicOps<T> ops) {
                return self.keys(ops);
            }

            @Override
            public <T> RecordBuilder<T> encode(A input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
                return function.coApply(ops, input, self.encode(input, ops, prefix));
            }

            @Override
            public <T> DataResult<A> decode(DynamicOps<T> ops, MapLike<T> input) {
                return function.apply(ops, input, self.decode(ops, input));
            }

            @Override
            public String toString() {
                return self + "[mapResult " + function + "]";
            }
        };
    }

    /** A map codec's orElse and orElseGet: as a codec's (orElse above). */
    static <A> MapCodec.ResultFunction<A> mapOrElse(UnaryOperator<String> onError, Supplier<? extends A> value, boolean get) {
        return new MapCodec.ResultFunction<A>() {
            @Override
            public <T> DataResult<A> apply(DynamicOps<T> ops, MapLike<T> input, DataResult<A> a) {
                DataResult<A> heard = onError == null ? a : a.mapError(onError);
                return DataResult.success(heard.result().orElseGet(value));
            }

            @Override
            public <T> RecordBuilder<T> coApply(DynamicOps<T> ops, A input, RecordBuilder<T> t) {
                return onError == null ? t : t.mapError(onError);
            }

            @Override
            public String toString() {
                return (get ? "OrElseGet[" : "OrElse[") + (onError == null ? "" : onError + " ") + value.get() + "]";
            }
        };
    }

    /** Observed: an error's partial value the supplier's; its text "SetPartial[" the supplier "]". */
    static <A> MapCodec.ResultFunction<A> mapSetPartial(Supplier<A> value) {
        return new MapCodec.ResultFunction<A>() {
            @Override
            public <T> DataResult<A> apply(DynamicOps<T> ops, MapLike<T> input, DataResult<A> a) {
                return a.setPartial(value);
            }

            @Override
            public <T> RecordBuilder<T> coApply(DynamicOps<T> ops, A input, RecordBuilder<T> t) {
                return t;
            }

            @Override
            public String toString() {
                return "SetPartial[" + value + "]";
            }
        };
    }
}
