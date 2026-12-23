package net.neoforged.neoforge.common.util;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.HorizonCodecs;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import java.util.function.Function;

/**
 * The stand-in for NeoForge's NeoForgeExtraCodecs: the ones a mod's ingredients and recipes are read with, their results,
 * errors, partial values, keys and texts observed (ExtraCodecProbe).
 */
public class NeoForgeExtraCodecs {
    public NeoForgeExtraCodecs() {}

    /** Observed: the first of the names the map has a value for that can be read, written under the first (each name an alternative to those before it). */
    public static <T> MapCodec<T> aliasedFieldOf(Codec<T> codec, String... names) {
        if (names.length == 0) throw new IllegalArgumentException("Must have at least one name!");
        MapCodec<T> fields = codec.fieldOf(names[0]);
        for (int i = 1; i < names.length; i++) fields = mapWithAlternative(fields, codec.fieldOf(names[i]));
        return fields;
    }

    /** Observed: the default where there is none (a wrong one an error, the default its partial value), always written. */
    public static <T> MapCodec<T> optionalFieldAlwaysWrite(Codec<T> codec, String name, T defaultValue) {
        return codec.optionalFieldOf(name).xmap(read -> read.orElse(defaultValue), Optional::of);
    }

    /** Observed: DataFixerUpper's either of the two, written by the first alone. */
    @SuppressWarnings("unchecked")
    public static <T> MapCodec<T> mapWithAlternative(MapCodec<T> codec, MapCodec<? extends T> alternative) {
        return Codec.mapEither(codec, (MapCodec<T>) alternative).xmap(either -> either.map(Function.identity(), Function.identity()), Either::left);
    }

    /** Observed: HorizonCodecs.AlternativeMap. */
    public static <T> MapCodec<T> withAlternative(MapCodec<T> codec, MapCodec<T> alternative) {
        return new HorizonCodecs.AlternativeMap<>(codec, alternative);
    }

    /** Observed: HorizonCodecs.DispatchOrElse, its key "type". */
    public static <A, E, B> MapCodec<Either<E, B>> dispatchMapOrElse(Codec<A> typeCodec, Function<? super E, ? extends A> type,
            Function<? super A, ? extends MapCodec<? extends E>> codec, MapCodec<B> fallbackCodec) {
        return new HorizonCodecs.DispatchOrElse<>(typeCodec.<E>dispatchMap(type, codec), fallbackCodec);
    }

    /** Observed: HorizonCodecs.XorMap. */
    public static <F, S> MapCodec<Either<F, S>> xor(MapCodec<F> first, MapCodec<S> second) {
        return new HorizonCodecs.XorMap<>(first, second);
    }

    /** Observed (EffectProbe): a list's, each once, in no order that lasts. */
    public static <A> Codec<java.util.Set<A>> setOf(Codec<A> codec) {
        return codec.listOf().xmap(java.util.HashSet::new, java.util.ArrayList::new);
    }
}
