package it.unimi.dsi.fastutil.objects;

import it.unimi.dsi.fastutil.ints.AbstractIntCollection;
import it.unimi.dsi.fastutil.ints.IntCollection;
import it.unimi.dsi.fastutil.ints.IntIterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.Consumer;

/**
 * The stand-in for fastutil's Object2IntArrayMap: Object2ObjectArrayMap's (see there) of objects to ints: its keys and values in two arrays, in
 * the order they were put, a key found from the last one back, the arrays doubling when full, a removal moving the following ones down,
 * its views made once. Observed against fastutil (FastutilMoreProbe). Their spliterators are Java's defaults.
 */
public class Object2IntArrayMap<K> extends AbstractObject2IntMap<K> implements java.io.Serializable, Cloneable {
    protected transient Object[] key;
    protected transient int[] value;
    protected int size;
    protected transient Object2IntMap.FastEntrySet<K> entries;
    protected transient ObjectSet<K> keys;
    protected transient IntCollection values;

    public Object2IntArrayMap(Object[] key, int[] value) {
        this.key = key;
        this.value = value;
        size = key.length;
        if (key.length != value.length) throw new IllegalArgumentException("Keys and values have different lengths (" + key.length + ", " + value.length + ")");
    }

    public Object2IntArrayMap() {
        this.key = new Object[0];
        this.value = new int[0];
    }

    public Object2IntArrayMap(int capacity) {
        this.key = new Object[capacity];
        this.value = new int[capacity];
    }

    public Object2IntArrayMap(Object2IntMap<K> m) {
        this(m.size());
        int i = 0;
        for (Object2IntMap.Entry<K> e : m.object2IntEntrySet()) {
            key[i] = e.getKey();
            value[i] = e.getIntValue();
            i++;
        }
        size = i;
    }

    public Object2IntArrayMap(Map<? extends K, ? extends Integer> m) {
        this(m.size());
        int i = 0;
        for (Map.Entry<? extends K, ? extends Integer> e : m.entrySet()) {
            key[i] = e.getKey();
            value[i] = e.getValue();
            i++;
        }
        size = i;
    }

    public Object2IntArrayMap(Object[] key, int[] value, int size) {
        this.key = key;
        this.value = value;
        this.size = size;
        if (key.length != value.length) throw new IllegalArgumentException("Keys and values have different lengths (" + key.length + ", " + value.length + ")");
        if (size > key.length) throw new IllegalArgumentException("The provided size (" + size + ") is larger than or equal to the backing-arrays size (" + key.length + ")");
    }

    /** The view of its entries, made once: new entries, or one reused by fastIterator and fastForEach. */
    @Override
    public Object2IntMap.FastEntrySet<K> object2IntEntrySet() {
        if (entries == null) entries = new EntrySet();
        return entries;
    }

    private int findKey(Object k) {
        for (int i = size; i-- != 0;) if (java.util.Objects.equals(key[i], k)) return i;
        return -1;
    }

    @Override
    public int getInt(Object k) {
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
    public boolean containsValue(int v) {
        for (int i = size; i-- != 0;) if (value[i] == v) return true;
        return false;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public int put(K k, int v) {
        int oldKey = findKey(k);
        if (oldKey != -1) {
            int oldValue = value[oldKey];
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
    public int removeInt(Object k) {
        int oldPos = findKey(k);
        if (oldPos == -1) return defRetValue;
        int oldValue = value[oldPos];
        removeAt(oldPos);
        return oldValue;
    }

    /** The view of its keys, made once. */
    @Override
    public ObjectSet<K> keySet() {
        if (keys == null) keys = new KeySet();
        return keys;
    }

    /** The view of its values, made once. */
    @Override
    public IntCollection values() {
        if (values == null) values = new ValuesCollection();
        return values;
    }

    /** A copy with arrays of its own, as long as its, and views of its own; a subclass's refuses. */
    @Override
    public Object2IntArrayMap<K> clone() {
        if (getClass() != Object2IntArrayMap.class) throw new UnsupportedOperationException("cloning a subclass of fastutil's Object2IntArrayMap isn't modelled (horizon-port-neoforge)");
        Object2IntArrayMap<K> c = new Object2IntArrayMap<>(key.clone(), value.clone(), size);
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
    private AbstractObject2IntMap.BasicEntry<K> entry(int i) {
        return new AbstractObject2IntMap.BasicEntry<>((K) key[i], value[i]);
    }

    private final class EntrySet extends AbstractObjectSet<Object2IntMap.Entry<K>> implements Object2IntMap.FastEntrySet<K> {
        /** Goes through its entries, each new, or one reused (`fast`). */
        private ObjectIterator<Object2IntMap.Entry<K>> from(boolean fast) {
            return new ObjectIterator<Object2IntMap.Entry<K>>() {
                int curr = -1, next = 0;
                final AbstractObject2IntMap.BasicEntry<K> entry = fast ? new AbstractObject2IntMap.BasicEntry<>() : null;

                private Object2IntMap.Entry<K> at(int i) {
                    if (!fast) return entry(i);
                    AbstractObject2IntMap.BasicEntry<K> e = entry(i);
                    entry.key = e.key;
                    entry.value = e.value;
                    return entry;
                }

                @Override
                public boolean hasNext() {
                    return next < size;
                }

                @Override
                public Object2IntMap.Entry<K> next() {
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
                public void forEachRemaining(Consumer<? super Object2IntMap.Entry<K>> action) {
                    int max = size;
                    while (next < max) action.accept(at(curr = next++));
                }
            };
        }

        @Override
        public ObjectIterator<Object2IntMap.Entry<K>> iterator() {
            return from(false);
        }

        @Override
        public ObjectIterator<Object2IntMap.Entry<K>> fastIterator() {
            return from(true);
        }

        @Override
        public void forEach(Consumer<? super Object2IntMap.Entry<K>> action) {
            for (int i = 0, max = size; i < max; ++i) action.accept(entry(i));
        }

        @Override
        public void fastForEach(Consumer<? super Object2IntMap.Entry<K>> action) {
            from(true).forEachRemaining(action);
        }

        @Override
        public int size() {
            return size;
        }

        /** Where an entry's key is, when it holds that value; -1. */
        private int find(Object o) {
            if (!(o instanceof Map.Entry<?, ?> e) || !(e.getValue() instanceof Integer v)) return -1;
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

    private final class KeySet extends AbstractObjectSet<K> {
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
            Object2IntArrayMap.this.clear();
        }
    }

    private final class ValuesCollection extends AbstractIntCollection {
        @Override
        public boolean contains(int v) {
            return containsValue(v);
        }

        @Override
        public IntIterator iterator() {
            return new IntIterator() {
                int pos = 0;

                @Override
                public boolean hasNext() {
                    return pos < size;
                }

                @Override
                public int nextInt() {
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
            Object2IntArrayMap.this.clear();
        }
    }
}
