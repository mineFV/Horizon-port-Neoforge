package it.unimi.dsi.fastutil.ints;

import java.util.Collection;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * The stand-in for fastutil's IntArraySet, as fastutil 8.5.12 writes it (read in its bytecode, Apache 2.0, and observed:
 * IntArraySetProbe): its ints in an array in the order they came, a removal moving the ones after it down, the array
 * doubling when full (two when empty), a search from the last one back; its iterator ($1), which removes through the
 * set; of's duplicate checks with their two messages (two elements: its own; more: IntOpenHashSet.of's); a clone whose
 * array is as long as the original's. Not here: its spliterator (refusing), its serialization, a subclass's clone
 * (refusing: fastutil's copies the object as Object.clone does).
 */
public class IntArraySet extends AbstractIntSet implements java.io.Serializable, Cloneable {
    protected transient int[] a;
    protected int size;

    public IntArraySet(int[] a) {
        this.a = a;
        size = a.length;
    }

    public IntArraySet() {
        a = IntArrays.EMPTY_ARRAY;
    }

    public IntArraySet(int capacity) {
        a = new int[capacity];
    }

    public IntArraySet(IntCollection c) {
        this(c.size());
        addAll(c);
    }

    public IntArraySet(Collection<? extends Integer> c) {
        this(c.size());
        addAll(c);
    }

    public IntArraySet(IntSet c) {
        this(c.size());
        int i = 0;
        for (Integer x : c) {
            a[i] = x;
            i++;
        }
        size = i;
    }

    public IntArraySet(Set<? extends Integer> c) {
        this(c.size());
        int i = 0;
        for (Integer x : c) {
            a[i] = x;
            i++;
        }
        size = i;
    }

    public IntArraySet(int[] a, int size) {
        this.a = a;
        this.size = size;
        if (size > a.length) {
            throw new IllegalArgumentException("The provided size (" + size + ") is larger than or equal to the array size (" + a.length + ")");
        }
    }

    public static IntArraySet of() {
        return ofUnchecked();
    }

    public static IntArraySet of(int e) {
        return ofUnchecked(new int[] {e});
    }

    public static IntArraySet of(int... a) {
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

    public static IntArraySet ofUnchecked() {
        return new IntArraySet();
    }

    public static IntArraySet ofUnchecked(int... a) {
        return new IntArraySet(a);
    }

    private int findKey(int o) {
        int i = size;
        while (i-- != 0) {
            if (a[i] == o) return i;
        }
        return -1;
    }

    @Override
    public IntIterator iterator() {
        return new IntIterator() {
            int next = 0;

            @Override
            public boolean hasNext() {
                return next < size;
            }

            @Override
            public int nextInt() {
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
    public IntSpliterator spliterator() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.ints.IntArraySet.spliterator");
    }

    @Override
    public boolean contains(int k) {
        return findKey(k) != -1;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean remove(int k) {
        int pos = findKey(k);
        if (pos == -1) return false;
        int tail = size - pos - 1;
        for (int i = 0; i < tail; i++) a[pos + i] = a[pos + i + 1];
        size--;
        return true;
    }

    @Override
    public boolean add(int k) {
        int pos = findKey(k);
        if (pos != -1) return false;
        if (size == a.length) {
            int[] b = new int[size == 0 ? 2 : size * 2];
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
    public int[] toIntArray() {
        if (size == 0) return IntArrays.EMPTY_ARRAY;
        return java.util.Arrays.copyOf(a, size);
    }

    @Override
    public int[] toArray(int[] a) {
        if (a == null || a.length < size) a = new int[size];
        System.arraycopy(this.a, 0, a, 0, size);
        return a;
    }

    @Override
    public IntArraySet clone() {
        if (getClass() != IntArraySet.class) throw new UnsupportedOperationException("cloning a subclass of fastutil's IntArraySet isn't modelled (horizon-port-neoforge)");
        return new IntArraySet(a.clone(), size);
    }
}
