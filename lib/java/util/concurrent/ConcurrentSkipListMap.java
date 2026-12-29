package java.util.concurrent;

import java.io.Serializable;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * The model of java.util.concurrent.ConcurrentSkipListMap: thread-safe sorted map built on a randomized
 * skip list with an internal monitor for writes, non-null keys and values, weakly consistent iterators (which never
 * throw ConcurrentModificationException), immutable entry snapshots, and write-through subMap/descending views.
 */
public class ConcurrentSkipListMap<K, V> extends AbstractMap<K, V> implements ConcurrentNavigableMap<K, V>, Cloneable, Serializable {
    private static final int MAX_HEIGHT = 32;

    private static final class SkipNode<K, V> {
        final K key;
        volatile V val;
        final SkipNode<K, V>[] forward;
        volatile SkipNode<K, V> prev0;

        @SuppressWarnings("unchecked")
        SkipNode(K key, V val, int height) {
            this.key = key;
            this.val = val;
            this.forward = (SkipNode<K, V>[]) new SkipNode<?, ?>[height];
        }
    }

    private final transient Object guard = new Object();
    private final Comparator<? super K> order;
    private final SkipNode<K, V> sentinel;
    private volatile SkipNode<K, V> tailNode;
    private int currentHeight = 1;
    private int count;
    private long rngState = 0x9e3779b97f4a7c15L;

    public ConcurrentSkipListMap() {
        this.order = null;
        this.sentinel = new SkipNode<>(null, null, MAX_HEIGHT);
    }

    public ConcurrentSkipListMap(Comparator<? super K> comparator) {
        this.order = comparator;
        this.sentinel = new SkipNode<>(null, null, MAX_HEIGHT);
    }

    public ConcurrentSkipListMap(Map<? extends K, ? extends V> m) {
        this();
        putAll(m);
    }

    public ConcurrentSkipListMap(SortedMap<K, ? extends V> m) {
        this.order = m.comparator();
        this.sentinel = new SkipNode<>(null, null, MAX_HEIGHT);
        putAll(m);
    }

    @SuppressWarnings("unchecked")
    int compareKeys(Object a, Object b) {
        Objects.requireNonNull(a);
        Objects.requireNonNull(b);
        if (order != null) return order.compare((K) a, (K) b);
        return ((Comparable<? super K>) a).compareTo((K) b);
    }

    private int drawHeight() {
        long x = rngState;
        x ^= x << 13;
        x ^= x >>> 7;
        x ^= x << 17;
        rngState = x;
        int h = 1;
        while (h < MAX_HEIGHT && (x & 1L) == 0L) {
            h++;
            x >>>= 1;
        }
        return h;
    }

    /** Finds the node strictly less than key (or sentinel) and fills preds[0..currentHeight-1] if non-null. */
    private SkipNode<K, V> findPredecessorLocked(Object key, SkipNode<K, V>[] preds) {
        SkipNode<K, V> cur = sentinel;
        for (int lvl = currentHeight - 1; lvl >= 0; lvl--) {
            SkipNode<K, V> next = cur.forward[lvl];
            while (next != null && compareKeys(next.key, key) < 0) {
                cur = next;
                next = cur.forward[lvl];
            }
            if (preds != null) preds[lvl] = cur;
        }
        return cur;
    }

    private SkipNode<K, V> findNodeLocked(Object key) {
        SkipNode<K, V> pred = findPredecessorLocked(key, null);
        SkipNode<K, V> cand = pred.forward[0];
        if (cand != null && compareKeys(cand.key, key) == 0) return cand;
        return null;
    }

    @SuppressWarnings("unchecked")
    private V insertLocked(K key, V value, boolean onlyIfAbsent) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);
        SkipNode<K, V>[] preds = (SkipNode<K, V>[]) new SkipNode<?, ?>[MAX_HEIGHT];
        SkipNode<K, V> pred = findPredecessorLocked(key, preds);
        SkipNode<K, V> existing = pred.forward[0];
        if (existing != null && compareKeys(existing.key, key) == 0) {
            V old = existing.val;
            if (!onlyIfAbsent) existing.val = value;
            return old;
        }
        int h = drawHeight();
        if (h > currentHeight) {
            for (int lvl = currentHeight; lvl < h; lvl++) preds[lvl] = sentinel;
            currentHeight = h;
        }
        SkipNode<K, V> fresh = new SkipNode<>(key, value, h);
        for (int lvl = 0; lvl < h; lvl++) {
            fresh.forward[lvl] = preds[lvl].forward[lvl];
            preds[lvl].forward[lvl] = fresh;
        }
        fresh.prev0 = (pred == sentinel) ? null : pred;
        SkipNode<K, V> after = fresh.forward[0];
        if (after != null) after.prev0 = fresh;
        else tailNode = fresh;
        count++;
        return null;
    }

    @SuppressWarnings("unchecked")
    private V removeNodeLocked(Object key, Object expectedVal) {
        Objects.requireNonNull(key);
        SkipNode<K, V>[] preds = (SkipNode<K, V>[]) new SkipNode<?, ?>[MAX_HEIGHT];
        SkipNode<K, V> pred = findPredecessorLocked(key, preds);
        SkipNode<K, V> target = pred.forward[0];
        if (target == null || compareKeys(target.key, key) != 0) return null;
        V curVal = target.val;
        if (expectedVal != null && !expectedVal.equals(curVal)) return null;
        target.val = null;
        for (int lvl = 0; lvl < currentHeight; lvl++) {
            if (preds[lvl].forward[lvl] != target) break;
            preds[lvl].forward[lvl] = target.forward[lvl];
        }
        SkipNode<K, V> after = target.forward[0];
        if (after != null) after.prev0 = target.prev0;
        else tailNode = target.prev0;
        while (currentHeight > 1 && sentinel.forward[currentHeight - 1] == null) {
            currentHeight--;
        }
        count--;
        return curVal;
    }

    @Override
    public ConcurrentSkipListMap<K, V> clone() {
        ConcurrentSkipListMap<K, V> copy = new ConcurrentSkipListMap<>(order);
        copy.putAll(this);
        return copy;
    }

    @Override
    public boolean containsKey(Object key) {
        return get(key) != null;
    }

    @Override
    public V get(Object key) {
        Objects.requireNonNull(key);
        synchronized (guard) {
            SkipNode<K, V> n = findNodeLocked(key);
            return n == null ? null : n.val;
        }
    }

    @Override
    public V getOrDefault(Object key, V defaultValue) {
        V v = get(key);
        return v == null ? defaultValue : v;
    }

    @Override
    public V put(K key, V value) {
        synchronized (guard) {
            return insertLocked(key, value, false);
        }
    }

    @Override
    public V putIfAbsent(K key, V value) {
        synchronized (guard) {
            return insertLocked(key, value, true);
        }
    }

    @Override
    public V remove(Object key) {
        synchronized (guard) {
            return removeNodeLocked(key, null);
        }
    }

    @Override
    public boolean remove(Object key, Object value) {
        Objects.requireNonNull(key);
        if (value == null) return false;
        synchronized (guard) {
            return removeNodeLocked(key, value) != null;
        }
    }

    @Override
    public boolean replace(K key, V oldValue, V newValue) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(oldValue);
        Objects.requireNonNull(newValue);
        synchronized (guard) {
            SkipNode<K, V> n = findNodeLocked(key);
            if (n == null || !oldValue.equals(n.val)) return false;
            n.val = newValue;
            return true;
        }
    }

    @Override
    public V replace(K key, V value) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);
        synchronized (guard) {
            SkipNode<K, V> n = findNodeLocked(key);
            if (n == null) return null;
            V old = n.val;
            n.val = value;
            return old;
        }
    }

    @Override
    public boolean containsValue(Object value) {
        Objects.requireNonNull(value);
        for (SkipNode<K, V> cur = sentinel.forward[0]; cur != null; cur = cur.forward[0]) {
            V v = cur.val;
            if (v != null && value.equals(v)) return true;
        }
        return false;
    }

    @Override
    public int size() {
        synchronized (guard) {
            return count;
        }
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public void clear() {
        synchronized (guard) {
            for (SkipNode<K, V> cur = sentinel.forward[0]; cur != null; cur = cur.forward[0]) {
                cur.val = null;
            }
            for (int lvl = 0; lvl < MAX_HEIGHT; lvl++) sentinel.forward[lvl] = null;
            tailNode = null;
            currentHeight = 1;
            count = 0;
        }
    }

    @Override
    public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(mappingFunction);
        V cur = get(key);
        if (cur != null) return cur;
        V created = mappingFunction.apply(key);
        if (created == null) return null;
        V prev = putIfAbsent(key, created);
        return prev != null ? prev : created;
    }

    @Override
    public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(remappingFunction);
        while (true) {
            V old = get(key);
            if (old == null) return null;
            V next = remappingFunction.apply(key, old);
            if (next != null) {
                if (replace(key, old, next)) return next;
            } else {
                if (remove(key, old)) return null;
            }
        }
    }

    @Override
    public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(remappingFunction);
        while (true) {
            V old = get(key);
            V next = remappingFunction.apply(key, old);
            if (next != null) {
                if (old == null) {
                    if (putIfAbsent(key, next) == null) return next;
                } else {
                    if (replace(key, old, next)) return next;
                }
            } else {
                if (old == null || remove(key, old)) return null;
            }
        }
    }

    @Override
    public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);
        Objects.requireNonNull(remappingFunction);
        while (true) {
            V old = get(key);
            if (old == null) {
                if (putIfAbsent(key, value) == null) return value;
            } else {
                V next = remappingFunction.apply(old, value);
                if (next != null) {
                    if (replace(key, old, next)) return next;
                } else {
                    if (remove(key, old)) return null;
                }
            }
        }
    }

    @Override
    public Comparator<? super K> comparator() {
        return order;
    }

    @Override
    public V putFirst(K k, V v) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V putLast(K k, V v) {
        throw new UnsupportedOperationException();
    }

    private Entry<K, V> snapshot(SkipNode<K, V> node) {
        if (node == null) return null;
        V v = node.val;
        return v == null ? null : new SimpleImmutableEntry<>(node.key, v);
    }

    @Override
    public Entry<K, V> firstEntry() {
        synchronized (guard) {
            return snapshot(sentinel.forward[0]);
        }
    }

    @Override
    public Entry<K, V> lastEntry() {
        synchronized (guard) {
            return snapshot(tailNode);
        }
    }

    @Override
    public K firstKey() {
        Entry<K, V> e = firstEntry();
        if (e == null) throw new NoSuchElementException();
        return e.getKey();
    }

    @Override
    public K lastKey() {
        Entry<K, V> e = lastEntry();
        if (e == null) throw new NoSuchElementException();
        return e.getKey();
    }

    @Override
    public Entry<K, V> pollFirstEntry() {
        synchronized (guard) {
            SkipNode<K, V> first = sentinel.forward[0];
            if (first == null) return null;
            K k = first.key;
            V v = removeNodeLocked(k, null);
            return v == null ? null : new SimpleImmutableEntry<>(k, v);
        }
    }

    @Override
    public Entry<K, V> pollLastEntry() {
        synchronized (guard) {
            SkipNode<K, V> last = tailNode;
            if (last == null) return null;
            K k = last.key;
            V v = removeNodeLocked(k, null);
            return v == null ? null : new SimpleImmutableEntry<>(k, v);
        }
    }

    private SkipNode<K, V> findNearLocked(K key, int mode) {
        // mode: -2 = lower (<), -1 = floor (<=), +1 = ceiling (>=), +2 = higher (>)
        SkipNode<K, V> pred = findPredecessorLocked(key, null);
        SkipNode<K, V> next = pred.forward[0];
        if (mode < 0) {
            if (mode == -1 && next != null && compareKeys(next.key, key) == 0) return next;
            return pred == sentinel ? null : pred;
        }
        if (next == null) return null;
        if (mode == 2 && compareKeys(next.key, key) == 0) return next.forward[0];
        return next;
    }

    @Override public Entry<K, V> lowerEntry(K key) { Objects.requireNonNull(key); synchronized (guard) { return snapshot(findNearLocked(key, -2)); } }
    @Override public K lowerKey(K key) { Entry<K, V> e = lowerEntry(key); return e == null ? null : e.getKey(); }
    @Override public Entry<K, V> floorEntry(K key) { Objects.requireNonNull(key); synchronized (guard) { return snapshot(findNearLocked(key, -1)); } }
    @Override public K floorKey(K key) { Entry<K, V> e = floorEntry(key); return e == null ? null : e.getKey(); }
    @Override public Entry<K, V> ceilingEntry(K key) { Objects.requireNonNull(key); synchronized (guard) { return snapshot(findNearLocked(key, 1)); } }
    @Override public K ceilingKey(K key) { Entry<K, V> e = ceilingEntry(key); return e == null ? null : e.getKey(); }
    @Override public Entry<K, V> higherEntry(K key) { Objects.requireNonNull(key); synchronized (guard) { return snapshot(findNearLocked(key, 2)); } }
    @Override public K higherKey(K key) { Entry<K, V> e = higherEntry(key); return e == null ? null : e.getKey(); }

    @Override
    public void forEach(BiConsumer<? super K, ? super V> action) {
        Objects.requireNonNull(action);
        for (Entry<K, V> e : entrySet()) {
            action.accept(e.getKey(), e.getValue());
        }
    }

    @Override
    public void replaceAll(BiFunction<? super K, ? super V, ? extends V> function) {
        Objects.requireNonNull(function);
        for (Entry<K, V> e : entrySet()) {
            K k = e.getKey();
            V old = e.getValue();
            while (true) {
                V next = Objects.requireNonNull(function.apply(k, old));
                if (replace(k, old, next)) break;
                old = get(k);
                if (old == null) break;
            }
        }
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof Map<?, ?> other)) return false;
        try {
            for (Entry<K, V> e : entrySet()) {
                if (!e.getValue().equals(other.get(e.getKey()))) return false;
            }
            for (Entry<?, ?> e : other.entrySet()) {
                Object k = e.getKey(), v = e.getValue();
                if (k == null || v == null || !v.equals(get(k))) return false;
            }
            return true;
        } catch (ClassCastException | NullPointerException unused) {
            return false;
        }
    }

    @Override public NavigableSet<K> keySet() { return new SkipKeySet<>(this); }
    @Override public NavigableSet<K> navigableKeySet() { return new SkipKeySet<>(this); }
    @Override public NavigableSet<K> descendingKeySet() { return descendingMap().navigableKeySet(); }

    @Override
    public Collection<V> values() {
        return new AbstractCollection<V>() {
            @Override public int size() { return ConcurrentSkipListMap.this.size(); }
            @Override public boolean isEmpty() { return ConcurrentSkipListMap.this.isEmpty(); }
            @Override public boolean contains(Object o) { return ConcurrentSkipListMap.this.containsValue(o); }
            @Override public void clear() { ConcurrentSkipListMap.this.clear(); }
            @Override public Iterator<V> iterator() {
                Iterator<Entry<K, V>> it = entrySet().iterator();
                return new Iterator<V>() {
                    @Override public boolean hasNext() { return it.hasNext(); }
                    @Override public V next() { return it.next().getValue(); }
                    @Override public void remove() { it.remove(); }
                };
            }
        };
    }

    @Override
    public Set<Entry<K, V>> entrySet() {
        return new AbstractSet<Entry<K, V>>() {
            @Override public int size() { return ConcurrentSkipListMap.this.size(); }
            @Override public boolean isEmpty() { return ConcurrentSkipListMap.this.isEmpty(); }
            @Override public void clear() { ConcurrentSkipListMap.this.clear(); }
            @Override public boolean contains(Object o) {
                if (!(o instanceof Entry<?, ?> e)) return false;
                Object k = e.getKey(), v = e.getValue();
                if (k == null || v == null) return false;
                V got = ConcurrentSkipListMap.this.get(k);
                return got != null && v.equals(got);
            }
            @Override public boolean remove(Object o) {
                if (!(o instanceof Entry<?, ?> e)) return false;
                Object k = e.getKey(), v = e.getValue();
                return k != null && v != null && ConcurrentSkipListMap.this.remove(k, v);
            }
            @Override public Iterator<Entry<K, V>> iterator() {
                return new WeakSkipEntryIter(null, false, null, false, false);
            }
        };
    }

    @Override
    public ConcurrentNavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
        Objects.requireNonNull(fromKey);
        Objects.requireNonNull(toKey);
        return new SubSkipMap<>(this, fromKey, fromInclusive, toKey, toInclusive, false);
    }

    @Override
    public ConcurrentNavigableMap<K, V> headMap(K toKey, boolean inclusive) {
        Objects.requireNonNull(toKey);
        return new SubSkipMap<>(this, null, false, toKey, inclusive, false);
    }

    @Override
    public ConcurrentNavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
        Objects.requireNonNull(fromKey);
        return new SubSkipMap<>(this, fromKey, inclusive, null, false, false);
    }

    @Override public ConcurrentNavigableMap<K, V> subMap(K fromKey, K toKey) { return subMap(fromKey, true, toKey, false); }
    @Override public ConcurrentNavigableMap<K, V> headMap(K toKey) { return headMap(toKey, false); }
    @Override public ConcurrentNavigableMap<K, V> tailMap(K fromKey) { return tailMap(fromKey, true); }

    @Override
    public ConcurrentNavigableMap<K, V> descendingMap() {
        return new SubSkipMap<>(this, null, false, null, false, true);
    }

    /** Weakly consistent entry iterator advancing by key order so concurrent deletions never fail or stall. */
    private final class WeakSkipEntryIter implements Iterator<Entry<K, V>> {
        private final K lo;
        private final boolean loInc;
        private final K hi;
        private final boolean hiInc;
        private final boolean descending;
        private Entry<K, V> upcoming;
        private K lastKey;

        WeakSkipEntryIter(K lo, boolean loInc, K hi, boolean hiInc, boolean descending) {
            this.lo = lo;
            this.loInc = loInc;
            this.hi = hi;
            this.hiInc = hiInc;
            this.descending = descending;
            this.upcoming = findInitial();
        }

        private boolean inBounds(K k) {
            if (lo != null) {
                int c = compareKeys(k, lo);
                if (c < 0 || (c == 0 && !loInc)) return false;
            }
            if (hi != null) {
                int c = compareKeys(k, hi);
                if (c > 0 || (c == 0 && !hiInc)) return false;
            }
            return true;
        }

        private Entry<K, V> findInitial() {
            Entry<K, V> e;
            if (!descending) {
                e = (lo == null) ? firstEntry() : (loInc ? ceilingEntry(lo) : higherEntry(lo));
            } else {
                e = (hi == null) ? lastEntry() : (hiInc ? floorEntry(hi) : lowerEntry(hi));
            }
            return (e != null && inBounds(e.getKey())) ? e : null;
        }

        @Override
        public boolean hasNext() {
            return upcoming != null;
        }

        @Override
        public Entry<K, V> next() {
            Entry<K, V> cur = upcoming;
            if (cur == null) throw new NoSuchElementException();
            lastKey = cur.getKey();
            Entry<K, V> nxt = descending ? lowerEntry(lastKey) : higherEntry(lastKey);
            upcoming = (nxt != null && inBounds(nxt.getKey())) ? nxt : null;
            return cur;
        }

        @Override
        public void remove() {
            K k = lastKey;
            if (k == null) throw new IllegalStateException();
            lastKey = null;
            ConcurrentSkipListMap.this.remove(k);
        }
    }

    /** NavigableSet view over any ConcurrentNavigableMap's keys (used by keySet and ConcurrentSkipListSet). */
    static final class SkipKeySet<K, V> extends AbstractSet<K> implements NavigableSet<K> {
        final ConcurrentNavigableMap<K, V> map;

        SkipKeySet(ConcurrentNavigableMap<K, V> map) {
            this.map = map;
        }

        @Override public int size() { return map.size(); }
        @Override public boolean isEmpty() { return map.isEmpty(); }
        @Override public boolean contains(Object o) { return map.containsKey(o); }
        @Override public boolean remove(Object o) { return map.remove(o) != null; }
        @Override public void clear() { map.clear(); }
        @Override public K lower(K e) { return map.lowerKey(e); }
        @Override public K floor(K e) { return map.floorKey(e); }
        @Override public K ceiling(K e) { return map.ceilingKey(e); }
        @Override public K higher(K e) { return map.higherKey(e); }
        @Override public Comparator<? super K> comparator() { return map.comparator(); }
        @Override public K first() { return map.firstKey(); }
        @Override public K last() { return map.lastKey(); }
        @Override public K pollFirst() { Entry<K, V> e = map.pollFirstEntry(); return e == null ? null : e.getKey(); }
        @Override public K pollLast() { Entry<K, V> e = map.pollLastEntry(); return e == null ? null : e.getKey(); }
        @Override public NavigableSet<K> subSet(K f, boolean fi, K t, boolean ti) { return new SkipKeySet<>(map.subMap(f, fi, t, ti)); }
        @Override public NavigableSet<K> headSet(K t, boolean ti) { return new SkipKeySet<>(map.headMap(t, ti)); }
        @Override public NavigableSet<K> tailSet(K f, boolean fi) { return new SkipKeySet<>(map.tailMap(f, fi)); }
        @Override public SortedSet<K> subSet(K f, K t) { return subSet(f, true, t, false); }
        @Override public SortedSet<K> headSet(K t) { return headSet(t, false); }
        @Override public SortedSet<K> tailSet(K f) { return tailSet(f, true); }
        @Override public NavigableSet<K> descendingSet() { return new SkipKeySet<>(map.descendingMap()); }
        @Override public Iterator<K> descendingIterator() { return descendingSet().iterator(); }

        @Override
        public Iterator<K> iterator() {
            Iterator<Entry<K, V>> it = map.entrySet().iterator();
            return new Iterator<K>() {
                @Override public boolean hasNext() { return it.hasNext(); }
                @Override public K next() { return it.next().getKey(); }
                @Override public void remove() { it.remove(); }
            };
        }

        @Override
        public Spliterator<K> spliterator() {
            int chars = Spliterator.CONCURRENT | Spliterator.DISTINCT | Spliterator.NONNULL | Spliterator.ORDERED | Spliterator.SORTED;
            return new Spliterators.AbstractSpliterator<K>(Long.MAX_VALUE, chars) {
                private final Iterator<K> it = iterator();
                @Override public boolean tryAdvance(java.util.function.Consumer<? super K> action) {
                    Objects.requireNonNull(action);
                    if (!it.hasNext()) return false;
                    action.accept(it.next());
                    return true;
                }
                @Override public Comparator<? super K> getComparator() { return map.comparator(); }
            };
        }
    }

    /** Unified bounded and/or reversed ConcurrentNavigableMap view over ConcurrentSkipListMap. */
    private static final class SubSkipMap<K, V> extends AbstractMap<K, V> implements ConcurrentNavigableMap<K, V>, Serializable {
        private final ConcurrentSkipListMap<K, V> root;
        private final K lo;
        private final boolean loInc;
        private final K hi;
        private final boolean hiInc;
        private final boolean reversed;

        SubSkipMap(ConcurrentSkipListMap<K, V> root, K lo, boolean loInc, K hi, boolean hiInc, boolean reversed) {
            if (lo != null && hi != null && root.compareKeys(lo, hi) > 0) {
                throw new IllegalArgumentException("inconsistent range");
            }
            this.root = root;
            this.lo = lo;
            this.loInc = loInc;
            this.hi = hi;
            this.hiInc = hiInc;
            this.reversed = reversed;
        }

        private boolean tooLow(Object key) {
            if (lo == null) return false;
            int c = root.compareKeys(key, lo);
            return c < 0 || (c == 0 && !loInc);
        }

        private boolean tooHigh(Object key) {
            if (hi == null) return false;
            int c = root.compareKeys(key, hi);
            return c > 0 || (c == 0 && !hiInc);
        }

        private boolean inBounds(Object key) {
            return !tooLow(key) && !tooHigh(key);
        }

        private void requireInBounds(Object key) {
            if (!inBounds(key)) throw new IllegalArgumentException("key out of range");
        }

        private Entry<K, V> filter(Entry<K, V> e) {
            return (e != null && inBounds(e.getKey())) ? e : null;
        }

        @Override public boolean containsKey(Object key) { Objects.requireNonNull(key); return inBounds(key) && root.containsKey(key); }
        @Override public V get(Object key) { Objects.requireNonNull(key); return inBounds(key) ? root.get(key) : null; }
        @Override public V put(K key, V value) { requireInBounds(key); return root.put(key, value); }
        @Override public V remove(Object key) { Objects.requireNonNull(key); return inBounds(key) ? root.remove(key) : null; }
        @Override public V putIfAbsent(K key, V value) { requireInBounds(key); return root.putIfAbsent(key, value); }
        @Override public boolean remove(Object key, Object value) { Objects.requireNonNull(key); return inBounds(key) && root.remove(key, value); }
        @Override public boolean replace(K key, V oldV, V newV) { requireInBounds(key); return root.replace(key, oldV, newV); }
        @Override public V replace(K key, V value) { requireInBounds(key); return root.replace(key, value); }
        @Override public V putFirst(K k, V v) { throw new UnsupportedOperationException(); }
        @Override public V putLast(K k, V v) { throw new UnsupportedOperationException(); }

        @Override
        public int size() {
            int n = 0;
            for (Iterator<Entry<K, V>> it = entrySet().iterator(); it.hasNext(); it.next()) {
                if (++n == Integer.MAX_VALUE) break;
            }
            return n;
        }

        @Override public boolean isEmpty() { return !entrySet().iterator().hasNext(); }

        @Override
        public void clear() {
            for (Iterator<Entry<K, V>> it = entrySet().iterator(); it.hasNext(); ) {
                it.next();
                it.remove();
            }
        }

        @Override
        public Comparator<? super K> comparator() {
            Comparator<? super K> c = root.comparator();
            return reversed ? Collections.reverseOrder(c) : c;
        }

        private Entry<K, V> lowestEntry() {
            Entry<K, V> e = (lo == null) ? root.firstEntry() : (loInc ? root.ceilingEntry(lo) : root.higherEntry(lo));
            return filter(e);
        }

        private Entry<K, V> highestEntry() {
            Entry<K, V> e = (hi == null) ? root.lastEntry() : (hiInc ? root.floorEntry(hi) : root.lowerEntry(hi));
            return filter(e);
        }

        @Override public Entry<K, V> firstEntry() { return reversed ? highestEntry() : lowestEntry(); }
        @Override public Entry<K, V> lastEntry() { return reversed ? lowestEntry() : highestEntry(); }
        @Override public K firstKey() { Entry<K, V> e = firstEntry(); if (e == null) throw new NoSuchElementException(); return e.getKey(); }
        @Override public K lastKey() { Entry<K, V> e = lastEntry(); if (e == null) throw new NoSuchElementException(); return e.getKey(); }

        @Override
        public Entry<K, V> pollFirstEntry() {
            while (true) {
                Entry<K, V> e = firstEntry();
                if (e == null) return null;
                if (root.remove(e.getKey(), e.getValue())) return e;
            }
        }

        @Override
        public Entry<K, V> pollLastEntry() {
            while (true) {
                Entry<K, V> e = lastEntry();
                if (e == null) return null;
                if (root.remove(e.getKey(), e.getValue())) return e;
            }
        }

        private Entry<K, V> absLower(K key) {
            if (tooHigh(key)) return highestEntry();
            return filter(root.lowerEntry(key));
        }

        private Entry<K, V> absFloor(K key) {
            if (tooHigh(key)) return highestEntry();
            return filter(root.floorEntry(key));
        }

        private Entry<K, V> absCeiling(K key) {
            if (tooLow(key)) return lowestEntry();
            return filter(root.ceilingEntry(key));
        }

        private Entry<K, V> absHigher(K key) {
            if (tooLow(key)) return lowestEntry();
            return filter(root.higherEntry(key));
        }

        @Override public Entry<K, V> lowerEntry(K key) { Objects.requireNonNull(key); return reversed ? absHigher(key) : absLower(key); }
        @Override public K lowerKey(K key) { Entry<K, V> e = lowerEntry(key); return e == null ? null : e.getKey(); }
        @Override public Entry<K, V> floorEntry(K key) { Objects.requireNonNull(key); return reversed ? absCeiling(key) : absFloor(key); }
        @Override public K floorKey(K key) { Entry<K, V> e = floorEntry(key); return e == null ? null : e.getKey(); }
        @Override public Entry<K, V> ceilingEntry(K key) { Objects.requireNonNull(key); return reversed ? absFloor(key) : absCeiling(key); }
        @Override public K ceilingKey(K key) { Entry<K, V> e = ceilingEntry(key); return e == null ? null : e.getKey(); }
        @Override public Entry<K, V> higherEntry(K key) { Objects.requireNonNull(key); return reversed ? absLower(key) : absHigher(key); }
        @Override public K higherKey(K key) { Entry<K, V> e = higherEntry(key); return e == null ? null : e.getKey(); }

        private SubSkipMap<K, V> narrow(K fromKey, boolean fromInc, K toKey, boolean toInc) {
            if (reversed) {
                K tk = fromKey; boolean ti = fromInc;
                fromKey = toKey; fromInc = toInc;
                toKey = tk; toInc = ti;
            }
            if (fromKey != null) {
                if (tooLow(fromKey) || tooHigh(fromKey)) throw new IllegalArgumentException("key out of range");
            } else {
                fromKey = lo;
                fromInc = loInc;
            }
            if (toKey != null) {
                if (tooLow(toKey) || tooHigh(toKey)) throw new IllegalArgumentException("key out of range");
            } else {
                toKey = hi;
                toInc = hiInc;
            }
            return new SubSkipMap<>(root, fromKey, fromInc, toKey, toInc, reversed);
        }

        @Override public ConcurrentNavigableMap<K, V> subMap(K f, boolean fi, K t, boolean ti) { Objects.requireNonNull(f); Objects.requireNonNull(t); return narrow(f, fi, t, ti); }
        @Override public ConcurrentNavigableMap<K, V> headMap(K t, boolean ti) { Objects.requireNonNull(t); return narrow(null, false, t, ti); }
        @Override public ConcurrentNavigableMap<K, V> tailMap(K f, boolean fi) { Objects.requireNonNull(f); return narrow(f, fi, null, false); }
        @Override public ConcurrentNavigableMap<K, V> subMap(K f, K t) { return subMap(f, true, t, false); }
        @Override public ConcurrentNavigableMap<K, V> headMap(K t) { return headMap(t, false); }
        @Override public ConcurrentNavigableMap<K, V> tailMap(K f) { return tailMap(f, true); }
        @Override public ConcurrentNavigableMap<K, V> descendingMap() { return new SubSkipMap<>(root, lo, loInc, hi, hiInc, !reversed); }
        @Override public NavigableSet<K> keySet() { return new SkipKeySet<>(this); }
        @Override public NavigableSet<K> navigableKeySet() { return new SkipKeySet<>(this); }
        @Override public NavigableSet<K> descendingKeySet() { return descendingMap().navigableKeySet(); }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return new AbstractSet<Entry<K, V>>() {
                @Override public int size() { return SubSkipMap.this.size(); }
                @Override public boolean isEmpty() { return SubSkipMap.this.isEmpty(); }
                @Override public void clear() { SubSkipMap.this.clear(); }
                @Override public boolean contains(Object o) {
                    if (!(o instanceof Entry<?, ?> e)) return false;
                    Object k = e.getKey(), v = e.getValue();
                    if (k == null || v == null || !inBounds(k)) return false;
                    V got = root.get(k);
                    return got != null && v.equals(got);
                }
                @Override public boolean remove(Object o) {
                    if (!(o instanceof Entry<?, ?> e)) return false;
                    Object k = e.getKey(), v = e.getValue();
                    return k != null && v != null && inBounds(k) && root.remove(k, v);
                }
                @Override public Iterator<Entry<K, V>> iterator() {
                    return root.new WeakSkipEntryIter(lo, loInc, hi, hiInc, reversed);
                }
            };
        }
    }
}
