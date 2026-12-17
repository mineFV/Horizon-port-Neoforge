package it.unimi.dsi.fastutil.doubles;

/** Not fastutil's: what the stand-ins of its lists of doubles share. */
final class HorizonDoubles {
    private HorizonDoubles() {}

    /** An index-based list iterator over a list of doubles, changing it through the list's own methods. */
    static final class ListIterator implements DoubleListIterator {
        private final DoubleList list;
        private int pos, last = -1;

        ListIterator(DoubleList list, int index) {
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
        public double nextDouble() {
            if (!hasNext()) throw new java.util.NoSuchElementException();
            return list.getDouble(last = pos++);
        }

        @Override
        public double previousDouble() {
            if (!hasPrevious()) throw new java.util.NoSuchElementException();
            return list.getDouble(last = --pos);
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
        public void add(double k) {
            list.add(pos++, k);
            last = -1;
        }

        @Override
        public void set(double k) {
            if (last == -1) throw new IllegalStateException();
            list.set(last, k);
        }

        @Override
        public void remove() {
            if (last == -1) throw new IllegalStateException();
            list.removeDouble(last);
            if (last < pos) pos--;
            last = -1;
        }
    }
}
