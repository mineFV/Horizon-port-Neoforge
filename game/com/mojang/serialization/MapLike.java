package com.mojang.serialization;

import com.mojang.datafixers.util.Pair;
import java.util.Map;
import java.util.stream.Stream;

/** The stand-in for DataFixerUpper's MapLike (MIT): a map a codec reads, by key. */
public interface MapLike<T> {
    T get(T key);

    T get(String key);

    Stream<Pair<T, T>> entries();

    /** A Java map's view, its keys made by the ops from a string: its text "MapLike[" the map "]". */
    static <T> MapLike<T> forMap(Map<T, T> map, DynamicOps<T> ops) {
        return HorizonCodecs.forMap(map, ops);
    }
}
