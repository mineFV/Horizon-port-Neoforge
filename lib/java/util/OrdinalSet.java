package java.util;

/**
 * Unified EnumSet implementation storing membership bits in a long[] for any enum cardinality.
 * Iterators scan the bit array directly: weakly consistent (no ConcurrentModificationException) and observe removals.
 */
final class OrdinalSet<E extends Enum<E>> extends EnumSet<E> {
    private long[] words;
    private int cardinality;

    OrdinalSet(Class<E> enumClass, Enum<?>[] constants) {
        super(enumClass, constants);
        int wordCount = (constants.length + 63) >>> 6;
        this.words = new long[wordCount];
    }

    private int checkOrdinal(E e) {
        Objects.requireNonNull(e);
        if (!enumClass.isInstance(e)) {
            throw new ClassCastException(e.getClass().toString().concat(" != ").concat(enumClass.toString()));
        }
        return e.ordinal();
    }

    private int lookupOrdinal(Object o) {
        return enumClass.isInstance(o) ? ((Enum<?>) o).ordinal() : -1;
    }

    private long tailValidBits() {
        int rem = constants.length & 63;
        return rem == 0 ? -1L : (1L << rem) - 1L;
    }

    OrdinalSet<E> include(E e) {
        add(e);
        return this;
    }

    void includeArray(E[] items) {
        Objects.requireNonNull(items);
        for (int i = 0; i < items.length; i++) add(items[i]);
    }

    void selectRange(int lo, int hi) {
        long[] w = words;
        int firstW = lo >>> 6;
        int lastW = hi >>> 6;
        for (int idx = firstW; idx <= lastW; idx++) {
            int startBit = idx == firstW ? (lo & 63) : 0;
            int endBit = idx == lastW ? (hi & 63) : 63;
            int width = endBit - startBit + 1;
            long span = width == 64 ? -1L : ((1L << width) - 1L) << startBit;
            w[idx] |= span;
        }
        cardinality = hi - lo + 1;
    }

    void selectAll() {
        int total = constants.length;
        if (total > 0) selectRange(0, total - 1);
    }

    void invertAll() {
        long[] w = words;
        int len = w.length;
        if (len == 0) return;
        for (int i = 0; i < len; i++) w[i] = ~w[i];
        w[len - 1] &= tailValidBits();
        cardinality = constants.length - cardinality;
    }

    @Override
    public int size() {
        return cardinality;
    }

    @Override
    public boolean isEmpty() {
        return cardinality == 0;
    }

    @Override
    public boolean contains(Object o) {
        int ord = lookupOrdinal(o);
        return ord >= 0 && (words[ord >>> 6] & (1L << ord)) != 0L;
    }

    @Override
    public boolean add(E e) {
        int ord = checkOrdinal(e);
        long[] w = words;
        int idx = ord >>> 6;
        long bit = 1L << ord;
        long prev = w[idx];
        if ((prev & bit) != 0L) return false;
        w[idx] = prev | bit;
        cardinality++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int ord = lookupOrdinal(o);
        if (ord < 0) return false;
        return clearOrdinal(ord);
    }

    boolean clearOrdinal(int ord) {
        long[] w = words;
        int idx = ord >>> 6;
        long bit = 1L << ord;
        long prev = w[idx];
        if ((prev & bit) == 0L) return false;
        w[idx] = prev & ~bit;
        cardinality--;
        return true;
    }

    @Override
    public void clear() {
        if (cardinality == 0) return;
        Arrays.fill(words, 0L);
        cardinality = 0;
    }

    private boolean applyWordOp(long[] otherWords, int mode) {
        // mode: 0 = union (|), 1 = difference (&~), 2 = intersection (&)
        long[] mine = words;
        int len = mine.length;
        int total = 0;
        boolean modified = false;
        for (int i = 0; i < len; i++) {
            long cur = mine[i];
            long next = mode == 0 ? (cur | otherWords[i]) : (mode == 1 ? (cur & ~otherWords[i]) : (cur & otherWords[i]));
            if (next != cur) {
                mine[i] = next;
                modified = true;
            }
            if (next != 0L) total += Long.bitCount(next);
        }
        cardinality = total;
        return modified;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        if (!(c instanceof OrdinalSet<?> other)) return super.containsAll(c);
        int otherSize = other.cardinality;
        if (otherSize == 0) return true;
        if (other.enumClass != enumClass || otherSize > cardinality) return false;
        long[] mine = words;
        long[] theirs = other.words;
        for (int i = 0; i < mine.length; i++) {
            if ((theirs[i] & ~mine[i]) != 0L) return false;
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        if (!(c instanceof OrdinalSet<?> other)) return super.addAll(c);
        if (other.cardinality == 0) return false;
        if (other.enumClass != enumClass) {
            throw new ClassCastException(other.enumClass.toString().concat(" != ").concat(enumClass.toString()));
        }
        return applyWordOp(other.words, 0);
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        if (!(c instanceof OrdinalSet<?> other)) return super.removeAll(c);
        if (other.enumClass != enumClass || cardinality == 0 || other.cardinality == 0) return false;
        return applyWordOp(other.words, 1);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        if (!(c instanceof OrdinalSet<?> other)) return super.retainAll(c);
        if (cardinality == 0) return false;
        if (other.enumClass != enumClass) {
            clear();
            return true;
        }
        return applyWordOp(other.words, 2);
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof OrdinalSet<?> other)) return super.equals(o);
        int mySize = cardinality;
        if (mySize != other.cardinality) return false;
        if (mySize == 0) return true;
        if (enumClass != other.enumClass) return false;
        long[] mine = words;
        long[] theirs = other.words;
        for (int i = 0; i < mine.length; i++) {
            if (mine[i] != theirs[i]) return false;
        }
        return true;
    }

    @Override
    public EnumSet<E> clone() {
        OrdinalSet<E> copy = (OrdinalSet<E>) super.clone();
        copy.words = words.clone();
        return copy;
    }

    int nextSetOrdinal(int from) {
        long[] w = words;
        int len = w.length;
        int wordIdx = from >>> 6;
        if (wordIdx >= len) return -1;
        long cur = w[wordIdx] & (-1L << from);
        while (cur == 0L) {
            if (++wordIdx >= len) return -1;
            cur = w[wordIdx];
        }
        return (wordIdx << 6) + Long.numberOfTrailingZeros(cur);
    }

    @Override
    public Iterator<E> iterator() {
        return new LiveCursor();
    }

    private final class LiveCursor implements Iterator<E> {
        private int scanFrom = 0;
        private int lastReturned = -1;

        @Override
        public boolean hasNext() {
            int found = nextSetOrdinal(scanFrom);
            if (found < 0) return false;
            scanFrom = found;
            return true;
        }

        @Override
        @SuppressWarnings("unchecked")
        public E next() {
            int found = nextSetOrdinal(scanFrom);
            if (found < 0) throw new NoSuchElementException();
            lastReturned = found;
            scanFrom = found + 1;
            return (E) constants[found];
        }

        @Override
        public void remove() {
            int ord = lastReturned;
            if (ord < 0) throw new IllegalStateException();
            lastReturned = -1;
            clearOrdinal(ord);
        }
    }
}
