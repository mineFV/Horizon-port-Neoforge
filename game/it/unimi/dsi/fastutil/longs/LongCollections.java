package it.unimi.dsi.fastutil.longs;

/**
 * The stand-in for fastutil's LongCollections: its unmodifiable view of a collection alone (fastutil's class, which
 * LongLists' unmodifiable list extends): what it is given answers, a change refuses (an UnsupportedOperationException
 * without a message), its text, hash and equality the collection's.
 */
public final class LongCollections {
    private LongCollections() {}

    static class UnmodifiableCollection implements LongCollection, java.io.Serializable {
        private static final long serialVersionUID = -7046029254386353129L;

        protected final LongCollection collection;

        protected UnmodifiableCollection(LongCollection c) {
            this.collection = java.util.Objects.requireNonNull(c);
        }

        @Override
        public boolean add(long k) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean rem(long k) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int size() {
            return collection.size();
        }

        @Override
        public boolean isEmpty() {
            return collection.isEmpty();
        }

        @Override
        public boolean contains(long o) {
            return collection.contains(o);
        }

        @Override
        public LongIterator iterator() {
            return LongIterators.unmodifiable(collection.iterator());
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return collection.toArray(a);
        }

        @Override
        public Object[] toArray() {
            return collection.toArray();
        }

        @Override
        public void forEach(java.util.function.LongConsumer action) {
            collection.forEach(action);
        }

        @Override
        public boolean containsAll(java.util.Collection<?> c) {
            return collection.containsAll(c);
        }

        @Override
        public boolean addAll(java.util.Collection<? extends Long> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean removeAll(java.util.Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean retainAll(java.util.Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean add(Long k) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean contains(Object k) {
            return collection.contains(k);
        }

        @Override
        public boolean remove(Object k) {
            throw new UnsupportedOperationException();
        }

        @Override
        public long[] toLongArray() {
            return collection.toLongArray();
        }

        @Override
        public long[] toLongArray(long[] a) {
            return toArray(a);
        }

        @Override
        public long[] toArray(long[] a) {
            return collection.toArray(a);
        }

        @Override
        public boolean containsAll(LongCollection c) {
            return collection.containsAll(c);
        }

        @Override
        public boolean addAll(LongCollection c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean removeAll(LongCollection c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean retainAll(LongCollection c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public String toString() {
            return collection.toString();
        }

        @Override
        public int hashCode() {
            return collection.hashCode();
        }

        @Override
        public boolean equals(Object o) {
            if (o == this) return true;
            return collection.equals(o);
        }
    }
}
