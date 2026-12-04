package com.mojang.serialization;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.UnaryOperator;

/**
 * The stand-in for DataFixerUpper's RecordBuilder (MIT): a map's entries added one by one, each a result, then merged
 * into a prefix. Observed through NbtOps' own builder (`standins`, CodecRunProbe): errors' messages joined, the last
 * first, partial values kept, a key that isn't a string an error of the whole, a builder emptied by build.
 */
public interface RecordBuilder<T> {
    DynamicOps<T> ops();

    RecordBuilder<T> add(T key, T value);

    RecordBuilder<T> add(T key, DataResult<T> value);

    RecordBuilder<T> add(DataResult<T> key, DataResult<T> value);

    RecordBuilder<T> withErrorsFrom(DataResult<?> result);

    RecordBuilder<T> setLifecycle(Lifecycle lifecycle);

    RecordBuilder<T> mapError(UnaryOperator<String> onError);

    DataResult<T> build(T prefix);

    default DataResult<T> build(DataResult<T> prefix) {
        return prefix.flatMap(this::build);
    }

    default RecordBuilder<T> add(String key, T value) {
        return add(ops().createString(key), value);
    }

    default RecordBuilder<T> add(String key, DataResult<T> value) {
        return add(ops().createString(key), value);
    }

    default <E> RecordBuilder<T> add(String key, E value, Encoder<E> encoder) {
        return add(key, encoder.encodeStart(ops(), value));
    }

    abstract class AbstractBuilder<T, R> implements RecordBuilder<T> {
        private final DynamicOps<T> ops;
        protected DataResult<R> builder;

        protected AbstractBuilder(DynamicOps<T> ops) {
            this.ops = ops;
            this.builder = DataResult.success(initBuilder(), Lifecycle.stable());
        }

        @Override
        public DynamicOps<T> ops() {
            return ops;
        }

        protected abstract R initBuilder();

        protected abstract DataResult<T> build(R builder, T prefix);

        @Override
        public DataResult<T> build(T prefix) {
            DataResult<T> result = builder.flatMap(b -> build(b, prefix));
            builder = DataResult.success(initBuilder(), Lifecycle.stable());
            return result;
        }

        @Override
        public RecordBuilder<T> withErrorsFrom(DataResult<?> result) {
            builder = builder.flatMap(v -> result.map(r -> v));
            return this;
        }

        @Override
        public RecordBuilder<T> setLifecycle(Lifecycle lifecycle) {
            builder = builder.setLifecycle(lifecycle);
            return this;
        }

        @Override
        public RecordBuilder<T> mapError(UnaryOperator<String> onError) {
            builder = builder.mapError(onError);
            return this;
        }
    }

    abstract class AbstractStringBuilder<T, R> extends AbstractBuilder<T, R> {
        protected AbstractStringBuilder(DynamicOps<T> ops) {
            super(ops);
        }

        protected abstract R append(String key, T value, R builder);

        @Override
        public RecordBuilder<T> add(String key, T value) {
            builder = builder.map(b -> append(key, value, b));
            return this;
        }

        @Override
        public RecordBuilder<T> add(String key, DataResult<T> value) {
            builder = builder.apply2stable((b, v) -> append(key, v, b), value);
            return this;
        }

        @Override
        public RecordBuilder<T> add(T key, T value) {
            builder = ops().getStringValue(key).flatMap(k -> {
                add(k, value);
                return builder;
            });
            return this;
        }

        @Override
        public RecordBuilder<T> add(T key, DataResult<T> value) {
            builder = ops().getStringValue(key).flatMap(k -> {
                add(k, value);
                return builder;
            });
            return this;
        }

        @Override
        public RecordBuilder<T> add(DataResult<T> key, DataResult<T> value) {
            builder = key.flatMap(ops()::getStringValue).flatMap(k -> {
                add(k, value);
                return builder;
            });
            return this;
        }
    }

    abstract class AbstractUniversalBuilder<T, R> extends AbstractBuilder<T, R> {
        protected AbstractUniversalBuilder(DynamicOps<T> ops) {
            super(ops);
        }

        protected abstract R append(T key, T value, R builder);

        @Override
        public RecordBuilder<T> add(T key, T value) {
            builder = builder.map(b -> append(key, value, b));
            return this;
        }

        @Override
        public RecordBuilder<T> add(T key, DataResult<T> value) {
            builder = builder.apply2stable((b, v) -> append(key, v, b), value);
            return this;
        }

        @Override
        public RecordBuilder<T> add(DataResult<T> key, DataResult<T> value) {
            builder = builder.ap(key.apply2stable((k, v) -> b -> append(k, v, b), value));
            return this;
        }
    }

    /** The default builder: a map in the order its keys came, the last value of a key kept, merged by mergeToMap. */
    final class MapBuilder<T> extends AbstractUniversalBuilder<T, Map<T, T>> {
        public MapBuilder(DynamicOps<T> ops) {
            super(ops);
        }

        @Override
        protected Map<T, T> initBuilder() {
            return new LinkedHashMap<>();
        }

        @Override
        protected Map<T, T> append(T key, T value, Map<T, T> builder) {
            builder.put(key, value);
            return builder;
        }

        @Override
        protected DataResult<T> build(Map<T, T> builder, T prefix) {
            return ops().mergeToMap(prefix, builder);
        }
    }
}
