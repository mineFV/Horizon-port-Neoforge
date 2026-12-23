package it.unimi.dsi.fastutil.objects;

import it.unimi.dsi.fastutil.longs.AbstractLongCollection;
import it.unimi.dsi.fastutil.longs.LongCollection;
import it.unimi.dsi.fastutil.longs.LongIterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.Consumer;

/**
 * The stand-in for fastutil's Reference2LongArrayMap: Object2ObjectArrayMap's (see there) of objects, told apart by identity, to longs: its keys and values in two arrays, in
 * the order they were put, a key found from the last one back, the arrays doubling when full, a removal moving the following ones down,
 * its views made once. Observed against fastutil (FastutilMoreProbe). Their spliterators are Java's defaults.
 */
public class Reference2LongArrayMap<K> extends AbstractReference2LongMap<K> implements java.io.Serializable, Cloneable {
    protected transient Object[] key;
    protected transient long[] value;
    protected int size;
    protected transient Reference2LongMap.FastEntrySet<K> entries;
    protected transient ReferenceSet<K> keys;
    protected transient LongCollection values;

    public Reference2LongArrayMap(Object[] key, long[] value) {
        this.key = key;
        this.value = value;
        size = key.length;
        if (key.length != value.length) throw new IllegalArgumentException("Keys and values have different lengths (" + key.length + ", " + value.length + ")");
    }

    public Reference2LongArrayMap() {
        this.key = new Object[0];
        this.value = new long[0];
    }

    public Reference2LongArrayMap(int capacity) {
        this.key = new Object[capacity];
        this.value = new long[capacity];
    }

    public Reference2LongArrayMap(Reference2LongMap<K> m) {
        this(m.size());
        int i = 0;
        for (Reference2LongMap.Entry<K> e : m.reference2LongEntrySet()) {
            key[i] = e.getKey();
            value[i] = e.getLongValue();
            i++;
        }
        size = i;
    }

    public Reference2LongArrayMap(Map<? extends K, ? extends Long> m) {
        this(m.size());
        int i = 0;
        for (Map.Entry<? extends K, ? extends Long> e : m.entrySet()) {
            key[i] = e.getKey();
            value[i] = e.getValue();
            i++;
        }
        size = i;
    }

    public Reference2LongArrayMap(Object[] key, long[] value, int size) {
        this.key = key;
        this.value = value;
        this.size = size;
        if (key.length != value.length) throw new IllegalArgumentException("Keys and values have different lengths (" + key.length + ", " + value.length + ")");
        if (size > key.length) throw new IllegalArgumentException("The provided size (" + size + ") is larger than or equal to the backing-arrays size (" + key.length + ")");
    }

    /** The view of its entries, made once: new entries, or one reused by fastIterator and fastForEach. */
    @Override
    public Reference2LongMap.FastEntrySet<K> reference2LongEntrySet() {
        if (entries == null) entries = new EntrySet();
        return entries;
    }

    private int findKey(Object k) {
        for (int i = size; i-- != 0;) if (key[i] == k) return i;
        return -1;
    }

    @Override
    public long getLong(Object k) {
        int i = findKey(k);
        return i == -1 ? defRetValue : value[i];
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = size; i-- != 0;) key[i] = null;
        size = 0;
    }

    @Override
    public boolean containsKey(Object k) {
        return findKey(k) != -1;
    }

    @Override
    public boolean containsValue(long v) {
        for (int i = size; i-- != 0;) if (value[i] == v) return true;
        return false;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public long put(K k, long v) {
        int oldKey = findKey(k);
        if (oldKey != -1) {
            long oldValue = value[oldKey];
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
    public long removeLong(Object k) {
        int oldPos = findKey(k);
        if (oldPos == -1) return defRetValue;
        long oldValue = value[oldPos];
        removeAt(oldPos);
        return oldValue;
    }

    /** The view of its keys, made once. */
    @Override
    public ReferenceSet<K> keySet() {
        if (keys == null) keys = new KeySet();
        return keys;
    }

    /** The view of its values, made once. */
    @Override
    public LongCollection values() {
        if (values == null) values = new ValuesCollection();
        return values;
    }

    /** A copy with arrays of its own, as long as its, and views of its own; a subclass's refuses. */
    @Override
    public Reference2LongArrayMap<K> clone() {
        if (getClass() != Reference2LongArrayMap.class) throw new UnsupportedOperationException("cloning a subclass of fastutil's Reference2LongArrayMap isn't modelled (horizon-port-neoforge)");
        Reference2LongArrayMap<K> c = new Reference2LongArrayMap<>(key.clone(), value.clone(), size);
        c.defRetValue = defRetValue;
        return c;
    }

    /** Removes the element at i, moving the following ones down. */
    private void removeAt(int i) {
        int tail = size - i - 1;
        System.arraycopy(key, i + 1, key, i, tail);
        System.arraycopy(value, i + 1, value, i, tail);
        size--;
        key[size] = null;
    }

    @SuppressWarnings("unchecked")
    private AbstractReference2LongMap.BasicEntry<K> entry(int i) {
        return new AbstractReference2LongMap.BasicEntry<>((K) key[i], value[i]);
    }

    private final class EntrySet extends AbstractObjectSet<Reference2LongMap.Entry<K>> implements Reference2LongMap.FastEntrySet<K> {
        /** Goes through its entries, each new, or one reused (`fast`). */
        private ObjectIterator<Reference2LongMap.Entry<K>> from(boolean fast) {
            return new ObjectIterator<Reference2LongMap.Entry<K>>() {
                int curr = -1, next = 0;
                final AbstractReference2LongMap.BasicEntry<K> entry = fast ? new AbstractReference2LongMap.BasicEntry<>() : null;

                private Reference2LongMap.Entry<K> at(int i) {
                    if (!fast) return entry(i);
                    AbstractReference2LongMap.BasicEntry<K> e = entry(i);
                    entry.key = e.key;
                    entry.value = e.value;
                    return entry;
                }

                @Override
                public boolean hasNext() {
                    return next < size;
                }

                @Override
                public Reference2LongMap.Entry<K> next() {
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
                public void forEachRemaining(Consumer<? super Reference2LongMap.Entry<K>> action) {
                    int max = size;
                    while (next < max) action.accept(at(curr = next++));
                }
            };
        }

        @Override
        public ObjectIterator<Reference2LongMap.Entry<K>> iterator() {
            return from(false);
        }

        @Override
        public ObjectIterator<Reference2LongMap.Entry<K>> fastIterator() {
            return from(true);
        }

        @Override
        public void forEach(Consumer<? super Reference2LongMap.Entry<K>> action) {
            for (int i = 0, max = size; i < max; ++i) action.accept(entry(i));
        }

        @Override
        public void fastForEach(Consumer<? super Reference2LongMap.Entry<K>> action) {
            from(true).forEachRemaining(action);
        }

        @Override
        public int size() {
            return size;
        }

        /** Where an entry's key is, when it holds that value; -1. */
        private int find(Object o) {
            if (!(o instanceof Map.Entry<?, ?> e) || !(e.getValue() instanceof Long v)) return -1;
            int i = findKey(e.getKey());
            return i != -1 && value[i] == v ? i : -1;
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

    private final class KeySet extends AbstractReferenceSet<K> {
        @Override
        public boolean contains(Object k) {
            return findKey(k) != -1;
        }

        @Override
        public boolean remove(Object k) {
            int oldPos = findKey(k);
            if (oldPos == -1) return false;
            removeAt(oldPos);
            return true;
        }

        @Override
        public ObjectIterator<K> iterator() {
            return new ObjectIterator<K>() {
                int pos = 0;

                @Override
                public boolean hasNext() {
                    return pos < size;
                }

                @Override
                @SuppressWarnings("unchecked")
                public K next() {
                    if (!hasNext()) throw new NoSuchElementException();
                    return (K) key[pos++];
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
            Reference2LongArrayMap.this.clear();
        }
    }

    private final class ValuesCollection extends AbstractLongCollection {
        @Override
        public boolean contains(long v) {
            return containsValue(v);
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
            Reference2LongArrayMap.this.clear();
        }
    }
}
