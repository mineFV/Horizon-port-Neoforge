package it.unimi.dsi.fastutil.objects;

import java.util.NoSuchElementException;
import java.util.function.Consumer;

/**
 * The stand-in for fastutil's ObjectIterators: the empty iterator, and an iterator's unmodifiable view, one way or both
 * (fastutil's code, read in its bytecode; fastutil is Apache 2.0; observed, Object2IntProbe). Not here: the rest of its
 * iterators (over arrays, concatenated, wrapped, unmodifiable list iterators...).
 */
public final class ObjectIterators {
    private ObjectIterators() {}

    /** An iterator of nothing, either way: one for all (observed against fastutil, `standins`). */
    public static class EmptyIterator<K> implements ObjectListIterator<K>, java.io.Serializable, Cloneable {
        protected EmptyIterator() {}

        @Override
        public boolean hasNext() {
            return false;
        }

        @Override
        public boolean hasPrevious() {
            return false;
        }

        @Override
        public K next() {
            throw new NoSuchElementException();
        }

        @Override
        public K previous() {
            throw new NoSuchElementException();
        }

        @Override
        public int nextIndex() {
            return 0;
        }

        @Override
        public int previousIndex() {
            return -1;
        }

        @Override
        public int skip(int n) {
            return 0;
        }

        @Override
        public int back(int n) {
            return 0;
        }

        @Override
        public void forEachRemaining(Consumer<? super K> action) {}

        @Override
        public Object clone() {
            return EMPTY_ITERATOR;
        }
    }

    @SuppressWarnings("rawtypes")
    public static final EmptyIterator EMPTY_ITERATOR = new EmptyIterator();

    @SuppressWarnings("unchecked")
    public static <K> ObjectIterator<K> emptyIterator() {
        return EMPTY_ITERATOR;
    }

    /** An iterator's view: its elements, its removal refused (ObjectIterator's own default refusal). */
    public static class UnmodifiableIterator<K> implements ObjectIterator<K> {
        protected final ObjectIterator<? extends K> i;

        public UnmodifiableIterator(ObjectIterator<? extends K> i) {
            this.i = i;
        }

        @Override
        public boolean hasNext() {
            return i.hasNext();
        }

        @Override
        public K next() {
            return i.next();
        }

        @Override
        public void forEachRemaining(Consumer<? super K> action) {
            i.forEachRemaining(action);
        }
    }

    public static <K> ObjectIterator<K> unmodifiable(ObjectIterator<? extends K> i) {
        return new UnmodifiableIterator<>(i);
    }

    /** A bidirectional iterator's view: its elements either way, its removal refused. */
    public static class UnmodifiableBidirectionalIterator<K> implements ObjectBidirectionalIterator<K> {
        protected final ObjectBidirectionalIterator<? extends K> i;

        public UnmodifiableBidirectionalIterator(ObjectBidirectionalIterator<? extends K> i) {
            this.i = i;
        }

        @Override
        public boolean hasNext() {
            return i.hasNext();
        }

        @Override
        public boolean hasPrevious() {
            return i.hasPrevious();
        }

        @Override
        public K next() {
            return i.next();
        }

        @Override
        public K previous() {
            return i.previous();
        }

        @Override
        public void forEachRemaining(Consumer<? super K> action) {
            i.forEachRemaining(action);
        }
    }

    public static <K> ObjectBidirectionalIterator<K> unmodifiable(ObjectBidirectionalIterator<? extends K> i) {
        return new UnmodifiableBidirectionalIterator<>(i);
    }
}
