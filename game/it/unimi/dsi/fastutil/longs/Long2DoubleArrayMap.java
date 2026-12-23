package it.unimi.dsi.fastutil.longs;

import it.unimi.dsi.fastutil.objects.AbstractObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.doubles.AbstractDoubleCollection;
import it.unimi.dsi.fastutil.doubles.DoubleCollection;
import it.unimi.dsi.fastutil.doubles.DoubleIterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.Consumer;

/**
 * The stand-in for fastutil's Long2DoubleArrayMap: Object2ObjectArrayMap's (see there) of longs to doubles: its keys and values in two arrays, in
 * the order they were put, a key found from the last one back, the arrays doubling when full, a removal moving the following ones down,
 * its views made once. Observed against fastutil (FastutilMoreProbe). Their spliterators are Java's defaults.
 */
public class Long2DoubleArrayMap extends AbstractLong2DoubleMap implements java.io.Serializable, Cloneable {
    protected transient long[] key;
    protected transient double[] value;
    protected int size;
    protected transient Long2DoubleMap.FastEntrySet entries;
    protected transient LongSet keys;
    protected transient DoubleCollection values;

    public Long2DoubleArrayMap(long[] key, double[] value) {
        this.key = key;
        this.value = value;
        size = key.length;
        if (key.length != value.length) throw new IllegalArgumentException("Keys and values have different lengths (" + key.length + ", " + value.length + ")");
    }

    public Long2DoubleArrayMap() {
        this.key = new long[0];
        this.value = new double[0];
    }

    public Long2DoubleArrayMap(int capacity) {
        this.key = new long[capacity];
        this.value = new double[capacity];
    }

    public Long2DoubleArrayMap(Long2DoubleMap m) {
        this(m.size());
        int i = 0;
        for (Long2DoubleMap.Entry e : m.long2DoubleEntrySet()) {
            key[i] = e.getLongKey();
            value[i] = e.getDoubleValue();
            i++;
        }
        size = i;
    }

    public Long2DoubleArrayMap(Map<? extends Long, ? extends Double> m) {
        this(m.size());
        int i = 0;
        for (Map.Entry<? extends Long, ? extends Double> e : m.entrySet()) {
            key[i] = e.getKey();
            value[i] = e.getValue();
            i++;
        }
        size = i;
    }

    public Long2DoubleArrayMap(long[] key, double[] value, int size) {
        this.key = key;
        this.value = value;
        this.size = size;
        if (key.length != value.length) throw new IllegalArgumentException("Keys and values have different lengths (" + key.length + ", " + value.length + ")");
        if (size > key.length) throw new IllegalArgumentException("The provided size (" + size + ") is larger than or equal to the backing-arrays size (" + key.length + ")");
    }

    /** The view of its entries, made once: new entries, or one reused by fastIterator and fastForEach. */
    @Override
    public Long2DoubleMap.FastEntrySet long2DoubleEntrySet() {
        if (entries == null) entries = new EntrySet();
        return entries;
    }

    private int findKey(long k) {
        for (int i = size; i-- != 0;) if (key[i] == k) return i;
        return -1;
    }

    @Override
    public double get(long k) {
        int i = findKey(k);
        return i == -1 ? defRetValue : value[i];
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        size = 0;
    }

    @Override
    public boolean containsKey(long k) {
        return findKey(k) != -1;
    }

    @Override
    public boolean containsValue(double v) {
        for (int i = size; i-- != 0;) if (Double.doubleToLongBits(value[i]) == Double.doubleToLongBits(v)) return true;
        return false;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public double put(long k, double v) {
        int oldKey = findKey(k);
        if (oldKey != -1) {
            double oldValue = value[oldKey];
            value[oldKey] = v;
            return oldValue;
        }
        if (size == key.length) {
            key = java.util.Arrays.copyOf(key, size == 0 ? 2 : size * 2);
            value = java.util.Arrays.copyOf(value, size == 0 ? 2 : size * 2);
        }
        key[size] = k;
        value[size] = v;
        size++;
        return defRetValue;
    }

    @Override
    public double remove(long k) {
        int oldPos = findKey(k);
        if (oldPos == -1) return defRetValue;
        double oldValue = value[oldPos];
        removeAt(oldPos);
        return oldValue;
    }

    /** The view of its keys, made once. */
    @Override
    public LongSet keySet() {
        if (keys == null) keys = new KeySet();
        return keys;
    }

    /** The view of its values, made once. */
    @Override
    public DoubleCollection values() {
        if (values == null) values = new ValuesCollection();
        return values;
    }

    /** A copy with arrays of its own, as long as its, and views of its own; a subclass's refuses. */
    @Override
    public Long2DoubleArrayMap clone() {
        if (getClass() != Long2DoubleArrayMap.class) throw new UnsupportedOperationException("cloning a subclass of fastutil's Long2DoubleArrayMap isn't modelled (horizon-port-neoforge)");
        Long2DoubleArrayMap c = new Long2DoubleArrayMap(key.clone(), value.clone(), size);
        c.defRetValue = defRetValue;
        return c;
    }

    /** Removes the element at i, moving the following ones down. */
    private void removeAt(int i) {
        int tail = size - i - 1;
        System.arraycopy(key, i + 1, key, i, tail);
        System.arraycopy(value, i + 1, value, i, tail);
        size--;
    }

    private AbstractLong2DoubleMap.BasicEntry entry(int i) {
        return new AbstractLong2DoubleMap.BasicEntry(key[i], value[i]);
    }

    private final class EntrySet extends AbstractObjectSet<Long2DoubleMap.Entry> implements Long2DoubleMap.FastEntrySet {
        /** Goes through its entries, each new, or one reused (`fast`). */
        private ObjectIterator<Long2DoubleMap.Entry> from(boolean fast) {
            return new ObjectIterator<Long2DoubleMap.Entry>() {
                int curr = -1, next = 0;
                final AbstractLong2DoubleMap.BasicEntry entry = fast ? new AbstractLong2DoubleMap.BasicEntry() : null;

                private Long2DoubleMap.Entry at(int i) {
                    if (!fast) return entry(i);
                    AbstractLong2DoubleMap.BasicEntry e = entry(i);
                    entry.key = e.key;
                    entry.value = e.value;
                    return entry;
                }

                @Override
                public boolean hasNext() {
                    return next < size;
                }

                @Override
                public Long2DoubleMap.Entry next() {
                    if (!hasNext()) throw new NoSuchElementException();
                    return at(curr = next++);
                }

                @Override
                public void remove() {
                    if (curr == -1) throw new IllegalStateException();
                    curr = -1;
                    removeAt(--next);
                }

                @Override
                public void forEachRemaining(Consumer<? super Long2DoubleMap.Entry> action) {
                    int max = size;
                    while (next < max) action.accept(at(curr = next++));
                }
            };
        }

        @Override
        public ObjectIterator<Long2DoubleMap.Entry> iterator() {
            return from(false);
        }

        @Override
        public ObjectIterator<Long2DoubleMap.Entry> fastIterator() {
            return from(true);
        }

        @Override
        public void forEach(Consumer<? super Long2DoubleMap.Entry> action) {
            for (int i = 0, max = size; i < max; ++i) action.accept(entry(i));
        }

        @Override
        public void fastForEach(Consumer<? super Long2DoubleMap.Entry> action) {
            from(true).forEachRemaining(action);
        }

        @Override
        public int size() {
            return size;
        }

        /** Where an entry's key is, when it holds that value; -1. */
        private int find(Object o) {
            if (!(o instanceof Map.Entry<?, ?> e) || !(e.getKey() instanceof Long k) || !(e.getValue() instanceof Double v)) return -1;
            int i = findKey(k);
            return i != -1 && Double.doubleToLongBits(value[i]) == Double.doubleToLongBits(v) ? i : -1;
        }

        @Override
        public boolean contains(Object o) {
            return find(o) != -1;
        }

        @Override
        public boolean remove(Object o) {
            int i = find(o);
            if (i == -1) return false;
            removeAt(i);
            return true;
        }
    }

    private final class KeySet extends AbstractLongSet {
        @Override
        public boolean contains(long k) {
            return findKey(k) != -1;
        }

        @Override
        public boolean remove(long k) {
            int oldPos = findKey(k);
            if (oldPos == -1) return false;
            removeAt(oldPos);
            return true;
        }

        @Override
        public LongIterator iterator() {
            return new LongIterator() {
                int pos = 0;

                @Override
                public boolean hasNext() {
                    return pos < size;
                }

                @Override
                public long nextLong() {
                    if (!hasNext()) throw new NoSuchElementException();
                    return key[pos++];
                }

                @Override
                public void remove() {
                    if (pos == 0) throw new IllegalStateException();
                    removeAt(--pos);
                }
            };
        }

        @Override
        public int size() {
            return size;
        }

        @Override
        public void clear() {
            Long2DoubleArrayMap.this.clear();
        }
    }

    private final class ValuesCollection extends AbstractDoubleCollection {
        @Override
        public boolean contains(double v) {
            return containsValue(v);
        }

        @Override
        public DoubleIterator iterator() {
            return new DoubleIterator() {
                int pos = 0;

                @Override
                public boolean hasNext() {
                    return pos < size;
                }

                @Override
                public double nextDouble() {
                    if (!hasNext()) throw new NoSuchElementException();
                    return value[pos++];
                }

                @Override
                public void remove() {
                    if (pos == 0) throw new IllegalStateException();
                    removeAt(--pos);
                }
            };
        }

        @Override
        public int size() {
            return size;
        }

        @Override
        public void clear() {
            Long2DoubleArrayMap.this.clear();
        }
    }
}
