package com.mojang.serialization.codecs;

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

/** Not the game's: a record's map codec (RecordCodecBuilder.build), and how it applies its fields (see there). */
final class HorizonRecords {
    private HorizonRecords() {}

    /**
     * How DataFixerUpper applies fields to the function: a level of up to four fields; more, split in two, the first
     * half applied to the function mapped once more (its "[mapped]"), the second half to that. Not the game's API.
     */
    record Level(Level inner, int mapped, int from, int to) {
        /** Up to four fields are a level; more: the first half inside (mapped), the second half outside. */
        static Level of(Level inner, int mapped, int from, int to) {
            int n = to - from;
            if (n <= 4) return new Level(inner, mapped, from, to);
            int k = n / 2;
            Level first = of(inner, mapped + 1, from, from + k);
            return of(first, 0, from + k, to);
        }
    }

    /** A field read by the decoder another field's value chooses (RecordCodecBuilder.dependent), as a map codec. Not the game's class. */
    static final class Dependent<O, F, E> extends MapCodec<E> {
        private final RecordCodecBuilder<O, F> first;
        private final MapEncoder<E> encoder;
        private final Function<? super F, ? extends MapDecoder<E>> decoderGetter;

        Dependent(RecordCodecBuilder<O, F> first, MapEncoder<E> encoder, Function<? super F, ? extends MapDecoder<E>> decoderGetter) {
            this.first = first;
            this.encoder = encoder;
            this.decoderGetter = decoderGetter;
        }

        @Override
        public <T> Stream<T> keys(DynamicOps<T> ops) {
            return encoder.keys(ops);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> DataResult<E> decode(DynamicOps<T> ops, MapLike<T> input) {
            DataResult<MapDecoder<E>> decoder = ((DataResult<F>) first.readPart(ops, input)).map(decoderGetter);
            return decoder.flatMap(d -> d.decode(ops, input).map(Function.identity()));
        }

        @Override
        public <T> RecordBuilder<T> encode(E input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
            return encoder.encode(input, ops, prefix);
        }

        @Override
        public String toString() {
            return "Dependent[" + encoder + "]";
        }
    }

    /** A record's map codec: what build makes. Not the game's class. */
    static final class Built<O> extends MapCodec<O> {
        private final RecordCodecBuilder<O, O> builder;

        Built(RecordCodecBuilder<O, O> builder) {
            this.builder = builder;
        }

        private List<RecordCodecBuilder<O, ?>> fields() {
            return builder.parts != null ? builder.parts : List.of(builder);
        }

        @Override
        public <T> Stream<T> keys(DynamicOps<T> ops) {
            Stream<T> keys = Stream.empty();
            for (RecordCodecBuilder<O, ?> part : fields()) keys = Stream.concat(keys, part.partKeys(ops));
            return keys;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> DataResult<O> decode(DynamicOps<T> ops, MapLike<T> input) {
            if (builder.parts == null) {
                if (builder.codec != null) return builder.codec.decode(ops, input);
                return (DataResult<O>) builder.readPart(ops, input);
            }
            List<DataResult<?>> read = new ArrayList<>();
            for (RecordCodecBuilder<O, ?> part : builder.parts) read.add(part.readPart(ops, input));
            Lifecycle lifecycle = Lifecycle.experimental();
            boolean errors = false, partials = true;
            Object[] values = new Object[read.size()];
            for (int i = 0; i < read.size(); i++) {
                DataResult<?> r = read.get(i);
                lifecycle = lifecycle.add(r.lifecycle());
                if (r.isError()) errors = true;
                Optional<?> v = r.resultOrPartial();
                if (v.isPresent()) values[i] = v.get();
                else partials = false;
            }
            if (!errors) return DataResult.success((O) HorizonApply.apply(builder.function, values), lifecycle);
            Supplier<String> message = () -> {
                String m = null;
                for (int i = read.size() - 1; i >= 0; i--) {
                    Optional<? extends DataResult.Error<?>> e = read.get(i).error();
                    if (e.isPresent()) m = m == null ? e.get().message() : DataResult.appendMessages(m, e.get().message());
                }
                return m;
            };
            if (!partials) return DataResult.error(message, lifecycle);
            return DataResult.error(message, (O) HorizonApply.apply(builder.function, values), lifecycle);
        }

        @Override
        public <T> RecordBuilder<T> encode(O input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
            if (builder.parts == null) {
                builder.writePart(input, ops, prefix);
                return prefix;
            }
            write(Level.of(null, 0, 0, builder.parts.size()), input, ops, prefix);
            return prefix;
        }

        /** A level's own fields, then its inner level's. */
        private <T> void write(Level level, O input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
            for (int i = level.from(); i < level.to(); i++) builder.parts.get(i).writePart(input, ops, prefix);
            if (level.inner() != null) write(level.inner(), input, ops, prefix);
        }

        /** Observed: "RecordCodec[UnitDecoder[" the function "]", each level's fields after " * ", "[mapped]" where it was mapped. */
        @Override
        public String toString() {
            if (builder.parts == null) return "RecordCodec[" + builder.partText() + "]";
            return "RecordCodec[" + text(Level.of(null, 0, 0, builder.parts.size())) + "]";
        }

        private String text(Level level) {
            StringBuilder b = new StringBuilder(level.inner() == null ? "UnitDecoder[" + builder.function + "]" : text(level.inner()));
            for (int i = 0; i < level.mapped(); i++) b.append("[mapped]");
            for (int i = level.from(); i < level.to(); i++) b.append(" * ").append(builder.parts.get(i).partText());
            return b.toString();
        }
    }
}
