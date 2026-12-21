package it.unimi.dsi.fastutil.ints;

import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.HashCommon;
import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import it.unimi.dsi.fastutil.objects.AbstractObjectCollection;
import it.unimi.dsi.fastutil.objects.AbstractObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectCollection;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectSet;

/**
 * The stand-in for fastutil's Int2ObjectOpenHashMap: the open hash table of IntOpenHashSet with a value beside
 * each key (the 0 key's last, as null is the object map's), gone through in the same order; Long2ObjectOpenHashMap's
 * with int keys, hashed by HashCommon.mix(int). Observed against fastutil's own (`standins`).
 */
public class Int2ObjectOpenHashMap<V> extends AbstractInt2ObjectMap<V> implements java.io.Serializable, Cloneable, Hash {
    protected transient int[] key;
    protected transient V[] value;
    protected transient int mask;
    protected transient boolean containsNullKey;
    protected transient int n;
    protected transient int maxFill;
    /** Final in fastutil's: not here, so that a clone keeps it, as Object.clone keeps fastutil's. */
    protected transient int minN;
    protected int size;
    protected final float f;
    protected transient FastEntrySet<V> entries;
    protected transient IntSet keys;
    protected transient ObjectCollection<V> values;

    @SuppressWarnings("unchecked")
    public Int2ObjectOpenHashMap(int expected, float f) {
        if (f <= 0 || f >= 1) throw new IllegalArgumentException("Load factor must be greater than 0 and smaller than 1");
        if (expected < 0) throw new IllegalArgumentException("The expected number of elements must be nonnegative");
        this.f = f;
        minN = n = HashCommon.arraySize(expected, f);
        mask = n - 1;
        maxFill = HashCommon.maxFill(n, f);
        key = new int[n + 1];
        value = (V[]) new Object[n + 1];
    }

    public Int2ObjectOpenHashMap(int expected) {
        this(expected, DEFAULT_LOAD_FACTOR);
    }

    public Int2ObjectOpenHashMap() {
        this(DEFAULT_INITIAL_SIZE, DEFAULT_LOAD_FACTOR);
    }

    public Int2ObjectOpenHashMap(Map<? extends Integer, ? extends V> m, float f) {
        this(m.size(), f);
        putAll(m);
    }

    public Int2ObjectOpenHashMap(Map<? extends Integer, ? extends V> m) {
        this(m, DEFAULT_LOAD_FACTOR);
    }

    public Int2ObjectOpenHashMap(Int2ObjectMap<V> m, float f) {
        this(m.size(), f);
        putAll(m);
    }

    public Int2ObjectOpenHashMap(Int2ObjectMap<V> m) {
        this(m, DEFAULT_LOAD_FACTOR);
    }

    public Int2ObjectOpenHashMap(int[] k, V[] v, float f) {
        this(k.length, f);
        if (k.length != v.length) throw new IllegalArgumentException("The key array and the value array have different lengths (" + k.length + " and " + v.length + ")");
        for (int i = 0; i < k.length; i++) put(k[i], v[i]);
    }

    public Int2ObjectOpenHashMap(int[] k, V[] v) {
        this(k, v, DEFAULT_LOAD_FACTOR);
    }

    private int realSize() {
        return containsNullKey ? size - 1 : size;
    }

    public void ensureCapacity(int capacity) {
        int needed = HashCommon.arraySize(capacity, f);
        if (needed > n) rehash(needed);
    }

    private void tryCapacity(long capacity) {
        int needed = (int) Math.min(1 << 30, Math.max(2, HashCommon.nextPowerOfTwo((long) Math.ceil(capacity / f))));
        if (needed > n) rehash(needed);
    }

    private V removeEntry(int pos) {
        V oldValue = value[pos];
        value[pos] = null;
        size--;
        shiftKeys(pos);
        if (n > minN && size < maxFill / 4 && n > DEFAULT_INITIAL_SIZE) rehash(n / 2);
        return oldValue;
    }

    private V removeNullEntry() {
        containsNullKey = false;
        key[n] = 0;
        V oldValue = value[n];
        value[n] = null;
        size--;
        if (n > minN && size < maxFill / 4 && n > DEFAULT_INITIAL_SIZE) rehash(n / 2);
        return oldValue;
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends V> m) {
        if (f <= .5) ensureCapacity(m.size());
        else tryCapacity(size() + m.size());
        super.putAll(m);
    }

    /** The key's slot, else -(the free slot it would go in) - 1. */
    private int find(int k) {
        if (k == 0) return containsNullKey ? n : -(n + 1);
        int curr;
        int pos;
        if ((curr = key[pos = HashCommon.mix(k) & mask]) == 0) return -(pos + 1);
        if (k == curr) return pos;
        while (true) {
            if ((curr = key[pos = (pos + 1) & mask]) == 0) return -(pos + 1);
            if (k == curr) return pos;
        }
    }

    private void insert(int pos, int k, V v) {
        if (pos == n) containsNullKey = true;
        key[pos] = k;
        value[pos] = v;
        if (size++ >= maxFill) rehash(HashCommon.arraySize(size + 1, f));
    }

    @Override
    public V put(int k, V v) {
        int pos = find(k);
        if (pos < 0) {
            insert(-pos - 1, k, v);
            return defRetValue;
        }
        V oldValue = value[pos];
        value[pos] = v;
        return oldValue;
    }

    protected final void shiftKeys(int pos) {
        int last, slot;
        int curr;
        for (;;) {
            pos = ((last = pos) + 1) & mask;
            for (;;) {
                if ((curr = key[pos]) == 0) {
                    key[last] = 0;
                    value[last] = null;
                    return;
                }
                slot = HashCommon.mix(curr) & mask;
                if (last <= pos ? last >= slot || slot > pos : last >= slot && slot > pos) break;
                pos = (pos + 1) & mask;
            }
            key[last] = curr;
            value[last] = value[pos];
        }
    }

    @Override
    public V remove(int k) {
        if (k == 0) return containsNullKey ? removeNullEntry() : defRetValue;
        int pos = find(k);
        return pos < 0 ? defRetValue : removeEntry(pos);
    }

    @Override
    public V get(int k) {
        int pos = find(k);
        return pos < 0 ? defRetValue : value[pos];
    }

    @Override
    public boolean containsKey(int k) {
        return find(k) >= 0;
    }

    @Override
    public boolean containsValue(Object v) {
        if (containsNullKey && Objects.equals(value[n], v)) return true;
        for (int i = n; i-- != 0;) if (key[i] != 0 && Objects.equals(value[i], v)) return true;
        return false;
    }

    @Override
    public V getOrDefault(int k, V defaultValue) {
        int pos = find(k);
        return pos < 0 ? defaultValue : value[pos];
    }

    @Override
    public V putIfAbsent(int k, V v) {
        int pos = find(k);
        if (pos >= 0) return value[pos];
        insert(-pos - 1, k, v);
        return defRetValue;
    }

    @Override
    public boolean remove(int k, Object v) {
        int pos = find(k);
        if (pos < 0 || !Objects.equals(v, value[pos])) return false;
        if (k == 0) removeNullEntry();
        else removeEntry(pos);
        return true;
    }

    @Override
    public boolean replace(int k, V oldValue, V v) {
        int pos = find(k);
        if (pos < 0 || !Objects.equals(oldValue, value[pos])) return false;
        value[pos] = v;
        return true;
    }

    @Override
    public V replace(int k, V v) {
        int pos = find(k);
        if (pos < 0) return defRetValue;
        V oldValue = value[pos];
        value[pos] = v;
        return oldValue;
    }

    @Override
    public V computeIfAbsent(int k, java.util.function.IntFunction<? extends V> mapping) {
        Objects.requireNonNull(mapping);
        int pos = find(k);
        if (pos >= 0) return value[pos];
        V newValue = mapping.apply(k);
        insert(-pos - 1, k, newValue);
        return newValue;
    }

    @Override
    public V computeIfAbsent(int k, Int2ObjectFunction<? extends V> mapping) {
        Objects.requireNonNull(mapping);
        int pos = find(k);
        if (pos >= 0) return value[pos];
        if (!mapping.containsKey(k)) return defRetValue;
        V newValue = mapping.get(k);
        insert(-pos - 1, k, newValue);
        return newValue;
    }

    @Override
    public V computeIfPresent(int k, BiFunction<? super Integer, ? super V, ? extends V> remapping) {
        Objects.requireNonNull(remapping);
        int pos = find(k);
        if (pos < 0) return defRetValue;
        if (value[pos] == null) return defRetValue;
        V newValue = remapping.apply(k, value[pos]);
        if (newValue == null) {
            if (k == 0) removeNullEntry();
            else removeEntry(pos);
            return defRetValue;
        }
        return value[pos] = newValue;
    }

    @Override
    public V compute(int k, BiFunction<? super Integer, ? super V, ? extends V> remapping) {
        Objects.requireNonNull(remapping);
        int pos = find(k);
        V newValue = remapping.apply(k, pos >= 0 ? value[pos] : null);
        if (newValue == null) {
            if (pos >= 0) {
                if (k == 0) removeNullEntry();
                else removeEntry(pos);
            }
            return defRetValue;
        }
        if (pos < 0) {
            insert(-pos - 1, k, newValue);
            return newValue;
        }
        return value[pos] = newValue;
    }

    @Override
    public V merge(int k, V v, BiFunction<? super V, ? super V, ? extends V> remapping) {
        Objects.requireNonNull(remapping);
        Objects.requireNonNull(v);
        int pos = find(k);
        if (pos < 0 || value[pos] == null) {
            if (pos < 0) insert(-pos - 1, k, v);
            else value[pos] = v;
            return v;
        }
        V newValue = remapping.apply(value[pos], v);
        if (newValue == null) {
            if (k == 0) removeNullEntry();
            else removeEntry(pos);
            return defRetValue;
        }
        return value[pos] = newValue;
    }

    @Override
    public void clear() {
        if (size == 0) return;
        size = 0;
        containsNullKey = false;
        Arrays.fill(key, 0);
        Arrays.fill(value, null);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    /** An entry: the map's slot it reads and writes. */
    final class MapEntry implements Int2ObjectMap.Entry<V>, Map.Entry<Integer, V>, IntObjectPair<V> {
        int index;

        MapEntry(int index) {
            this.index = index;
        }

        MapEntry() {}

        @Override
        public int getIntKey() {
            return key[index];
        }

        @Override
        public int leftInt() {
            return key[index];
        }

        @Override
        public V getValue() {
            return value[index];
        }

        @Override
        public V right() {
            return value[index];
        }

        @Override
        public IntObjectPair<V> right(V v) {
            value[index] = v;
            return this;
        }

        @Override
        public V setValue(V v) {
            V oldValue = value[index];
            value[index] = v;
            return oldValue;
        }

        @Override
        public Integer getKey() {
            return key[index];
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Map.Entry<?, ?> e && e.getKey() instanceof Integer l && key[index] == l.intValue() && Objects.equals(value[index], e.getValue());
        }

        @Override
        public int hashCode() {
            return key[index] ^ (value[index] == null ? 0 : value[index].hashCode());
        }

        @Override
        public String toString() {
            return key[index] + "=>" + value[index];
        }
    }

    /** The slots from the last to the first, the null key's first; a removal behind it is gone through as fastutil's. */
    private abstract class MapIterator {
        int pos = n;
        int last = -1;
        int c = size;
        boolean mustReturnNullKey = Int2ObjectOpenHashMap.this.containsNullKey;
        IntArrayList wrapped;

        public boolean hasNext() {
            return c != 0;
        }

        int nextEntry() {
            if (!hasNext()) throw new NoSuchElementException();
            c--;
            if (mustReturnNullKey) {
                mustReturnNullKey = false;
                return last = n;
            }
            for (;;) {
                if (--pos < 0) {
                    last = Integer.MIN_VALUE;
                    int k = wrapped.getInt(-pos - 1);
                    int p = HashCommon.mix(k) & mask;
                    while (k != key[p]) p = (p + 1) & mask;
                    return p;
                }
                if (key[pos] != 0) return last = pos;
            }
        }

        private void shiftKeys(int pos) {
            int last, slot;
            int curr;
            for (;;) {
                pos = ((last = pos) + 1) & mask;
                for (;;) {
                    if ((curr = key[pos]) == 0) {
                        key[last] = 0;
                        value[last] = null;
                        return;
                    }
                    slot = HashCommon.mix(curr) & mask;
                    if (last <= pos ? last >= slot || slot > pos : last >= slot && slot > pos) break;
                    pos = (pos + 1) & mask;
                }
                if (pos < last) {
                    if (wrapped == null) wrapped = new IntArrayList();
                    wrapped.add(key[pos]);
                }
                key[last] = curr;
                value[last] = value[pos];
            }
        }

        public void remove() {
            if (last == -1) throw new IllegalStateException();
            if (last == n) {
                containsNullKey = false;
                key[n] = 0;
                value[n] = null;
            } else if (pos >= 0) {
                shiftKeys(last);
            } else {
                Int2ObjectOpenHashMap.this.remove(wrapped.getInt(-pos - 1));
                last = -1;
                return;
            }
            size--;
            last = -1;
        }

        public int skip(int skip) {
            int i = skip;
            while (i-- != 0 && hasNext()) nextEntry();
            return skip - i - 1;
        }
    }

    private final class EntryIterator extends MapIterator implements ObjectIterator<Entry<V>> {
        private MapEntry entry;

        @Override
        public MapEntry next() {
            return entry = new MapEntry(nextEntry());
        }

        @Override
        public void remove() {
            super.remove();
            entry.index = -1;
        }

        @Override
        public void forEachRemaining(Consumer<? super Entry<V>> action) {
            while (hasNext()) action.accept(next());
        }
    }

    private final class FastEntryIterator extends MapIterator implements ObjectIterator<Entry<V>> {
        private final MapEntry entry = new MapEntry();

        @Override
        public MapEntry next() {
            entry.index = nextEntry();
            return entry;
        }

        @Override
        public void forEachRemaining(Consumer<? super Entry<V>> action) {
            while (hasNext()) action.accept(next());
        }
    }

    private final class KeyIterator extends MapIterator implements IntIterator {
        @Override
        public int nextInt() {
            return key[nextEntry()];
        }
    }

    private final class ValueIterator extends MapIterator implements ObjectIterator<V> {
        @Override
        public V next() {
            return value[nextEntry()];
        }

        @Override
        public void forEachRemaining(Consumer<? super V> action) {
            while (hasNext()) action.accept(next());
        }
    }

    private final class MapEntrySet extends AbstractObjectSet<Entry<V>> implements FastEntrySet<V> {
        @Override
        public ObjectIterator<Entry<V>> iterator() {
            return new EntryIterator();
        }

        @Override
        public ObjectIterator<Entry<V>> fastIterator() {
            return new FastEntryIterator();
        }

        @Override
        public boolean contains(Object o) {
            if (!(o instanceof Map.Entry<?, ?> e) || !(e.getKey() instanceof Integer l)) return false;
            int pos = find(l.intValue());
            return pos >= 0 && Objects.equals(value[pos], e.getValue());
        }

        @Override
        public boolean remove(Object o) {
            if (!(o instanceof Map.Entry<?, ?> e) || !(e.getKey() instanceof Integer l)) return false;
            int pos = find(l.intValue());
            if (pos < 0 || !Objects.equals(value[pos], e.getValue())) return false;
            if (l.intValue() == 0) removeNullEntry();
            else removeEntry(pos);
            return true;
        }

        @Override
        public int size() {
            return size;
        }

        @Override
        public void clear() {
            Int2ObjectOpenHashMap.this.clear();
        }

        @Override
        public void forEach(Consumer<? super Entry<V>> consumer) {
            if (containsNullKey) consumer.accept(new MapEntry(n));
            for (int pos = n; pos-- != 0;) if (key[pos] != 0) consumer.accept(new MapEntry(pos));
        }

        @Override
        public void fastForEach(Consumer<? super Entry<V>> consumer) {
            MapEntry entry = new MapEntry();
            if (containsNullKey) {
                entry.index = n;
                consumer.accept(entry);
            }
            for (int pos = n; pos-- != 0;) {
                if (key[pos] != 0) {
                    entry.index = pos;
                    consumer.accept(entry);
                }
            }
        }
    }

    @Override
    public FastEntrySet<V> int2ObjectEntrySet() {
        if (entries == null) entries = new MapEntrySet();
        return entries;
    }

    private final class KeySet extends AbstractIntSet {
        @Override
        public IntIterator iterator() {
            return new KeyIterator();
        }

        @Override
        public void forEach(java.util.function.IntConsumer consumer) {
            if (containsNullKey) consumer.accept(key[n]);
            for (int pos = n; pos-- != 0;) if (key[pos] != 0) consumer.accept(key[pos]);
        }

        @Override
        public int size() {
            return size;
        }

        @Override
        public boolean contains(int k) {
            return containsKey(k);
        }

        @Override
        public boolean remove(int k) {
            int oldSize = size;
            Int2ObjectOpenHashMap.this.remove(k);
            return size != oldSize;
        }

        @Override
        public void clear() {
            Int2ObjectOpenHashMap.this.clear();
        }
    }

    @Override
    public IntSet keySet() {
        if (keys == null) keys = new KeySet();
        return keys;
    }

    @Override
    public ObjectCollection<V> values() {
        if (values == null) values = new AbstractObjectCollection<V>() {
            @Override
            public ObjectIterator<V> iterator() {
                return new ValueIterator();
            }

            @Override
            public void forEach(Consumer<? super V> consumer) {
                if (containsNullKey) consumer.accept(value[n]);
                for (int pos = n; pos-- != 0;) if (key[pos] != 0) consumer.accept(value[pos]);
            }

            @Override
            public int size() {
                return size;
            }

            @Override
            public boolean contains(Object v) {
                return containsValue(v);
            }

            @Override
            public void clear() {
                Int2ObjectOpenHashMap.this.clear();
            }
        };
        return values;
    }

    public boolean trim() {
        return trim(size);
    }

    public boolean trim(int wanted) {
        int l = HashCommon.nextPowerOfTwo((int) Math.ceil(wanted / f));
        if (l >= n || size > HashCommon.maxFill(l, f)) return true;
        rehash(l);
        return true;
    }

    @SuppressWarnings("unchecked")
    protected void rehash(int newN) {
        int[] key = this.key;
        V[] value = this.value;
        int mask = newN - 1;
        int[] newKey = new int[newN + 1];
        V[] newValue = (V[]) new Object[newN + 1];
        int i = n, pos;
        for (int j = realSize(); j-- != 0;) {
            while (key[--i] == 0) {
            }
            if (newKey[pos = HashCommon.mix(key[i]) & mask] != 0) while (newKey[pos = (pos + 1) & mask] != 0) {
            }
            newKey[pos] = key[i];
            newValue[pos] = value[i];
        }
        newValue[newN] = value[n];
        n = newN;
        this.mask = mask;
        maxFill = HashCommon.maxFill(n, f);
        this.key = newKey;
        this.value = newValue;
    }

    @Override
    public Int2ObjectOpenHashMap<V> clone() {
        Int2ObjectOpenHashMap<V> c = new Int2ObjectOpenHashMap<>(0, f);
        c.minN = minN;
        c.key = key.clone();
        c.value = value.clone();
        c.mask = mask;
        c.n = n;
        c.maxFill = maxFill;
        c.size = size;
        c.containsNullKey = containsNullKey;
        c.defRetValue = defRetValue;
        return c;
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (int j = realSize(), i = 0, t = 0; j-- != 0;) {
            while (key[i] == 0) i++;
            t = key[i];
            if (this != value[i]) t ^= value[i] == null ? 0 : value[i].hashCode();
            h += t;
            i++;
        }
        if (containsNullKey) h += value[n] == null ? 0 : value[n].hashCode();
        return h;
    }
}
