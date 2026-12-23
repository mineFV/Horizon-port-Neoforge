package it.unimi.dsi.fastutil.objects;

/** The stand-in for fastutil's Object2BooleanFunctions: the function of nothing, the superclass of the map of nothing. */
public final class Object2BooleanFunctions {
    private Object2BooleanFunctions() {}

    /** A function of nothing: 0 for every key, its default return value fixed, equal to any function of size 0. */
    public static class EmptyFunction<K> extends AbstractObject2BooleanFunction<K> implements java.io.Serializable, Cloneable {
        protected EmptyFunction() {}

        @Override
        public boolean getBoolean(Object k) {
            return false;
        }

        @Override
        public boolean getOrDefault(Object k, boolean defaultValue) {
            return defaultValue;
        }

        @Override
        public boolean containsKey(Object k) {
            return false;
        }

        @Override
        public boolean defaultReturnValue() {
            return false;
        }

        @Override
        public void defaultReturnValue(boolean defRetValue) {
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
}
