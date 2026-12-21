package it.unimi.dsi.fastutil.objects;

/**
 * The stand-in for fastutil's ObjectSets: the empty set, and a set's unmodifiable view (fastutil's code, read in its
 * bytecode; fastutil is Apache 2.0; observed, Object2IntProbe). Not here: its singletons, synchronized views and
 * iterable sets.
 */
public final class ObjectSets {
    private ObjectSets() {}

    /** A set of nothing: equal to any empty set, its removals refused, one for all. */
    public static class EmptySet<K> extends ObjectCollections.EmptyCollection<K> implements ObjectSet<K>, java.io.Serializable, Cloneable {
        protected EmptySet() {}

        @Override
        public boolean remove(Object ok) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object clone() {
            return EMPTY_SET;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof java.util.Set<?> s && s.isEmpty();
        }
    }

    @SuppressWarnings("rawtypes")
    public static final EmptySet EMPTY_SET = new EmptySet();

    @SuppressWarnings("unchecked")
    public static <K> ObjectSet<K> emptySet() {
        return EMPTY_SET;
    }

    /** A set's view that refuses every change and answers the rest from the set (its hash and equality too). */
    public static class UnmodifiableSet<K> extends ObjectCollections.UnmodifiableCollection<K> implements ObjectSet<K>, java.io.Serializable {
        protected UnmodifiableSet(ObjectSet<? extends K> s) {
            super(s);
        }

        @Override
        public boolean remove(Object k) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean equals(Object o) {
            if (o == this) return true;
            return collection.equals(o);
        }

        @Override
        public int hashCode() {
            return collection.hashCode();
        }

        @Override
        public String toString() {
            return super.toString();
        }
    }

    public static <K> ObjectSet<K> unmodifiable(ObjectSet<? extends K> s) {
        return new UnmodifiableSet<>(s);
    }
}
