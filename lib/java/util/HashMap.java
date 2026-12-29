package java.util;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Clean-room model of java.util.HashMap backed by an index-addressed cell array, parallel next-slot indices,
 * and power-of-two bucket heads. Cells carry no link pointers so entries never form reference cycles while still
 * serving directly as live Map.Entry instances with zero per-step allocation during iteration.
 * Matches the JDK's observable iteration order: hash spreading, power-of-two bucket sizes, growth limits,
 * bin splits, tail insertion for put/putIfAbsent, head insertion for computeIfAbsent/compute/merge, and pre-64
 * bin-length resizing. Bins of nine or more entries in tables of at least 64 buckets remain lists.
 */
public class HashMap<K, V> extends AbstractMap<K, V> implements Map<K, V>, Cloneable, java.io.Serializable {
    static final int INITIAL_BUCKETS = 16;
    static final int MAX_BUCKETS = 1 << 30;
    static final float STD_LOAD = 0.75f;
    static final int NONE = -1;

    /** A stored key/value entry with its spread hash; links live separately in slotNext. */
    static final class Cell<K, V> implements Map.Entry<K, V> {
        final int hash;
        final K key;
        V value;

        Cell(int hash, K key, V value) {
            this.hash = hash;
            this.key = key;
            this.value = value;
        }

        @Override
        public K getKey() {
            return key;
        }

        @Override
        public V getValue() {
            return value;
        }

        @Override
        public V setValue(V newValue) {
            V old = value;
            value = newValue;
            return old;
        }

        @Override
        public boolean equals(Object o) {
            if (o == this) return true;
            return o instanceof Map.Entry<?, ?> e && Objects.equals(key, e.getKey()) && Objects.equals(value, e.getValue());
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(key) ^ Objects.hashCode(value);
        }

        @Override
        public String toString() {
            return String.valueOf(key).concat("=").concat(String.valueOf(value));
        }
    }

    transient int[] buckets;
    transient Cell<K, V>[] cells;
    transient int[] slotNext;

    transient int allocated;
    transient int freeHead = NONE;
    transient int entryCount;
    transient int revision;
    transient int growAt;
    transient int pendingCap;
    final float loadRatio;

    transient Set<Map.Entry<K, V>> entriesView;

    public HashMap(int initialCapacity, float loadFactor) {
        if (initialCapacity < 0) {
            throw new IllegalArgumentException("Illegal initial capacity: ".concat(Integer.toString(initialCapacity)));
        }
        if (initialCapacity > MAX_BUCKETS) initialCapacity = MAX_BUCKETS;
        if (loadFactor <= 0 || Float.isNaN(loadFactor)) {
            throw new IllegalArgumentException("Illegal load factor: ".concat(Float.toString(loadFactor)));
        }
        this.loadRatio = loadFactor;
        this.pendingCap = ceilPow2(initialCapacity);
    }

    public HashMap(int initialCapacity) {
        this(initialCapacity, STD_LOAD);
    }

    public HashMap() {
        this.loadRatio = STD_LOAD;
    }

    public HashMap(Map<? extends K, ? extends V> m) {
        this.loadRatio = STD_LOAD;
        insertAllFrom(m, false);
    }

    public static <K, V> HashMap<K, V> newHashMap(int numMappings) {
        if (numMappings < 0) {
            throw new IllegalArgumentException("Negative number of mappings: ".concat(Integer.toString(numMappings)));
        }
        return new HashMap<>(capacityFor(numMappings));
    }

    static int capacityFor(int expected) {
        if (expected <= 0) return 0;
        long needed = ((long) expected * 4L + 2L) / 3L;
        return needed >= MAX_BUCKETS ? MAX_BUCKETS : (int) needed;
    }

    static int ceilPow2(int n) {
        if (n <= 1) return 1;
        if (n >= MAX_BUCKETS) return MAX_BUCKETS;
        return 1 << (32 - Integer.numberOfLeadingZeros(n - 1));
    }

    static int spreadHash(Object key) {
        if (key == null) return 0;
        int h = key.hashCode();
        return h ^ (h >>> 16);
    }

    static boolean keysMatch(Object a, Object b) {
        return a == b || (a != null && a.equals(b));
    }

    /** How many entries a table of the given bucket count holds before doubling. */
    int limitFor(int bins) {
        if (bins >= MAX_BUCKETS) return Integer.MAX_VALUE;
        double scaled = (double) bins * (double) loadRatio;
        return scaled >= (double) MAX_BUCKETS ? Integer.MAX_VALUE : (int) scaled;
    }

    /** Smallest power-of-two bucket count that fits the given number of entries at loadRatio. */
    int binsFor(int entries) {
        double raw = (double) entries / (double) loadRatio;
        if (raw >= (double) MAX_BUCKETS) return MAX_BUCKETS;
        int whole = (int) raw;
        return ceilPow2((double) whole < raw ? whole + 1 : whole);
    }

    // Lifecycle hooks overridden by LinkedHashMap to maintain encounter/access order.
    void onSlotPoolGrown(int newCap) {}

    void onSlotAdded(int slot, boolean atFront, boolean allowEvict) {}

    void onSlotAccessed(int slot) {}

    void onSlotDeleted(int slot) {}

    void onMapCleared() {}

    void resetSubState() {}

    @SuppressWarnings("unchecked")
    private void growSlotPool(int newCap) {
        Cell<K, V>[] oldCells = cells;
        int oldCap = oldCells == null ? 0 : oldCells.length;
        Cell<K, V>[] nc = (Cell<K, V>[]) new Cell<?, ?>[newCap];
        int[] nn = new int[newCap];
        if (oldCap > 0) {
            System.arraycopy(oldCells, 0, nc, 0, oldCap);
            System.arraycopy(slotNext, 0, nn, 0, oldCap);
        }
        cells = nc;
        slotNext = nn;
        onSlotPoolGrown(newCap);
    }

    int allocSlot(int hash, K key, V value, int next) {
        int s;
        int fh = freeHead;
        if (fh != NONE) {
            s = fh;
            freeHead = slotNext[s];
        } else {
            Cell<K, V>[] cs = cells;
            int idx = allocated;
            if (cs == null) {
                int cap = INITIAL_BUCKETS;
                int[] tbl = buckets;
                if (tbl != null && tbl.length > cap) cap = Math.min(tbl.length, 256);
                growSlotPool(cap);
            } else if (idx == cs.length) {
                growSlotPool(cs.length << 1);
            }
            s = idx;
            allocated = idx + 1;
        }
        cells[s] = new Cell<>(hash, key, value);
        slotNext[s] = next;
        return s;
    }

    void releaseSlot(int s) {
        cells[s] = null;
        slotNext[s] = freeHead;
        freeHead = s;
    }

    int[] growBuckets() {
        int[] old = buckets;
        int oldCap = old == null ? 0 : old.length;
        int newCap;
        if (oldCap == 0) {
            int req = pendingCap;
            if (req > 0) {
                newCap = req;
                pendingCap = 0;
                growAt = limitFor(newCap);
            } else {
                newCap = INITIAL_BUCKETS;
                growAt = (int) (STD_LOAD * INITIAL_BUCKETS);
            }
            int[] fresh = new int[newCap];
            Arrays.fill(fresh, NONE);
            buckets = fresh;
            if (cells == null) {
                growSlotPool(Math.min(Math.max(INITIAL_BUCKETS, newCap), 256));
            }
            return fresh;
        }
        if (oldCap >= MAX_BUCKETS) {
            growAt = Integer.MAX_VALUE;
            return old;
        }
        newCap = oldCap << 1;
        growAt = limitFor(newCap);
        int[] fresh = new int[newCap];
        Arrays.fill(fresh, NONE);
        Cell<K, V>[] cs = cells;
        int[] next = slotNext;
        int mask = newCap - 1;
        for (int b = 0; b < oldCap; b++) {
            int s = old[b];
            if (s == NONE) continue;
            if (next[s] == NONE) {
                fresh[cs[s].hash & mask] = s;
                continue;
            }
            int stayFirst = NONE, stayLast = NONE;
            int moveFirst = NONE, moveLast = NONE;
            while (s != NONE) {
                int following = next[s];
                next[s] = NONE;
                if ((cs[s].hash & oldCap) == 0) {
                    if (stayLast == NONE) stayFirst = s;
                    else next[stayLast] = s;
                    stayLast = s;
                } else {
                    if (moveLast == NONE) moveFirst = s;
                    else next[moveLast] = s;
                    moveLast = s;
                }
                s = following;
            }
            fresh[b] = stayFirst;
            fresh[b + oldCap] = moveFirst;
        }
        buckets = fresh;
        return fresh;
    }

    int findSlot(int hash, Object key) {
        int[] tbl = buckets;
        if (tbl == null || entryCount == 0) return NONE;
        int s = tbl[hash & (tbl.length - 1)];
        if (s == NONE) return NONE;
        Cell<K, V>[] cs = cells;
        int[] next = slotNext;
        while (s != NONE) {
            Cell<K, V> c = cs[s];
            if (c.hash == hash && keysMatch(c.key, key)) return s;
            s = next[s];
        }
        return NONE;
    }

    Cell<K, V> findCell(int hash, Object key) {
        int[] tbl = buckets;
        if (tbl == null || entryCount == 0) return null;
        int s = tbl[hash & (tbl.length - 1)];
        if (s == NONE) return null;
        Cell<K, V>[] cs = cells;
        int[] next = slotNext;
        while (s != NONE) {
            Cell<K, V> c = cs[s];
            if (c.hash == hash && keysMatch(c.key, key)) return c;
            s = next[s];
        }
        return null;
    }

    V insertAtTail(K key, V value, boolean onlyIfAbsent, boolean allowEvict) {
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
            Cell<K, V>[] cs = cells;
            int[] next = slotNext;
            int prev = NONE;
            int walked = 0;
            while (cur != NONE) {
                Cell<K, V> c = cs[cur];
                if (c.hash == h && keysMatch(c.key, key)) {
                    V prior = c.value;
                    if (!onlyIfAbsent || prior == null) c.value = value;
                    onSlotAccessed(cur);
                    return prior;
                }
                walked++;
                prev = cur;
                cur = next[cur];
            }
            created = allocSlot(h, key, value, NONE);
            slotNext[prev] = created;
            // Resize small tables when a bin reaches 9 entries, matching the JDK's pre-treeify expansion.
            if (walked >= 8 && tbl.length < 64) growBuckets();
        }
        revision++;
        int n = entryCount + 1;
        entryCount = n;
        if (n > growAt) growBuckets();
        onSlotAdded(created, false, allowEvict);
        return null;
    }

    Cell<K, V> unlinkByKey(int hash, Object key, Object expectedValue, boolean checkValue) {
        int[] tbl = buckets;
        if (tbl == null || entryCount == 0) return null;
        int idx = hash & (tbl.length - 1);
        int cur = tbl[idx];
        if (cur == NONE) return null;
        Cell<K, V>[] cs = cells;
        int[] next = slotNext;
        int prev = NONE;
        while (cur != NONE) {
            Cell<K, V> c = cs[cur];
            if (c.hash == hash && keysMatch(c.key, key)) {
                if (checkValue && !Objects.equals(c.value, expectedValue)) return null;
                if (prev == NONE) tbl[idx] = next[cur];
                else next[prev] = next[cur];
                revision++;
                entryCount--;
                onSlotDeleted(cur);
                releaseSlot(cur);
                return c;
            }
            prev = cur;
            cur = next[cur];
        }
        return null;
    }

    void deleteLiveSlot(int target) {
        int[] tbl = buckets;
        Cell<K, V> c = cells[target];
        int idx = c.hash & (tbl.length - 1);
        int[] next = slotNext;
        int prev = NONE;
        int cur = tbl[idx];
        while (cur != NONE) {
            if (cur == target) {
                if (prev == NONE) tbl[idx] = next[cur];
                else next[prev] = next[cur];
                revision++;
                entryCount--;
                onSlotDeleted(cur);
                releaseSlot(cur);
                return;
            }
            prev = cur;
            cur = next[cur];
        }
    }

    private void reserveFor(int incoming) {
        if (buckets == null) {
            int want = binsFor(incoming);
            if (want > pendingCap) pendingCap = want;
        } else {
            while (incoming > growAt && buckets.length < MAX_BUCKETS) growBuckets();
        }
    }

    void insertAllFrom(Map<? extends K, ? extends V> m, boolean allowEvict) {
        int incoming = m.size();
        if (incoming == 0) return;
        reserveFor(incoming);
        for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) {
            insertAtTail(e.getKey(), e.getValue(), false, allowEvict);
        }
    }

    /** Inserts a newly computed entry at the front of bucket idx, matching the JDK's compute/merge order. */
    private void prependAtBucket(int[] tbl, int idx, int h, K key, V value, int walked) {
        int created = allocSlot(h, key, value, tbl[idx]);
        tbl[idx] = created;
        if (walked >= 7 && tbl.length < 64) growBuckets();
        revision++;
        entryCount++;
        onSlotAdded(created, false, true);
    }

    @Override
    public int size() {
        return entryCount;
    }

    @Override
    public boolean isEmpty() {
        return entryCount == 0;
    }

    @Override
    public V get(Object key) {
        Cell<K, V> c = findCell(spreadHash(key), key);
        return c == null ? null : c.value;
    }

    @Override
    public V getOrDefault(Object key, V defaultValue) {
        Cell<K, V> c = findCell(spreadHash(key), key);
        return c == null ? defaultValue : c.value;
    }

    @Override
    public boolean containsKey(Object key) {
        return findCell(spreadHash(key), key) != null;
    }

    @Override
    public V put(K key, V value) {
        return insertAtTail(key, value, false, true);
    }

    @Override
    public void putAll(Map<? extends K, ? extends V> m) {
        insertAllFrom(m, true);
    }

    @Override
    public V remove(Object key) {
        Cell<K, V> removed = unlinkByKey(spreadHash(key), key, null, false);
        return removed == null ? null : removed.value;
    }

    @Override
    public boolean remove(Object key, Object value) {
        return unlinkByKey(spreadHash(key), key, value, true) != null;
    }

    @Override
    public void clear() {
        revision++;
        int[] tbl = buckets;
        if (tbl != null && entryCount > 0) {
            Arrays.fill(tbl, NONE);
            Cell<K, V>[] cs = cells;
            int upto = allocated;
            for (int i = 0; i < upto; i++) cs[i] = null;
            allocated = 0;
            freeHead = NONE;
            entryCount = 0;
            onMapCleared();
        }
    }

    @Override
    public boolean containsValue(Object value) {
        int[] tbl = buckets;
        if (tbl == null || entryCount == 0) return false;
        Cell<K, V>[] cs = cells;
        int[] next = slotNext;
        for (int b = 0; b < tbl.length; b++) {
            for (int s = tbl[b]; s != NONE; s = next[s]) {
                if (Objects.equals(cs[s].value, value)) return true;
            }
        }
        return false;
    }

    @Override
    public V putIfAbsent(K key, V value) {
        return insertAtTail(key, value, true, true);
    }

    @Override
    public boolean replace(K key, V oldValue, V newValue) {
        int s = findSlot(spreadHash(key), key);
        if (s != NONE) {
            Cell<K, V> c = cells[s];
            if (Objects.equals(c.value, oldValue)) {
                c.value = newValue;
                onSlotAccessed(s);
                return true;
            }
        }
        return false;
    }

    @Override
    public V replace(K key, V value) {
        int s = findSlot(spreadHash(key), key);
        if (s != NONE) {
            Cell<K, V> c = cells[s];
            V prior = c.value;
            c.value = value;
            onSlotAccessed(s);
            return prior;
        }
        return null;
    }

    @Override
    public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
        Objects.requireNonNull(mappingFunction);
        int h = spreadHash(key);
        int[] tbl = buckets;
        if (tbl == null || entryCount > growAt) tbl = growBuckets();
        int idx = h & (tbl.length - 1);
        Cell<K, V>[] cs = cells;
        int[] next = slotNext;
        int found = NONE;
        int walked = 0;
        for (int s = tbl[idx]; s != NONE; s = next[s]) {
            Cell<K, V> c = cs[s];
            if (c.hash == h && keysMatch(c.key, key)) {
                found = s;
                break;
            }
            walked++;
        }
        if (found != NONE && cs[found].value != null) {
            onSlotAccessed(found);
            return cs[found].value;
        }
        int before = revision;
        V computed = mappingFunction.apply(key);
        if (before != revision) throw new ConcurrentModificationException();
        if (computed == null) return null;
        if (found != NONE) {
            cells[found].value = computed;
            onSlotAccessed(found);
            return computed;
        }
        prependAtBucket(tbl, idx, h, key, computed, walked);
        return computed;
    }

    @Override
    public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        int s = findSlot(spreadHash(key), key);
        if (s != NONE) {
            Cell<K, V> c = cells[s];
            V oldVal = c.value;
            if (oldVal != null) {
                int before = revision;
                V nextVal = remappingFunction.apply(key, oldVal);
                if (before != revision) throw new ConcurrentModificationException();
                if (nextVal != null) {
                    c.value = nextVal;
                    onSlotAccessed(s);
                    return nextVal;
                }
                deleteLiveSlot(s);
            }
        }
        return null;
    }

    @Override
    public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        int h = spreadHash(key);
        int[] tbl = buckets;
        if (tbl == null || entryCount > growAt) tbl = growBuckets();
        int idx = h & (tbl.length - 1);
        Cell<K, V>[] cs = cells;
        int[] next = slotNext;
        int found = NONE;
        int walked = 0;
        for (int s = tbl[idx]; s != NONE; s = next[s]) {
            Cell<K, V> c = cs[s];
            if (c.hash == h && keysMatch(c.key, key)) {
                found = s;
                break;
            }
            walked++;
        }
        V oldVal = found == NONE ? null : cs[found].value;
        int before = revision;
        V nextVal = remappingFunction.apply(key, oldVal);
        if (before != revision) throw new ConcurrentModificationException();
        if (found != NONE) {
            if (nextVal != null) {
                cells[found].value = nextVal;
                onSlotAccessed(found);
            } else {
                deleteLiveSlot(found);
            }
        } else if (nextVal != null) {
            prependAtBucket(tbl, idx, h, key, nextVal, walked);
        }
        return nextVal;
    }

    @Override
    public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
        Objects.requireNonNull(value);
        Objects.requireNonNull(remappingFunction);
        int h = spreadHash(key);
        int[] tbl = buckets;
        if (tbl == null || entryCount > growAt) tbl = growBuckets();
        int idx = h & (tbl.length - 1);
        Cell<K, V>[] cs = cells;
        int[] next = slotNext;
        int walked = 0;
        for (int s = tbl[idx]; s != NONE; s = next[s]) {
            Cell<K, V> c = cs[s];
            if (c.hash == h && keysMatch(c.key, key)) {
                V merged = value;
                if (c.value != null) {
                    int before = revision;
                    merged = remappingFunction.apply(c.value, value);
                    if (before != revision) throw new ConcurrentModificationException();
                }
                if (merged == null) {
                    deleteLiveSlot(s);
                } else {
                    c.value = merged;
                    onSlotAccessed(s);
                }
                return merged;
            }
            walked++;
        }
        prependAtBucket(tbl, idx, h, key, value, walked);
        return value;
    }

    @Override
    public void forEach(BiConsumer<? super K, ? super V> action) {
        Objects.requireNonNull(action);
        int[] tbl = buckets;
        if (entryCount > 0 && tbl != null) {
            int before = revision;
            Cell<K, V>[] cs = cells;
            int[] next = slotNext;
            for (int b = 0; b < tbl.length; b++) {
                for (int s = tbl[b]; s != NONE; s = next[s]) {
                    Cell<K, V> c = cs[s];
                    action.accept(c.key, c.value);
                }
            }
            if (revision != before) throw new ConcurrentModificationException();
        }
    }

    @Override
    public void replaceAll(BiFunction<? super K, ? super V, ? extends V> function) {
        Objects.requireNonNull(function);
        int[] tbl = buckets;
        if (entryCount > 0 && tbl != null) {
            int before = revision;
            Cell<K, V>[] cs = cells;
            int[] next = slotNext;
            for (int b = 0; b < tbl.length; b++) {
                for (int s = tbl[b]; s != NONE; s = next[s]) {
                    Cell<K, V> c = cs[s];
                    c.value = function.apply(c.key, c.value);
                }
            }
            if (revision != before) throw new ConcurrentModificationException();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Object clone() {
        HashMap<K, V> copy;
        try {
            copy = (HashMap<K, V>) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new InternalError(e);
        }
        copy.buckets = null;
        copy.cells = null;
        copy.slotNext = null;
        copy.allocated = 0;
        copy.freeHead = NONE;
        copy.entryCount = 0;
        copy.revision = 0;
        copy.growAt = 0;
        copy.pendingCap = 0;
        copy.keySet = null;
        copy.values = null;
        copy.entriesView = null;
        copy.resetSubState();
        copy.insertAllFrom(this, false);
        return copy;
    }

    @Override
    public Set<K> keySet() {
        Set<K> ks = keySet;
        if (ks == null) {
            ks = new BucketKeyView();
            keySet = ks;
        }
        return ks;
    }

    @Override
    public Collection<V> values() {
        Collection<V> vs = values;
        if (vs == null) {
            vs = new BucketValueView();
            values = vs;
        }
        return vs;
    }

    @Override
    public Set<Map.Entry<K, V>> entrySet() {
        Set<Map.Entry<K, V>> es = entriesView;
        if (es == null) {
            es = new BucketEntryView();
            entriesView = es;
        }
        return es;
    }

    /** Walks buckets and chains using cached array references with fail-fast revision checking. */
    private abstract class BucketCursor<T> implements Iterator<T> {
        final int[] tbl;
        final Cell<K, V>[] cs;
        final int[] next;
        int bucketIdx;
        int upcoming = NONE;
        int lastSlot = NONE;
        int expectedRev;

        BucketCursor() {
            this.expectedRev = revision;
            this.tbl = buckets;
            this.cs = cells;
            this.next = slotNext;
            if (entryCount > 0 && tbl != null) {
                int len = tbl.length;
                for (int i = 0; i < len; i++) {
                    int head = tbl[i];
                    if (head != NONE) {
                        bucketIdx = i + 1;
                        upcoming = head;
                        break;
                    }
                }
            }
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
            Cell<K, V> cell = cs[s];
            int follow = next[s];
            if (follow != NONE) {
                upcoming = follow;
            } else {
                int[] t = tbl;
                int len = t.length;
                int bi = bucketIdx;
                int found = NONE;
                while (bi < len) {
                    int head = t[bi++];
                    if (head != NONE) {
                        found = head;
                        break;
                    }
                }
                bucketIdx = bi;
                upcoming = found;
            }
            return cell;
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

    /** Non-splitting spliterator over table buckets; checks revision on advance and after forEachRemaining. */
    private abstract class BucketSpliterator<T> implements Spliterator<T> {
        int[] tbl;
        Cell<K, V>[] cs;
        int[] next;
        int bucketIdx;
        int current = NONE;
        /** How many there were as the walk began: the JDK's says so to its end (observed). */
        int atFirst;
        int expectedRev;
        boolean started;

        private void init() {
            if (!started) {
                started = true;
                expectedRev = revision;
                atFirst = entryCount;
                tbl = buckets;
                cs = cells;
                next = slotNext;
                advanceToNonEmpty();
            }
        }

        private void advanceToNonEmpty() {
            int[] t = tbl;
            if (t == null) {
                current = NONE;
                return;
            }
            int len = t.length;
            int bi = bucketIdx;
            int found = NONE;
            while (bi < len) {
                int head = t[bi++];
                if (head != NONE) {
                    found = head;
                    break;
                }
            }
            bucketIdx = bi;
            current = found;
        }

        abstract T extract(Cell<K, V> cell);

        @Override
        public boolean tryAdvance(Consumer<? super T> action) {
            Objects.requireNonNull(action);
            init();
            int s = current;
            if (s == NONE) return false;
            Cell<K, V> cell = cs[s];
            int follow = next[s];
            if (follow != NONE) current = follow;
            else advanceToNonEmpty();
            action.accept(extract(cell));
            if (revision != expectedRev) throw new ConcurrentModificationException();
            return true;
        }

        @Override
        public void forEachRemaining(Consumer<? super T> action) {
            Objects.requireNonNull(action);
            init();
            int[] localTbl = tbl;
            int s = current;
            int bi = bucketIdx;
            int len = localTbl == null ? 0 : localTbl.length;
            while (s != NONE) {
                action.accept(extract(cells[s]));
                int follow = slotNext[s];
                if (follow != NONE) {
                    s = follow;
                } else {
                    s = NONE;
                    while (bi < len) {
                        int head = localTbl[bi++];
                        if (head != NONE) {
                            s = head;
                            break;
                        }
                    }
                }
            }
            current = NONE;
            bucketIdx = bi;
            if (revision != expectedRev) throw new ConcurrentModificationException();
        }

        @Override
        public Spliterator<T> trySplit() {
            return null;
        }

        @Override
        public long estimateSize() {
            return started ? atFirst : entryCount;
        }
    }

    private final class BucketKeyView extends AbstractSet<K> {
        @Override
        public int size() {
            return entryCount;
        }

        @Override
        public void clear() {
            HashMap.this.clear();
        }

        @Override
        public boolean contains(Object o) {
            return containsKey(o);
        }

        @Override
        public boolean remove(Object key) {
            return unlinkByKey(spreadHash(key), key, null, false) != null;
        }

        @Override
        public Iterator<K> iterator() {
            return new BucketCursor<K>() {
                @Override
                public K next() {
                    return stepCell().key;
                }
            };
        }

        @Override
        public void forEach(Consumer<? super K> action) {
            Objects.requireNonNull(action);
            int[] tbl = buckets;
            if (entryCount > 0 && tbl != null) {
                int before = revision;
                Cell<K, V>[] cs = cells;
                int[] next = slotNext;
                for (int b = 0; b < tbl.length; b++) {
                    for (int s = tbl[b]; s != NONE; s = next[s]) {
                        action.accept(cs[s].key);
                    }
                }
                if (revision != before) throw new ConcurrentModificationException();
            }
        }

        @Override
        public Spliterator<K> spliterator() {
            return new BucketSpliterator<K>() {
                @Override
                K extract(Cell<K, V> cell) {
                    return cell.key;
                }

                @Override
                public int characteristics() {
                    return Spliterator.SIZED | Spliterator.DISTINCT;
                }
            };
        }
    }

    private final class BucketValueView extends AbstractCollection<V> {
        @Override
        public int size() {
            return entryCount;
        }

        @Override
        public void clear() {
            HashMap.this.clear();
        }

        @Override
        public boolean contains(Object o) {
            return containsValue(o);
        }

        @Override
        public Iterator<V> iterator() {
            return new BucketCursor<V>() {
                @Override
                public V next() {
                    return stepCell().value;
                }
            };
        }

        @Override
        public void forEach(Consumer<? super V> action) {
            Objects.requireNonNull(action);
            int[] tbl = buckets;
            if (entryCount > 0 && tbl != null) {
                int before = revision;
                Cell<K, V>[] cs = cells;
                int[] next = slotNext;
                for (int b = 0; b < tbl.length; b++) {
                    for (int s = tbl[b]; s != NONE; s = next[s]) {
                        action.accept(cs[s].value);
                    }
                }
                if (revision != before) throw new ConcurrentModificationException();
            }
        }

        @Override
        public Spliterator<V> spliterator() {
            return new BucketSpliterator<V>() {
                @Override
                V extract(Cell<K, V> cell) {
                    return cell.value;
                }

                @Override
                public int characteristics() {
                    return Spliterator.SIZED;
                }
            };
        }
    }

    private final class BucketEntryView extends AbstractSet<Map.Entry<K, V>> {
        @Override
        public int size() {
            return entryCount;
        }

        @Override
        public void clear() {
            HashMap.this.clear();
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
            return unlinkByKey(spreadHash(e.getKey()), e.getKey(), e.getValue(), true) != null;
        }

        @Override
        public Iterator<Map.Entry<K, V>> iterator() {
            return new BucketCursor<Map.Entry<K, V>>() {
                @Override
                public Map.Entry<K, V> next() {
                    return stepCell();
                }
            };
        }

        @Override
        public void forEach(Consumer<? super Map.Entry<K, V>> action) {
            Objects.requireNonNull(action);
            int[] tbl = buckets;
            if (entryCount > 0 && tbl != null) {
                int before = revision;
                Cell<K, V>[] cs = cells;
                int[] next = slotNext;
                for (int b = 0; b < tbl.length; b++) {
                    for (int s = tbl[b]; s != NONE; s = next[s]) {
                        action.accept(cs[s]);
                    }
                }
                if (revision != before) throw new ConcurrentModificationException();
            }
        }

        @Override
        public Spliterator<Map.Entry<K, V>> spliterator() {
            return new BucketSpliterator<Map.Entry<K, V>>() {
                @Override
                Map.Entry<K, V> extract(Cell<K, V> cell) {
                    return cell;
                }

                @Override
                public int characteristics() {
                    return Spliterator.SIZED | Spliterator.DISTINCT;
                }
            };
        }
    }
}
