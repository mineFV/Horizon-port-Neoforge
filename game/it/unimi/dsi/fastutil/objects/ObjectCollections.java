package it.unimi.dsi.fastutil.objects;

import java.util.Collection;
import java.util.function.Consumer;

/**
 * The stand-in for fastutil's ObjectCollections: the empty collection, and a collection's unmodifiable view (fastutil's
 * code, read in its bytecode; fastutil is Apache 2.0; observed, Object2IntProbe). Not here: its synchronized views, its
 * IterableCollection and size-known collections.
 */
public final class ObjectCollections {
    private ObjectCollections() {}

    /**
     * A collection of nothing: equal to any empty collection, of hash 0, changing it refused (but clear, and removeIf
     * finding nothing). Its spliterator is Java's default for it (characteristics aren't fastutil's).
     */
    public abstract static class EmptyCollection<K> extends AbstractObjectCollection<K> {
        protected EmptyCollection() {}

        @Override
        public boolean contains(Object k) {
            return false;
        }

        @Override
        public Object[] toArray() {
            return ObjectArrays.EMPTY_ARRAY;
        }

        @Override
        public <T> T[] toArray(T[] array) {
            if (array.length > 0) array[0] = null;
            return array;
        }

        @Override
        @SuppressWarnings("unchecked")
        public ObjectBidirectionalIterator<K> iterator() {
            return ObjectIterators.EMPTY_ITERATOR;
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public void clear() {}

        @Override
        public int hashCode() {
            return 0;
        }

        @Override
        public boolean equals(Object o) {
            if (o == this) return true;
            if (!(o instanceof Collection<?> c)) return false;
            return c.isEmpty();
        }

        @Override
        public void forEach(Consumer<? super K> action) {}

        @Override
        public boolean containsAll(Collection<?> c) {
            return c.isEmpty();
        }

        @Override
        public boolean addAll(Collection<? extends K> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean removeIf(java.util.function.Predicate<? super K> filter) {
            java.util.Objects.requireNonNull(filter);
            return false;
        }
    }

    /**
     * A collection's view that refuses every change and answers the rest from the collection (its text, hash, equality,
     * stream). Its spliterator, the collection's own in fastutil, isn't modelled.
     */
    static class UnmodifiableCollection<K> implements ObjectCollection<K>, java.io.Serializable {
        protected final ObjectCollection<? extends K> collection;

        protected UnmodifiableCollection(ObjectCollection<? extends K> c) {
            this.collection = java.util.Objects.requireNonNull(c);
        }

        @Override
        public boolean add(K k) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean remove(Object k) {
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
        public boolean contains(Object o) {
            return collection.contains(o);
        }

        @Override
        public ObjectIterator<K> iterator() {
            return ObjectIterators.unmodifiable(collection.iterator());
        }

        /** fastutil's is the collection's own spliterator: not modelled. */
        @Override
        public ObjectSpliterator<K> spliterator() {
            throw new UnsupportedOperationException("fastutil's spliterator of an unmodifiable collection isn't modelled (horizon-port-neoforge)");
        }

        @Override
        @SuppressWarnings("unchecked")
        public java.util.stream.Stream<K> stream() {
            return (java.util.stream.Stream<K>) collection.stream();
        }

        @Override
        @SuppressWarnings("unchecked")
        public java.util.stream.Stream<K> parallelStream() {
            return (java.util.stream.Stream<K>) collection.parallelStream();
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
        public void forEach(Consumer<? super K> action) {
            collection.forEach(action);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return collection.containsAll(c);
        }

        @Override
        public boolean addAll(Collection<? extends K> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean removeIf(java.util.function.Predicate<? super K> filter) {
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

    public static <K> ObjectCollection<K> unmodifiable(ObjectCollection<? extends K> c) {
        return new UnmodifiableCollection<>(c);
    }
}
