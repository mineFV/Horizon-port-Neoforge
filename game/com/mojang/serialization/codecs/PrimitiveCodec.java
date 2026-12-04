package com.mojang.serialization.codecs;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;

/**
 * The stand-in for DataFixerUpper's PrimitiveCodec (MIT): a value read and written whole. Observed: decoding leaves the
 * empty value, encoding merges into the prefix as a primitive (DynamicOps.mergeToPrimitive).
 */
public interface PrimitiveCodec<A> extends Codec<A> {
    <T> DataResult<A> read(DynamicOps<T> ops, T input);

    <T> T write(DynamicOps<T> ops, A value);

    @Override
    default <T> DataResult<Pair<A, T>> decode(DynamicOps<T> ops, T input) {
        return read(ops, input).map(r -> Pair.of(r, ops.empty()));
    }

    @Override
    default <T> DataResult<T> encode(A input, DynamicOps<T> ops, T prefix) {
        return ops.mergeToPrimitive(prefix, write(ops, input));
    }
}
