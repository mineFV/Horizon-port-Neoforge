package it.unimi.dsi.fastutil.objects;

import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.HashCommon;
import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;

/**
 * The stand-in for fastutil's Object2IntLinkedOpenHashMap: ObjectLinkedOpenHashSet's linked open hash table (each key
 * at its mixed hash or the next free slot after it, the null key in the slot past the table; a removal shifts the
 * following ones back; a table twice as large past its load factor, half as large below a quarter of it; each slot
 * linked to the one put before and after it), with each key's int in a second array, so that it is gone through in the
 * order its keys were first put. As fastutil's code does it, read in its bytecode (fastutil is Apache 2.0), and observed
 * against fastutil (`standins`, Object2IntProbe). Not here: its array constructors, its moves to the first or last
 * place (getAndMoveToFirst...), trim, its keys and values as views (keySet, values), and its entries' spliterator.
 */
public class Object2IntLinkedOpenHashMap<K> extends AbstractObject2IntSortedMap<K> implements java.io.Serializable, Cloneable, Hash {
    protected transient K[] key;
    protected transient int[] value;
    protected transient int mask;
    protected transient boolean containsNullKey;
    protected transient int first = -1;
    protected transient int last = -1;
    protected transient long[] link;
    protected transient int n;
    protected transient int maxFill;
    protected final transient int minN;
    protected int size;
    protected final float f;
    protected transient Object2IntSortedMap.FastSortedEntrySet<K> entries;

    @SuppressWarnings("unchecked")
    public Object2IntLinkedOpenHashMap(int expected, float f) {
        if (f <= 0 || f >= 1) throw new IllegalArgumentException("Load factor must be greater than 0 and smaller than 1");
        if (expected < 0) throw new IllegalArgumentException("The expected number of elements must be nonnegative");
        this.f = f;
        minN = n = HashCommon.arraySize(expected, f);
        mask = n - 1;
        maxFill = HashCommon.maxFill(n, f);
        key = (K[]) new Object[n + 1];
        value = new int[n + 1];
        link = new long[n + 1];
    }

    public Object2IntLinkedOpenHashMap(int expected) {
        this(expected, DEFAULT_LOAD_FACTOR);
    }

    public Object2IntLinkedOpenHashMap() {
        this(DEFAULT_INITIAL_SIZE, DEFAULT_LOAD_FACTOR);
    }

    public Object2IntLinkedOpenHashMap(Map<? extends K, ? extends Integer> m, float f) {
        this(m.size(), f);
        putAll(m);
    }

    public Object2IntLinkedOpenHashMap(Map<? extends K, ? extends Integer> m) {
        this(m, DEFAULT_LOAD_FACTOR);
    }

    public Object2IntLinkedOpenHashMap(Object2IntMap<K> m, float f) {
        this(m.size(), f);
        putAll(m);
    }

    public Object2IntLinkedOpenHashMap(Object2IntMap<K> m) {
        this(m, DEFAULT_LOAD_FACTOR);
    }

    /** What fastutil's clone copies (Object.clone: every field), its tables and links then cloned, its views not. Not fastutil's API. */
    private Object2IntLinkedOpenHashMap(Object2IntLinkedOpenHashMap<K> from, boolean cloned) {
        defRetValue = from.defRetValue;
        key = from.key.clone();
        value = from.value.clone();
        mask = from.mask;
        containsNullKey = from.containsNullKey;
        first = from.first;
        last = from.last;
        link = from.link.clone();
        n = from.n;
        maxFill = from.maxFill;
        minN = from.minN;
        size = from.size;
        f = from.f;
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

    private int removeEntry(int pos) {
        int oldValue = value[pos];
        size--;
        fixPointers(pos);
        shiftKeys(pos);
        if (n > minN && size < maxFill / 4 && n > DEFAULT_INITIAL_SIZE) rehash(n / 2);
        return oldValue;
    }

    private int removeNullEntry() {
        containsNullKey = false;
        key[n] = null;
        int oldValue = value[n];
        size--;
        fixPointers(n);
        if (n > minN && size < maxFill / 4 && n > DEFAULT_INITIAL_SIZE) rehash(n / 2);
        return oldValue;
    }

    @Override
    public void putAll(Map<? extends K, ? extends Integer> m) {
        if (f <= .5) ensureCapacity(m.size());
        else tryCapacity(size() + m.size());
        super.putAll(m);
    }

    /** The key's slot, or minus one minus the free slot where it would go. */
    private int find(K k) {
        if (k == null) return containsNullKey ? n : -(n + 1);
        K curr;
        K[] key = this.key;
        int pos;
        if ((curr = key[pos = HashCommon.mix(k.hashCode()) & mask]) == null) return -(pos + 1);
        if (k.equals(curr)) return pos;
        while (true) {
            if ((curr = key[pos = (pos + 1) & mask]) == null) return -(pos + 1);
            if (k.equals(curr)) return pos;
        }
    }

    /** The slot `pos` given k and v, linked after the last one (the first when it is empty). */
    private void insert(int pos, K k, int v) {
        if (pos == n) containsNullKey = true;
        key[pos] = k;
        value[pos] = v;
        if (size == 0) {
            first = last = pos;
            link[pos] = -1L;
        } else {
            link[last] ^= (link[last] ^ (pos & 0xFFFFFFFFL)) & 0xFFFFFFFFL;
            link[pos] = ((last & 0xFFFFFFFFL) << 32) | 0xFFFFFFFFL;
            last = pos;
        }
        if (size++ >= maxFill) rehash(HashCommon.arraySize(size + 1, f));
    }

    @Override
    public int put(K k, int v) {
        int pos = find(k);
        if (pos < 0) {
            insert(-pos - 1, k, v);
            return defRetValue;
        }
        int oldValue = value[pos];
        value[pos] = v;
        return oldValue;
    }

    private int addToValue(int pos, int incr) {
        int oldValue = value[pos];
        value[pos] = oldValue + incr;
        return oldValue;
    }

    /** Adds incr to k's value (to the default return value when k isn't there): its value before. */
    public int addTo(K k, int incr) {
        int pos;
        if (k == null) {
            if (containsNullKey) return addToValue(n, incr);
            pos = n;
            containsNullKey = true;
        } else {
            K curr;
            K[] key = this.key;
            if ((curr = key[pos = HashCommon.mix(k.hashCode()) & mask]) != null) {
                if (curr.equals(k)) return addToValue(pos, incr);
                while ((curr = key[pos = (pos + 1) & mask]) != null) if (curr.equals(k)) return addToValue(pos, incr);
            }
        }
        key[pos] = k;
        value[pos] = defRetValue + incr;
        if (size == 0) {
            first = last = pos;
            link[pos] = -1L;
        } else {
            link[last] ^= (link[last] ^ (pos & 0xFFFFFFFFL)) & 0xFFFFFFFFL;
            link[pos] = ((last & 0xFFFFFFFFL) << 32) | 0xFFFFFFFFL;
            last = pos;
        }
        if (size++ >= maxFill) rehash(HashCommon.arraySize(size + 1, f));
        return defRetValue;
    }

    protected final void shiftKeys(int pos) {
        int last, slot;
        K curr;
        K[] key = this.key;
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
            fixPointers(pos, last);
        }
    }

    @Override
    public int removeInt(Object k) {
        if (k == null) {
            if (containsNullKey) return removeNullEntry();
            return defRetValue;
        }
        K curr;
        K[] key = this.key;
        int pos;
        if ((curr = key[pos = HashCommon.mix(k.hashCode()) & mask]) == null) return defRetValue;
        if (k.equals(curr)) return removeEntry(pos);
        while (true) {
            if ((curr = key[pos = (pos + 1) & mask]) == null) return defRetValue;
            if (k.equals(curr)) return removeEntry(pos);
        }
    }

    /** Its first key's value, the key taken out. */
    public int removeFirstInt() {
        if (size == 0) throw new NoSuchElementException();
        int pos = first;
        if (size == 1) first = last = -1;
        else {
            first = (int) link[pos];
            if (0 <= first) link[first] |= 0xFFFFFFFF00000000L;
        }
        size--;
        int v = value[pos];
        if (pos == n) {
            containsNullKey = false;
            key[n] = null;
        } else shiftKeys(pos);
        if (n > minN && size < maxFill / 4 && n > DEFAULT_INITIAL_SIZE) rehash(n / 2);
        return v;
    }

    /** Its last key's value, the key taken out. */
    public int removeLastInt() {
        if (size == 0) throw new NoSuchElementException();
        int pos = last;
        if (size == 1) first = last = -1;
        else {
            last = (int) (link[pos] >>> 32);
            if (0 <= last) link[last] |= 0xFFFFFFFFL;
        }
        size--;
        int v = value[pos];
        if (pos == n) {
            containsNullKey = false;
            key[n] = null;
        } else shiftKeys(pos);
        if (n > minN && size < maxFill / 4 && n > DEFAULT_INITIAL_SIZE) rehash(n / 2);
        return v;
    }

    @Override
    public int getInt(Object k) {
        if (k == null) return containsNullKey ? value[n] : defRetValue;
        K curr;
        K[] key = this.key;
        int pos;
        if ((curr = key[pos = HashCommon.mix(k.hashCode()) & mask]) == null) return defRetValue;
        if (k.equals(curr)) return value[pos];
        while (true) {
            if ((curr = key[pos = (pos + 1) & mask]) == null) return defRetValue;
            if (k.equals(curr)) return value[pos];
        }
    }

    @Override
    public boolean containsKey(Object k) {
        if (k == null) return containsNullKey;
        K curr;
        K[] key = this.key;
        int pos;
        if ((curr = key[pos = HashCommon.mix(k.hashCode()) & mask]) == null) return false;
        if (k.equals(curr)) return true;
        while (true) {
            if ((curr = key[pos = (pos + 1) & mask]) == null) return false;
            if (k.equals(curr)) return true;
        }
    }

    @Override
    public boolean containsValue(int v) {
        int[] value = this.value;
        K[] key = this.key;
        if (containsNullKey && value[n] == v) return true;
        for (int i = n; i-- != 0;) if (key[i] != null && value[i] == v) return true;
        return false;
    }

    @Override
    public int getOrDefault(Object k, int defaultValue) {
        if (k == null) return containsNullKey ? value[n] : defaultValue;
        K curr;
        K[] key = this.key;
        int pos;
        if ((curr = key[pos = HashCommon.mix(k.hashCode()) & mask]) == null) return defaultValue;
        if (k.equals(curr)) return value[pos];
        while (true) {
            if ((curr = key[pos = (pos + 1) & mask]) == null) return defaultValue;
            if (k.equals(curr)) return value[pos];
        }
    }

    @Override
    public int putIfAbsent(K k, int v) {
        int pos = find(k);
        if (pos >= 0) return value[pos];
        insert(-pos - 1, k, v);
        return defRetValue;
    }

    @Override
    public boolean remove(Object k, int v) {
        if (k == null) {
            if (containsNullKey && v == value[n]) {
                removeNullEntry();
                return true;
            }
            return false;
        }
        K curr;
        K[] key = this.key;
        int pos;
        if ((curr = key[pos = HashCommon.mix(k.hashCode()) & mask]) == null) return false;
        if (k.equals(curr) && v == value[pos]) {
            removeEntry(pos);
            return true;
        }
        while (true) {
            if ((curr = key[pos = (pos + 1) & mask]) == null) return false;
            if (k.equals(curr) && v == value[pos]) {
                removeEntry(pos);
                return true;
            }
        }
    }

    @Override
    public boolean replace(K k, int oldValue, int v) {
        int pos = find(k);
        if (pos < 0 || oldValue != value[pos]) return false;
        value[pos] = v;
        return true;
    }

    @Override
    public int replace(K k, int v) {
        int pos = find(k);
        if (pos < 0) return defRetValue;
        int oldValue = value[pos];
        value[pos] = v;
        return oldValue;
    }

    @Override
    public int computeIfAbsent(K k, ToIntFunction<? super K> mappingFunction) {
        java.util.Objects.requireNonNull(mappingFunction);
        int pos = find(k);
        if (pos >= 0) return value[pos];
        int newValue = mappingFunction.applyAsInt(k);
        insert(-pos - 1, k, newValue);
        return newValue;
    }

    @Override
    public int computeIfAbsent(K key, Object2IntFunction<? super K> mappingFunction) {
        java.util.Objects.requireNonNull(mappingFunction);
        int pos = find(key);
        if (pos >= 0) return value[pos];
        if (!mappingFunction.containsKey(key)) return defRetValue;
        int newValue = mappingFunction.getInt(key);
        insert(-pos - 1, key, newValue);
        return newValue;
    }

    @Override
    public int computeIntIfPresent(K k, BiFunction<? super K, ? super Integer, ? extends Integer> remappingFunction) {
        java.util.Objects.requireNonNull(remappingFunction);
        int pos = find(k);
        if (pos < 0) return defRetValue;
        Integer newValue = remappingFunction.apply(k, Integer.valueOf(value[pos]));
        if (newValue == null) {
            if (k == null) removeNullEntry();
            else removeEntry(pos);
            return defRetValue;
        }
        return value[pos] = newValue.intValue();
    }

    @Override
    public int computeInt(K k, BiFunction<? super K, ? super Integer, ? extends Integer> remappingFunction) {
        java.util.Objects.requireNonNull(remappingFunction);
        int pos = find(k);
        Integer newValue = remappingFunction.apply(k, pos >= 0 ? Integer.valueOf(value[pos]) : null);
        if (newValue == null) {
            if (pos >= 0) {
                if (k == null) removeNullEntry();
                else removeEntry(pos);
            }
            return defRetValue;
        }
        int newVal = newValue.intValue();
        if (pos < 0) {
            insert(-pos - 1, k, newVal);
            return newVal;
        }
        return value[pos] = newVal;
    }

    @Override
    public int merge(K k, int v, BiFunction<? super Integer, ? super Integer, ? extends Integer> remappingFunction) {
        java.util.Objects.requireNonNull(remappingFunction);
        int pos = find(k);
        if (pos < 0) {
            if (pos < 0) insert(-pos - 1, k, v);
            else value[pos] = v;
            return v;
        }
        Integer newValue = remappingFunction.apply(Integer.valueOf(value[pos]), Integer.valueOf(v));
        if (newValue == null) {
            if (k == null) removeNullEntry();
            else removeEntry(pos);
            return defRetValue;
        }
        return value[pos] = newValue.intValue();
    }

    /** Empty: its keys cleared, its values and links left as they were (none is read once it is empty). */
    @Override
    public void clear() {
        if (size == 0) return;
        size = 0;
        containsNullKey = false;
        Arrays.fill(key, null);
        first = last = -1;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    /** The slot i taken out of the links (its neighbours linked to each other), size already lowered. */
    protected void fixPointers(int i) {
        if (size == 0) {
            first = last = -1;
            return;
        }
        if (first == i) {
            first = (int) link[i];
            if (0 <= first) link[first] |= 0xFFFFFFFF00000000L;
            return;
        }
        if (last == i) {
            last = (int) (link[i] >>> 32);
            if (0 <= last) link[last] |= 0xFFFFFFFFL;
            return;
        }
        long linki = link[i];
        int prev = (int) (linki >>> 32);
        int next = (int) linki;
        link[prev] ^= (link[prev] ^ (linki & 0xFFFFFFFFL)) & 0xFFFFFFFFL;
        link[next] ^= (link[next] ^ (linki & 0xFFFFFFFF00000000L)) & 0xFFFFFFFF00000000L;
    }

    /** The key at slot s moved to slot d: its links follow it. */
    protected void fixPointers(int s, int d) {
        if (size == 1) {
            first = last = d;
            link[d] = -1L;
            return;
        }
        if (first == s) {
            first = d;
            link[(int) link[s]] ^= (link[(int) link[s]] ^ ((d & 0xFFFFFFFFL) << 32)) & 0xFFFFFFFF00000000L;
            link[d] = link[s];
            return;
        }
        if (last == s) {
            last = d;
            link[(int) (link[s] >>> 32)] ^= (link[(int) (link[s] >>> 32)] ^ (d & 0xFFFFFFFFL)) & 0xFFFFFFFFL;
            link[d] = link[s];
            return;
        }
        long links = link[s];
        int prev = (int) (links >>> 32);
        int next = (int) links;
        link[prev] ^= (link[prev] ^ (d & 0xFFFFFFFFL)) & 0xFFFFFFFFL;
        link[next] ^= (link[next] ^ ((d & 0xFFFFFFFFL) << 32)) & 0xFFFFFFFF00000000L;
        link[d] = links;
    }

    @Override
    public K firstKey() {
        if (size == 0) throw new NoSuchElementException();
        return key[first];
    }

    @Override
    public K lastKey() {
        if (size == 0) throw new NoSuchElementException();
        return key[last];
    }

    /** fastutil's: refused, without a message. */
    @Override
    public Object2IntSortedMap<K> tailMap(K from) {
        throw new UnsupportedOperationException();
    }

    /** fastutil's: refused, without a message. */
    @Override
    public Object2IntSortedMap<K> headMap(K to) {
        throw new UnsupportedOperationException();
    }

    /** fastutil's: refused, without a message. */
    @Override
    public Object2IntSortedMap<K> subMap(K from, K to) {
        throw new UnsupportedOperationException();
    }

    /** None: its order is the order its keys were first put in. */
    @Override
    public java.util.Comparator<? super K> comparator() {
        return null;
    }

    /** An entry of the map at a slot: its key and value as they are there now, its value set there. */
    final class MapEntry implements Object2IntMap.Entry<K>, Map.Entry<K, Integer>, ObjectIntPair<K> {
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
        public K left() {
            return key[index];
        }

        @Override
        public int getIntValue() {
            return value[index];
        }

        @Override
        public int rightInt() {
            return value[index];
        }

        @Override
        public int setValue(int v) {
            int oldValue = value[index];
            value[index] = v;
            return oldValue;
        }

        @Override
        public ObjectIntPair<K> right(int v) {
            value[index] = v;
            return this;
        }

        @Deprecated
        @Override
        public Integer getValue() {
            return Integer.valueOf(value[index]);
        }

        @Deprecated
        @Override
        public Integer setValue(Integer v) {
            return Integer.valueOf(setValue(v.intValue()));
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Map.Entry)) return false;
            Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
            return java.util.Objects.equals(key[index], e.getKey()) && value[index] == ((Integer) e.getValue()).intValue();
        }

        @Override
        public int hashCode() {
            return (key[index] == null ? 0 : key[index].hashCode()) ^ value[index];
        }

        @Override
        public String toString() {
            return key[index] + "=>" + value[index];
        }
    }

    /** Its entries in the order they were put, both ways, from the start or just after a key (which must be there). */
    abstract class MapIterator<ConsumerType> {
        int prev = -1;
        int next = -1;
        int curr = -1;
        int index = -1;

        abstract void acceptOnIndex(ConsumerType action, int index);

        protected MapIterator() {
            next = first;
            index = 0;
        }

        private MapIterator(K from) {
            if (from == null) {
                if (containsNullKey) {
                    next = (int) link[n];
                    prev = n;
                    return;
                }
                throw new NoSuchElementException("The key " + from + " does not belong to this map.");
            }
            if (java.util.Objects.equals(key[last], from)) {
                prev = last;
                index = size;
                return;
            }
            int pos = HashCommon.mix(from.hashCode()) & mask;
            while (key[pos] != null) {
                if (key[pos].equals(from)) {
                    next = (int) link[pos];
                    prev = pos;
                    return;
                }
                pos = (pos + 1) & mask;
            }
            throw new NoSuchElementException("The key " + from + " does not belong to this map.");
        }

        public boolean hasNext() {
            return next != -1;
        }

        public boolean hasPrevious() {
            return prev != -1;
        }

        private void ensureIndexKnown() {
            if (index >= 0) return;
            if (prev == -1) {
                index = 0;
                return;
            }
            if (next == -1) {
                index = size;
                return;
            }
            int pos = first;
            index = 1;
            while (pos != prev) {
                pos = (int) link[pos];
                index++;
            }
        }

        public int nextIndex() {
            ensureIndexKnown();
            return index;
        }

        public int previousIndex() {
            ensureIndexKnown();
            return index - 1;
        }

        public int nextEntry() {
            if (!hasNext()) throw new NoSuchElementException();
            curr = next;
            next = (int) link[curr];
            prev = curr;
            if (index >= 0) index++;
            return curr;
        }

        public int previousEntry() {
            if (!hasPrevious()) throw new NoSuchElementException();
            curr = prev;
            prev = (int) (link[curr] >>> 32);
            next = curr;
            if (index >= 0) index--;
            return curr;
        }

        public void forEachRemaining(ConsumerType action) {
            while (hasNext()) {
                curr = next;
                next = (int) link[curr];
                prev = curr;
                if (index >= 0) index++;
                acceptOnIndex(action, curr);
            }
        }

        /** As remove does it, but the table never shrinks. */
        public void remove() {
            ensureIndexKnown();
            if (curr == -1) throw new IllegalStateException();
            if (curr == prev) {
                index--;
                prev = (int) (link[curr] >>> 32);
            } else next = (int) link[curr];
            size--;
            if (prev == -1) first = next;
            else link[prev] ^= (link[prev] ^ (next & 0xFFFFFFFFL)) & 0xFFFFFFFFL;
            if (next == -1) last = prev;
            else link[next] ^= (link[next] ^ ((prev & 0xFFFFFFFFL) << 32)) & 0xFFFFFFFF00000000L;
            int pos = curr;
            curr = -1;
            if (pos == n) {
                containsNullKey = false;
                key[n] = null;
            } else {
                int last, slot;
                K c;
                K[] key = Object2IntLinkedOpenHashMap.this.key;
                int[] value = Object2IntLinkedOpenHashMap.this.value;
                for (;;) {
                    pos = ((last = pos) + 1) & mask;
                    for (;;) {
                        if ((c = key[pos]) == null) {
                            key[last] = null;
                            return;
                        }
                        slot = HashCommon.mix(c.hashCode()) & mask;
                        if (last <= pos ? last >= slot || slot > pos : last >= slot && slot > pos) break;
                        pos = (pos + 1) & mask;
                    }
                    key[last] = c;
                    value[last] = value[pos];
                    if (next == pos) next = last;
                    if (prev == pos) prev = last;
                    fixPointers(pos, last);
                }
            }
        }

        public int skip(int n) {
            int i = n;
            while (i-- != 0 && hasNext()) nextEntry();
            return n - i - 1;
        }

        public int back(int n) {
            int i = n;
            while (i-- != 0 && hasPrevious()) previousEntry();
            return n - i - 1;
        }

        public void set(Object2IntMap.Entry<K> ok) {
            throw new UnsupportedOperationException();
        }

        public void add(Object2IntMap.Entry<K> ok) {
            throw new UnsupportedOperationException();
        }
    }

    /** Its entries, a new entry object for each. */
    final class EntryIterator extends MapIterator<Consumer<? super Object2IntMap.Entry<K>>> implements ObjectListIterator<Object2IntMap.Entry<K>> {
        private MapEntry entry;

        public EntryIterator() {}

        public EntryIterator(K from) {
            super(from);
        }

        @Override
        final void acceptOnIndex(Consumer<? super Object2IntMap.Entry<K>> action, int index) {
            action.accept(new MapEntry(index));
        }

        @Override
        public MapEntry next() {
            return entry = new MapEntry(nextEntry());
        }

        @Override
        public MapEntry previous() {
            return entry = new MapEntry(previousEntry());
        }

        @Override
        public void remove() {
            super.remove();
            entry.index = -1;
        }
    }

    /** Its entries, one entry object given again and again, moved from slot to slot. */
    final class FastEntryIterator extends MapIterator<Consumer<? super Object2IntMap.Entry<K>>> implements ObjectListIterator<Object2IntMap.Entry<K>> {
        final MapEntry entry = new MapEntry();

        public FastEntryIterator() {}

        public FastEntryIterator(K from) {
            super(from);
        }

        @Override
        final void acceptOnIndex(Consumer<? super Object2IntMap.Entry<K>> action, int index) {
            entry.index = index;
            action.accept(entry);
        }

        @Override
        public MapEntry next() {
            entry.index = nextEntry();
            return entry;
        }

        @Override
        public MapEntry previous() {
            entry.index = previousEntry();
            return entry;
        }
    }

    /** Its entries as a set, in their order: what it holds and takes out is asked of the table. */
    final class MapEntrySet extends AbstractObjectSortedSet<Object2IntMap.Entry<K>> implements Object2IntSortedMap.FastSortedEntrySet<K> {
        private MapEntrySet() {}

        @Override
        public ObjectBidirectionalIterator<Object2IntMap.Entry<K>> iterator() {
            return new EntryIterator();
        }

        /** fastutil's is its own over the iterator (ObjectSpliterators.asSpliterator): not modelled. */
        @Override
        public ObjectSpliterator<Object2IntMap.Entry<K>> spliterator() {
            throw new UnsupportedOperationException("fastutil's spliterator of a linked hash map's entries isn't modelled (horizon-port-neoforge)");
        }

        @Override
        public java.util.Comparator<? super Object2IntMap.Entry<K>> comparator() {
            return null;
        }

        @Override
        public ObjectSortedSet<Object2IntMap.Entry<K>> subSet(Object2IntMap.Entry<K> fromElement, Object2IntMap.Entry<K> toElement) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ObjectSortedSet<Object2IntMap.Entry<K>> headSet(Object2IntMap.Entry<K> toElement) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ObjectSortedSet<Object2IntMap.Entry<K>> tailSet(Object2IntMap.Entry<K> fromElement) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object2IntMap.Entry<K> first() {
            if (size == 0) throw new NoSuchElementException();
            return new MapEntry(Object2IntLinkedOpenHashMap.this.first);
        }

        @Override
        public Object2IntMap.Entry<K> last() {
            if (size == 0) throw new NoSuchElementException();
            return new MapEntry(Object2IntLinkedOpenHashMap.this.last);
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean contains(Object o) {
            if (!(o instanceof Map.Entry)) return false;
            Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
            if (e.getValue() == null || !(e.getValue() instanceof Integer)) return false;
            K k = (K) e.getKey();
            int v = ((Integer) e.getValue()).intValue();
            if (k == null) return containsNullKey && value[n] == v;
            K curr;
            K[] key = Object2IntLinkedOpenHashMap.this.key;
            int pos;
            if ((curr = key[pos = HashCommon.mix(k.hashCode()) & mask]) == null) return false;
            if (k.equals(curr)) return value[pos] == v;
            while (true) {
                if ((curr = key[pos = (pos + 1) & mask]) == null) return false;
                if (k.equals(curr)) return value[pos] == v;
            }
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean remove(Object o) {
            if (!(o instanceof Map.Entry)) return false;
            Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
            if (e.getValue() == null || !(e.getValue() instanceof Integer)) return false;
            K k = (K) e.getKey();
            int v = ((Integer) e.getValue()).intValue();
            if (k == null) {
                if (containsNullKey && value[n] == v) {
                    removeNullEntry();
                    return true;
                }
                return false;
            }
            K curr;
            K[] key = Object2IntLinkedOpenHashMap.this.key;
            int pos;
            if ((curr = key[pos = HashCommon.mix(k.hashCode()) & mask]) == null) return false;
            if (curr.equals(k)) {
                if (value[pos] == v) {
                    removeEntry(pos);
                    return true;
                }
                return false;
            }
            while (true) {
                if ((curr = key[pos = (pos + 1) & mask]) == null) return false;
                if (curr.equals(k)) {
                    if (value[pos] == v) {
                        removeEntry(pos);
                        return true;
                    }
                }
            }
        }

        @Override
        public int size() {
            return size;
        }

        @Override
        public void clear() {
            Object2IntLinkedOpenHashMap.this.clear();
        }

        @Override
        public ObjectListIterator<Object2IntMap.Entry<K>> iterator(Object2IntMap.Entry<K> from) {
            return new EntryIterator(from.getKey());
        }

        @Override
        public ObjectListIterator<Object2IntMap.Entry<K>> fastIterator() {
            return new FastEntryIterator();
        }

        @Override
        public ObjectListIterator<Object2IntMap.Entry<K>> fastIterator(Object2IntMap.Entry<K> from) {
            return new FastEntryIterator(from.getKey());
        }

        @Override
        public void forEach(Consumer<? super Object2IntMap.Entry<K>> consumer) {
            for (int i = size, curr, next = Object2IntLinkedOpenHashMap.this.first; i-- != 0;) {
                curr = next;
                next = (int) link[curr];
                consumer.accept(new MapEntry(curr));
            }
        }

        @Override
        public void fastForEach(Consumer<? super Object2IntMap.Entry<K>> consumer) {
            MapEntry entry = new MapEntry();
            for (int i = size, curr, next = Object2IntLinkedOpenHashMap.this.first; i-- != 0;) {
                curr = next;
                next = (int) link[curr];
                entry.index = curr;
                consumer.accept(entry);
            }
        }
    }

    @Override
    public Object2IntSortedMap.FastSortedEntrySet<K> object2IntEntrySet() {
        if (entries == null) entries = new MapEntrySet();
        return entries;
    }

    /** fastutil's is a view of its keys (its KeySet): not modelled. */
    @Override
    public ObjectSortedSet<K> keySet() {
        throw new UnsupportedOperationException("fastutil's keys of a linked hash map (Object2IntLinkedOpenHashMap.keySet) aren't modelled (horizon-port-neoforge)");
    }

    /** fastutil's is a view of its values (an anonymous AbstractIntCollection): not modelled. */
    @Override
    public it.unimi.dsi.fastutil.ints.IntCollection values() {
        throw new UnsupportedOperationException("fastutil's values of a linked hash map (Object2IntLinkedOpenHashMap.values) aren't modelled (horizon-port-neoforge)");
    }

    @SuppressWarnings("unchecked")
    protected void rehash(int newN) {
        K[] key = this.key;
        int[] value = this.value;
        int mask = newN - 1;
        K[] newKey = (K[]) new Object[newN + 1];
        int[] newValue = new int[newN + 1];
        int i = first, prev = -1, newPrev = -1, t, pos;
        long[] link = this.link;
        long[] newLink = new long[newN + 1];
        first = -1;
        for (int j = size; j-- != 0;) {
            if (key[i] == null) pos = newN;
            else {
                pos = HashCommon.mix(key[i].hashCode()) & mask;
                while (newKey[pos] != null) pos = (pos + 1) & mask;
            }
            newKey[pos] = key[i];
            newValue[pos] = value[i];
            if (prev != -1) {
                newLink[newPrev] ^= (newLink[newPrev] ^ (pos & 0xFFFFFFFFL)) & 0xFFFFFFFFL;
                newLink[pos] ^= (newLink[pos] ^ ((newPrev & 0xFFFFFFFFL) << 32)) & 0xFFFFFFFF00000000L;
                newPrev = pos;
            } else {
                newPrev = first = pos;
                newLink[pos] = -1L;
            }
            t = i;
            i = (int) link[i];
            prev = t;
        }
        this.link = newLink;
        this.last = newPrev;
        if (newPrev != -1) newLink[newPrev] |= 0xFFFFFFFFL;
        n = newN;
        this.mask = mask;
        maxFill = HashCommon.maxFill(n, f);
        this.key = newKey;
        this.value = newValue;
    }

    /** As fastutil's (Object.clone, its tables and links cloned, its views not); refused for a subclass, whose clone would be of its own class. */
    @Override
    public Object2IntLinkedOpenHashMap<K> clone() {
        if (getClass() != Object2IntLinkedOpenHashMap.class) throw new UnsupportedOperationException("cloning a subclass of fastutil's Object2IntLinkedOpenHashMap isn't modelled (horizon-port-neoforge)");
        return new Object2IntLinkedOpenHashMap<>(this, true);
    }

    /** The sum of each key's hash xored with its value; a key that is the map itself counts the hash before it, as fastutil's code does. */
    @Override
    public int hashCode() {
        int h = 0;
        for (int j = realSize(), i = 0, t = 0; j-- != 0;) {
            while (key[i] == null) i++;
            if (this != key[i]) t = key[i].hashCode();
            t ^= value[i];
            h += t;
            i++;
        }
        if (containsNullKey) h += value[n];
        return h;
    }
}
