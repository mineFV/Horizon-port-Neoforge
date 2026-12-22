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
}
