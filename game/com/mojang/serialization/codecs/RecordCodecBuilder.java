package com.mojang.serialization.codecs;

import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.K1;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapDecoder;
import com.mojang.serialization.MapEncoder;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * The stand-in for DataFixerUpper's RecordCodecBuilder (MIT): a field of a record (its getter and its map codec), a point
 * (a value), or fields applied to a function of them (the record's constructor), as `group(...).apply(instance, ...)`
 * makes them. create and mapCodec run the mod's builder at once, as the game does.
 *
 * <p>A record reads each of its fields in their order, and is the function of their values; an error's messages are
 * joined the last field's first, its partial value the function's of every field's value or partial value, when each
 * has one (observed, `standins`, CodecRunProbe). It writes its fields level by level, as DataFixerUpper applies them:
 * up to four fields are one level; more are split in two, the first half (a level of its own, or split again) inside
 * the second's, whose fields are written first (observed on records of one to sixteen fields: the order of their
 * errors, and their texts).
 */
public final class RecordCodecBuilder<O, F> implements App<RecordCodecBuilder.Mu<O>, F> {
    final Function<O, F> getter;
    final MapCodec<F> codec;
    final Object point;
    final Lifecycle pointLifecycle;
    final List<RecordCodecBuilder<O, ?>> parts;
    final Object function;

    private RecordCodecBuilder(Function<O, F> getter, MapCodec<F> codec, Object point, Lifecycle pointLifecycle, List<RecordCodecBuilder<O, ?>> parts, Object function) {
        this.getter = getter;
        this.codec = codec;
        this.point = point;
        this.pointLifecycle = pointLifecycle;
        this.parts = parts;
        this.function = function;
    }

    @SuppressWarnings("unchecked")
    public static <O, F> RecordCodecBuilder<O, F> unbox(App<Mu<O>, F> box) {
        return (RecordCodecBuilder<O, F>) box;
    }

    public static <O> Instance<O> instance() {
        return new Instance<>();
    }

    public static <O, F> RecordCodecBuilder<O, F> of(Function<O, F> getter, String name, Codec<F> codec) {
        return of(getter, codec.fieldOf(name));
    }

    public static <O, F> RecordCodecBuilder<O, F> of(Function<O, F> getter, MapCodec<F> codec) {
        return new RecordCodecBuilder<>(getter, codec, null, null, null, null);
    }

    /**
     * Observed: a field read by the decoder that what this field reads chooses, from the same entries (either's error
     * is its); the encoder alone writes it, and says its keys. Its text "Dependent[" the encoder's "]".
     */
    public <E> RecordCodecBuilder<O, E> dependent(Function<O, E> getter, MapEncoder<E> encoder, Function<? super F, ? extends MapDecoder<E>> decoderGetter) {
        return of(getter, new HorizonRecords.Dependent<>(this, encoder, decoderGetter));
    }

    public static <O, F> RecordCodecBuilder<O, F> point(F value) {
        return new RecordCodecBuilder<>(null, null, value, null, null, null);
    }

    public static <O, F> RecordCodecBuilder<O, F> stable(F value) {
        return point(value, Lifecycle.stable());
    }

    public static <O, F> RecordCodecBuilder<O, F> point(F value, Lifecycle lifecycle) {
        return new RecordCodecBuilder<>(null, null, value, lifecycle, null, null);
    }

    public static <O> Codec<O> create(Function<Instance<O>, ? extends App<Mu<O>, O>> builder) {
        return mapCodec(builder).codec();
    }

    public static <O> MapCodec<O> mapCodec(Function<Instance<O>, ? extends App<Mu<O>, O>> builder) {
        return build(builder.apply(instance()));
    }

    public static <O> MapCodec<O> build(App<Mu<O>, O> builder) {
        return new HorizonRecords.Built<>(unbox(builder));
    }

    /** Products' apply: the fields applied to the function. Only RecordCodecBuilder's instance is modelled. Not the game's API. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static <F extends K1, R> App<F, R> horizonApply(Applicative<F, ?> instance, Object function, App... fields) {
        if (!(instance instanceof Instance<?>)) throw new UnsupportedOperationException("an applicative other than RecordCodecBuilder's isn't modelled (horizon-port-neoforge)");
        List<RecordCodecBuilder<Object, ?>> parts = new ArrayList<>();
        for (App f : fields) parts.add((RecordCodecBuilder<Object, ?>) f);
        return (App<F, R>) new RecordCodecBuilder(null, null, null, null, List.copyOf(parts), function);
    }

    /** The fields' getters and map codecs, in order (none for a point). Not the game's API. */
    public List<RecordCodecBuilder<O, ?>> horizonParts() {
        return parts == null ? (codec != null ? List.of(this) : List.of()) : parts;
    }

    /** The function its fields are applied to, or a point's value. Not the game's API. */
    public Object horizonFunction() {
        return function != null ? function : point;
    }

    /** The map codec of a field; null for a point or an application. Not the game's API. */
    public MapCodec<F> horizonCodec() {
        return codec;
    }

    // A part (a field or a point) of an application, read, written, its keys and its text.

    <T> DataResult<?> readPart(DynamicOps<T> ops, MapLike<T> input) {
        if (codec != null) return codec.decode(ops, input);
        if (parts != null) return applied().decode(ops, input);
        return pointLifecycle == null ? DataResult.success(point) : DataResult.success(point, pointLifecycle);
    }

    <T> void writePart(O whole, DynamicOps<T> ops, RecordBuilder<T> prefix) {
        if (codec != null) {
            codec.encode(getter.apply(whole), ops, prefix);
        } else if (parts != null) {
            applied().encode(whole, ops, prefix);
        } else if (pointLifecycle != null) {
            prefix.setLifecycle(pointLifecycle);
        }
    }

    <T> Stream<T> partKeys(DynamicOps<T> ops) {
        if (codec != null) return codec.keys(ops);
        if (parts != null) return applied().keys(ops);
        return Stream.empty();
    }

    String partText() {
        if (codec != null) return codec.toString();
        if (parts != null) return applied().toString();
        return "UnitDecoder[" + point + "]";
    }

    /** An application among a record's parts, as a map codec of the record. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private HorizonRecords.Built<O> applied() {
        return new HorizonRecords.Built<>((RecordCodecBuilder) this);
    }

    public static final class Mu<O> implements K1 {
        public Mu() {}
    }

    public static final class Instance<O> implements Applicative<Mu<O>, Instance.Mu<O>> {
        public Instance() {}

        public <A> App<RecordCodecBuilder.Mu<O>, A> stable(A a) {
            return RecordCodecBuilder.stable(a);
        }

        public <A> App<RecordCodecBuilder.Mu<O>, A> point(A a, Lifecycle lifecycle) {
            return RecordCodecBuilder.point(a, lifecycle);
        }

        @Override
        public <A> App<RecordCodecBuilder.Mu<O>, A> point(A a) {
            return RecordCodecBuilder.point(a);
        }

        static final class Mu<O> implements Applicative.Mu {
            private Mu() {}
        }
    }
}
