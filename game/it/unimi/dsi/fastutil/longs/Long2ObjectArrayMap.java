package it.unimi.dsi.fastutil.longs;

import it.unimi.dsi.fastutil.objects.AbstractObjectCollection;
import it.unimi.dsi.fastutil.objects.AbstractObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectArrays;
import it.unimi.dsi.fastutil.objects.ObjectCollection;
import it.unimi.dsi.fastutil.objects.ObjectIterator;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * The stand-in for fastutil's Long2ObjectArrayMap: Object2ObjectArrayMap's two arrays with longs for keys, in the order
 * they were put, a key found from the last one back; the arrays doubling when full; a removal, from the map or through a
 * view or an iterator, moving the following ones down. Its views are made once. Observed against fastutil
 * (`standins`). Their spliterators are Java's defaults (characteristics aren't fastutil's).
 */
public class Long2ObjectArrayMap<V> extends AbstractLong2ObjectMap<V> implements java.io.Serializable, Cloneable {
    protected transient long[] key;
    protected transient Object[] value;
    protected int size;
    protected transient Long2ObjectMap.FastEntrySet<V> entries;
    protected transient LongSet keys;
    protected transient ObjectCollection<V> values;

    public Long2ObjectArrayMap(long[] key, Object[] value) {
        this.key = key;
        this.value = value;
        size = key.length;
        if (key.length != value.length) throw new IllegalArgumentException("Keys and values have different lengths (" + key.length + ", " + value.length + ")");
    }

    public Long2ObjectArrayMap() {
        this.key = LongArrays.EMPTY_ARRAY;
        this.value = ObjectArrays.EMPTY_ARRAY;
    }

    public Long2ObjectArrayMap(int capacity) {
        this.key = new long[capacity];
        this.value = new Object[capacity];
    }

    public Long2ObjectArrayMap(Long2ObjectMap<V> m) {
        this(m.size());
        int i = 0;
        for (Long2ObjectMap.Entry<V> e : m.long2ObjectEntrySet()) {
            key[i] = e.getLongKey();
            value[i] = e.getValue();
            i++;
        }
        size = i;
    }

    public Long2ObjectArrayMap(Map<? extends Long, ? extends V> m) {
        this(m.size());
        int i = 0;
        for (Map.Entry<? extends Long, ? extends V> e : m.entrySet()) {
            key[i] = e.getKey();
            value[i] = e.getValue();
            i++;
        }
        size = i;
    }

    public Long2ObjectArrayMap(long[] key, Object[] value, int size) {
        this.key = key;
        this.value = value;
        this.size = size;
        if (key.length != value.length) throw new IllegalArgumentException("Keys and values have different lengths (" + key.length + ", " + value.length + ")");
        if (size > key.length) throw new IllegalArgumentException("The provided size (" + size + ") is larger than or equal to the backing-arrays size (" + key.length + ")");
    }

    /** The view of its entries, made once: new entries, or one reused by fastIterator and fastForEach. */
    @Override
    public Long2ObjectMap.FastEntrySet<V> long2ObjectEntrySet() {
        if (entries == null) entries = new EntrySet();
        return entries;
    }

    private int findKey(long k) {
        long[] key = this.key;
        for (int i = size; i-- != 0;) if (key[i] == k) return i;
        return -1;
    }

    @Override
    @SuppressWarnings("unchecked")
    public V get(long k) {
        long[] key = this.key;
        for (int i = size; i-- != 0;) if (key[i] == k) return (V) value[i];
        return defRetValue;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = size; i-- != 0;) value[i] = null;
        size = 0;
    }

    @Override
    public boolean containsKey(long k) {
        return findKey(k) != -1;
    }

    @Override
    public boolean containsValue(Object v) {
        for (int i = size; i-- != 0;) if (Objects.equals(value[i], v)) return true;
        return false;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    @SuppressWarnings("unchecked")
    public V put(long k, V v) {
        int oldKey = findKey(k);
        if (oldKey != -1) {
            V oldValue = (V) value[oldKey];
            value[oldKey] = v;
            return oldValue;
        }
        if (size == key.length) {
            long[] newKey = new long[size == 0 ? 2 : size * 2];
            Object[] newValue = new Object[size == 0 ? 2 : size * 2];
            for (int i = size; i-- != 0;) {
                newKey[i] = key[i];
                newValue[i] = value[i];
            }
            key = newKey;
            value = newValue;
        }
        key[size] = k;
        value[size] = v;
        size++;
        return defRetValue;
    }

    @Override
    @SuppressWarnings("unchecked")
    public V remove(long k) {
        int oldPos = findKey(k);
        if (oldPos == -1) return defRetValue;
        V oldValue = (V) value[oldPos];
        int tail = size - oldPos - 1;
        System.arraycopy(key, oldPos + 1, key, oldPos, tail);
        System.arraycopy(value, oldPos + 1, value, oldPos, tail);
        size--;
        value[size] = null;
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
    public ObjectCollection<V> values() {
        if (values == null) values = new ValuesCollection();
        return values;
    }

    /** A copy with arrays of its own, as long as its, and views of its own; a subclass's refuses. */
    @Override
    @SuppressWarnings("unchecked")
    public Long2ObjectArrayMap<V> clone() {
        if (getClass() != Long2ObjectArrayMap.class) throw new UnsupportedOperationException("cloning a subclass of fastutil's Long2ObjectArrayMap isn't modelled (horizon-port-neoforge)");
        Long2ObjectArrayMap<V> c = new Long2ObjectArrayMap<>(key.clone(), value.clone(), size);
        c.defRetValue = defRetValue;
        return c;
    }

    /** Removes the element at i, moving the following ones down. */
    private void removeAt(int i) {
        int tail = size - i - 1;
        System.arraycopy(key, i + 1, key, i, tail);
        System.arraycopy(value, i + 1, value, i, tail);
        size--;
        value[size] = null;
    }

    private final class EntrySet extends AbstractObjectSet<Long2ObjectMap.Entry<V>> implements Long2ObjectMap.FastEntrySet<V> {
        @Override
        public ObjectIterator<Long2ObjectMap.Entry<V>> iterator() {
            return new ObjectIterator<Long2ObjectMap.Entry<V>>() {
                int curr = -1, next = 0;

                @Override
                public boolean hasNext() {
                    return next < size;
                }

                @Override
                @SuppressWarnings("unchecked")
                public Long2ObjectMap.Entry<V> next() {
                    if (!hasNext()) throw new NoSuchElementException();
                    return new AbstractLong2ObjectMap.BasicEntry<>(key[curr = next], (V) value[next++]);
                }

                @Override
                public void remove() {
                    if (curr == -1) throw new IllegalStateException();
                    curr = -1;
                    removeAt(--next);
                }

                @Override
                @SuppressWarnings("unchecked")
                public void forEachRemaining(Consumer<? super Long2ObjectMap.Entry<V>> action) {
                    int max = size;
                    while (next < max) action.accept(new AbstractLong2ObjectMap.BasicEntry<>(key[curr = next], (V) value[next++]));
                }
            };
        }

        @Override
        public ObjectIterator<Long2ObjectMap.Entry<V>> fastIterator() {
            return new ObjectIterator<Long2ObjectMap.Entry<V>>() {
                int next = 0, curr = -1;
                final AbstractLong2ObjectMap.BasicEntry<V> entry = new AbstractLong2ObjectMap.BasicEntry<>();

                @Override
                public boolean hasNext() {
                    return next < size;
                }

                @Override
                @SuppressWarnings("unchecked")
                public Long2ObjectMap.Entry<V> next() {
                    if (!hasNext()) throw new NoSuchElementException();
                    entry.key = key[curr = next];
                    entry.value = (V) value[next++];
                    return entry;
                }

                @Override
                public void remove() {
                    if (curr == -1) throw new IllegalStateException();
                    curr = -1;
                    removeAt(--next);
                }

                @Override
                @SuppressWarnings("unchecked")
                public void forEachRemaining(Consumer<? super Long2ObjectMap.Entry<V>> action) {
                    int max = size;
                    while (next < max) {
                        entry.key = key[curr = next];
                        entry.value = (V) value[next++];
                        action.accept(entry);
                    }
                }
            };
        }

        @Override
        @SuppressWarnings("unchecked")
        public void forEach(Consumer<? super Long2ObjectMap.Entry<V>> action) {
            for (int i = 0, max = size; i < max; ++i) action.accept(new AbstractLong2ObjectMap.BasicEntry<>(key[i], (V) value[i]));
        }

        @Override
        @SuppressWarnings("unchecked")
        public void fastForEach(Consumer<? super Long2ObjectMap.Entry<V>> action) {
            AbstractLong2ObjectMap.BasicEntry<V> entry = new AbstractLong2ObjectMap.BasicEntry<>();
            for (int i = 0, max = size; i < max; ++i) {
                entry.key = key[i];
                entry.value = (V) value[i];
                action.accept(entry);
            }
        }

        @Override
        public int size() {
            return size;
        }

        /** An entry of a long key it holds, with the value it holds there. */
        @Override
        public boolean contains(Object o) {
            if (!(o instanceof Map.Entry<?, ?> e)) return false;
            if (!(e.getKey() instanceof Long i)) return false;
            long k = i.longValue();
            return Long2ObjectArrayMap.this.containsKey(k) && Objects.equals(Long2ObjectArrayMap.this.get(k), e.getValue());
        }

        /** The entry of that key, when it holds that value. */
        @Override
        public boolean remove(Object o) {
            if (!(o instanceof Map.Entry<?, ?> e)) return false;
            if (!(e.getKey() instanceof Long i)) return false;
            int oldPos = findKey(i.longValue());
            if (oldPos == -1 || !Objects.equals(e.getValue(), value[oldPos])) return false;
            removeAt(oldPos);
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

                @Override
                public void forEachRemaining(java.util.function.LongConsumer action) {
                    int max = size;
                    while (pos < max) action.accept(key[pos++]);
                }
            };
        }

        @Override
        public void forEach(java.util.function.LongConsumer action) {
            for (int i = 0, max = size; i < max; ++i) action.accept(key[i]);
        }

        @Override
        public int size() {
            return size;
        }

        @Override
        public void clear() {
            Long2ObjectArrayMap.this.clear();
        }
    }

    private final class ValuesCollection extends AbstractObjectCollection<V> {
        @Override
        public boolean contains(Object v) {
            return containsValue(v);
        }

        @Override
        public ObjectIterator<V> iterator() {
            return new ObjectIterator<V>() {
                int pos = 0;

                @Override
                public boolean hasNext() {
                    return pos < size;
                }

                @Override
                @SuppressWarnings("unchecked")
                public V next() {
                    if (!hasNext()) throw new NoSuchElementException();
                    return (V) value[pos++];
                }

                @Override
                public void remove() {
                    if (pos == 0) throw new IllegalStateException();
                    removeAt(--pos);
                }

                @Override
                @SuppressWarnings("unchecked")
                public void forEachRemaining(Consumer<? super V> action) {
                    int max = size;
                    while (pos < max) action.accept((V) value[pos++]);
                }
            };
        }

        @Override
        @SuppressWarnings("unchecked")
        public void forEach(Consumer<? super V> action) {
            for (int i = 0, max = size; i < max; ++i) action.accept((V) value[i]);
        }

        @Override
        public int size() {
            return size;
        }

        @Override
        public void clear() {
            Long2ObjectArrayMap.this.clear();
        }
    }
}
