package com.mojang.serialization.codecs;

import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.RecordBuilder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * The stand-in for DataFixerUpper's DispatchedMapCodec (MIT): a map whose keys each give their value's codec. Written
 * entry by entry into the ops' map builder; read as BaseMapCodec reads, in the map's order, an entry that can't be read
 * left out and named after " missed input: ", errors' messages joined in the entries' order. A key that can't be read
 * fails its value too: its message comes twice. Observed through NbtOps and RegistryOps (`standins --horizon-src`,
 * StackCodecProbe; the game's DataComponentPatch.CODEC is one).
 */
public record DispatchedMapCodec<K, V>(Codec<K> keyCodec, Function<K, Codec<? extends V>> valueCodecFunction) implements Codec<Map<K, V>> {
    @Override
    public <T> DataResult<T> encode(Map<K, V> input, DynamicOps<T> ops, T prefix) {
        RecordBuilder<T> mapBuilder = ops.mapBuilder();
        for (Map.Entry<K, V> entry : input.entrySet()) {
            mapBuilder.add(keyCodec.encodeStart(ops, entry.getKey()), encodeValue(valueCodecFunction.apply(entry.getKey()), entry.getValue(), ops));
        }
        return mapBuilder.build(prefix);
    }

    @SuppressWarnings("unchecked")
    private <T, V2 extends V> DataResult<T> encodeValue(Codec<V2> codec, V input, DynamicOps<T> ops) {
        return codec.encodeStart(ops, (V2) input);
    }

    @Override
    public <T> DataResult<Pair<Map<K, V>, T>> decode(DynamicOps<T> ops, T input) {
        return ops.getMap(input).flatMap(map -> {
            Map<K, V> entries = new LinkedHashMap<>();
            List<Pair<T, T>> failed = new ArrayList<>();
            DataResult<Unit> result = DataResult.success(Unit.INSTANCE, Lifecycle.stable());
            for (Pair<T, T> entry : map.entries().toList()) result = parseEntry(result, ops, entry, entries, failed);
            Pair<Map<K, V>, T> pair = Pair.of(Collections.unmodifiableMap(entries), input);
            T errors = ops.createMap(failed.stream());
            return result.map(ignored -> pair).setPartial(pair).mapError(error -> error + " missed input: " + errors);
        });
    }

    private <T> DataResult<Unit> parseEntry(DataResult<Unit> input, DynamicOps<T> ops, Pair<T, T> entry, Map<K, V> entries, List<Pair<T, T>> failed) {
        DataResult<K> keyResult = keyCodec.parse(ops, entry.getFirst());
        DataResult<V> valueResult = keyResult.map(valueCodecFunction).flatMap(valueCodec -> valueCodec.parse(ops, entry.getSecond()).map(Function.identity()));
        DataResult<Pair<K, V>> entryResult = keyResult.apply2stable(Pair::of, valueResult);
        Optional<Pair<K, V>> resultOrPartial = entryResult.resultOrPartial();
        if (resultOrPartial.isPresent()) {
            K key = resultOrPartial.get().getFirst();
            V value = resultOrPartial.get().getSecond();
            if (entries.putIfAbsent(key, value) != null) {
                failed.add(entry);
                return input.apply2stable((u, p) -> u, DataResult.error(() -> "Duplicate entry for key: '" + key + "'"));
            }
        }
        if (entryResult.isError()) failed.add(entry);
        return input.apply2stable((u, p) -> u, entryResult);
    }
}
