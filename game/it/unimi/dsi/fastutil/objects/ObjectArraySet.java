package it.unimi.dsi.fastutil.objects;

import java.util.Arrays;
import java.util.Collection;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;

/**
 * The stand-in for fastutil's ObjectArraySet, as fastutil 8.5.12 writes it (read in its bytecode, Apache 2.0, and
 * observed: ObjectSetsProbe): IntArraySet's array of elements, in the order they came, compared with equals; its
 * iterator ($1), which removes through the set, and its spliterator, which goes as far as the set does until it is
 * split. Not here: its serialization, a subclass's clone (refusing: fastutil's copies the object as Object.clone does).
 */
public class ObjectArraySet<K> extends AbstractObjectSet<K> implements java.io.Serializable, Cloneable {
    protected transient Object[] a;
    protected int size;

    public ObjectArraySet(Object[] a) {
        this.a = a;
        size = a.length;
    }

    public ObjectArraySet() {
        a = ObjectArrays.EMPTY_ARRAY;
    }

    public ObjectArraySet(int capacity) {
        a = new Object[capacity];
    }

    public ObjectArraySet(ObjectCollection<K> c) {
        this(c.size());
        addAll(c);
    }

    public ObjectArraySet(Collection<? extends K> c) {
        this(c.size());
        addAll(c);
    }

    public ObjectArraySet(ObjectSet<K> c) {
        this(c.size());
        int i = 0;
        for (K x : c) {
            a[i] = x;
            i++;
        }
        size = i;
    }

    public ObjectArraySet(Set<? extends K> c) {
        this(c.size());
        int i = 0;
        for (K x : c) {
            a[i] = x;
            i++;
        }
        size = i;
    }

    public ObjectArraySet(Object[] a, int size) {
        this.a = a;
        this.size = size;
        if (size > a.length) {
            throw new IllegalArgumentException("The provided size (" + size + ") is larger than or equal to the array size (" + a.length + ")");
        }
    }

    public static <K> ObjectArraySet<K> of() {
        return ofUnchecked();
    }

    @SuppressWarnings("unchecked")
    public static <K> ObjectArraySet<K> of(K e) {
        return ofUnchecked((K[]) new Object[] {e});
    }

    @SafeVarargs
    public static <K> ObjectArraySet<K> of(K... a) {
        if (a.length == 2) {
            if (Objects.equals(a[0], a[1])) throw new IllegalArgumentException("Duplicate element: " + a[1]);
        } else if (a.length > 2) {
            // fastutil builds an ObjectOpenHashSet of them (ObjectOpenHashSet.of) and drops it.
            ObjectOpenHashSet<K> s = new ObjectOpenHashSet<>(a.length, it.unimi.dsi.fastutil.Hash.DEFAULT_LOAD_FACTOR);
            for (K x : a) if (!s.add(x)) throw new IllegalArgumentException("Duplicate element " + x);
        }
        return ofUnchecked(a);
    }

    public static <K> ObjectArraySet<K> ofUnchecked() {
        return new ObjectArraySet<>();
    }

    @SafeVarargs
    public static <K> ObjectArraySet<K> ofUnchecked(K... a) {
        return new ObjectArraySet<>(a);
    }

    private int findKey(Object o) {
        int i = size;
        while (i-- != 0) if (Objects.equals(a[i], o)) return i;
        return -1;
    }

    @Override
    public ObjectIterator<K> iterator() {
        return new ObjectIterator<K>() {
            int next = 0;

            @Override
            public boolean hasNext() {
                return next < size;
            }

            @Override
            @SuppressWarnings("unchecked")
            public K next() {
                if (!hasNext()) throw new NoSuchElementException();
                return (K) a[next++];
            }

            @Override
            public void remove() {
                int tail = size-- - next--;
                System.arraycopy(a, next + 1, a, next, tail);
                a[size] = null;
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

    /** The elements from pos on, up to the set's own size, or to max once split. */
    private final class Spliterator implements ObjectSpliterator<K> {
        boolean hasSplit;
        int pos;
        int max;

        Spliterator() {
            this(0, size, false);
        }

        private Spliterator(int pos, int max, boolean hasSplit) {
            this.pos = pos;
            this.max = max;
            this.hasSplit = hasSplit;
        }

        private int getWorkingMax() {
            return hasSplit ? max : size;
        }

        @Override
        public int characteristics() {
            return SIZED | SUBSIZED | ORDERED | DISTINCT;
        }

        @Override
        public long estimateSize() {
            return getWorkingMax() - pos;
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean tryAdvance(Consumer<? super K> action) {
            if (pos >= getWorkingMax()) return false;
            action.accept((K) a[pos++]);
            return true;
        }

        @Override
        @SuppressWarnings("unchecked")
        public void forEachRemaining(Consumer<? super K> action) {
            int max = getWorkingMax();
            while (pos < max) {
                action.accept((K) a[pos]);
                ++pos;
            }
        }

        @Override
        public ObjectSpliterator<K> trySplit() {
            int max = getWorkingMax();
            int half = (max - pos) >> 1;
            if (half <= 1) return null;
            this.max = max;
            int middle = pos + half, from = pos;
            pos = middle;
            hasSplit = true;
            return new Spliterator(from, middle, true);
        }
    }

    @Override
    public ObjectSpliterator<K> spliterator() {
        return new Spliterator();
    }

    @Override
    public boolean contains(Object k) {
        return findKey(k) != -1;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean remove(Object k) {
        int pos = findKey(k);
        if (pos == -1) return false;
        int tail = size - pos - 1;
        for (int i = 0; i < tail; i++) a[pos + i] = a[pos + i + 1];
        size--;
        a[size] = null;
        return true;
    }

    @Override
    public boolean add(K k) {
        int pos = findKey(k);
        if (pos != -1) return false;
        if (size == a.length) {
            Object[] b = new Object[size == 0 ? 2 : size * 2];
            for (int i = size; i-- != 0;) b[i] = a[i];
            a = b;
        }
        a[size++] = k;
        return true;
    }

    @Override
    public void clear() {
        Arrays.fill(a, 0, size, null);
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public Object[] toArray() {
        int size = size();
        if (size == 0) return ObjectArrays.EMPTY_ARRAY;
        // An array of objects, whatever a's own type.
        Object[] b = new Object[size];
        System.arraycopy(a, 0, b, 0, size);
        return b;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        if (a == null) a = (T[]) new Object[size];
        else if (a.length < size) a = Arrays.copyOf(a, size);
        System.arraycopy(this.a, 0, a, 0, size);
        if (a.length > size) a[size] = null;
        return a;
    }

    @Override
    public ObjectArraySet<K> clone() {
        if (getClass() != ObjectArraySet.class) throw new UnsupportedOperationException("cloning a subclass of fastutil's ObjectArraySet isn't modelled (horizon-port-neoforge)");
        return new ObjectArraySet<>(a.clone(), size);
    }
}
