package java.util;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Clean-room model of java.util.LinkedHashMap layered over HashMap's cell array with parallel prev/next index arrays.
 * Avoids doubly-linked object cycles while supporting O(1) insertion/access ordering, putFirst/putLast,
 * removeEldestEntry, zero-allocation entry iteration, and a live reversed() SequencedMap view.
 */
public class LinkedHashMap<K, V> extends HashMap<K, V> implements SequencedMap<K, V> {
    transient int[] orderPrev;
    transient int[] orderNext;
    transient int oldest = NONE;
    transient int newest = NONE;
    final boolean byAccess;

    private transient SequencedSet<K> linkedKeys;
    private transient SequencedCollection<V> linkedValues;
    private transient SequencedSet<Map.Entry<K, V>> linkedEntries;
    private transient SequencedMap<K, V> reversedView;

    public LinkedHashMap(int initialCapacity, float loadFactor) {
        super(initialCapacity, loadFactor);
        this.byAccess = false;
    }

    public LinkedHashMap(int initialCapacity) {
        super(initialCapacity);
        this.byAccess = false;
    }

    public LinkedHashMap() {
        super();
        this.byAccess = false;
    }

    public LinkedHashMap(Map<? extends K, ? extends V> m) {
        super();
        this.byAccess = false;
        insertAllFrom(m, false);
    }

    public LinkedHashMap(int initialCapacity, float loadFactor, boolean accessOrder) {
        super(initialCapacity, loadFactor);
        this.byAccess = accessOrder;
    }

    public static <K, V> LinkedHashMap<K, V> newLinkedHashMap(int numMappings) {
        if (numMappings < 0) {
            throw new IllegalArgumentException("Negative number of mappings: ".concat(Integer.toString(numMappings)));
        }
        return new LinkedHashMap<>(capacityFor(numMappings));
    }

    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return false;
    }

    @Override
    void onSlotPoolGrown(int newCap) {
        int[] oldP = orderPrev;
        int oldCap = oldP == null ? 0 : oldP.length;
        int[] np = new int[newCap];
        int[] nn = new int[newCap];
        if (oldCap > 0) {
            System.arraycopy(oldP, 0, np, 0, oldCap);
            System.arraycopy(orderNext, 0, nn, 0, oldCap);
        }
        orderPrev = np;
        orderNext = nn;
    }

    private void linkAtFront(int slot) {
        int first = oldest;
        orderPrev[slot] = NONE;
        orderNext[slot] = first;
        if (first == NONE) newest = slot;
        else orderPrev[first] = slot;
        oldest = slot;
    }

    private void linkAtBack(int slot) {
        int last = newest;
        orderPrev[slot] = last;
        orderNext[slot] = NONE;
        if (last == NONE) oldest = slot;
        else orderNext[last] = slot;
        newest = slot;
    }

    private void unlinkOrder(int slot) {
        int[] prevArr = orderPrev;
        int[] nextArr = orderNext;
        int p = prevArr[slot];
        int n = nextArr[slot];
        if (p == NONE) oldest = n;
        else nextArr[p] = n;
        if (n == NONE) newest = p;
        else prevArr[n] = p;
        prevArr[slot] = NONE;
        nextArr[slot] = NONE;
    }

    private void moveToFront(int slot) {
        if (oldest != slot) {
            unlinkOrder(slot);
            linkAtFront(slot);
            revision++;
        }
    }

    private void moveToBack(int slot) {
        if (newest != slot) {
            unlinkOrder(slot);
            linkAtBack(slot);
            revision++;
        }
    }

    private void evictIfNeeded(boolean allowEvict) {
        if (allowEvict) {
            int first = oldest;
            if (first != NONE && removeEldestEntry(cells[first])) {
                deleteLiveSlot(first);
            }
        }
    }

    @Override
    void onSlotAdded(int slot, boolean atFront, boolean allowEvict) {
        if (atFront) linkAtFront(slot);
        else linkAtBack(slot);
        evictIfNeeded(allowEvict);
    }

    @Override
    void onSlotAccessed(int slot) {
        if (byAccess) moveToBack(slot);
    }

    @Override
    void onSlotDeleted(int slot) {
        unlinkOrder(slot);
    }

    @Override
    void onMapCleared() {
        oldest = NONE;
        newest = NONE;
    }

    @Override
    void resetSubState() {
        orderPrev = null;
        orderNext = null;
        oldest = NONE;
        newest = NONE;
        linkedKeys = null;
        linkedValues = null;
        linkedEntries = null;
        reversedView = null;
    }

    @Override
    public V putFirst(K k, V v) {
        int h = spreadHash(k);
        int existing = findSlot(h, k);
        if (existing != NONE) {
            Cell<K, V> c = cells[existing];
            V prior = c.value;
            c.value = v;
            moveToFront(existing);
            return prior;
        }
        insertPositioned(k, v, true);
        return null;
    }

    @Override
    public V putLast(K k, V v) {
        int h = spreadHash(k);
        int existing = findSlot(h, k);
        if (existing != NONE) {
            Cell<K, V> c = cells[existing];
            V prior = c.value;
            c.value = v;
            moveToBack(existing);
            return prior;
        }
        insertPositioned(k, v, false);
        return null;
    }

    private void insertPositioned(K key, V value, boolean atFront) {
        int[] tbl = buckets;
        if (tbl == null) tbl = growBuckets();
        int h = spreadHash(key);
        int idx = h & (tbl.length - 1);
        int cur = tbl[idx];
        int created;
        if (cur == NONE) {
            created = allocSlot(h, key, value, NONE);
            tbl[idx] = created;
        } else {
            int[] next = slotNext;
            int prev = NONE;
            int walked = 0;
            while (cur != NONE) {
                walked++;
                prev = cur;
                cur = next[cur];
            }
            created = allocSlot(h, key, value, NONE);
            slotNext[prev] = created;
            if (walked >= 8 && tbl.length < 64) growBuckets();
        }
        revision++;
        int n = entryCount + 1;
        entryCount = n;
        if (n > growAt) growBuckets();
        onSlotAdded(created, atFront, true);
    }

    @Override
    public boolean containsValue(Object value) {
        int s = oldest;
        if (s == NONE) return false;
        Cell<K, V>[] cs = cells;
        int[] next = orderNext;
        while (s != NONE) {
            if (Objects.equals(cs[s].value, value)) return true;
            s = next[s];
        }
        return false;
    }

    @Override
    public V get(Object key) {
        int s = findSlot(spreadHash(key), key);
        if (s == NONE) return null;
        if (byAccess) moveToBack(s);
        return cells[s].value;
    }

    @Override
    public V getOrDefault(Object key, V defaultValue) {
        int s = findSlot(spreadHash(key), key);
        if (s == NONE) return defaultValue;
        if (byAccess) moveToBack(s);
        return cells[s].value;
    }

    @Override
    public void clear() {
        super.clear();
        oldest = NONE;
        newest = NONE;
    }

    @Override
    public Map.Entry<K, V> firstEntry() {
        int s = oldest;
        if (s == NONE) return null;
        Cell<K, V> c = cells[s];
        return new jdk.internal.util.NullableKeyValueHolder<>(c.key, c.value);
    }

    @Override
    public Map.Entry<K, V> lastEntry() {
        int s = newest;
        if (s == NONE) return null;
        Cell<K, V> c = cells[s];
        return new jdk.internal.util.NullableKeyValueHolder<>(c.key, c.value);
    }

    @Override
    public Map.Entry<K, V> pollFirstEntry() {
        int s = oldest;
        if (s == NONE) return null;
        Cell<K, V> c = cells[s];
        Map.Entry<K, V> copy = new jdk.internal.util.NullableKeyValueHolder<>(c.key, c.value);
        deleteLiveSlot(s);
        return copy;
    }

    @Override
    public Map.Entry<K, V> pollLastEntry() {
        int s = newest;
        if (s == NONE) return null;
        Cell<K, V> c = cells[s];
        Map.Entry<K, V> copy = new jdk.internal.util.NullableKeyValueHolder<>(c.key, c.value);
        deleteLiveSlot(s);
        return copy;
    }

    K oldestKey() {
        int s = oldest;
        if (s == NONE) throw new NoSuchElementException();
        return cells[s].key;
    }

    K newestKey() {
        int s = newest;
        if (s == NONE) throw new NoSuchElementException();
        return cells[s].key;
    }

    @Override
    public void forEach(BiConsumer<? super K, ? super V> action) {
        Objects.requireNonNull(action);
        int s = oldest;
        if (s == NONE) return;
        int before = revision;
        Cell<K, V>[] cs = cells;
        int[] next = orderNext;
        while (s != NONE) {
            Cell<K, V> c = cs[s];
            action.accept(c.key, c.value);
            s = next[s];
        }
        if (revision != before) throw new ConcurrentModificationException();
    }

    @Override
    public void replaceAll(BiFunction<? super K, ? super V, ? extends V> function) {
        Objects.requireNonNull(function);
        int s = oldest;
        if (s == NONE) return;
        int before = revision;
        Cell<K, V>[] cs = cells;
        int[] next = orderNext;
        while (s != NONE) {
            Cell<K, V> c = cs[s];
            c.value = function.apply(c.key, c.value);
            s = next[s];
        }
        if (revision != before) throw new ConcurrentModificationException();
    }

    @Override
    public Set<K> keySet() {
        return sequencedKeySet();
    }

    @Override
    public SequencedSet<K> sequencedKeySet() {
        SequencedSet<K> ks = linkedKeys;
        if (ks == null) {
            ks = new OrderKeyView(false);
            linkedKeys = ks;
        }
        return ks;
    }

    @Override
    public Collection<V> values() {
        return sequencedValues();
    }

    @Override
    public SequencedCollection<V> sequencedValues() {
        SequencedCollection<V> vs = linkedValues;
        if (vs == null) {
            vs = new OrderValueView(false);
            linkedValues = vs;
        }
        return vs;
    }

    @Override
    public Set<Map.Entry<K, V>> entrySet() {
        return sequencedEntrySet();
    }

    @Override
    public SequencedSet<Map.Entry<K, V>> sequencedEntrySet() {
        SequencedSet<Map.Entry<K, V>> es = linkedEntries;
        if (es == null) {
            es = new OrderEntryView(false);
            linkedEntries = es;
        }
        return es;
    }

    @Override
    public SequencedMap<K, V> reversed() {
        SequencedMap<K, V> rv = reversedView;
        if (rv == null) {
            rv = new ReversedOrderMap();
            reversedView = rv;
        }
        return rv;
    }

    private abstract class OrderCursor<T> implements Iterator<T> {
        final Cell<K, V>[] cs;
        final int[] links;
        int upcoming;
        int lastSlot = NONE;
        int expectedRev;

        OrderCursor(boolean reverse) {
            this.expectedRev = revision;
            this.cs = cells;
            this.links = reverse ? orderPrev : orderNext;
            this.upcoming = reverse ? newest : oldest;
        }

        @Override
        public final boolean hasNext() {
            return upcoming != NONE;
        }

        final Cell<K, V> stepCell() {
            if (revision != expectedRev) throw new ConcurrentModificationException();
            int s = upcoming;
            if (s == NONE) throw new NoSuchElementException();
            lastSlot = s;
            upcoming = links[s];
            return cs[s];
        }

        @Override
        public final void remove() {
            int s = lastSlot;
            if (s == NONE) throw new IllegalStateException();
            if (revision != expectedRev) throw new ConcurrentModificationException();
            lastSlot = NONE;
            deleteLiveSlot(s);
            expectedRev = revision;
        }
    }

    private final class OrderKeyView extends AbstractSet<K> implements SequencedSet<K> {
        private final boolean reverse;

        OrderKeyView(boolean reverse) {
            this.reverse = reverse;
        }

        @Override
        public int size() {
            return entryCount;
        }

        @Override
        public void clear() {
            LinkedHashMap.this.clear();
        }

        @Override
        public boolean contains(Object o) {
            return containsKey(o);
        }

        @Override
        public boolean remove(Object o) {
            return unlinkByKey(spreadHash(o), o, null, false) != null;
        }

        @Override
        public Iterator<K> iterator() {
            return new OrderCursor<K>(reverse) {
                @Override
                public K next() {
                    return stepCell().key;
                }
            };
        }

        @Override
        public void forEach(Consumer<? super K> action) {
            Objects.requireNonNull(action);
            int s = reverse ? newest : oldest;
            if (s == NONE) return;
            int before = revision;
            Cell<K, V>[] cs = cells;
            int[] links = reverse ? orderPrev : orderNext;
            while (s != NONE) {
                action.accept(cs[s].key);
                s = links[s];
            }
            if (revision != before) throw new ConcurrentModificationException();
        }

        @Override
        public Spliterator<K> spliterator() {
            return Spliterators.spliterator(this, Spliterator.SIZED | Spliterator.ORDERED | Spliterator.DISTINCT);
        }

        @Override
        public K getFirst() {
            return reverse ? newestKey() : oldestKey();
        }

        @Override
        public K getLast() {
            return reverse ? oldestKey() : newestKey();
        }

        @Override
        public K removeFirst() {
            Map.Entry<K, V> e = reverse ? pollLastEntry() : pollFirstEntry();
            if (e == null) throw new NoSuchElementException();
            return e.getKey();
        }

        @Override
        public K removeLast() {
            Map.Entry<K, V> e = reverse ? pollFirstEntry() : pollLastEntry();
            if (e == null) throw new NoSuchElementException();
            return e.getKey();
        }

        @Override
        public SequencedSet<K> reversed() {
            return reverse ? LinkedHashMap.this.sequencedKeySet() : new OrderKeyView(true);
        }
    }

    private final class OrderValueView extends AbstractCollection<V> implements SequencedCollection<V> {
        private final boolean reverse;

        OrderValueView(boolean reverse) {
            this.reverse = reverse;
        }

        @Override
        public int size() {
            return entryCount;
        }

        @Override
        public void clear() {
            LinkedHashMap.this.clear();
        }

        @Override
        public boolean contains(Object o) {
            return containsValue(o);
        }

        @Override
        public Iterator<V> iterator() {
            return new OrderCursor<V>(reverse) {
                @Override
                public V next() {
                    return stepCell().value;
                }
            };
        }

        @Override
        public void forEach(Consumer<? super V> action) {
            Objects.requireNonNull(action);
            int s = reverse ? newest : oldest;
            if (s == NONE) return;
            int before = revision;
            Cell<K, V>[] cs = cells;
            int[] links = reverse ? orderPrev : orderNext;
            while (s != NONE) {
                action.accept(cs[s].value);
                s = links[s];
            }
            if (revision != before) throw new ConcurrentModificationException();
        }

        @Override
        public Spliterator<V> spliterator() {
            return Spliterators.spliterator(this, Spliterator.SIZED | Spliterator.ORDERED);
        }

        @Override
        public V getFirst() {
            int s = reverse ? newest : oldest;
            if (s == NONE) throw new NoSuchElementException();
            return cells[s].value;
        }

        @Override
        public V getLast() {
            int s = reverse ? oldest : newest;
            if (s == NONE) throw new NoSuchElementException();
            return cells[s].value;
        }

        @Override
        public V removeFirst() {
            Map.Entry<K, V> e = reverse ? pollLastEntry() : pollFirstEntry();
            if (e == null) throw new NoSuchElementException();
            return e.getValue();
        }

        @Override
        public V removeLast() {
            Map.Entry<K, V> e = reverse ? pollFirstEntry() : pollLastEntry();
            if (e == null) throw new NoSuchElementException();
            return e.getValue();
        }

        @Override
        public SequencedCollection<V> reversed() {
            return reverse ? LinkedHashMap.this.sequencedValues() : new OrderValueView(true);
        }
    }

    private final class OrderEntryView extends AbstractSet<Map.Entry<K, V>> implements SequencedSet<Map.Entry<K, V>> {
        private final boolean reverse;

        OrderEntryView(boolean reverse) {
            this.reverse = reverse;
        }

        @Override
        public int size() {
            return entryCount;
        }

        @Override
        public void clear() {
            LinkedHashMap.this.clear();
        }

        @Override
        public boolean contains(Object o) {
            if (!(o instanceof Map.Entry<?, ?> e)) return false;
            Cell<K, V> c = findCell(spreadHash(e.getKey()), e.getKey());
            return c != null && Objects.equals(c.value, e.getValue());
        }

        @Override
        public boolean remove(Object o) {
            if (!(o instanceof Map.Entry<?, ?> e)) return false;
            return LinkedHashMap.this.remove(e.getKey(), e.getValue());
        }

        @Override
        public Iterator<Map.Entry<K, V>> iterator() {
            return new OrderCursor<Map.Entry<K, V>>(reverse) {
                @Override
                public Map.Entry<K, V> next() {
                    return stepCell();
                }
            };
        }

        @Override
        public void forEach(Consumer<? super Map.Entry<K, V>> action) {
            Objects.requireNonNull(action);
            int s = reverse ? newest : oldest;
            if (s == NONE) return;
            int before = revision;
            Cell<K, V>[] cs = cells;
            int[] links = reverse ? orderPrev : orderNext;
            while (s != NONE) {
                action.accept(cs[s]);
                s = links[s];
            }
            if (revision != before) throw new ConcurrentModificationException();
        }

        @Override
        public Spliterator<Map.Entry<K, V>> spliterator() {
            return Spliterators.spliterator(this, Spliterator.SIZED | Spliterator.ORDERED | Spliterator.DISTINCT);
        }

        @Override
        public Map.Entry<K, V> getFirst() {
            int s = reverse ? newest : oldest;
            if (s == NONE) throw new NoSuchElementException();
            return cells[s];
        }

        @Override
        public Map.Entry<K, V> getLast() {
            int s = reverse ? oldest : newest;
            if (s == NONE) throw new NoSuchElementException();
            return cells[s];
        }

        @Override
        public Map.Entry<K, V> removeFirst() {
            Map.Entry<K, V> e = reverse ? pollLastEntry() : pollFirstEntry();
            if (e == null) throw new NoSuchElementException();
            return e;
        }

        @Override
        public Map.Entry<K, V> removeLast() {
            Map.Entry<K, V> e = reverse ? pollFirstEntry() : pollLastEntry();
            if (e == null) throw new NoSuchElementException();
            return e;
        }

        @Override
        public SequencedSet<Map.Entry<K, V>> reversed() {
            return reverse ? LinkedHashMap.this.sequencedEntrySet() : new OrderEntryView(true);
        }
    }

    /** Reversed SequencedMap view over LinkedHashMap. */
    private final class ReversedOrderMap extends AbstractMap<K, V> implements SequencedMap<K, V> {
        @Override
        public SequencedMap<K, V> reversed() {
            return LinkedHashMap.this;
        }

        @Override
        public int size() {
            return LinkedHashMap.this.size();
        }

        @Override
        public boolean isEmpty() {
            return LinkedHashMap.this.isEmpty();
        }

        @Override
        public boolean containsKey(Object key) {
            return LinkedHashMap.this.containsKey(key);
        }

        @Override
        public boolean containsValue(Object value) {
            return LinkedHashMap.this.containsValue(value);
        }

        @Override
        public V get(Object key) {
            return LinkedHashMap.this.get(key);
        }

        @Override
        public V getOrDefault(Object key, V defaultValue) {
            return LinkedHashMap.this.getOrDefault(key, defaultValue);
        }

        @Override
        public V put(K key, V value) {
            return LinkedHashMap.this.put(key, value);
        }

        @Override
        public V putFirst(K k, V v) {
            return LinkedHashMap.this.putLast(k, v);
        }

        @Override
        public V putLast(K k, V v) {
            return LinkedHashMap.this.putFirst(k, v);
        }

        @Override
        public V remove(Object key) {
            return LinkedHashMap.this.remove(key);
        }

        @Override
        public boolean remove(Object key, Object value) {
            return LinkedHashMap.this.remove(key, value);
        }

        @Override
        public V putIfAbsent(K key, V value) {
            return LinkedHashMap.this.putIfAbsent(key, value);
        }

        @Override
        public boolean replace(K key, V oldValue, V newValue) {
            return LinkedHashMap.this.replace(key, oldValue, newValue);
        }

        @Override
        public V replace(K key, V value) {
            return LinkedHashMap.this.replace(key, value);
        }

        @Override
        public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
            return LinkedHashMap.this.computeIfAbsent(key, mappingFunction);
        }

        @Override
        public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
            return LinkedHashMap.this.computeIfPresent(key, remappingFunction);
        }

        @Override
        public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
            return LinkedHashMap.this.compute(key, remappingFunction);
        }

        @Override
        public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
            return LinkedHashMap.this.merge(key, value, remappingFunction);
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            LinkedHashMap.this.putAll(m);
        }

        @Override
        public void clear() {
            LinkedHashMap.this.clear();
        }

        @Override
        public Map.Entry<K, V> firstEntry() {
            return LinkedHashMap.this.lastEntry();
        }

        @Override
        public Map.Entry<K, V> lastEntry() {
            return LinkedHashMap.this.firstEntry();
        }

        @Override
        public Map.Entry<K, V> pollFirstEntry() {
            return LinkedHashMap.this.pollLastEntry();
        }

        @Override
        public Map.Entry<K, V> pollLastEntry() {
            return LinkedHashMap.this.pollFirstEntry();
        }

        @Override
        public Set<K> keySet() {
            return new OrderKeyView(true);
        }

        @Override
        public SequencedSet<K> sequencedKeySet() {
            return new OrderKeyView(true);
        }

        @Override
        public Collection<V> values() {
            return new OrderValueView(true);
        }

        @Override
        public SequencedCollection<V> sequencedValues() {
            return new OrderValueView(true);
        }

        @Override
        public Set<Map.Entry<K, V>> entrySet() {
            return new OrderEntryView(true);
        }

        @Override
        public SequencedSet<Map.Entry<K, V>> sequencedEntrySet() {
            return new OrderEntryView(true);
        }

        @Override
        public boolean equals(Object o) {
            return LinkedHashMap.this.equals(o);
        }

        @Override
        public int hashCode() {
            return LinkedHashMap.this.hashCode();
        }

        @Override
        public void forEach(BiConsumer<? super K, ? super V> action) {
            Objects.requireNonNull(action);
            int s = newest;
            if (s == NONE) return;
            int before = revision;
            Cell<K, V>[] cs = cells;
            int[] prev = orderPrev;
            while (s != NONE) {
                Cell<K, V> c = cs[s];
                action.accept(c.key, c.value);
                s = prev[s];
            }
            if (revision != before) throw new ConcurrentModificationException();
        }

        @Override
        public void replaceAll(BiFunction<? super K, ? super V, ? extends V> function) {
            Objects.requireNonNull(function);
            int s = newest;
            if (s == NONE) return;
            int before = revision;
            Cell<K, V>[] cs = cells;
            int[] prev = orderPrev;
            while (s != NONE) {
                Cell<K, V> c = cs[s];
                c.value = function.apply(c.key, c.value);
                s = prev[s];
            }
            if (revision != before) throw new ConcurrentModificationException();
        }
    }
}
