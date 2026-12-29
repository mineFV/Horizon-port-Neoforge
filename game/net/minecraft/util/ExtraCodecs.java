package net.minecraft.util;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Optional;

/** The stand-in for the game's ExtraCodecs: those Mekanism uses, built as the game builds them. */
public class ExtraCodecs {
    /** Observed (StackCodecProbe): an int from the least, else "Value must be non-negative: " the value, read or written. */
    public static final Codec<Integer> NON_NEGATIVE_INT = intFrom(0, "Value must be non-negative: ");
    /** Observed (StackCodecProbe): as NON_NEGATIVE_INT, from 1, "Value must be positive: ". */
    public static final Codec<Integer> POSITIVE_INT = intFrom(1, "Value must be positive: ");
    public static final Codec<String> NON_EMPTY_STRING = Codec.STRING.validate(s -> s.isEmpty()
            ? com.mojang.serialization.DataResult.error(() -> "Expected non-empty string") : com.mojang.serialization.DataResult.success(s));

    /** Observed (LoadingProbe): three floats, no more and no less. */
    public static final Codec<org.joml.Vector3f> VECTOR3F = Codec.FLOAT.listOf().comapFlatMap(all -> all.size() == 3 ? com.mojang.serialization.DataResult.success(new org.joml.Vector3f(all.get(0), all.get(1), all.get(2)))
            : com.mojang.serialization.DataResult.error(() -> "Input is not a list of 3 elements"), v -> List.of(v.x(), v.y(), v.z()));
    /** Observed (LoadingProbe). */
    public static final Codec<Float> POSITIVE_FLOAT = Codec.FLOAT.validate(f -> f > 0.0F && f <= Float.MAX_VALUE ? com.mojang.serialization.DataResult.success(f) : com.mojang.serialization.DataResult.error(() -> "Value must be positive: " + f));

    private static Codec<Integer> intFrom(int least, String message) {
        return Codec.INT.validate(n -> n >= least ? com.mojang.serialization.DataResult.success(n) : com.mojang.serialization.DataResult.error(() -> message + n));
    }

    public static <T> Codec<List<T>> nonEmptyList(Codec<List<T>> codec) {
        return codec.validate(l -> l.isEmpty() ? com.mojang.serialization.DataResult.error(() -> "List must have contents") : com.mojang.serialization.DataResult.success(l));
    }

    /** Observed (StackCodecProbe): an int between the two, else "Value must be within range [least;most]: " the value. */
    public static Codec<Integer> intRange(int least, int most) {
        return Codec.INT.validate(n -> n >= least && n <= most ? com.mojang.serialization.DataResult.success(n)
                : com.mojang.serialization.DataResult.error(() -> "Value must be within range [" + least + ";" + most + "]: " + n));
    }

    /** Observed (StackCodecProbe): none as an empty map, whatever it is written after; a map with nothing in it read as none; else the codec's. */
    public static <A> Codec<Optional<A>> optionalEmptyMap(Codec<A> codec) {
        return new com.mojang.serialization.HorizonCodecs.OptionalEmptyMap<>(codec);
    }

    /** A map read whole or not at all (StrictUnboundedMapCodec). */
    public static <K, V> StrictUnboundedMapCodec<K, V> strictUnboundedMap(Codec<K> key, Codec<V> value) {
        return new StrictUnboundedMapCodec<>(key, value);
    }

    /**
     * The stand-in for the game's ExtraCodecs.StrictUnboundedMapCodec: a map of keys and values of two codecs, in the map's order, which its
     * first entry that can't be read refuses, with no partial value. Observed (probe/ExtraCodecProbe.java): the key's error as it is, the
     * value's after "Map entry 'key' : ", or when neither can be read the value's then the key's.
     */
    public record StrictUnboundedMapCodec<K, V>(Codec<K> keyCodec, Codec<V> elementCodec) implements Codec<java.util.Map<K, V>>, com.mojang.serialization.codecs.BaseMapCodec<K, V> {
        @Override
        public <T> com.mojang.serialization.DataResult<java.util.Map<K, V>> decode(com.mojang.serialization.DynamicOps<T> ops, com.mojang.serialization.MapLike<T> input) {
            java.util.Map<K, V> read = new java.util.LinkedHashMap<>();
            for (com.mojang.datafixers.util.Pair<T, T> entry : input.entries().toList()) {
                com.mojang.serialization.DataResult<K> key = keyCodec.parse(ops, entry.getFirst());
                com.mojang.serialization.DataResult<V> value = elementCodec.parse(ops, entry.getSecond());
                if (key.isError() || value.isError()) {
                    String why = !value.isError() ? key.error().get().message() : !key.isError() ? "Map entry '" + key.result().get() + "' : " + value.error().get().message()
                            : value.error().get().message() + "; " + key.error().get().message();
                    return com.mojang.serialization.DataResult.error(() -> why);
                }
                read.put(key.result().get(), value.result().get());
            }
            return com.mojang.serialization.DataResult.success(com.google.common.collect.ImmutableMap.copyOf(read));
        }

        @Override
        public <T> com.mojang.serialization.DataResult<com.mojang.datafixers.util.Pair<java.util.Map<K, V>, T>> decode(com.mojang.serialization.DynamicOps<T> ops, T input) {
            return ops.getMap(input).setLifecycle(com.mojang.serialization.Lifecycle.stable()).flatMap(map -> decode(ops, map)).map(read -> com.mojang.datafixers.util.Pair.of(read, input));
        }

        @Override
        public <T> com.mojang.serialization.DataResult<T> encode(java.util.Map<K, V> input, com.mojang.serialization.DynamicOps<T> ops, T prefix) {
            return encode(input, ops, ops.mapBuilder()).build(prefix);
        }

        @Override
        public String toString() {
            return "StrictUnboundedMapCodec[" + keyCodec + " -> " + elementCodec + "]";
        }
    }

    /** From 0 to 255, written as a byte (observed: probe/EffectProbe). */
    public static final Codec<Integer> UNSIGNED_BYTE = Codec.BYTE.flatComapMap(b -> b & 255, i -> i > 255 ? com.mojang.serialization.DataResult.error(() -> "Unsigned byte was too large: " + i + " > 255")
            : com.mojang.serialization.DataResult.success(i.byteValue()));
}
