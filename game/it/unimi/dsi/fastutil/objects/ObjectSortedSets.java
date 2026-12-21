package it.unimi.dsi.fastutil.objects;

import java.util.NoSuchElementException;

/**
 * The stand-in for fastutil's ObjectSortedSets: the empty sorted set, and a sorted set's unmodifiable view (fastutil's
 * code, read in its bytecode; fastutil is Apache 2.0; observed, Object2IntProbe). Not here: its singletons and
 * synchronized views.
 */
public final class ObjectSortedSets {
    private ObjectSortedSets() {}

    /** A sorted set of nothing: its parts itself, no first nor last, no comparator. */
    public static class EmptySet<K> extends ObjectSets.EmptySet<K> implements ObjectSortedSet<K>, java.io.Serializable, Cloneable {
        protected EmptySet() {}

        @Override
        @SuppressWarnings("unchecked")
        public ObjectBidirectionalIterator<K> iterator(K from) {
            return ObjectIterators.EMPTY_ITERATOR;
        }

        @Override
        @SuppressWarnings("unchecked")
        public ObjectSortedSet<K> subSet(K from, K to) {
            return EMPTY_SET;
        }

        @Override
        @SuppressWarnings("unchecked")
        public ObjectSortedSet<K> headSet(K from) {
            return EMPTY_SET;
        }

        @Override
        @SuppressWarnings("unchecked")
        public ObjectSortedSet<K> tailSet(K to) {
            return EMPTY_SET;
        }

        @Override
        public K first() {
            throw new NoSuchElementException();
        }

        @Override
        public K last() {
            throw new NoSuchElementException();
        }

        @Override
        public java.util.Comparator<? super K> comparator() {
            return null;
        }

        @Override
        public Object clone() {
            return EMPTY_SET;
        }
    }

    @SuppressWarnings("rawtypes")
    public static final EmptySet EMPTY_SET = new EmptySet();

    @SuppressWarnings("unchecked")
    public static <K> ObjectSet<K> emptySet() {
        return EMPTY_SET;
    }

    /** A sorted set's view that refuses every change: its parts views of the set's, its iterators unmodifiable. */
    public static class UnmodifiableSortedSet<K> extends ObjectSets.UnmodifiableSet<K> implements ObjectSortedSet<K>, java.io.Serializable {
        protected final ObjectSortedSet<K> sortedSet;

        protected UnmodifiableSortedSet(ObjectSortedSet<K> s) {
            super(s);
            sortedSet = s;
        }

        @Override
        public java.util.Comparator<? super K> comparator() {
            return sortedSet.comparator();
        }

        @Override
        public ObjectSortedSet<K> subSet(K from, K to) {
            return new UnmodifiableSortedSet<>(sortedSet.subSet(from, to));
        }

        @Override
        public ObjectSortedSet<K> headSet(K to) {
            return new UnmodifiableSortedSet<>(sortedSet.headSet(to));
        }

        @Override
        public ObjectSortedSet<K> tailSet(K from) {
            return new UnmodifiableSortedSet<>(sortedSet.tailSet(from));
        }

        @Override
        public ObjectBidirectionalIterator<K> iterator() {
            return ObjectIterators.unmodifiable(sortedSet.iterator());
        }

        @Override
        public ObjectBidirectionalIterator<K> iterator(K from) {
            return ObjectIterators.unmodifiable(sortedSet.iterator(from));
        }

        @Override
        public K first() {
            return sortedSet.first();
        }

        @Override
        public K last() {
            return sortedSet.last();
        }
    }

    public static <K> ObjectSortedSet<K> unmodifiable(ObjectSortedSet<K> s) {
        return new UnmodifiableSortedSet<>(s);
    }
}
