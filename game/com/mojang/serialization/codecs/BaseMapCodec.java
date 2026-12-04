package com.mojang.serialization.codecs;

import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The stand-in for DataFixerUpper's BaseMapCodec (MIT): a map of keys and values of two codecs. Observed through NbtOps
 * (`standins`, CodecRunProbe): the entries read in the map's order, those that can't be read left out and named
 * after " missed input: ", errors' messages joined, the last first.
 */
public interface BaseMapCodec<K, V> {
    Codec<K> keyCodec();

    Codec<V> elementCodec();

    default <T> DataResult<Map<K, V>> decode(DynamicOps<T> ops, MapLike<T> input) {
        Map<K, V> read = new LinkedHashMap<>();
        List<Pair<T, T>> failed = new ArrayList<>();
        DataResult<Unit> result = DataResult.success(Unit.INSTANCE, Lifecycle.stable());
        for (Pair<T, T> pair : input.entries().toList()) {
            DataResult<K> k = keyCodec().parse(ops, pair.getFirst());
            DataResult<V> v = elementCodec().parse(ops, pair.getSecond());
            DataResult<Pair<K, V>> entry = k.apply2stable(Pair::of, v);
            entry.resultOrPartial().ifPresent(kv -> read.put(kv.getFirst(), kv.getSecond()));
            if (entry.isError()) failed.add(pair);
            result = result.apply2stable((u, p) -> u, entry);
        }
        Map<K, V> elements = Collections.unmodifiableMap(read);
        T errors = ops.createMap(failed.stream());
        return result.map(unit -> elements).setPartial(elements).mapError(e -> e + " missed input: " + errors);
    }

    default <T> RecordBuilder<T> encode(Map<K, V> input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
        for (Map.Entry<K, V> entry : input.entrySet()) {
            prefix.add(keyCodec().encodeStart(ops, entry.getKey()), elementCodec().encodeStart(ops, entry.getValue()));
        }
        return prefix;
    }
}
