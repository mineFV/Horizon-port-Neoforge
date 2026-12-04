package com.mojang.serialization;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

/**
 * The stand-in for DataFixerUpper's ListBuilder (MIT): values added one by one, each a result, then merged into a prefix
 * by the ops (mergeToList). Observed through NbtOps (`standins`, CodecRunProbe): errors' messages joined, the last
 * first, partial values kept, a builder emptied by build.
 */
public interface ListBuilder<T> {
    DynamicOps<T> ops();

    DataResult<T> build(T prefix);

    ListBuilder<T> add(T value);

    ListBuilder<T> add(DataResult<T> value);

    ListBuilder<T> withErrorsFrom(DataResult<?> result);

    ListBuilder<T> mapError(UnaryOperator<String> onError);

    default DataResult<T> build(DataResult<T> prefix) {
        return prefix.flatMap(this::build);
    }

    default <E> ListBuilder<T> add(E value, Encoder<E> encoder) {
        return add(encoder.encodeStart(ops(), value));
    }

    /** Observed: each value encoded, and none added (the list built after is without them). */
    default <E> ListBuilder<T> addAll(Iterable<E> values, Encoder<E> encoder) {
        values.forEach(v -> encoder.encode(v, ops(), ops().empty()));
        return this;
    }

    final class Builder<T> implements ListBuilder<T> {
        private final DynamicOps<T> ops;
        private DataResult<List<T>> builder = DataResult.success(new ArrayList<>(), Lifecycle.stable());

        public Builder(DynamicOps<T> ops) {
            this.ops = ops;
        }

        @Override
        public DynamicOps<T> ops() {
            return ops;
        }

        @Override
        public ListBuilder<T> add(T value) {
            builder = builder.map(b -> {
                b.add(value);
                return b;
            });
            return this;
        }

        @Override
        public ListBuilder<T> add(DataResult<T> value) {
            builder = builder.apply2stable((b, v) -> {
                b.add(v);
                return b;
            }, value);
            return this;
        }

        @Override
        public ListBuilder<T> withErrorsFrom(DataResult<?> result) {
            builder = builder.flatMap(r -> result.map(v -> r));
            return this;
        }

        @Override
        public ListBuilder<T> mapError(UnaryOperator<String> onError) {
            builder = builder.mapError(onError);
            return this;
        }

        @Override
        public DataResult<T> build(T prefix) {
            DataResult<T> result = builder.flatMap(b -> ops.mergeToList(prefix, List.copyOf(b)));
            builder = DataResult.success(new ArrayList<>(), Lifecycle.stable());
            return result;
        }
    }
}
