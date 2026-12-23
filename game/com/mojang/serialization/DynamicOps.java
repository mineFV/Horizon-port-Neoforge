package com.mojang.serialization;

import com.mojang.datafixers.util.Pair;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

/**
 * The stand-in for DataFixerUpper's DynamicOps (MIT): what a codec writes to and reads from. Its defaults as DataFixerUpper
 * gives them, observed through the game's NbtOps, which keeps them (`standins`, CodecRunProbe): numbers' conversions,
 * booleans as numbers, a primitive merged only into the empty value, a key looked up in a map, lists of numbers.
 */
public interface DynamicOps<T> {
    T empty();

    default T emptyMap() {
        return createMap(new java.util.LinkedHashMap<>());
    }

    default T emptyList() {
        return createList(Stream.empty());
    }

    <U> U convertTo(DynamicOps<U> outOps, T input);

    DataResult<Number> getNumberValue(T input);

    default Number getNumberValue(T input, Number defaultValue) {
        return getNumberValue(input).result().orElse(defaultValue);
    }

    T createNumeric(Number i);

    default T createByte(byte value) {
        return createNumeric(value);
    }

    default T createShort(short value) {
        return createNumeric(value);
    }

    default T createInt(int value) {
        return createNumeric(value);
    }

    default T createLong(long value) {
        return createNumeric(value);
    }

    default T createFloat(float value) {
        return createNumeric(value);
    }

    default T createDouble(double value) {
        return createNumeric(value);
    }

    /** Observed: a number, true when its byteValue isn't 0 (256 is false). */
    default DataResult<Boolean> getBooleanValue(T input) {
        return getNumberValue(input).map(number -> number.byteValue() != 0);
    }

    default T createBoolean(boolean value) {
        return createByte((byte) (value ? 1 : 0));
    }

    DataResult<String> getStringValue(T input);

    T createString(String value);

    DataResult<T> mergeToList(T list, T value);

    default DataResult<T> mergeToList(T list, List<T> values) {
        DataResult<T> result = DataResult.success(list);
        for (T value : values) result = result.flatMap(r -> mergeToList(r, value));
        return result;
    }

    DataResult<T> mergeToMap(T map, T key, T value);

    default DataResult<T> mergeToMap(T map, Map<T, T> values) {
        return mergeToMap(map, MapLike.forMap(values, this));
    }

    default DataResult<T> mergeToMap(T map, MapLike<T> values) {
        DataResult<T>[] result = new DataResult[] {DataResult.success(map)};
        values.entries().forEach(entry -> result[0] = result[0].flatMap(r -> mergeToMap(r, entry.getFirst(), entry.getSecond())));
        return result[0];
    }

    /** Observed: the value, when the prefix is the empty value; else an error naming both, the value its partial. */
    default DataResult<T> mergeToPrimitive(T prefix, T value) {
        if (!Objects.equals(prefix, empty())) return DataResult.error(() -> "Do not know how to append a primitive value " + value + " to " + prefix, value);
        return DataResult.success(value);
    }

    DataResult<Stream<Pair<T, T>>> getMapValues(T input);

    default DataResult<Consumer<BiConsumer<T, T>>> getMapEntries(T input) {
        return getMapValues(input).map(s -> c -> s.forEach(p -> c.accept(p.getFirst(), p.getSecond())));
    }

    T createMap(Stream<Pair<T, T>> map);

    default DataResult<MapLike<T>> getMap(T input) {
        return getMapValues(input).flatMap(s -> {
            Map<T, T> map = new java.util.HashMap<>();
            for (Pair<T, T> p : s.toList()) {
                T before = map.get(p.getFirst());
                if (before != null) {
                    return DataResult.error(() -> "Error while building map: Duplicate key " + p.getFirst() + " (attempted merging values " + before + " and " + p.getSecond() + ")");
                }
                map.put(p.getFirst(), p.getSecond());
            }
            return DataResult.success(MapLike.forMap(map, this));
        });
    }

    default T createMap(Map<T, T> map) {
        return createMap(map.entrySet().stream().map(e -> Pair.of(e.getKey(), e.getValue())));
    }

    DataResult<Stream<T>> getStream(T input);

    default DataResult<Consumer<Consumer<T>>> getList(T input) {
        return getStream(input).map(s -> c -> s.forEach(c));
    }

    T createList(Stream<T> input);

    /** Observed: a list whose elements are all numbers, as their bytes; else an error naming the list. */
    default DataResult<ByteBuffer> getByteBuffer(T input) {
        return getStream(input).flatMap(stream -> {
            List<T> list = stream.toList();
            if (!HorizonCodecs.numbers(this, list)) return DataResult.error(() -> "Some elements are not bytes: " + input);
            ByteBuffer buffer = ByteBuffer.wrap(new byte[list.size()]);
            for (int i = 0; i < list.size(); i++) buffer.put(i, getNumberValue(list.get(i)).result().get().byteValue());
            return DataResult.success(buffer);
        });
    }

    default T createByteList(ByteBuffer input) {
        ByteBuffer buffer = input.duplicate().clear();
        List<T> list = new ArrayList<>();
        for (int i = 0; i < buffer.capacity(); i++) list.add(createByte(buffer.get(i)));
        return createList(list.stream());
    }

    /** Observed: a list whose elements are all numbers, as ints; else an error naming the list. */
    default DataResult<IntStream> getIntStream(T input) {
        return getStream(input).flatMap(stream -> {
            List<T> list = stream.toList();
            if (!HorizonCodecs.numbers(this, list)) return DataResult.error(() -> "Some elements are not ints: " + input);
            return DataResult.success(list.stream().mapToInt(element -> getNumberValue(element).result().get().intValue()));
        });
    }

    default T createIntList(IntStream input) {
        return createList(input.boxed().map(this::createInt));
    }

    /** Observed: a list whose elements are all numbers, as longs; else an error naming the list. */
    default DataResult<LongStream> getLongStream(T input) {
        return getStream(input).flatMap(stream -> {
            List<T> list = stream.toList();
            if (!HorizonCodecs.numbers(this, list)) return DataResult.error(() -> "Some elements are not longs: " + input);
            return DataResult.success(list.stream().mapToLong(element -> getNumberValue(element).result().get().longValue()));
        });
    }

    default T createLongList(LongStream input) {
        return createList(input.boxed().map(this::createLong));
    }

    T remove(T input, String key);

    default boolean compressMaps() {
        return false;
    }

    default DataResult<T> get(T input, String key) {
        return getGeneric(input, createString(key));
    }

    /** Observed: the map's value for the key; else an error naming the key and the input. */
    default DataResult<T> getGeneric(T input, T key) {
        return getMap(input).flatMap(map -> {
            T value = map.get(key);
            return value != null ? DataResult.success(value) : DataResult.error(() -> "No element " + key + " in the map " + input);
        });
    }

    default T set(T input, String key, T value) {
        return mergeToMap(input, createString(key), value).result().orElse(input);
    }

    default T update(T input, String key, Function<T, T> function) {
        return get(input, key).map(value -> set(input, key, function.apply(value))).result().orElse(input);
    }

    default T updateGeneric(T input, T key, Function<T, T> function) {
        return getGeneric(input, key).flatMap(value -> mergeToMap(input, key, function.apply(value))).result().orElse(input);
    }

    default ListBuilder<T> listBuilder() {
        return new ListBuilder.Builder<>(this);
    }

    default RecordBuilder<T> mapBuilder() {
        return new RecordBuilder.MapBuilder<>(this);
    }

    default <E> Function<E, DataResult<T>> withEncoder(Encoder<E> encoder) {
        return e -> encoder.encodeStart(this, e);
    }

    default <E> Function<T, DataResult<Pair<E, T>>> withDecoder(Decoder<E> decoder) {
        return t -> decoder.decode(this, t);
    }

    default <E> Function<T, DataResult<E>> withParser(Decoder<E> decoder) {
        return t -> decoder.parse(this, t);
    }

    /** As DataFixerUpper has them (MIT): each element, each key and value, made again by the other ops (observed: probe/CompoundCodecProbe.java). */
    default <U> U convertList(DynamicOps<U> outOps, T input) {
        return outOps.createList(getStream(input).result().orElse(Stream.empty()).map(e -> convertTo(outOps, e)));
    }

    default <U> U convertMap(DynamicOps<U> outOps, T input) {
        return outOps.createMap(getMapValues(input).result().orElse(Stream.empty()).map(e -> Pair.of(convertTo(outOps, e.getFirst()), convertTo(outOps, e.getSecond()))));
    }
}
