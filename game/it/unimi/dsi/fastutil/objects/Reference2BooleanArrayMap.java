package it.unimi.dsi.fastutil.objects;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.Consumer;

/**
 * The stand-in for fastutil's Reference2BooleanArrayMap: Object2ObjectArrayMap's (see there) of objects, told apart by identity, to booleans: its keys and values in two arrays, in
 * the order they were put, a key found from the last one back, the arrays doubling when full, a removal moving the following ones down,
 * its views made once; its values as a collection refuse. Observed against fastutil (FastutilMoreProbe). Their spliterators are Java's defaults.
 */
public class Reference2BooleanArrayMap<K> extends AbstractReference2BooleanMap<K> implements java.io.Serializable, Cloneable {
    protected transient Object[] key;
    protected transient boolean[] value;
    protected int size;
    protected transient Reference2BooleanMap.FastEntrySet<K> entries;
    protected transient ReferenceSet<K> keys;

    public Reference2BooleanArrayMap(Object[] key, boolean[] value) {
        this.key = key;
        this.value = value;
        size = key.length;
        if (key.length != value.length) throw new IllegalArgumentException("Keys and values have different lengths (" + key.length + ", " + value.length + ")");
    }

    public Reference2BooleanArrayMap() {
        this.key = new Object[0];
        this.value = new boolean[0];
    }

    public Reference2BooleanArrayMap(int capacity) {
        this.key = new Object[capacity];
        this.value = new boolean[capacity];
    }

    public Reference2BooleanArrayMap(Reference2BooleanMap<K> m) {
        this(m.size());
        int i = 0;
        for (Reference2BooleanMap.Entry<K> e : m.reference2BooleanEntrySet()) {
            key[i] = e.getKey();
            value[i] = e.getBooleanValue();
            i++;
        }
        size = i;
    }

    public Reference2BooleanArrayMap(Map<? extends K, ? extends Boolean> m) {
        this(m.size());
        int i = 0;
        for (Map.Entry<? extends K, ? extends Boolean> e : m.entrySet()) {
            key[i] = e.getKey();
            value[i] = e.getValue();
            i++;
        }
        size = i;
    }

    public Reference2BooleanArrayMap(Object[] key, boolean[] value, int size) {
        this.key = key;
        this.value = value;
        this.size = size;
        if (key.length != value.length) throw new IllegalArgumentException("Keys and values have different lengths (" + key.length + ", " + value.length + ")");
        if (size > key.length) throw new IllegalArgumentException("The provided size (" + size + ") is larger than or equal to the backing-arrays size (" + key.length + ")");
    }

    /** The view of its entries, made once: new entries, or one reused by fastIterator and fastForEach. */
    @Override
    public Reference2BooleanMap.FastEntrySet<K> reference2BooleanEntrySet() {
        if (entries == null) entries = new EntrySet();
        return entries;
    }

    private int findKey(Object k) {
        for (int i = size; i-- != 0;) if (key[i] == k) return i;
        return -1;
    }

    @Override
    public boolean getBoolean(Object k) {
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
    public boolean containsValue(boolean v) {
        for (int i = size; i-- != 0;) if (value[i] == v) return true;
        return false;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean put(K k, boolean v) {
        int oldKey = findKey(k);
        if (oldKey != -1) {
            boolean oldValue = value[oldKey];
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
    public boolean removeBoolean(Object k) {
        int oldPos = findKey(k);
        if (oldPos == -1) return defRetValue;
        boolean oldValue = value[oldPos];
        removeAt(oldPos);
        return oldValue;
    }

    /** The view of its keys, made once. */
    @Override
    public ReferenceSet<K> keySet() {
        if (keys == null) keys = new KeySet();
        return keys;
    }

    /** A copy with arrays of its own, as long as its, and views of its own; a subclass's refuses. */
    @Override
    public Reference2BooleanArrayMap<K> clone() {
        if (getClass() != Reference2BooleanArrayMap.class) throw new UnsupportedOperationException("cloning a subclass of fastutil's Reference2BooleanArrayMap isn't modelled (horizon-port-neoforge)");
        Reference2BooleanArrayMap<K> c = new Reference2BooleanArrayMap<>(key.clone(), value.clone(), size);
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
    private AbstractReference2BooleanMap.BasicEntry<K> entry(int i) {
        return new AbstractReference2BooleanMap.BasicEntry<>((K) key[i], value[i]);
    }

    private final class EntrySet extends AbstractObjectSet<Reference2BooleanMap.Entry<K>> implements Reference2BooleanMap.FastEntrySet<K> {
        /** Goes through its entries, each new, or one reused (`fast`). */
        private ObjectIterator<Reference2BooleanMap.Entry<K>> from(boolean fast) {
            return new ObjectIterator<Reference2BooleanMap.Entry<K>>() {
                int curr = -1, next = 0;
                final AbstractReference2BooleanMap.BasicEntry<K> entry = fast ? new AbstractReference2BooleanMap.BasicEntry<>() : null;

                private Reference2BooleanMap.Entry<K> at(int i) {
                    if (!fast) return entry(i);
                    AbstractReference2BooleanMap.BasicEntry<K> e = entry(i);
                    entry.key = e.key;
                    entry.value = e.value;
                    return entry;
                }

                @Override
                public boolean hasNext() {
                    return next < size;
                }

                @Override
                public Reference2BooleanMap.Entry<K> next() {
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
                public void forEachRemaining(Consumer<? super Reference2BooleanMap.Entry<K>> action) {
                    int max = size;
                    while (next < max) action.accept(at(curr = next++));
                }
            };
        }

        @Override
        public ObjectIterator<Reference2BooleanMap.Entry<K>> iterator() {
            return from(false);
        }

        @Override
        public ObjectIterator<Reference2BooleanMap.Entry<K>> fastIterator() {
            return from(true);
        }

        @Override
        public void forEach(Consumer<? super Reference2BooleanMap.Entry<K>> action) {
            for (int i = 0, max = size; i < max; ++i) action.accept(entry(i));
        }

        @Override
        public void fastForEach(Consumer<? super Reference2BooleanMap.Entry<K>> action) {
            from(true).forEachRemaining(action);
        }

        @Override
        public int size() {
            return size;
        }

        /** Where an entry's key is, when it holds that value; -1. */
        private int find(Object o) {
            if (!(o instanceof Map.Entry<?, ?> e) || !(e.getValue() instanceof Boolean v)) return -1;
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
            Reference2BooleanArrayMap.this.clear();
        }
    }
}
