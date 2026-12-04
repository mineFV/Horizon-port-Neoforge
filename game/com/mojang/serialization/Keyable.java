package com.mojang.serialization;

import java.util.function.Supplier;
import java.util.stream.Stream;

/** The stand-in for DataFixerUpper's Keyable (MIT): the keys a map codec reads and writes. */
public interface Keyable {
    <T> Stream<T> keys(DynamicOps<T> ops);

    static Keyable forStrings(Supplier<Stream<String>> keys) {
        return HorizonCodecs.forStrings(keys);
    }
}
