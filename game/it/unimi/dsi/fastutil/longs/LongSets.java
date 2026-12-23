package it.unimi.dsi.fastutil.longs;

/** The stand-in for fastutil's LongSets: the set of nothing, which refuses every change (observed, FastutilMoreProbe). */
public final class LongSets {
    private LongSets() {}

    public static class EmptySet extends LongCollections.EmptyCollection implements LongSet, java.io.Serializable, Cloneable {
        protected EmptySet() {}

        @Override
        public boolean remove(long ok) {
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

        @Override
        public boolean rem(long k) {
            return super.rem(k);
        }
    }

    public static final EmptySet EMPTY_SET = new EmptySet();

    public static LongSet emptySet() {
        return EMPTY_SET;
    }
}
