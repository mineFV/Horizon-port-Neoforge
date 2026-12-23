package it.unimi.dsi.fastutil.objects;

/** The stand-in for fastutil's ReferenceSets: the set of nothing, which refuses every change (observed, FastutilMoreProbe). */
public final class ReferenceSets {
    private ReferenceSets() {}

    public static class EmptySet<K> extends ReferenceCollections.EmptyCollection<K> implements ReferenceSet<K>, java.io.Serializable, Cloneable {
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
    public static <K> ReferenceSet<K> emptySet() {
        return EMPTY_SET;
    }
}
