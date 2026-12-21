package it.unimi.dsi.fastutil.longs;

/** Not fastutil's: what the stand-ins of its lists of longs share. */
final class HorizonLongs {
    private HorizonLongs() {}

    /** An index-based list iterator over a list of longs, changing it through the list's own methods. */
    static final class ListIterator implements LongListIterator {
        private final LongList list;
        private int pos, last = -1;

        ListIterator(LongList list, int index) {
            this.list = list;
            this.pos = index;
        }

        @Override
        public boolean hasNext() {
            return pos < list.size();
        }

        @Override
        public boolean hasPrevious() {
            return pos > 0;
        }

        @Override
        public long nextLong() {
            if (!hasNext()) throw new java.util.NoSuchElementException();
            return list.getLong(last = pos++);
        }

        @Override
        public long previousLong() {
            if (!hasPrevious()) throw new java.util.NoSuchElementException();
            return list.getLong(last = --pos);
        }

        @Override
        public int nextIndex() {
            return pos;
        }

        @Override
        public int previousIndex() {
            return pos - 1;
        }

        @Override
        public void add(long k) {
            list.add(pos++, k);
            last = -1;
        }

        @Override
        public void set(long k) {
            if (last == -1) throw new IllegalStateException();
            list.set(last, k);
        }

        @Override
        public void remove() {
            if (last == -1) throw new IllegalStateException();
            list.removeLong(last);
            if (last < pos) pos--;
            last = -1;
        }
    }
}
