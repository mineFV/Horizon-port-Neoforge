package it.unimi.dsi.fastutil.longs;

import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.RandomAccess;

/**
 * The stand-in for fastutil's LongArrayList, as IntArrayList's for ints: longs in an array that grows by half (a
 * list made without a capacity starts empty and takes 10 at its first element), its errors' texts and its list
 * iterator as fastutil's, observed against fastutil (`standins`: LongListProbe). Mekanism's logistical transporters
 * keep their paths in one (TransporterPathfinder, TransporterStack). Not here: its spliterator, sorting,
 * wrapping an array, a part of it as a view unless it is the whole list.
 */
public class LongArrayList extends AbstractLongList implements RandomAccess, Cloneable, java.io.Serializable {
    public static final int DEFAULT_INITIAL_CAPACITY = 10;

    /** fastutil's largest array (it.unimi.dsi.fastutil.Arrays.MAX_ARRAY_SIZE). */
    private static final int MAX_ARRAY_SIZE = Integer.MAX_VALUE - 8;

    protected transient long[] a;
    protected int size;

    public LongArrayList(int capacity) {
        if (capacity < 0) throw new IllegalArgumentException("Initial capacity (" + capacity + ") is negative");
        a = capacity == 0 ? LongArrays.EMPTY_ARRAY : new long[capacity];
    }

    public LongArrayList() {
        a = LongArrays.DEFAULT_EMPTY_ARRAY;
    }

    public LongArrayList(long[] a) {
        this(a.length);
        System.arraycopy(a, 0, this.a, 0, a.length);
        size = a.length;
    }

    public LongArrayList(LongCollection c) {
        this(c.size());
        for (LongIterator i = c.iterator(); i.hasNext();) a[size++] = i.nextLong();
    }

    public LongArrayList(LongList l) {
        this(l.size());
        for (LongIterator i = l.iterator(); i.hasNext();) a[size++] = i.nextLong();
    }

    public LongArrayList(Collection<? extends Long> c) {
        this(c.size());
        if (c instanceof LongCollection longs) {
            LongIterator i = longs.iterator();
            while (size < a.length && i.hasNext()) a[size++] = i.nextLong();
        } else {
            java.util.Iterator<? extends Long> i = c.iterator();
            while (size < a.length && i.hasNext()) a[size++] = i.next().longValue();
        }
    }

    /** The backing array itself (its length is the capacity). */
    public long[] elements() {
        return a;
    }

    public void ensureCapacity(int capacity) {
        if (capacity <= a.length || (a == LongArrays.DEFAULT_EMPTY_ARRAY && capacity <= DEFAULT_INITIAL_CAPACITY)) return;
        long[] t = new long[capacity];
        System.arraycopy(a, 0, t, 0, size);
        a = t;
    }

    private void grow(int capacity) {
        if (capacity <= a.length) return;
        if (a != LongArrays.DEFAULT_EMPTY_ARRAY) capacity = (int) Math.max(Math.min((long) a.length + (a.length >> 1), MAX_ARRAY_SIZE), capacity);
        else if (capacity < DEFAULT_INITIAL_CAPACITY) capacity = DEFAULT_INITIAL_CAPACITY;
        long[] t = new long[capacity];
        System.arraycopy(a, 0, t, 0, size);
        a = t;
    }

    @Override
    public void add(int index, long k) {
        ensureIndex(index);
        grow(size + 1);
        if (index != size) System.arraycopy(a, index, a, index + 1, size - index);
        a[index] = k;
        size++;
    }

    @Override
    public boolean add(long k) {
        grow(size + 1);
        a[size++] = k;
        return true;
    }

    @Override
    public long getLong(int index) {
        if (index >= size) throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + size + ")");
        return a[index];
    }

    @Override
    public int indexOf(long k) {
        for (int i = 0; i < size; i++) if (k == a[i]) return i;
        return -1;
    }

    @Override
    public int lastIndexOf(long k) {
        for (int i = size; i-- != 0;) if (k == a[i]) return i;
        return -1;
    }

    @Override
    public long removeLong(int index) {
        if (index >= size) throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + size + ")");
        long old = a[index];
        size--;
        if (index != size) System.arraycopy(a, index + 1, a, index, size - index);
        return old;
    }

    @Override
    public boolean rem(long k) {
        int index = indexOf(k);
        if (index == -1) return false;
        removeLong(index);
        return true;
    }

    @Override
    public long set(int index, long k) {
        if (index >= size) throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + size + ")");
        long old = a[index];
        a[index] = k;
        return old;
    }

    @Override
    public void clear() {
        size = 0;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void size(int size) {
        if (size > a.length) {
            long[] t = new long[size];
            System.arraycopy(a, 0, t, 0, this.size);
            a = t;
        }
        if (size > this.size) java.util.Arrays.fill(a, this.size, size, 0);
        this.size = size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    public void trim() {
        trim(0);
    }

    public void trim(int n) {
        if (n >= a.length || size == a.length) return;
        long[] t = new long[Math.max(n, size)];
        System.arraycopy(a, 0, t, 0, size);
        a = t;
    }

    @Override
    public LongList subList(int from, int to) {
        if (from == 0 && to == size()) return this;
        return super.subList(from, to);
    }

    @Override
    public void forEach(java.util.function.LongConsumer action) {
        for (int i = 0; i < size; ++i) action.accept(a[i]);
    }

    /** The collection's longs inserted at the index; another LongArrayList's array is read as it is once room is made. */
    @Override
    public boolean addAll(int index, LongCollection c) {
        ensureIndex(index);
        int n = c.size();
        if (n == 0) return false;
        grow(size + n);
        System.arraycopy(a, index, a, index + n, size - index);
        if (c instanceof LongArrayList l) {
            System.arraycopy(l.a, 0, a, index, n);
            size += n;
            return true;
        }
        LongIterator i = c.iterator();
        size += n;
        while (n-- != 0) a[index++] = i.nextLong();
        return true;
    }

    @Override
    public boolean removeAll(LongCollection c) {
        long[] a = this.a;
        int j = 0;
        for (int i = 0; i < size; i++) if (!c.contains(a[i])) a[j++] = a[i];
        boolean modified = size != j;
        size = j;
        return modified;
    }

    @Override
    public long[] toArray(long[] a) {
        if (a == null || a.length < size) a = java.util.Arrays.copyOf(a, size);
        System.arraycopy(this.a, 0, a, 0, size);
        return a;
    }

    @Override
    public LongListIterator listIterator(final int index) {
        ensureIndex(index);
        return new LongListIterator() {
            int pos = index, last = -1;

            @Override
            public boolean hasNext() {
                return pos < size;
            }

            @Override
            public boolean hasPrevious() {
                return pos > 0;
            }

            @Override
            public long nextLong() {
                if (!hasNext()) throw new NoSuchElementException();
                return a[last = pos++];
            }

            @Override
            public long previousLong() {
                if (!hasPrevious()) throw new NoSuchElementException();
                return a[last = --pos];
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
                LongArrayList.this.add(pos++, k);
                last = -1;
            }

            @Override
            public void set(long k) {
                if (last == -1) throw new IllegalStateException();
                LongArrayList.this.set(last, k);
            }

            @Override
            public void remove() {
                if (last == -1) throw new IllegalStateException();
                LongArrayList.this.removeLong(last);
                if (last < pos) pos--;
                last = -1;
            }

            @Override
            public void forEachRemaining(java.util.function.LongConsumer action) {
                while (pos < size) action.accept(a[last = pos++]);
            }

            /** As IntArrayList's (fastutil's template is the same): how far it may go back is measured from the end. */
            @Override
            public int back(int n) {
                if (n < 0) throw new IllegalArgumentException("Argument must be nonnegative: " + n);
                int remaining = size - pos;
                if (n < remaining) {
                    pos -= n;
                } else {
                    n = remaining;
                    pos = 0;
                }
                last = pos;
                return n;
            }

            @Override
            public int skip(int n) {
                if (n < 0) throw new IllegalArgumentException("Argument must be nonnegative: " + n);
                int remaining = size - pos;
                if (n < remaining) {
                    pos += n;
                } else {
                    n = remaining;
                    pos = size;
                }
                last = pos - 1;
                return n;
            }
        };
    }

    public boolean equals(LongArrayList l) {
        if (l == this) return true;
        int s = size();
        if (s != l.size()) return false;
        long[] a1 = a, a2 = l.a;
        if (a1 == a2) return true;
        while (s-- != 0) if (a1[s] != a2[s]) return false;
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (o == null) return false;
        if (!(o instanceof List)) return false;
        if (o instanceof LongArrayList l) return equals(l);
        return super.equals(o);
    }

    public int compareTo(LongArrayList l) {
        int s1 = size(), s2 = l.size();
        long[] a1 = a, a2 = l.a;
        if (a1 == a2 && s1 == s2) return 0;
        int r, i;
        for (i = 0; i < s1 && i < s2; i++) if ((r = Long.compare(a1[i], a2[i])) != 0) return r;
        return i < s2 ? -1 : (i < s1 ? 1 : 0);
    }

    @Override
    public int compareTo(List<? extends Long> l) {
        if (l instanceof LongArrayList longs) return compareTo(longs);
        return super.compareTo(l);
    }
}
