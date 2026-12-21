package it.unimi.dsi.fastutil.objects;

import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.HashCommon;
import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Consumer;

/**
 * The stand-in for fastutil's Object2ObjectOpenCustomHashMap: Object2ObjectOpenHashMap's open hash table (gone through in
 * the same order) whose keys are hashed and compared by a strategy, as fastutil 8.5.12 writes it: a key is the null key
 * when the strategy finds it equal to null (`strategy.equals(k, null)`), its slot is mixed from `strategy.hashCode(k)`,
 * and a key in the table matches when `strategy.equals(k, key[pos])` (`strategy.equals(key[pos], k)` where fastutil puts
 * it the other way: an entry set's remove). Each method asks the strategy what fastutil's asks, in the same order: a
 * strategy that counts or logs its calls sees the same ones (CustomMapProbe, observed against fastutil). Mekanism's
 * recipe caches key their stacks by the game's strategies (ComponentSensitiveInputCache with ItemStackLinkedSet.TYPE_AND_TAG
 * and FluidStackLinkedSet.TYPE_AND_COMPONENTS), and a fluid slot gathers the fluids an item holds in one
 * (IFluidHandlerSlot.gatherKnownFluids, its keys).
 */
public class Object2ObjectOpenCustomHashMap<K, V> extends AbstractObject2ObjectMap<K, V> implements java.io.Serializable, Cloneable, Hash {
    protected transient K[] key;
    protected transient V[] value;
    protected transient int mask;
    protected transient boolean containsNullKey;
    protected Hash.Strategy<? super K> strategy;
    protected transient int n;
    protected transient int maxFill;
    protected final transient int minN;
    protected int size;
    protected final float f;
    protected transient FastEntrySet<K, V> entries;
    protected transient ObjectSet<K> keys;
    protected transient ObjectCollection<V> values;

    @SuppressWarnings("unchecked")
    public Object2ObjectOpenCustomHashMap(int expected, float f, Hash.Strategy<? super K> strategy) {
        this.strategy = strategy;
        if (f <= 0 || f >= 1) throw new IllegalArgumentException("Load factor must be greater than 0 and smaller than 1");
        if (expected < 0) throw new IllegalArgumentException("The expected number of elements must be nonnegative");
        this.f = f;
        minN = n = HashCommon.arraySize(expected, f);
        mask = n - 1;
        maxFill = HashCommon.maxFill(n, f);
        key = (K[]) new Object[n + 1];
        value = (V[]) new Object[n + 1];
    }

    public Object2ObjectOpenCustomHashMap(int expected, Hash.Strategy<? super K> strategy) {
        this(expected, DEFAULT_LOAD_FACTOR, strategy);
    }

    public Object2ObjectOpenCustomHashMap(Hash.Strategy<? super K> strategy) {
        this(DEFAULT_INITIAL_SIZE, DEFAULT_LOAD_FACTOR, strategy);
    }

    public Object2ObjectOpenCustomHashMap(Map<? extends K, ? extends V> m, float f, Hash.Strategy<? super K> strategy) {
        this(m.size(), f, strategy);
        putAll(m);
    }

    public Object2ObjectOpenCustomHashMap(Map<? extends K, ? extends V> m, Hash.Strategy<? super K> strategy) {
        this(m, DEFAULT_LOAD_FACTOR, strategy);
    }

    public Object2ObjectOpenCustomHashMap(Object2ObjectMap<K, V> m, float f, Hash.Strategy<? super K> strategy) {
        this(m.size(), f, strategy);
        putAll(m);
    }

    public Object2ObjectOpenCustomHashMap(Object2ObjectMap<K, V> m, Hash.Strategy<? super K> strategy) {
        this(m, DEFAULT_LOAD_FACTOR, strategy);
    }

    public Object2ObjectOpenCustomHashMap(K[] k, V[] v, float f, Hash.Strategy<? super K> strategy) {
        this(k.length, f, strategy);
        if (k.length != v.length) throw new IllegalArgumentException("The key array and the value array have different lengths (" + k.length + " and " + v.length + ")");
        for (int i = 0; i < k.length; i++) put(k[i], v[i]);
    }

    public Object2ObjectOpenCustomHashMap(K[] k, V[] v, Hash.Strategy<? super K> strategy) {
        this(k, v, DEFAULT_LOAD_FACTOR, strategy);
    }

    /** A copy of every field, as Object.clone makes fastutil's (its least size among them). */
    private Object2ObjectOpenCustomHashMap(Object2ObjectOpenCustomHashMap<K, V> m) {
        key = m.key.clone();
        value = m.value.clone();
        mask = m.mask;
        containsNullKey = m.containsNullKey;
        strategy = m.strategy;
        n = m.n;
        maxFill = m.maxFill;
        minN = m.minN;
        size = m.size;
        f = m.f;
        defRetValue = m.defRetValue;
    }

    public Hash.Strategy<? super K> strategy() {
        return strategy;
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
        key[n] = null;
        V oldValue = value[n];
        value[n] = null;
        size--;
        if (n > minN && size < maxFill / 4 && n > DEFAULT_INITIAL_SIZE) rehash(n / 2);
        return oldValue;
    }

    @Override
    public void putAll(Map<? extends K, ? extends V> m) {
        if (f <= .5) ensureCapacity(m.size());
        else tryCapacity(size() + m.size());
        super.putAll(m);
    }

    @SuppressWarnings("unchecked")
    private boolean isNull(Object k) {
        return ((Hash.Strategy<Object>) strategy).equals(k, null);
    }

    @SuppressWarnings("unchecked")
    private int hash(Object k) {
        return HashCommon.mix(((Hash.Strategy<Object>) strategy).hashCode(k)) & mask;
    }

    @SuppressWarnings("unchecked")
    private boolean same(Object a, Object b) {
        return ((Hash.Strategy<Object>) strategy).equals(a, b);
    }

    /** A key the strategy doesn't find null: its slot, else -(the free slot it would go in) - 1. */
    private int seek(Object k) {
        K curr;
        int pos;
        if ((curr = key[pos = hash(k)]) == null) return -(pos + 1);
        if (same(k, curr)) return pos;
        while (true) {
            if ((curr = key[pos = (pos + 1) & mask]) == null) return -(pos + 1);
            if (same(k, curr)) return pos;
        }
    }

    /** The key's slot (the null key's, n), else -(the free slot it would go in) - 1. */
    private int find(Object k) {
        if (isNull(k)) return containsNullKey ? n : -(n + 1);
        return seek(k);
    }

    private void insert(int pos, K k, V v) {
        if (pos == n) containsNullKey = true;
        key[pos] = k;
        value[pos] = v;
        if (size++ >= maxFill) rehash(HashCommon.arraySize(size + 1, f));
    }

    @Override
    public V put(K k, V v) {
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
        K curr;
        for (;;) {
            pos = ((last = pos) + 1) & mask;
            for (;;) {
                if ((curr = key[pos]) == null) {
                    key[last] = null;
                    value[last] = null;
                    return;
                }
                slot = hash(curr);
                if (last <= pos ? last >= slot || slot > pos : last >= slot && slot > pos) break;
                pos = (pos + 1) & mask;
            }
            key[last] = curr;
            value[last] = value[pos];
        }
    }

    @Override
    public V remove(Object k) {
        if (isNull(k)) return containsNullKey ? removeNullEntry() : defRetValue;
        int pos = seek(k);
        return pos < 0 ? defRetValue : removeEntry(pos);
    }

    @Override
    public V get(Object k) {
        int pos = find(k);
        return pos < 0 ? defRetValue : value[pos];
    }

    @Override
    public boolean containsKey(Object k) {
        return find(k) >= 0;
    }

    @Override
    public boolean containsValue(Object v) {
        if (containsNullKey && Objects.equals(value[n], v)) return true;
        for (int i = n; i-- != 0;) if (key[i] != null && Objects.equals(value[i], v)) return true;
        return false;
    }

    @Override
    public V getOrDefault(Object k, V defaultValue) {
        int pos = find(k);
        return pos < 0 ? defaultValue : value[pos];
    }

    @Override
    public V putIfAbsent(K k, V v) {
        int pos = find(k);
        if (pos >= 0) return value[pos];
        insert(-pos - 1, k, v);
        return defRetValue;
    }

    /** As fastutil's: a key the strategy matches whose value isn't v doesn't end the search, which goes on to a free slot. */
    @Override
    public boolean remove(Object k, Object v) {
        if (isNull(k)) {
            if (containsNullKey && Objects.equals(v, value[n])) {
                removeNullEntry();
                return true;
            }
            return false;
        }
        K curr;
        int pos;
        if ((curr = key[pos = hash(k)]) == null) return false;
        if (same(k, curr) && Objects.equals(v, value[pos])) {
            removeEntry(pos);
            return true;
        }
        while (true) {
            if ((curr = key[pos = (pos + 1) & mask]) == null) return false;
            if (same(k, curr) && Objects.equals(v, value[pos])) {
                removeEntry(pos);
                return true;
            }
        }
    }

    @Override
    public boolean replace(K k, V oldValue, V v) {
        int pos = find(k);
        if (pos < 0 || !Objects.equals(oldValue, value[pos])) return false;
        value[pos] = v;
        return true;
    }

    @Override
    public V replace(K k, V v) {
        int pos = find(k);
        if (pos < 0) return defRetValue;
        V oldValue = value[pos];
        value[pos] = v;
        return oldValue;
    }

    @Override
    public V computeIfAbsent(K k, Object2ObjectFunction<? super K, ? extends V> mapping) {
        Objects.requireNonNull(mapping);
        int pos = find(k);
        if (pos >= 0) return value[pos];
        if (!mapping.containsKey(k)) return defRetValue;
        V newValue = mapping.get(k);
        insert(-pos - 1, k, newValue);
        return newValue;
    }

    @Override
    public V computeIfPresent(K k, BiFunction<? super K, ? super V, ? extends V> remapping) {
        Objects.requireNonNull(remapping);
        int pos = find(k);
        if (pos < 0) return defRetValue;
        if (value[pos] == null) return defRetValue;
        V newValue = remapping.apply(k, value[pos]);
        if (newValue == null) {
            if (isNull(k)) removeNullEntry();
            else removeEntry(pos);
            return defRetValue;
        }
        return value[pos] = newValue;
    }

    @Override
    public V compute(K k, BiFunction<? super K, ? super V, ? extends V> remapping) {
        Objects.requireNonNull(remapping);
        int pos = find(k);
        V newValue = remapping.apply(k, pos >= 0 ? value[pos] : null);
        if (newValue == null) {
            if (pos >= 0) {
                if (isNull(k)) removeNullEntry();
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
    public V merge(K k, V v, BiFunction<? super V, ? super V, ? extends V> remapping) {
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
            if (isNull(k)) removeNullEntry();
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
        Arrays.fill(key, null);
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

    /** An entry: the map's slot it reads and writes; its key compared and hashed by the strategy. */
    final class MapEntry implements Entry<K, V>, Map.Entry<K, V>, it.unimi.dsi.fastutil.Pair<K, V> {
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
        public V getValue() {
            return value[index];
        }

        @Override
        public V setValue(V v) {
            V oldValue = value[index];
            value[index] = v;
            return oldValue;
        }

        @Override
        public K left() {
            return key[index];
        }

        @Override
        public V right() {
            return value[index];
        }

        @Override
        public it.unimi.dsi.fastutil.Pair<K, V> right(V v) {
            value[index] = v;
            return this;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Map.Entry<?, ?> e && same(key[index], e.getKey()) && Objects.equals(value[index], e.getValue());
        }

        /** The strategy's hash of its key, even the null key's (fastutil asks it of null too). */
        @Override
        @SuppressWarnings("unchecked")
        public int hashCode() {
            return ((Hash.Strategy<Object>) strategy).hashCode(key[index]) ^ (value[index] == null ? 0 : value[index].hashCode());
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
        boolean mustReturnNullKey = Object2ObjectOpenCustomHashMap.this.containsNullKey;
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
                    int p = hash(k);
                    while (!same(k, key[p])) p = (p + 1) & mask;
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
                        value[last] = null;
                        return;
                    }
                    slot = hash(curr);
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
                value[n] = null;
            } else if (pos >= 0) {
                shiftKeys(last);
            } else {
                Object2ObjectOpenCustomHashMap.this.remove(wrapped.set(-pos - 1, null));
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

    private final class EntryIterator extends MapIterator implements ObjectIterator<Entry<K, V>> {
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
        public void forEachRemaining(Consumer<? super Entry<K, V>> action) {
            while (hasNext()) action.accept(next());
        }
    }

    private final class FastEntryIterator extends MapIterator implements ObjectIterator<Entry<K, V>> {
        private final MapEntry entry = new MapEntry();

        @Override
        public MapEntry next() {
            entry.index = nextEntry();
            return entry;
        }

        @Override
        public void forEachRemaining(Consumer<? super Entry<K, V>> action) {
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

    private final class MapEntrySet extends AbstractObjectSet<Entry<K, V>> implements FastEntrySet<K, V> {
        @Override
        public ObjectIterator<Entry<K, V>> iterator() {
            return new EntryIterator();
        }

        @Override
        public ObjectIterator<Entry<K, V>> fastIterator() {
            return new FastEntryIterator();
        }

        /** The entry's key and value asked first, as fastutil asks them. */
        @Override
        public boolean contains(Object o) {
            if (!(o instanceof Map.Entry<?, ?> e)) return false;
            Object k = e.getKey();
            Object v = e.getValue();
            if (isNull(k)) return containsNullKey && Objects.equals(value[n], v);
            K curr;
            int pos;
            if ((curr = key[pos = hash(k)]) == null) return false;
            if (same(k, curr)) return Objects.equals(value[pos], v);
            while (true) {
                if ((curr = key[pos = (pos + 1) & mask]) == null) return false;
                if (same(k, curr)) return Objects.equals(value[pos], v);
            }
        }

        /**
         * As fastutil's: the key in the table first in the strategy's equals; at the key's own slot a match whose value
         * differs ends the search, further on it goes on to a free slot.
         */
        @Override
        public boolean remove(Object o) {
            if (!(o instanceof Map.Entry<?, ?> e)) return false;
            Object k = e.getKey();
            Object v = e.getValue();
            if (isNull(k)) {
                if (containsNullKey && Objects.equals(value[n], v)) {
                    removeNullEntry();
                    return true;
                }
                return false;
            }
            K curr;
            int pos;
            if ((curr = key[pos = hash(k)]) == null) return false;
            if (same(curr, k)) {
                if (Objects.equals(value[pos], v)) {
                    removeEntry(pos);
                    return true;
                }
                return false;
            }
            while (true) {
                if ((curr = key[pos = (pos + 1) & mask]) == null) return false;
                if (same(curr, k) && Objects.equals(value[pos], v)) {
                    removeEntry(pos);
                    return true;
                }
            }
        }

        @Override
        public int size() {
            return size;
        }

        @Override
        public void clear() {
            Object2ObjectOpenCustomHashMap.this.clear();
        }

        @Override
        public void forEach(Consumer<? super Entry<K, V>> consumer) {
            if (containsNullKey) consumer.accept(new MapEntry(n));
            for (int pos = n; pos-- != 0;) if (key[pos] != null) consumer.accept(new MapEntry(pos));
        }

        @Override
        public void fastForEach(Consumer<? super Entry<K, V>> consumer) {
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
    public FastEntrySet<K, V> object2ObjectEntrySet() {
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
            Object2ObjectOpenCustomHashMap.this.remove(k);
            return size != oldSize;
        }

        @Override
        public void clear() {
            Object2ObjectOpenCustomHashMap.this.clear();
        }
    }

    @Override
    public ObjectSet<K> keySet() {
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
                for (int pos = n; pos-- != 0;) if (key[pos] != null) consumer.accept(value[pos]);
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
                Object2ObjectOpenCustomHashMap.this.clear();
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
        K[] key = this.key;
        V[] value = this.value;
        int mask = newN - 1;
        K[] newKey = (K[]) new Object[newN + 1];
        V[] newValue = (V[]) new Object[newN + 1];
        int i = n, pos;
        for (int j = realSize(); j-- != 0;) {
            while (key[--i] == null) {
            }
            if (newKey[pos = HashCommon.mix(((Hash.Strategy<Object>) strategy).hashCode(key[i])) & mask] != null) while (newKey[pos = (pos + 1) & mask] != null) {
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

    /** A copy with its own table and the same strategy; a subclass's isn't made here (fastutil's is Object.clone's). */
    @Override
    public Object2ObjectOpenCustomHashMap<K, V> clone() {
        if (getClass() != Object2ObjectOpenCustomHashMap.class) throw new UnsupportedOperationException("cloning a subclass of fastutil's Object2ObjectOpenCustomHashMap isn't modelled (horizon-port-neoforge)");
        return new Object2ObjectOpenCustomHashMap<>(this);
    }

    @Override
    @SuppressWarnings("unchecked")
    public int hashCode() {
        int h = 0;
        for (int j = realSize(), i = 0, t = 0; j-- != 0;) {
            while (key[i] == null) i++;
            if (this != key[i]) t = ((Hash.Strategy<Object>) strategy).hashCode(key[i]);
            if (this != value[i]) t ^= value[i] == null ? 0 : value[i].hashCode();
            h += t;
            i++;
        }
        if (containsNullKey) h += value[n] == null ? 0 : value[n].hashCode();
        return h;
    }
}
