package it.unimi.dsi.fastutil.bytes;

/**
 * The stand-in for fastutil's Byte2ObjectFunctions: its empty function, the superclass of the empty map
 * (Byte2ObjectMaps.EmptyMap); its other helpers aren't here. Read in fastutil's bytecode (Apache 2.0) and observed
 * against fastutil (SortedMapProbe, "byte map empty").
 */
public final class Byte2ObjectFunctions {
    private Byte2ObjectFunctions() {}

    @SuppressWarnings("rawtypes")
    public static final EmptyFunction EMPTY_FUNCTION = new EmptyFunction();

    /** A function of nothing: null for every key, its default return value fixed at null. */
    public static class EmptyFunction<V> extends AbstractByte2ObjectFunction<V> implements java.io.Serializable, Cloneable {
        protected EmptyFunction() {}

        @Override
        public V get(byte k) {
            return null;
        }

        @Override
        public V getOrDefault(byte k, V defaultValue) {
            return defaultValue;
        }

        @Override
        public boolean containsKey(byte k) {
            return false;
        }

        @Override
        public V defaultReturnValue() {
            return null;
        }

        @Override
        public void defaultReturnValue(V defRetValue) {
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
}
