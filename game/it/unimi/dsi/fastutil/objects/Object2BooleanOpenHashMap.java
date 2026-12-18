package it.unimi.dsi.fastutil.objects;

import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.HashCommon;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * The stand-in for fastutil's Object2BooleanOpenHashMap: the open hash table of Object2ObjectOpenHashMap with a boolean
 * beside each key (the null key's last), gone through in the same order, removals while iterating included. Observed
 * against fastutil's own (`standins`). Mekanism keeps the chunks whose tickets changed in one
 * (TransmitterNetworkRegistry). Not modelled: its boxed methods, its values as booleans, putAll, the computes and
 * merge, copying it.
 */
public class Object2BooleanOpenHashMap<K> extends AbstractObject2BooleanMap<K> implements java.io.Serializable, Cloneable, Hash {
    protected transient K[] key;
    protected transient boolean[] value;
    protected transient int mask;
    protected transient boolean containsNullKey;
    protected transient int n;
    protected transient int maxFill;
    protected final transient int minN;
    protected int size;
    protected final float f;
    protected transient FastEntrySet<K> entries;
    protected transient ObjectSet<K> keys;

    @SuppressWarnings("unchecked")
    public Object2BooleanOpenHashMap(int expected, float f) {
        if (f <= 0 || f >= 1) throw new IllegalArgumentException("Load factor must be greater than 0 and smaller than 1");
        if (expected < 0) throw new IllegalArgumentException("The expected number of elements must be nonnegative");
        this.f = f;
        minN = n = HashCommon.arraySize(expected, f);
        mask = n - 1;
        maxFill = HashCommon.maxFill(n, f);
        key = (K[]) new Object[n + 1];
        value = new boolean[n + 1];
    }

    public Object2BooleanOpenHashMap(int expected) {
        this(expected, DEFAULT_LOAD_FACTOR);
    }

    public Object2BooleanOpenHashMap() {
        this(DEFAULT_INITIAL_SIZE, DEFAULT_LOAD_FACTOR);
    }

    private int realSize() {
        return containsNullKey ? size - 1 : size;
    }

    private boolean removeEntry(int pos) {
        boolean oldValue = value[pos];
        size--;
        shiftKeys(pos);
        if (n > minN && size < maxFill / 4 && n > DEFAULT_INITIAL_SIZE) rehash(n / 2);
        return oldValue;
    }

    private boolean removeNullEntry() {
        containsNullKey = false;
        key[n] = null;
        boolean oldValue = value[n];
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

    private void insert(int pos, K k, boolean v) {
        if (pos == n) containsNullKey = true;
        key[pos] = k;
        value[pos] = v;
        if (size++ >= maxFill) rehash(HashCommon.arraySize(size + 1, f));
    }

    @Override
    public boolean put(K k, boolean v) {
        int pos = find(k);
        if (pos < 0) {
            insert(-pos - 1, k, v);
            return defRetValue;
        }
        boolean oldValue = value[pos];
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
    public boolean removeBoolean(Object k) {
        if (k == null) return containsNullKey ? removeNullEntry() : defRetValue;
        int pos = find(k);
        return pos < 0 ? defRetValue : removeEntry(pos);
    }

    @Override
    public boolean getBoolean(Object k) {
        int pos = find(k);
        return pos < 0 ? defRetValue : value[pos];
    }

    @Override
    public boolean containsKey(Object k) {
        return find(k) >= 0;
    }

    @Override
    public boolean containsValue(boolean v) {
        if (containsNullKey && value[n] == v) return true;
        for (int i = n; i-- != 0;) if (key[i] != null && value[i] == v) return true;
        return false;
    }

    @Override
    public boolean getOrDefault(Object k, boolean defaultValue) {
        int pos = find(k);
        return pos < 0 ? defaultValue : value[pos];
    }

    @Override
    public void putAll(java.util.Map<? extends K, ? extends Boolean> m) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap.putAll");
    }

    public boolean putIfAbsent(K k, boolean v) {
        int pos = find(k);
        if (pos >= 0) return value[pos];
        insert(-pos - 1, k, v);
        return defRetValue;
    }

    public boolean remove(Object k, boolean v) {
        int pos = find(k);
        if (pos < 0 || v != value[pos]) return false;
        if (k == null) removeNullEntry();
        else removeEntry(pos);
        return true;
    }

    public boolean replace(K k, boolean oldValue, boolean v) {
        int pos = find(k);
        if (pos < 0 || oldValue != value[pos]) return false;
        value[pos] = v;
        return true;
    }

    public boolean replace(K k, boolean v) {
        int pos = find(k);
        if (pos < 0) return defRetValue;
        boolean oldValue = value[pos];
        value[pos] = v;
        return oldValue;
    }

    @Override
    public boolean computeIfAbsent(K k, java.util.function.Predicate<? super K> mapping) {
        Objects.requireNonNull(mapping);
        int pos = find(k);
        if (pos >= 0) return value[pos];
        boolean newValue = mapping.test(k);
        insert(-pos - 1, k, newValue);
        return newValue;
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

    /** An entry: the map's slot it reads and writes. Its equality isn't modelled. */
    final class MapEntry implements Entry<K>, java.util.Map.Entry<K, Boolean>, ObjectBooleanPair<K> {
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
        public boolean getBooleanValue() {
            return value[index];
        }

        @Override
        public K left() {
            return key[index];
        }

        @Override
        public boolean rightBoolean() {
            return value[index];
        }

        @Override
        public boolean setValue(boolean v) {
            boolean oldValue = value[index];
            value[index] = v;
            return oldValue;
        }

        @Override
        public boolean equals(Object o) {
            throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap$MapEntry.equals");
        }

        @Override
        public int hashCode() {
            return (key[index] == null ? 0 : key[index].hashCode()) ^ (value[index] ? 1231 : 1237);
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
        boolean mustReturnNullKey = Object2BooleanOpenHashMap.this.containsNullKey;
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
                Object2BooleanOpenHashMap.this.removeBoolean(wrapped.set(-pos - 1, null));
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

    /** The entries: their equality with other entries (contains, remove) isn't modelled. */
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
            throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap$MapEntrySet.contains");
        }

        @Override
        public boolean remove(Object o) {
            throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap$MapEntrySet.remove");
        }

        @Override
        public int size() {
            return size;
        }

        @Override
        public void clear() {
            Object2BooleanOpenHashMap.this.clear();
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
    public FastEntrySet<K> object2BooleanEntrySet() {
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
            removeBoolean(k);
            return size != oldSize;
        }

        @Override
        public void clear() {
            Object2BooleanOpenHashMap.this.clear();
        }
    }

    @Override
    public ObjectSet<K> keySet() {
        if (keys == null) keys = new KeySet();
        return keys;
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
        boolean[] value = this.value;
        int mask = newN - 1;
        K[] newKey = (K[]) new Object[newN + 1];
        boolean[] newValue = new boolean[newN + 1];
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
    public int hashCode() {
        int h = 0;
        for (int j = realSize(), i = 0, t = 0; j-- != 0;) {
            while (key[i] == null) i++;
            if (this != key[i]) t = key[i].hashCode();
            t ^= value[i] ? 1231 : 1237;
            h += t;
            i++;
        }
        if (containsNullKey) h += value[n] ? 1231 : 1237;
        return h;
    }
}
