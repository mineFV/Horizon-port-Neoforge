package it.unimi.dsi.fastutil.bytes;

import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.RandomAccess;

/**
 * The stand-in for fastutil's ByteArrayList, as IntArrayList's for ints: longs in an array that grows by half (a
 * list made without a capacity starts empty and takes 10 at its first element), its errors' texts and its list
 * iterator as fastutil's, observed against fastutil (`standins`: ByteListProbe). Mekanism's logistical transporters
 * keep their paths in one (TransporterPathfinder, TransporterStack). Not here: its spliterator, sorting,
 * wrapping an array, a part of it as a view unless it is the whole list.
 */
public class ByteArrayList extends AbstractByteList implements RandomAccess, Cloneable, java.io.Serializable {
    public static final int DEFAULT_INITIAL_CAPACITY = 10;

    /** fastutil's largest array (it.unimi.dsi.fastutil.Arrays.MAX_ARRAY_SIZE). */
    private static final int MAX_ARRAY_SIZE = Integer.MAX_VALUE - 8;

    protected transient byte[] a;
    protected int size;

    public ByteArrayList(int capacity) {
        if (capacity < 0) throw new IllegalArgumentException("Initial capacity (" + capacity + ") is negative");
        a = capacity == 0 ? ByteArrays.EMPTY_ARRAY : new byte[capacity];
    }

    public ByteArrayList() {
        a = ByteArrays.EMPTY_ARRAY;
    }

    public ByteArrayList(byte[] a) {
        this(a.length);
        System.arraycopy(a, 0, this.a, 0, a.length);
        size = a.length;
    }

    public ByteArrayList(ByteCollection c) {
        this(c.size());
        for (ByteIterator i = c.iterator(); i.hasNext();) a[size++] = i.nextByte();
    }

    public ByteArrayList(ByteList l) {
        this(l.size());
        for (ByteIterator i = l.iterator(); i.hasNext();) a[size++] = i.nextByte();
    }

    public ByteArrayList(Collection<? extends Byte> c) {
        this(c.size());
        if (c instanceof ByteCollection longs) {
            ByteIterator i = longs.iterator();
            while (size < a.length && i.hasNext()) a[size++] = i.nextByte();
        } else {
            java.util.Iterator<? extends Byte> i = c.iterator();
            while (size < a.length && i.hasNext()) a[size++] = i.next().byteValue();
        }
    }

    /** The backing array itself (its length is the capacity). */
    public byte[] elements() {
        return a;
    }

    public void ensureCapacity(int capacity) {
        if (capacity <= a.length || (a == ByteArrays.EMPTY_ARRAY && capacity <= DEFAULT_INITIAL_CAPACITY)) return;
        byte[] t = new byte[capacity];
        System.arraycopy(a, 0, t, 0, size);
        a = t;
    }

    private void grow(int capacity) {
        if (capacity <= a.length) return;
        if (a != ByteArrays.EMPTY_ARRAY) capacity = (int) Math.max(Math.min((byte) a.length + (a.length >> 1), MAX_ARRAY_SIZE), capacity);
        else if (capacity < DEFAULT_INITIAL_CAPACITY) capacity = DEFAULT_INITIAL_CAPACITY;
        byte[] t = new byte[capacity];
        System.arraycopy(a, 0, t, 0, size);
        a = t;
    }

    @Override
    public void add(int index, byte k) {
        ensureIndex(index);
        grow(size + 1);
        if (index != size) System.arraycopy(a, index, a, index + 1, size - index);
        a[index] = k;
        size++;
    }

    @Override
    public boolean add(byte k) {
        grow(size + 1);
        a[size++] = k;
        return true;
    }

    @Override
    public byte getByte(int index) {
        if (index >= size) throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + size + ")");
        return a[index];
    }

    @Override
    public int indexOf(byte k) {
        for (int i = 0; i < size; i++) if (k == a[i]) return i;
        return -1;
    }

    @Override
    public int lastIndexOf(byte k) {
        for (int i = size; i-- != 0;) if (k == a[i]) return i;
        return -1;
    }

    @Override
    public byte removeByte(int index) {
        if (index >= size) throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + size + ")");
        byte old = a[index];
        size--;
        if (index != size) System.arraycopy(a, index + 1, a, index, size - index);
        return old;
    }

    @Override
    public boolean rem(byte k) {
        int index = indexOf(k);
        if (index == -1) return false;
        removeByte(index);
        return true;
    }

    @Override
    public byte set(int index, byte k) {
        if (index >= size) throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + size + ")");
        byte old = a[index];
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
            byte[] t = new byte[size];
            System.arraycopy(a, 0, t, 0, this.size);
            a = t;
        }
        if (size > this.size) java.util.Arrays.fill(a, this.size, size, (byte) 0);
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
        byte[] t = new byte[Math.max(n, size)];
        System.arraycopy(a, 0, t, 0, size);
        a = t;
    }

    @Override
    public ByteList subList(int from, int to) {
        if (from == 0 && to == size()) return this;
        return super.subList(from, to);
    }

    @Override
    public void forEach(ByteConsumer action) {
        for (int i = 0; i < size; ++i) action.accept(a[i]);
    }

    /** The collection's longs inserted at the index; another ByteArrayList's array is read as it is once room is made. */
    @Override
    public boolean addAll(int index, ByteCollection c) {
        ensureIndex(index);
        int n = c.size();
        if (n == 0) return false;
        grow(size + n);
        System.arraycopy(a, index, a, index + n, size - index);
        if (c instanceof ByteArrayList l) {
            System.arraycopy(l.a, 0, a, index, n);
            size += n;
            return true;
        }
        ByteIterator i = c.iterator();
        size += n;
        while (n-- != 0) a[index++] = i.nextByte();
        return true;
    }

    @Override
    public boolean removeAll(ByteCollection c) {
        byte[] a = this.a;
        int j = 0;
        for (int i = 0; i < size; i++) if (!c.contains(a[i])) a[j++] = a[i];
        boolean modified = size != j;
        size = j;
        return modified;
    }

    @Override
    public byte[] toArray(byte[] a) {
        if (a == null || a.length < size) a = java.util.Arrays.copyOf(a, size);
        System.arraycopy(this.a, 0, a, 0, size);
        return a;
    }

    @Override
    public ByteListIterator listIterator(final int index) {
        ensureIndex(index);
        return new ByteListIterator() {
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
            public byte nextByte() {
                if (!hasNext()) throw new NoSuchElementException();
                return a[last = pos++];
            }

            @Override
            public byte previousByte() {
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
            public void add(byte k) {
                ByteArrayList.this.add(pos++, k);
                last = -1;
            }

            @Override
            public void set(byte k) {
                if (last == -1) throw new IllegalStateException();
                ByteArrayList.this.set(last, k);
            }

            @Override
            public void remove() {
                if (last == -1) throw new IllegalStateException();
                ByteArrayList.this.removeByte(last);
                if (last < pos) pos--;
                last = -1;
            }

            @Override
            public void forEachRemaining(ByteConsumer action) {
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

    public boolean equals(ByteArrayList l) {
        if (l == this) return true;
        int s = size();
        if (s != l.size()) return false;
        byte[] a1 = a, a2 = l.a;
        if (a1 == a2) return true;
        while (s-- != 0) if (a1[s] != a2[s]) return false;
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (o == null) return false;
        if (!(o instanceof List)) return false;
        if (o instanceof ByteArrayList l) return equals(l);
        return super.equals(o);
    }

    public int compareTo(ByteArrayList l) {
        int s1 = size(), s2 = l.size();
        byte[] a1 = a, a2 = l.a;
        if (a1 == a2 && s1 == s2) return 0;
        int r, i;
        for (i = 0; i < s1 && i < s2; i++) if ((r = Byte.compare(a1[i], a2[i])) != 0) return r;
        return i < s2 ? -1 : (i < s1 ? 1 : 0);
    }

    @Override
    public int compareTo(List<? extends Byte> l) {
        if (l instanceof ByteArrayList longs) return compareTo(longs);
        return super.compareTo(l);
    }
}
