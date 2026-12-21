package it.unimi.dsi.fastutil.longs;

/**
 * The stand-in for fastutil's LongIterators: its unmodifiable views of an iterator and a list iterator alone (fastutil's
 * classes: what they are given goes on, a change refuses, an UnsupportedOperationException without a message).
 */
public final class LongIterators {
    private LongIterators() {}

    public static LongIterator unmodifiable(LongIterator i) {
        return new UnmodifiableIterator(i);
    }

    public static LongListIterator unmodifiable(LongListIterator i) {
        return new UnmodifiableListIterator(i);
    }

    public static class UnmodifiableIterator implements LongIterator {
        protected final LongIterator i;

        public UnmodifiableIterator(LongIterator i) {
            this.i = i;
        }

        @Override
        public boolean hasNext() {
            return i.hasNext();
        }

        @Override
        public long nextLong() {
            return i.nextLong();
        }

        @Override
        public void forEachRemaining(java.util.function.LongConsumer action) {
            i.forEachRemaining(action);
        }

        @Override
        public void forEachRemaining(java.util.function.Consumer<? super Long> action) {
            i.forEachRemaining(action);
        }
    }

    public static class UnmodifiableListIterator implements LongListIterator {
        protected final LongListIterator i;

        public UnmodifiableListIterator(LongListIterator i) {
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
            return i.nextLong();
        }

        @Override
        public long previousLong() {
            return i.previousLong();
        }

        @Override
        public int nextIndex() {
            return i.nextIndex();
        }

        @Override
        public int previousIndex() {
            return i.previousIndex();
        }

        @Override
        public void forEachRemaining(java.util.function.LongConsumer action) {
            i.forEachRemaining(action);
        }

        @Override
        public void forEachRemaining(java.util.function.Consumer<? super Long> action) {
            i.forEachRemaining(action);
        }
    }
}
