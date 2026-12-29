package net.minecraft.advancements.critereon;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;

/** The stand-in for the game's MinMaxBounds: a number between two others, as data say it: {min, max}, or the one it is (observed: LoadingProbe). Not here: reading one in a command. */
public interface MinMaxBounds<T extends Number> {
    Optional<T> min();

    Optional<T> max();

    default boolean isAny() {
        return min().isEmpty() && max().isEmpty();
    }

    /** The one number it is, when both ends are the same. */
    default Optional<T> unwrapPoint() {
        return min().equals(max()) ? min() : Optional.empty();
    }

    static <T extends Number, R extends MinMaxBounds<T>> Codec<R> createCodec(Codec<T> codec, BoundsFactory<T, R> boundsFactory) {
        Codec<R> both = RecordCodecBuilder.create(i -> i.group(codec.optionalFieldOf("min").forGetter(MinMaxBounds::min), codec.optionalFieldOf("max").forGetter(MinMaxBounds::max)).apply(i, boundsFactory::create));
        return Codec.either(both, codec).xmap(said -> said.map(bounds -> bounds, one -> boundsFactory.create(Optional.of(one), Optional.of(one))), bounds -> {
            Optional<T> one = bounds.unwrapPoint();
            return one.isPresent() ? Either.right(one.get()) : Either.left(bounds);
        });
    }

    /** The stand-in for MinMaxBounds.BoundsFactory. */
    @FunctionalInterface
    interface BoundsFactory<T extends Number, R extends MinMaxBounds<T>> {
        R create(Optional<T> min, Optional<T> max);
    }

    /** Between two of them, either or both left open. */
    record Ints(Optional<Integer> min, Optional<Integer> max, Optional<Long> minSq, Optional<Long> maxSq) implements MinMaxBounds<Integer> {
        public static final Ints ANY = new Ints(Optional.empty(), Optional.empty());
        public static final Codec<Ints> CODEC = MinMaxBounds.<Integer, Ints>createCodec(Codec.INT, Ints::new);

        private Ints(Optional<Integer> min, Optional<Integer> max) {
            this(min, max, min.map(Ints::square), max.map(Ints::square));
        }

        private static Long square(Integer value) {
            return value.longValue() * value;
        }

        public static Ints exactly(int value) {
            return new Ints(Optional.of(value), Optional.of(value));
        }

        public static Ints between(int min, int max) {
            return new Ints(Optional.of(min), Optional.of(max));
        }

        public static Ints atLeast(int min) {
            return new Ints(Optional.of(min), Optional.empty());
        }

        public static Ints atMost(int max) {
            return new Ints(Optional.empty(), Optional.of(max));
        }

        public boolean matches(int value) {
            return (min.isEmpty() || !(min.get() > value)) && (max.isEmpty() || !(max.get() < value));
        }

        public boolean matchesSqr(long value) {
            return (minSq.isEmpty() || !(minSq.get() > value)) && (maxSq.isEmpty() || !(maxSq.get() < value));
        }
    }

    /** Between two of them, either or both left open. */
    record Doubles(Optional<Double> min, Optional<Double> max, Optional<Double> minSq, Optional<Double> maxSq) implements MinMaxBounds<Double> {
        public static final Doubles ANY = new Doubles(Optional.empty(), Optional.empty());
        public static final Codec<Doubles> CODEC = MinMaxBounds.<Double, Doubles>createCodec(Codec.DOUBLE, Doubles::new);

        private Doubles(Optional<Double> min, Optional<Double> max) {
            this(min, max, min.map(Doubles::square), max.map(Doubles::square));
        }

        private static Double square(Double value) {
            return value * value;
        }

        public static Doubles exactly(double value) {
            return new Doubles(Optional.of(value), Optional.of(value));
        }

        public static Doubles between(double min, double max) {
            return new Doubles(Optional.of(min), Optional.of(max));
        }

        public static Doubles atLeast(double min) {
            return new Doubles(Optional.of(min), Optional.empty());
        }

        public static Doubles atMost(double max) {
            return new Doubles(Optional.empty(), Optional.of(max));
        }

        public boolean matches(double value) {
            return (min.isEmpty() || !(min.get() > value)) && (max.isEmpty() || !(max.get() < value));
        }

        public boolean matchesSqr(double value) {
            return (minSq.isEmpty() || !(minSq.get() > value)) && (maxSq.isEmpty() || !(maxSq.get() < value));
        }
    }
}
