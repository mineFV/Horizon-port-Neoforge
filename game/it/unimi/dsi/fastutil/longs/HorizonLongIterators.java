package it.unimi.dsi.fastutil.longs;

import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;

/** Not fastutil's: the iterators of its stand-ins of sets of longs: of nothing, and of a sorted set, through the entries of the map that keeps it. */
final class HorizonLongIterators {
    private HorizonLongIterators() {}

    static final class None implements LongBidirectionalIterator {
        static final None NONE = new None();

        @Override
        public boolean hasNext() {
            return false;
        }

        @Override
        public boolean hasPrevious() {
            return false;
        }

        @Override
        public long nextLong() {
            throw new java.util.NoSuchElementException();
        }

        @Override
        public long previousLong() {
            throw new java.util.NoSuchElementException();
        }
    }

    /** Removing through it, too: a sorted set's does, a map's keys' doesn't. */
    static final class Sorted implements LongBidirectionalIterator {
        private final ObjectBidirectionalIterator<Long2ObjectMap.Entry<Boolean>> i;

        Sorted(ObjectBidirectionalIterator<Long2ObjectMap.Entry<Boolean>> i) {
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
        public long nextLong() {
            return i.next().getLongKey();
        }

        @Override
        public long previousLong() {
            return i.previous().getLongKey();
        }

        @Override
        public void remove() {
            i.remove();
        }
    }
}
