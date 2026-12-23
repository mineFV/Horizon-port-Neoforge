package it.unimi.dsi.fastutil.bytes;

import java.util.Collection;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * The stand-in for fastutil's ByteArraySet: IntArraySet's (see there) of bytes: in an array, in the order they were added, found from the last one back.
 * Observed against fastutil (FastutilMoreProbe).
 */
public class ByteArraySet extends AbstractByteSet implements java.io.Serializable, Cloneable {
    protected transient byte[] a;
    protected int size;

    public ByteArraySet(byte[] a) {
        this.a = a;
        size = a.length;
    }

    public ByteArraySet() {
        a = ByteArrays.EMPTY_ARRAY;
    }

    public ByteArraySet(int capacity) {
        a = new byte[capacity];
    }

    public ByteArraySet(ByteCollection c) {
        this(c.size());
        addAll(c);
    }

    public ByteArraySet(Collection<? extends Byte> c) {
        this(c.size());
        addAll(c);
    }

    public ByteArraySet(ByteSet c) {
        this(c.size());
        int i = 0;
        for (Byte x : c) {
            a[i] = x;
            i++;
        }
        size = i;
    }

    public ByteArraySet(Set<? extends Byte> c) {
        this(c.size());
        int i = 0;
        for (Byte x : c) {
            a[i] = x;
            i++;
        }
        size = i;
    }

    public ByteArraySet(byte[] a, int size) {
        this.a = a;
        this.size = size;
        if (size > a.length) {
            throw new IllegalArgumentException("The provided size (" + size + ") is larger than or equal to the array size (" + a.length + ")");
        }
    }

    public static ByteArraySet of() {
        return ofUnchecked();
    }

    public static ByteArraySet of(byte e) {
        return ofUnchecked(new byte[] {e});
    }

    public static ByteArraySet of(byte... a) {
        if (a.length == 2) {
            if (a[0] == a[1]) {
                throw new IllegalArgumentException("Duplicate element: " + a[1]);
            }
        } else if (a.length > 2) {
            // fastutil builds an IntOpenHashSet of them and drops it: the first element equal to one before it is named.
            for (int i = 1; i < a.length; i++) {
                for (int j = 0; j < i; j++) {
                    if (a[j] == a[i]) {
                        throw new IllegalArgumentException("Duplicate element " + a[i]);
                    }
                }
            }
        }
        return ofUnchecked(a);
    }

    public static ByteArraySet ofUnchecked() {
        return new ByteArraySet();
    }

    public static ByteArraySet ofUnchecked(byte... a) {
        return new ByteArraySet(a);
    }

    private int findKey(byte o) {
        int i = size;
        while (i-- != 0) {
            if (a[i] == o) return i;
        }
        return -1;
    }

    @Override
    public ByteIterator iterator() {
        return new ByteIterator() {
            int next = 0;

            @Override
            public boolean hasNext() {
                return next < size;
            }

            @Override
            public byte nextByte() {
                if (!hasNext()) throw new NoSuchElementException();
                return a[next++];
            }

            @Override
            public void remove() {
                int tail = size-- - next--;
                System.arraycopy(a, next + 1, a, next, tail);
            }

            @Override
            public int skip(int n) {
                if (n < 0) throw new IllegalArgumentException("Argument must be nonnegative: " + n);
                int remaining = size - next;
                if (n < remaining) {
                    next += n;
                    return n;
                }
                n = remaining;
                next = size;
                return n;
            }
        };
    }

    @Override
    public boolean contains(byte k) {
        return findKey(k) != -1;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean remove(byte k) {
        int pos = findKey(k);
        if (pos == -1) return false;
        int tail = size - pos - 1;
        for (int i = 0; i < tail; i++) a[pos + i] = a[pos + i + 1];
        size--;
        return true;
    }

    @Override
    public boolean add(byte k) {
        int pos = findKey(k);
        if (pos != -1) return false;
        if (size == a.length) {
            byte[] b = new byte[size == 0 ? 2 : size * 2];
            for (int i = size; i-- != 0;) b[i] = a[i];
            a = b;
        }
        a[size++] = k;
        return true;
    }

    @Override
    public void clear() {
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public byte[] toByteArray() {
        if (size == 0) return ByteArrays.EMPTY_ARRAY;
        return java.util.Arrays.copyOf(a, size);
    }

    @Override
    public byte[] toArray(byte[] a) {
        if (a == null || a.length < size) a = new byte[size];
        System.arraycopy(this.a, 0, a, 0, size);
        return a;
    }

    @Override
    public ByteArraySet clone() {
        if (getClass() != ByteArraySet.class) throw new UnsupportedOperationException("cloning a subclass of fastutil's ByteArraySet isn't modelled (horizon-port-neoforge)");
        return new ByteArraySet(a.clone(), size);
    }
}
