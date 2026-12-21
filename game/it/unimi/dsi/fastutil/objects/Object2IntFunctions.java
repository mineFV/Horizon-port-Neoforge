package it.unimi.dsi.fastutil.objects;

/**
 * The stand-in for fastutil's Object2IntFunctions: the empty function and a function's unmodifiable view, as fastutil's
 * code makes them (read in its bytecode; fastutil is Apache 2.0; observed, Object2IntProbe). Not here: its singletons,
 * its synchronized views and `primitive`.
 */
public final class Object2IntFunctions {
    private Object2IntFunctions() {}

    /** A function of nothing: 0 for every key, its default return value fixed, equal to any function of size 0. */
    public static class EmptyFunction<K> extends AbstractObject2IntFunction<K> implements java.io.Serializable, Cloneable {
        protected EmptyFunction() {}

        @Override
        public int getInt(Object k) {
            return 0;
        }

        @Override
        public int getOrDefault(Object k, int defaultValue) {
            return defaultValue;
        }

        @Override
        public boolean containsKey(Object k) {
            return false;
        }

        @Override
        public int defaultReturnValue() {
            return 0;
        }

        @Override
        public void defaultReturnValue(int defRetValue) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public void clear() {}

        @Override
        public Object clone() {
            return EMPTY_FUNCTION;
        }

        @Override
        public int hashCode() {
            return 0;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof it.unimi.dsi.fastutil.Function)) return false;
            return ((it.unimi.dsi.fastutil.Function<?, ?>) o).size() == 0;
        }

        @Override
        public String toString() {
            return "{}";
        }
    }

    @SuppressWarnings("rawtypes")
    public static final EmptyFunction EMPTY_FUNCTION = new EmptyFunction();

    /** A function's view that refuses every change and answers the rest from the function (its text, hash, equality). */
    public static class UnmodifiableFunction<K> extends AbstractObject2IntFunction<K> implements java.io.Serializable {
        protected final Object2IntFunction<? extends K> function;

        protected UnmodifiableFunction(Object2IntFunction<? extends K> f) {
            if (f == null) throw new NullPointerException();
            this.function = f;
        }

        @Override
        public int size() {
            return function.size();
        }

        @Override
        public int defaultReturnValue() {
            return function.defaultReturnValue();
        }

        @Override
        public void defaultReturnValue(int defRetValue) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsKey(Object k) {
            return function.containsKey(k);
        }

        @Override
        public int put(K k, int v) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int getInt(Object k) {
            return function.getInt(k);
        }

        @Override
        public int getOrDefault(Object k, int defaultValue) {
            return function.getOrDefault(k, defaultValue);
        }

        @Override
        public int removeInt(Object k) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }

        @Deprecated
        @Override
        public Integer put(K k, Integer v) {
            throw new UnsupportedOperationException();
        }

        @Deprecated
        @Override
        @SuppressWarnings("deprecation")
        public Integer get(Object k) {
            return function.get(k);
        }

        @Deprecated
        @Override
        @SuppressWarnings("deprecation")
        public Integer getOrDefault(Object k, Integer defaultValue) {
            return function.getOrDefault(k, defaultValue);
        }

        @Deprecated
        @Override
        public Integer remove(Object k) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int hashCode() {
            return function.hashCode();
        }

        @Override
        public boolean equals(Object o) {
            return o == this || function.equals(o);
        }

        @Override
        public String toString() {
            return function.toString();
        }
    }

    public static <K> Object2IntFunction<K> unmodifiable(Object2IntFunction<? extends K> f) {
        return new UnmodifiableFunction<>(f);
    }
}
