package it.unimi.dsi.fastutil.objects;

import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.HashCommon;
import it.unimi.dsi.fastutil.longs.AbstractLongCollection;
import it.unimi.dsi.fastutil.longs.LongCollection;
import it.unimi.dsi.fastutil.longs.LongIterator;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * The stand-in for fastutil's Object2LongOpenHashMap: the open hash table of Object2ObjectOpenHashMap with a long beside each key (the
 * null key's last), gone through in the same order, removals while iterating included. Read in fastutil's bytecode (Apache 2.0) and
 * observed against it (FastutilProbe, "o2l"). Mekanism counts a QIO's items in one. Not modelled: its spliterators.
 */
public class Object2LongOpenHashMap<K> extends AbstractObject2LongMap<K> implements java.io.Serializable, Cloneable, Hash {
    protected transient K[] key;
    protected transient long[] value;
    protected transient int mask;
    protected transient boolean containsNullKey;
    protected transient int n;
    protected transient int maxFill;
    protected final transient int minN;
    protected int size;
    protected final float f;
    protected transient FastEntrySet<K> entries;
    protected transient ObjectSet<K> keys;
    protected transient LongCollection values;

    @SuppressWarnings("unchecked")
    public Object2LongOpenHashMap(int expected, float f) {
        if (f <= 0 || f >= 1) throw new IllegalArgumentException("Load factor must be greater than 0 and smaller than 1");
        if (expected < 0) throw new IllegalArgumentException("The expected number of elements must be nonnegative");
        this.f = f;
        minN = n = HashCommon.arraySize(expected, f);
        mask = n - 1;
        maxFill = HashCommon.maxFill(n, f);
        key = (K[]) new Object[n + 1];
        value = new long[n + 1];
    }

    public Object2LongOpenHashMap(int expected) {
        this(expected, DEFAULT_LOAD_FACTOR);
    }

    public Object2LongOpenHashMap() {
        this(DEFAULT_INITIAL_SIZE, DEFAULT_LOAD_FACTOR);
    }

    public Object2LongOpenHashMap(java.util.Map<? extends K, ? extends Long> m, float f) {
        this(m.size(), f);
        putAll(m);
    }

    public Object2LongOpenHashMap(java.util.Map<? extends K, ? extends Long> m) {
        this(m, DEFAULT_LOAD_FACTOR);
    }

    public Object2LongOpenHashMap(Object2LongMap<K> m, float f) {
        this(m.size(), f);
        putAll(m);
    }

    public Object2LongOpenHashMap(Object2LongMap<K> m) {
        this(m, DEFAULT_LOAD_FACTOR);
    }

    public Object2LongOpenHashMap(K[] k, long[] v, float f) {
        this(k.length, f);
        if (k.length != v.length) throw new IllegalArgumentException("The key array and the value array have different lengths (" + k.length + " and " + v.length + ")");
        for (int i = 0; i < k.length; i++) put(k[i], v[i]);
    }

    public Object2LongOpenHashMap(K[] k, long[] v) {
        this(k, v, DEFAULT_LOAD_FACTOR);
    }

    public void ensureCapacity(int capacity) {
        int needed = HashCommon.arraySize(capacity, f);
        if (needed > n) rehash(needed);
    }

    private void tryCapacity(long capacity) {
        int needed = (int) Math.min(1 << 30, Math.max(2, HashCommon.nextPowerOfTwo((long) Math.ceil(capacity / f))));
        if (needed > n) rehash(needed);
    }

    private int realSize() {
        return containsNullKey ? size - 1 : size;
    }

    private long removeEntry(int pos) {
        long oldValue = value[pos];
        size--;
        shiftKeys(pos);
        if (n > minN && size < maxFill / 4 && n > DEFAULT_INITIAL_SIZE) rehash(n / 2);
        return oldValue;
    }

    private long removeNullEntry() {
        containsNullKey = false;
        key[n] = null;
        long oldValue = value[n];
        size--;
        if (n > minN && size < maxFill / 4 && n > DEFAULT_INITIAL_SIZE) rehash(n / 2);
        return oldValue;
    }

    /** The key's slot, else -(the free slot it would go in) - 1. */
    private int find(Object k) {
        if (k == null) return containsNullKey ? n : -(n + 1);
        K curr;
        int pos;
        if ((curr = key[pos = HashCommon.mix(k.hashCode()) & mask]) == null) return -(pos + 1);
        if (k.equals(curr)) return pos;
        while (true) {
            if ((curr = key[pos = (pos + 1) & mask]) == null) return -(pos + 1);
            if (k.equals(curr)) return pos;
        }
    }

    private void insert(int pos, K k, long v) {
        if (pos == n) containsNullKey = true;
        key[pos] = k;
        value[pos] = v;
        if (size++ >= maxFill) rehash(HashCommon.arraySize(size + 1, f));
    }

    @Override
    public long put(K k, long v) {
        int pos = find(k);
        if (pos < 0) {
            insert(-pos - 1, k, v);
            return defRetValue;
        }
        long oldValue = value[pos];
        value[pos] = v;
        return oldValue;
    }

    protected final void shiftKeys(int pos) {
        int last, slot;
        K curr;
        for (;;) {
            pos = ((last = pos) + 1) & mask;
            for (;;) {
                if ((curr = key[pos]) == null) {
                    key[last] = null;
                    return;
                }
                slot = HashCommon.mix(curr.hashCode()) & mask;
                if (last <= pos ? last >= slot || slot > pos : last >= slot && slot > pos) break;
                pos = (pos + 1) & mask;
            }
            key[last] = curr;
            value[last] = value[pos];
        }
    }

    @Override
    public long removeLong(Object k) {
        if (k == null) return containsNullKey ? removeNullEntry() : defRetValue;
        int pos = find(k);
        return pos < 0 ? defRetValue : removeEntry(pos);
    }

    @Override
    public long getLong(Object k) {
        int pos = find(k);
        return pos < 0 ? defRetValue : value[pos];
    }

    @Override
    public boolean containsKey(Object k) {
        return find(k) >= 0;
    }

    @Override
    public boolean containsValue(long v) {
        if (containsNullKey && value[n] == v) return true;
        for (int i = n; i-- != 0;) if (key[i] != null && value[i] == v) return true;
        return false;
    }

    @Override
    public long getOrDefault(Object k, long defaultValue) {
        int pos = find(k);
        return pos < 0 ? defaultValue : value[pos];
    }

    @Override
    public void putAll(java.util.Map<? extends K, ? extends Long> m) {
        if (f <= .5) ensureCapacity(m.size());
        else tryCapacity(size() + m.size());
        super.putAll(m);
    }

    /** Adds to the key's value, else to the default return value. */
    public long addTo(K k, long incr) {
        int pos = find(k);
        if (pos >= 0) {
            long oldValue = value[pos];
            value[pos] = oldValue + incr;
            return oldValue;
        }
        insert(-pos - 1, k, defRetValue + incr);
        return defRetValue;
    }

    public long putIfAbsent(K k, long v) {
        int pos = find(k);
        if (pos >= 0) return value[pos];
        insert(-pos - 1, k, v);
        return defRetValue;
    }

    public boolean remove(Object k, long v) {
        int pos = find(k);
        if (pos < 0 || v != value[pos]) return false;
        if (k == null) removeNullEntry();
        else removeEntry(pos);
        return true;
    }

    public boolean replace(K k, long oldValue, long v) {
        int pos = find(k);
        if (pos < 0 || oldValue != value[pos]) return false;
        value[pos] = v;
        return true;
    }

    public long replace(K k, long v) {
        int pos = find(k);
        if (pos < 0) return defRetValue;
        long oldValue = value[pos];
        value[pos] = v;
        return oldValue;
    }

    @Override
    public long computeIfAbsent(K k, java.util.function.ToLongFunction<? super K> mapping) {
        Objects.requireNonNull(mapping);
        int pos = find(k);
        if (pos >= 0) return value[pos];
        long newValue = mapping.applyAsLong(k);
        insert(-pos - 1, k, newValue);
        return newValue;
    }

    @Override
    public long computeIfAbsent(K k, Object2LongFunction<? super K> mapping) {
        Objects.requireNonNull(mapping);
        int pos = find(k);
        if (pos >= 0) return value[pos];
        if (!mapping.containsKey(k)) return defRetValue;
        long newValue = mapping.getLong(k);
        insert(-pos - 1, k, newValue);
        return newValue;
    }

    @Override
    public long computeLongIfPresent(K k, java.util.function.BiFunction<? super K, ? super Long, ? extends Long> remapping) {
        Objects.requireNonNull(remapping);
        int pos = find(k);
        if (pos < 0) return defRetValue;
        return result(k, pos, remapping.apply(k, Long.valueOf(value[pos])));
    }

    @Override
    public long computeLong(K k, java.util.function.BiFunction<? super K, ? super Long, ? extends Long> remapping) {
        Objects.requireNonNull(remapping);
        int pos = find(k);
        Long newValue = remapping.apply(k, pos >= 0 ? Long.valueOf(value[pos]) : null);
        if (pos >= 0) return result(k, pos, newValue);
        if (newValue == null) return defRetValue;
        insert(-pos - 1, k, newValue.longValue());
        return newValue.longValue();
    }

    @Override
    public long merge(K k, long v, java.util.function.BiFunction<? super Long, ? super Long, ? extends Long> remapping) {
        Objects.requireNonNull(remapping);
        int pos = find(k);
        if (pos < 0) {
            insert(-pos - 1, k, v);
            return v;
        }
        return result(k, pos, remapping.apply(Long.valueOf(value[pos]), Long.valueOf(v)));
    }

    /** What a computation gave for the key at that slot: its new value, or null, which takes it out. */
    private long result(K k, int pos, Long newValue) {
        if (newValue != null) return value[pos] = newValue.longValue();
        if (k == null) removeNullEntry();
        else removeEntry(pos);
        return defRetValue;
    }

    @Override
    public void clear() {
        if (size == 0) return;
        size = 0;
        containsNullKey = false;
        Arrays.fill(key, null);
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
    final class MapEntry implements Entry<K>, java.util.Map.Entry<K, Long>, ObjectLongPair<K> {
        int index;

        MapEntry(int index) {
            this.index = index;
        }

        MapEntry() {}

        @Override
        public K getKey() {
            return key[index];
        }

        @Override
        public long getLongValue() {
            return value[index];
        }

        @Override
        public K left() {
            return key[index];
        }

        @Override
        public long rightLong() {
            return value[index];
        }

        @Override
        public long setValue(long v) {
            long oldValue = value[index];
            value[index] = v;
            return oldValue;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof java.util.Map.Entry<?, ?> e && Objects.equals(key[index], e.getKey()) && value[index] == ((Long) e.getValue()).longValue();
        }

        @Override
        public int hashCode() {
            return (key[index] == null ? 0 : key[index].hashCode()) ^ HashCommon.long2int(value[index]);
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
        boolean mustReturnNullKey = Object2LongOpenHashMap.this.containsNullKey;
        java.util.ArrayList<K> wrapped;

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
                    K k = wrapped.get(-pos - 1);
                    int p = HashCommon.mix(k.hashCode()) & mask;
                    while (!k.equals(key[p])) p = (p + 1) & mask;
                    return p;
                }
                if (key[pos] != null) return last = pos;
            }
        }

        private void shiftKeys(int pos) {
            int last, slot;
            K curr;
            for (;;) {
                pos = ((last = pos) + 1) & mask;
                for (;;) {
                    if ((curr = key[pos]) == null) {
                        key[last] = null;
                        return;
                    }
                    slot = HashCommon.mix(curr.hashCode()) & mask;
                    if (last <= pos ? last >= slot || slot > pos : last >= slot && slot > pos) break;
                    pos = (pos + 1) & mask;
                }
                if (pos < last) {
                    if (wrapped == null) wrapped = new java.util.ArrayList<>(2);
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
                key[n] = null;
            } else if (pos >= 0) {
                shiftKeys(last);
            } else {
                Object2LongOpenHashMap.this.removeLong(wrapped.set(-pos - 1, null));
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

    private final class EntryIterator extends MapIterator implements ObjectIterator<Entry<K>> {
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
        public void forEachRemaining(Consumer<? super Entry<K>> action) {
            while (hasNext()) action.accept(next());
        }
    }

    private final class FastEntryIterator extends MapIterator implements ObjectIterator<Entry<K>> {
        private final MapEntry entry = new MapEntry();

        @Override
        public MapEntry next() {
            entry.index = nextEntry();
            return entry;
        }

        @Override
        public void forEachRemaining(Consumer<? super Entry<K>> action) {
            while (hasNext()) action.accept(next());
        }
    }

    private final class KeyIterator extends MapIterator implements ObjectIterator<K> {
        @Override
        public K next() {
            return key[nextEntry()];
        }

        @Override
        public void forEachRemaining(Consumer<? super K> action) {
            while (hasNext()) action.accept(next());
        }
    }

    /** The entries: another map's entry is looked for by its key, its value then compared. */
    private final class MapEntrySet extends AbstractObjectSet<Entry<K>> implements FastEntrySet<K> {
        @Override
        public ObjectIterator<Entry<K>> iterator() {
            return new EntryIterator();
        }

        @Override
        public ObjectIterator<Entry<K>> fastIterator() {
            return new FastEntryIterator();
        }

        @Override
        public boolean contains(Object o) {
            if (!(o instanceof java.util.Map.Entry<?, ?> e) || !(e.getValue() instanceof Long v)) return false;
            int pos = find(e.getKey());
            return pos >= 0 && value[pos] == v.longValue();
        }

        @Override
        public boolean remove(Object o) {
            if (!(o instanceof java.util.Map.Entry<?, ?> e) || !(e.getValue() instanceof Long v)) return false;
            return Object2LongOpenHashMap.this.remove(e.getKey(), v.longValue());
        }

        @Override
        public int size() {
            return size;
        }

        @Override
        public void clear() {
            Object2LongOpenHashMap.this.clear();
        }

        @Override
        public void forEach(Consumer<? super Entry<K>> consumer) {
            if (containsNullKey) consumer.accept(new MapEntry(n));
            for (int pos = n; pos-- != 0;) if (key[pos] != null) consumer.accept(new MapEntry(pos));
        }

        @Override
        public void fastForEach(Consumer<? super Entry<K>> consumer) {
            MapEntry entry = new MapEntry();
            if (containsNullKey) {
                entry.index = n;
                consumer.accept(entry);
            }
            for (int pos = n; pos-- != 0;) {
                if (key[pos] != null) {
                    entry.index = pos;
                    consumer.accept(entry);
                }
            }
        }
    }

    @Override
    public FastEntrySet<K> object2LongEntrySet() {
        if (entries == null) entries = new MapEntrySet();
        return entries;
    }

    private final class KeySet extends AbstractObjectSet<K> {
        @Override
        public ObjectIterator<K> iterator() {
            return new KeyIterator();
        }

        @Override
        public void forEach(Consumer<? super K> consumer) {
            if (containsNullKey) consumer.accept(key[n]);
            for (int pos = n; pos-- != 0;) if (key[pos] != null) consumer.accept(key[pos]);
        }

        @Override
        public int size() {
            return size;
        }

        @Override
        public boolean contains(Object k) {
            return containsKey(k);
        }

        @Override
        public boolean remove(Object k) {
            int oldSize = size;
            removeLong(k);
            return size != oldSize;
        }

        @Override
        public void clear() {
            Object2LongOpenHashMap.this.clear();
        }
    }

    @Override
    public ObjectSet<K> keySet() {
        if (keys == null) keys = new KeySet();
        return keys;
    }

    private final class ValueIterator extends MapIterator implements LongIterator {
        @Override
        public long nextLong() {
            return value[nextEntry()];
        }

        @Override
        public void forEachRemaining(java.util.function.LongConsumer action) {
            while (hasNext()) action.accept(nextLong());
        }
    }

    /** fastutil's is its one anonymous class too. */
    @Override
    public LongCollection values() {
        if (values == null) {
            values = new AbstractLongCollection() {
                @Override
                public LongIterator iterator() {
                    return new ValueIterator();
                }

                @Override
                public void forEach(java.util.function.LongConsumer consumer) {
                    if (containsNullKey) consumer.accept(value[n]);
                    for (int pos = n; pos-- != 0;) if (key[pos] != null) consumer.accept(value[pos]);
                }

                @Override
                public int size() {
                    return size;
                }

                @Override
                public boolean contains(long v) {
                    return containsValue(v);
                }

                @Override
                public void clear() {
                    Object2LongOpenHashMap.this.clear();
                }
            };
        }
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
        K[] key = this.key;
        long[] value = this.value;
        int mask = newN - 1;
        K[] newKey = (K[]) new Object[newN + 1];
        long[] newValue = new long[newN + 1];
        int i = n, pos;
        for (int j = realSize(); j-- != 0;) {
            while (key[--i] == null) {
            }
            if (newKey[pos = HashCommon.mix(key[i].hashCode()) & mask] != null) while (newKey[pos = (pos + 1) & mask] != null) {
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
    @SuppressWarnings("unchecked")
    public Object2LongOpenHashMap<K> clone() {
        Object2LongOpenHashMap<K> c;
        try {
            c = (Object2LongOpenHashMap<K>) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new InternalError();
        }
        c.keys = null;
        c.values = null;
        c.entries = null;
        c.containsNullKey = containsNullKey;
        c.key = key.clone();
        c.value = value.clone();
        return c;
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (int j = realSize(), i = 0, t = 0; j-- != 0;) {
            while (key[i] == null) i++;
            if (this != key[i]) t = key[i].hashCode();
            t ^= HashCommon.long2int(value[i]);
            h += t;
            i++;
        }
        if (containsNullKey) h += HashCommon.long2int(value[n]);
        return h;
    }
}
