package com.google.common.collect;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Not Guava's: Iterables.concat's result. As Guava 32's own code (Apache 2.0) has it: the second is asked for its iterator
 * once the first has nothing left, removing goes to the iterator that gave the last element, and its text is a list's.
 */
final class HorizonConcat<T> implements Iterable<T> {
    private final Iterable<? extends T> first, second;

    HorizonConcat(Iterable<? extends T> first, Iterable<? extends T> second) {
        this.first = first;
        this.second = second;
    }

    @Override
    public Iterator<T> iterator() {
        return new Walk<>(first, second);
    }

    @Override
    public String toString() {
        StringBuilder text = new StringBuilder("[");
        boolean more = false;
        for (T element : this) {
            if (more) text.append(", ");
            more = true;
            text.append(element);
        }
        return text.append(']').toString();
    }

    private static final class Walk<T> implements Iterator<T> {
        private Iterable<? extends T> first, second;
        private Iterator<? extends T> now, last;

        Walk(Iterable<? extends T> first, Iterable<? extends T> second) {
            this.first = first;
            this.second = second;
        }

        @Override
        public boolean hasNext() {
            while (now == null || !now.hasNext()) {
                Iterable<? extends T> next = first != null ? first : second;
                if (next == null) return false;
                if (first != null) first = null;
                else second = null;
                now = next.iterator();
                if (now == null) throw new NullPointerException();
            }
            return true;
        }

        @Override
        public T next() {
            if (!hasNext()) throw new NoSuchElementException();
            last = now;
            return now.next();
        }

        @Override
        public void remove() {
            if (last == null) throw new IllegalStateException("no calls to next() since the last call to remove()");
            last.remove();
            last = null;
        }
    }
}
