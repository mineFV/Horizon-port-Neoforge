package it.unimi.dsi.fastutil.bytes;

/** Not fastutil's: what its SafeMath does for bytes (observed, `standins`). */
final class HorizonBytes {
    private HorizonBytes() {}

    static byte safeIntToByte(int value) {
        if (value < -128 || value > 127) throw new IllegalArgumentException(value + " can't be represented as byte (out of range)");
        return (byte) value;
    }

    /** An index-based list iterator over a list of longs, changing it through the list's own methods. */
    static final class ListIterator implements ByteListIterator {
        private final ByteList list;
        private int pos, last = -1;

        ListIterator(ByteList list, int index) {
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
        public byte nextByte() {
            if (!hasNext()) throw new java.util.NoSuchElementException();
            return list.getByte(last = pos++);
        }

        @Override
        public byte previousByte() {
            if (!hasPrevious()) throw new java.util.NoSuchElementException();
            return list.getByte(last = --pos);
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
        public void add(byte k) {
            list.add(pos++, k);
            last = -1;
        }

        @Override
        public void set(byte k) {
            if (last == -1) throw new IllegalStateException();
            list.set(last, k);
        }

        @Override
        public void remove() {
            if (last == -1) throw new IllegalStateException();
            list.removeByte(last);
            if (last < pos) pos--;
            last = -1;
        }
    }
}
