package java.util.concurrent;

import java.io.Serializable;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.*;

/**
 * The model of java.util.concurrent.ConcurrentHashMap using striped bucket locks and lock-free reads.
 * Reads walk the volatile bucket array and volatile node chains without taking any lock, so reading never waits on
 * a computation of another key. Mutations acquire a single stripe lock; table resizes acquire all stripes in fixed
 * ascending order after releasing any single stripe lock. Bucket sizing, load threshold (3/4), pre-64 eight-node bin
 * expansion, and resize bin-splitting match the JDK's observable iteration order; bins remain linked lists.
 */
public class ConcurrentHashMap<K, V> extends AbstractMap<K, V> implements ConcurrentMap<K, V>, Serializable {
    private static final int DEFAULT_BUCKETS = 16;
    private static final int MAX_BUCKETS = 1 << 30;
    /** Few: each map makes them, and most are small. */
    private static final int STRIPE_COUNT = 8;
    private static final int STRIPE_MASK = STRIPE_COUNT - 1;
    private static final int BIN_EXPAND_LIMIT = 8;
    private static final int MIN_TREE_CAPACITY = 64;

    private static final class BucketEntry<K, V> {
        final int hash;
        final K key;
        volatile V val;
        volatile BucketEntry<K, V> link;

        BucketEntry(int hash, K key, V val, BucketEntry<K, V> link) {
            this.hash = hash;
            this.key = key;
            this.val = val;
            this.link = link;
        }
    }

    private static final class StripeLock {
        // Bucket slot currently executing a compute callback on the thread owning this stripe, or -1.
        int activeSlot = -1;
    }

    private final StripeLock[] stripes;
    private final AtomicLong totalEntries = new AtomicLong();
    private volatile BucketEntry<K, V>[] buckets;
    private volatile int growThreshold;
    private volatile int pendingCapacity;

    private transient KeySetView<K, V> cachedKeySet;
    private transient Collection<V> cachedValuesView;
    private transient Set<Map.Entry<K, V>> cachedEntrySet;

    public ConcurrentHashMap() {
        this.stripes = makeStripes();
        this.pendingCapacity = 0;
    }

    public ConcurrentHashMap(int initialCapacity) {
        this(initialCapacity, 0.75f, 1);
    }

    public ConcurrentHashMap(Map<? extends K, ? extends V> m) {
        this.stripes = makeStripes();
        this.pendingCapacity = DEFAULT_BUCKETS;
        putAll(m);
    }

    public ConcurrentHashMap(int initialCapacity, float loadFactor) {
        this(initialCapacity, loadFactor, 1);
    }

    public ConcurrentHashMap(int initialCapacity, float loadFactor, int concurrencyLevel) {
        if (loadFactor <= 0.0f || initialCapacity < 0 || concurrencyLevel <= 0) {
            throw new IllegalArgumentException();
        }
        this.stripes = makeStripes();
        if (initialCapacity < concurrencyLevel) initialCapacity = concurrencyLevel;
        long est = (long) (1.0 + (long) initialCapacity / loadFactor);
        this.pendingCapacity = (est >= MAX_BUCKETS) ? MAX_BUCKETS : ceilPow2((int) est);
    }

    private static StripeLock[] makeStripes() {
        StripeLock[] locks = new StripeLock[STRIPE_COUNT];
        for (int i = 0; i < STRIPE_COUNT; i++) locks[i] = new StripeLock();
        return locks;
    }

    private static int ceilPow2(int n) {
        if (n <= 1) return 1;
        int shift = 32 - Integer.numberOfLeadingZeros(n - 1);
        return shift >= 30 ? MAX_BUCKETS : (1 << shift);
    }

    private static int spreadHash(int h) {
        return (h ^ (h >>> 16)) & 0x7fffffff;
    }

    private static int thresholdFor(int cap) {
        return cap - (cap >>> 2);
    }

    private StripeLock stripeForSlot(int slot) {
        return stripes[slot & STRIPE_MASK];
    }

    /** Executes an action while holding every stripe lock in ascending order, guaranteeing deadlock freedom. */
    private void withAllStripes(Runnable action) {
        lockStripesFrom(0, action);
    }

    private void lockStripesFrom(int idx, Runnable action) {
        if (idx == STRIPE_COUNT) {
            action.run();
            return;
        }
        synchronized (stripes[idx]) {
            lockStripesFrom(idx + 1, action);
        }
    }

    @SuppressWarnings("unchecked")
    private BucketEntry<K, V>[] ensureBuckets() {
        BucketEntry<K, V>[] tab = buckets;
        if (tab != null) return tab;
        withAllStripes(() -> {
            if (buckets == null) {
                int cap = pendingCapacity > 0 ? pendingCapacity : DEFAULT_BUCKETS;
                buckets = (BucketEntry<K, V>[]) new BucketEntry<?, ?>[cap];
                growThreshold = thresholdFor(cap);
            }
        });
        return buckets;
    }

    /** Matches JDK presizing behavior for putAll and small-table bin overflow. */
    @SuppressWarnings("unchecked")
    private void expandForCount(int size) {
        int want = (size >= (MAX_BUCKETS >>> 1)) ? MAX_BUCKETS : ceilPow2(size + (size >>> 1) + 1);
        withAllStripes(() -> {
            BucketEntry<K, V>[] cur = buckets;
            if (cur == null) {
                int cap = Math.max(pendingCapacity, want);
                if (cap == 0) cap = DEFAULT_BUCKETS;
                cur = (BucketEntry<K, V>[]) new BucketEntry<?, ?>[cap];
                buckets = cur;
                growThreshold = thresholdFor(cap);
            }
            while (want > growThreshold && buckets.length < MAX_BUCKETS) {
                rehashLocked();
            }
        });
    }

    private void maybeGrow(int binLen) {
        BucketEntry<K, V>[] cur = buckets;
        if (cur == null) return;
        int cap = cur.length;
        if (binLen >= BIN_EXPAND_LIMIT && cap < MIN_TREE_CAPACITY) {
            expandForCount(cap << 1);
            return;
        }
        if (totalEntries.get() >= growThreshold && cap < MAX_BUCKETS) {
            withAllStripes(() -> {
                while (totalEntries.get() >= growThreshold && buckets.length < MAX_BUCKETS) {
                    rehashLocked();
                }
            });
        }
    }

    /**
     * Doubles the bucket array under all stripe locks, preserving each bin's trailing run of same-side nodes
     * and prepending earlier nodes in reverse order, matching the JDK's exact iteration order after resize.
     */
    @SuppressWarnings("unchecked")
    private void rehashLocked() {
        BucketEntry<K, V>[] oldTab = buckets;
        int oldCap = oldTab.length;
        if (oldCap >= MAX_BUCKETS) return;
        int newCap = oldCap << 1;
        BucketEntry<K, V>[] nextTab = (BucketEntry<K, V>[]) new BucketEntry<?, ?>[newCap];
        for (int i = 0; i < oldCap; i++) {
            BucketEntry<K, V> head = oldTab[i];
            if (head == null) continue;
            if (head.link == null) {
                nextTab[head.hash & (newCap - 1)] = new BucketEntry<>(head.hash, head.key, head.val, null);
                continue;
            }
            // Locate the start of the final contiguous suffix that stays on the same side.
            int runBit = head.hash & oldCap;
            BucketEntry<K, V> tailStart = head;
            for (BucketEntry<K, V> cur = head.link; cur != null; cur = cur.link) {
                int bit = cur.hash & oldCap;
                if (bit != runBit) {
                    runBit = bit;
                    tailStart = cur;
                }
            }
            // Clone the trailing run preserving its order so concurrent readers of oldTab remain undisturbed.
            BucketEntry<K, V> tailCopy = cloneChain(tailStart);
            BucketEntry<K, V> loHead = (runBit == 0) ? tailCopy : null;
            BucketEntry<K, V> hiHead = (runBit == 0) ? null : tailCopy;
            for (BucketEntry<K, V> cur = head; cur != tailStart; cur = cur.link) {
                if ((cur.hash & oldCap) == 0) {
                    loHead = new BucketEntry<>(cur.hash, cur.key, cur.val, loHead);
                } else {
                    hiHead = new BucketEntry<>(cur.hash, cur.key, cur.val, hiHead);
                }
            }
            nextTab[i] = loHead;
            nextTab[i + oldCap] = hiHead;
        }
        buckets = nextTab;
        growThreshold = thresholdFor(newCap);
    }

    private BucketEntry<K, V> cloneChain(BucketEntry<K, V> start) {
        if (start == null) return null;
        BucketEntry<K, V> head = new BucketEntry<>(start.hash, start.key, start.val, null);
        BucketEntry<K, V> tail = head;
        for (BucketEntry<K, V> cur = start.link; cur != null; cur = cur.link) {
            BucketEntry<K, V> copy = new BucketEntry<>(cur.hash, cur.key, cur.val, null);
            tail.link = copy;
            tail = copy;
        }
        return head;
    }

    @Override
    public int size() {
        long n = totalEntries.get();
        return n < 0L ? 0 : (n > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) n);
    }

    public long mappingCount() {
        long n = totalEntries.get();
        return n < 0L ? 0L : n;
    }

    @Override
    public boolean isEmpty() {
        return totalEntries.get() <= 0L;
    }

    @Override
    public V get(Object key) {
        int h = spreadHash(key.hashCode());
        BucketEntry<K, V>[] tab = buckets;
        if (tab == null) return null;
        for (BucketEntry<K, V> cur = tab[h & (tab.length - 1)]; cur != null; cur = cur.link) {
            if (cur.hash == h && (cur.key == key || key.equals(cur.key))) {
                return cur.val;
            }
        }
        return null;
    }

    @Override
    public boolean containsKey(Object key) {
        return get(key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        if (value == null) throw new NullPointerException();
        BucketEntry<K, V>[] tab = buckets;
        if (tab == null) return false;
        for (int i = 0; i < tab.length; i++) {
            for (BucketEntry<K, V> cur = tab[i]; cur != null; cur = cur.link) {
                V v = cur.val;
                if (v == value || (v != null && value.equals(v))) return true;
            }
        }
        return false;
    }

    public boolean contains(Object value) {
        return containsValue(value);
    }

    @Override
    public V put(K key, V value) {
        return insertEntry(key, value, false);
    }

    @Override
    public V putIfAbsent(K key, V value) {
        return insertEntry(key, value, true);
    }

    private V insertEntry(K key, V value, boolean onlyIfAbsent) {
        if (key == null || value == null) throw new NullPointerException();
        int h = spreadHash(key.hashCode());
        V prior = null;
        boolean added = false;
        int binLen = 0;
        while (true) {
            BucketEntry<K, V>[] tab = ensureBuckets();
            int slot = h & (tab.length - 1);
            StripeLock stripe = stripeForSlot(slot);
            synchronized (stripe) {
                if (buckets != tab) continue;
                if (stripe.activeSlot == slot) throw new IllegalStateException("Recursive update");
                BucketEntry<K, V> head = tab[slot];
                if (head == null) {
                    tab[slot] = new BucketEntry<>(h, key, value, null);
                    added = true;
                    binLen = 1;
                } else {
                    BucketEntry<K, V> cur = head;
                    BucketEntry<K, V> prev = null;
                    while (cur != null) {
                        binLen++;
                        if (cur.hash == h && (cur.key == key || key.equals(cur.key))) {
                            prior = cur.val;
                            if (!onlyIfAbsent) cur.val = value;
                            break;
                        }
                        prev = cur;
                        cur = cur.link;
                    }
                    if (cur == null) {
                        prev.link = new BucketEntry<>(h, key, value, null);
                        added = true;
                    }
                }
                break;
            }
        }
        if (added) {
            totalEntries.incrementAndGet();
            maybeGrow(binLen);
        }
        return prior;
    }

    @Override
    public void putAll(Map<? extends K, ? extends V> m) {
        expandForCount(m.size());
        for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) {
            put(e.getKey(), e.getValue());
        }
    }

    @Override
    public V remove(Object key) {
        return replaceOrDelete(key, null, null);
    }

    @Override
    public boolean remove(Object key, Object value) {
        if (key == null) throw new NullPointerException();
        return value != null && replaceOrDelete(key, null, value) != null;
    }

    @Override
    public boolean replace(K key, V oldValue, V newValue) {
        if (key == null || oldValue == null || newValue == null) throw new NullPointerException();
        return replaceOrDelete(key, newValue, oldValue) != null;
    }

    @Override
    public V replace(K key, V value) {
        if (key == null || value == null) throw new NullPointerException();
        return replaceOrDelete(key, value, null);
    }

    private V replaceOrDelete(Object key, V replacement, Object expected) {
        int h = spreadHash(key.hashCode());
        V oldVal = null;
        boolean removed = false;
        while (true) {
            BucketEntry<K, V>[] tab = buckets;
            if (tab == null) return null;
            int slot = h & (tab.length - 1);
            StripeLock stripe = stripeForSlot(slot);
            synchronized (stripe) {
                if (buckets != tab) continue;
                if (stripe.activeSlot == slot) throw new IllegalStateException("Recursive update");
                BucketEntry<K, V> prev = null;
                for (BucketEntry<K, V> cur = tab[slot]; cur != null; prev = cur, cur = cur.link) {
                    if (cur.hash == h && (cur.key == key || key.equals(cur.key))) {
                        V curVal = cur.val;
                        if (expected == null || expected == curVal || expected.equals(curVal)) {
                            oldVal = curVal;
                            if (replacement != null) {
                                cur.val = replacement;
                            } else {
                                if (prev == null) tab[slot] = cur.link;
                                else prev.link = cur.link;
                                removed = true;
                            }
                        }
                        break;
                    }
                }
                break;
            }
        }
        if (removed) totalEntries.decrementAndGet();
        return oldVal;
    }

    @Override
    public void clear() {
        withAllStripes(() -> {
            BucketEntry<K, V>[] tab = buckets;
            if (tab != null) {
                for (int i = 0; i < tab.length; i++) tab[i] = null;
            }
            totalEntries.set(0L);
        });
    }

    @Override
    public V getOrDefault(Object key, V defaultValue) {
        V v = get(key);
        return v == null ? defaultValue : v;
    }

    @Override
    public void forEach(BiConsumer<? super K, ? super V> action) {
        Objects.requireNonNull(action);
        BucketEntry<K, V>[] tab = buckets;
        if (tab == null) return;
        for (int i = 0; i < tab.length; i++) {
            for (BucketEntry<K, V> cur = tab[i]; cur != null; cur = cur.link) {
                action.accept(cur.key, cur.val);
            }
        }
    }

    @Override
    public void replaceAll(BiFunction<? super K, ? super V, ? extends V> function) {
        Objects.requireNonNull(function);
        BucketEntry<K, V>[] tab = buckets;
        if (tab == null) return;
        for (int i = 0; i < tab.length; i++) {
            for (BucketEntry<K, V> cur = tab[i]; cur != null; cur = cur.link) {
                K k = cur.key;
                V oldVal = cur.val;
                while (true) {
                    V nextVal = Objects.requireNonNull(function.apply(k, oldVal));
                    if (replace(k, oldVal, nextVal)) break;
                    oldVal = get(k);
                    if (oldVal == null) break;
                }
            }
        }
    }

    @Override
    public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
        if (key == null || mappingFunction == null) throw new NullPointerException();
        int h = spreadHash(key.hashCode());
        V fast = get(key);
        if (fast != null) return fast;
        V result;
        boolean added = false;
        int binLen = 0;
        while (true) {
            BucketEntry<K, V>[] tab = ensureBuckets();
            int slot = h & (tab.length - 1);
            StripeLock stripe = stripeForSlot(slot);
            synchronized (stripe) {
                if (buckets != tab) continue;
                if (stripe.activeSlot == slot) throw new IllegalStateException("Recursive update");
                BucketEntry<K, V> cur = tab[slot];
                BucketEntry<K, V> prev = null;
                while (cur != null) {
                    binLen++;
                    if (cur.hash == h && (cur.key == key || key.equals(cur.key))) {
                        return cur.val;
                    }
                    prev = cur;
                    cur = cur.link;
                }
                int prevActive = stripe.activeSlot;
                stripe.activeSlot = slot;
                try {
                    result = mappingFunction.apply(key);
                } finally {
                    stripe.activeSlot = prevActive;
                }
                if (result != null) {
                    BucketEntry<K, V>[] curTab = buckets;
                    if (curTab != tab) {
                        tab = curTab;
                        slot = h & (tab.length - 1);
                        prev = null;
                        binLen = 0;
                        for (BucketEntry<K, V> c = tab[slot]; c != null; c = c.link) {
                            binLen++;
                            prev = c;
                        }
                    }
                    BucketEntry<K, V> fresh = new BucketEntry<>(h, key, result, null);
                    if (prev == null) {
                        tab[slot] = fresh;
                        binLen = 1;
                    } else {
                        prev.link = fresh;
                    }
                    added = true;
                }
                break;
            }
        }
        if (added) {
            totalEntries.incrementAndGet();
            maybeGrow(binLen);
        }
        return result;
    }

    @Override
    public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
        if (key == null || remappingFunction == null) throw new NullPointerException();
        int h = spreadHash(key.hashCode());
        V result = null;
        boolean removed = false;
        while (true) {
            BucketEntry<K, V>[] tab = buckets;
            if (tab == null) return null;
            int slot = h & (tab.length - 1);
            StripeLock stripe = stripeForSlot(slot);
            synchronized (stripe) {
                if (buckets != tab) continue;
                if (stripe.activeSlot == slot) throw new IllegalStateException("Recursive update");
                BucketEntry<K, V> prev = null;
                for (BucketEntry<K, V> cur = tab[slot]; cur != null; prev = cur, cur = cur.link) {
                    if (cur.hash == h && (cur.key == key || key.equals(cur.key))) {
                        result = remappingFunction.apply(key, cur.val);
                        if (result != null) {
                            cur.val = result;
                        } else {
                            if (prev == null) tab[slot] = cur.link;
                            else prev.link = cur.link;
                            removed = true;
                        }
                        break;
                    }
                }
                break;
            }
        }
        if (removed) totalEntries.decrementAndGet();
        return result;
    }

    @Override
    public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
        if (key == null || remappingFunction == null) throw new NullPointerException();
        int h = spreadHash(key.hashCode());
        V result = null;
        int delta = 0;
        int binLen = 0;
        while (true) {
            BucketEntry<K, V>[] tab = ensureBuckets();
            int slot = h & (tab.length - 1);
            StripeLock stripe = stripeForSlot(slot);
            synchronized (stripe) {
                if (buckets != tab) continue;
                if (stripe.activeSlot == slot) throw new IllegalStateException("Recursive update");
                BucketEntry<K, V> prev = null;
                BucketEntry<K, V> cur = tab[slot];
                while (cur != null) {
                    binLen++;
                    if (cur.hash == h && (cur.key == key || key.equals(cur.key))) {
                        int prevActive = stripe.activeSlot;
                        stripe.activeSlot = slot;
                        try {
                            result = remappingFunction.apply(key, cur.val);
                        } finally {
                            stripe.activeSlot = prevActive;
                        }
                        if (result != null) {
                            cur.val = result;
                        } else {
                            if (prev == null) tab[slot] = cur.link;
                            else prev.link = cur.link;
                            delta = -1;
                        }
                        break;
                    }
                    prev = cur;
                    cur = cur.link;
                }
                if (cur == null) {
                    int prevActive = stripe.activeSlot;
                    stripe.activeSlot = slot;
                    try {
                        result = remappingFunction.apply(key, null);
                    } finally {
                        stripe.activeSlot = prevActive;
                    }
                    if (result != null) {
                        BucketEntry<K, V>[] curTab = buckets;
                        if (curTab != tab) {
                            tab = curTab;
                            slot = h & (tab.length - 1);
                            prev = null;
                            binLen = 0;
                            for (BucketEntry<K, V> c = tab[slot]; c != null; c = c.link) {
                                binLen++;
                                prev = c;
                            }
                        }
                        BucketEntry<K, V> fresh = new BucketEntry<>(h, key, result, null);
                        if (prev == null) {
                            tab[slot] = fresh;
                            binLen = 1;
                        } else {
                            prev.link = fresh;
                        }
                        delta = 1;
                    }
                }
                break;
            }
        }
        if (delta > 0) {
            totalEntries.incrementAndGet();
            maybeGrow(binLen);
        } else if (delta < 0) {
            totalEntries.decrementAndGet();
        }
        return result;
    }

    @Override
    public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
        if (key == null || value == null || remappingFunction == null) throw new NullPointerException();
        int h = spreadHash(key.hashCode());
        V result = null;
        int delta = 0;
        int binLen = 0;
        while (true) {
            BucketEntry<K, V>[] tab = ensureBuckets();
            int slot = h & (tab.length - 1);
            StripeLock stripe = stripeForSlot(slot);
            synchronized (stripe) {
                if (buckets != tab) continue;
                if (stripe.activeSlot == slot) throw new IllegalStateException("Recursive update");
                BucketEntry<K, V> prev = null;
                BucketEntry<K, V> cur = tab[slot];
                while (cur != null) {
                    binLen++;
                    if (cur.hash == h && (cur.key == key || key.equals(cur.key))) {
                        result = remappingFunction.apply(cur.val, value);
                        if (result != null) {
                            cur.val = result;
                        } else {
                            if (prev == null) tab[slot] = cur.link;
                            else prev.link = cur.link;
                            delta = -1;
                        }
                        break;
                    }
                    prev = cur;
                    cur = cur.link;
                }
                if (cur == null) {
                    result = value;
                    BucketEntry<K, V> fresh = new BucketEntry<>(h, key, value, null);
                    if (prev == null) {
                        tab[slot] = fresh;
                        binLen = 1;
                    } else {
                        prev.link = fresh;
                    }
                    delta = 1;
                }
                break;
            }
        }
        if (delta > 0) {
            totalEntries.incrementAndGet();
            maybeGrow(binLen);
        } else if (delta < 0) {
            totalEntries.decrementAndGet();
        }
        return result;
    }

    @Override
    public int hashCode() {
        int sum = 0;
        BucketEntry<K, V>[] tab = buckets;
        if (tab != null) {
            for (int i = 0; i < tab.length; i++) {
                for (BucketEntry<K, V> cur = tab[i]; cur != null; cur = cur.link) {
                    sum += cur.key.hashCode() ^ cur.val.hashCode();
                }
            }
        }
        return sum;
    }

    @Override
    public String toString() {
        BucketEntry<K, V>[] tab = buckets;
        if (tab == null) return "{}";
        StringBuilder out = new StringBuilder();
        out.append('{');
        boolean first = true;
        for (int i = 0; i < tab.length; i++) {
            for (BucketEntry<K, V> cur = tab[i]; cur != null; cur = cur.link) {
                if (!first) out.append(", ");
                first = false;
                K k = cur.key;
                V v = cur.val;
                out.append(k == this ? "(this Map)" : k);
                out.append('=');
                out.append(v == this ? "(this Map)" : v);
            }
        }
        return out.append('}').toString();
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof Map<?, ?> other)) return false;
        BucketEntry<K, V>[] tab = buckets;
        if (tab != null) {
            for (int i = 0; i < tab.length; i++) {
                for (BucketEntry<K, V> cur = tab[i]; cur != null; cur = cur.link) {
                    Object ov = other.get(cur.key);
                    if (ov == null || (ov != cur.val && !ov.equals(cur.val))) return false;
                }
            }
        }
        for (Map.Entry<?, ?> e : other.entrySet()) {
            Object k = e.getKey();
            Object v = e.getValue();
            if (k == null || v == null) return false;
            V mine = get(k);
            if (mine == null || !v.equals(mine)) return false;
        }
        return true;
    }

    // ---- Views & Iterators ----

    @Override
    public KeySetView<K, V> keySet() {
        KeySetView<K, V> ks = cachedKeySet;
        if (ks == null) cachedKeySet = ks = new KeySetView<>(this, null);
        return ks;
    }

    public KeySetView<K, V> keySet(V mappedValue) {
        if (mappedValue == null) throw new NullPointerException();
        return new KeySetView<>(this, mappedValue);
    }

    public static <K> KeySetView<K, Boolean> newKeySet() {
        return new KeySetView<>(new ConcurrentHashMap<>(), Boolean.TRUE);
    }

    public static <K> KeySetView<K, Boolean> newKeySet(int initialCapacity) {
        return new KeySetView<>(new ConcurrentHashMap<>(initialCapacity), Boolean.TRUE);
    }

    @Override
    public Collection<V> values() {
        Collection<V> vs = cachedValuesView;
        if (vs == null) cachedValuesView = vs = new ValuesView<>(this);
        return vs;
    }

    @Override
    public Set<Map.Entry<K, V>> entrySet() {
        Set<Map.Entry<K, V>> es = cachedEntrySet;
        if (es == null) cachedEntrySet = es = new EntrySetView<>(this);
        return es;
    }

    public Enumeration<K> keys() {
        return new KeyIter<>(this);
    }

    public Enumeration<V> elements() {
        return new ValueIter<>(this);
    }

    /**
     * Weakly consistent traversal that follows dynamic power-of-two table resizes without revisiting
     * already-scanned bucket ranges. For each base slot in [0, baseCap), subFraction is a 30-bit
     * fixed-point progress cursor across the 2^k split descendants in DFS (bit-reversed) order.
     */
    private static class BucketScanner<K, V> {
        private static final int FULL_UNIT = 1 << 30;
        final ConcurrentHashMap<K, V> owner;
        final int baseCap;
        int rootSlot;
        int subFraction;
        BucketEntry<K, V> upcoming;
        BucketEntry<K, V> lastReturned;

        BucketScanner(ConcurrentHashMap<K, V> owner) {
            this.owner = owner;
            BucketEntry<K, V>[] tab = owner.buckets;
            this.baseCap = tab == null ? 0 : tab.length;
            advance();
        }

        final BucketEntry<K, V> advance() {
            BucketEntry<K, V> cur = upcoming;
            if (cur != null) cur = cur.link;
            while (cur == null) {
                if (rootSlot >= baseCap) {
                    upcoming = null;
                    return null;
                }
                BucketEntry<K, V>[] tab = owner.buckets;
                if (tab == null || tab.length < baseCap) {
                    upcoming = null;
                    return null;
                }
                int ratio = tab.length / baseCap;
                int offset = ratio == 1 ? 0 : (Integer.reverse(subFraction << 2) & (ratio - 1));
                cur = tab[rootSlot + offset * baseCap];
                int step = FULL_UNIT / ratio;
                subFraction += step;
                if (subFraction >= FULL_UNIT) {
                    subFraction = 0;
                    rootSlot++;
                }
            }
            upcoming = cur;
            return cur;
        }

        public final boolean hasNext() { return upcoming != null; }
        public final boolean hasMoreElements() { return upcoming != null; }

        public final void remove() {
            BucketEntry<K, V> last = lastReturned;
            if (last == null) throw new IllegalStateException();
            lastReturned = null;
            owner.remove(last.key);
        }
    }

    private static final class KeyIter<K, V> extends BucketScanner<K, V> implements Iterator<K>, Enumeration<K> {
        KeyIter(ConcurrentHashMap<K, V> owner) { super(owner); }

        @Override
        public K next() {
            BucketEntry<K, V> cur = upcoming;
            if (cur == null) throw new NoSuchElementException();
            lastReturned = cur;
            advance();
            return cur.key;
        }

        @Override
        public K nextElement() { return next(); }
    }

    private static final class ValueIter<K, V> extends BucketScanner<K, V> implements Iterator<V>, Enumeration<V> {
        ValueIter(ConcurrentHashMap<K, V> owner) { super(owner); }

        @Override
        public V next() {
            BucketEntry<K, V> cur = upcoming;
            if (cur == null) throw new NoSuchElementException();
            lastReturned = cur;
            advance();
            return cur.val;
        }

        @Override
        public V nextElement() { return next(); }
    }

    private static final class LiveEntry<K, V> implements Map.Entry<K, V> {
        private final K key;
        private V val;
        private final ConcurrentHashMap<K, V> owner;

        LiveEntry(K key, V val, ConcurrentHashMap<K, V> owner) {
            this.key = key;
            this.val = val;
            this.owner = owner;
        }

        @Override public K getKey() { return key; }
        @Override public V getValue() { return val; }

        @Override
        public V setValue(V value) {
            if (value == null) throw new NullPointerException();
            V old = val;
            val = value;
            owner.put(key, value);
            return old;
        }

        @Override
        public int hashCode() { return key.hashCode() ^ val.hashCode(); }

        @Override
        public boolean equals(Object o) {
            return o instanceof Map.Entry<?, ?> e
                    && e.getKey() != null && e.getValue() != null
                    && (e.getKey() == key || key.equals(e.getKey()))
                    && (e.getValue() == val || val.equals(e.getValue()));
        }

        @Override
        public String toString() { return key.toString().concat("=").concat(val.toString()); }
    }

    private static final class EntryIter<K, V> extends BucketScanner<K, V> implements Iterator<Map.Entry<K, V>> {
        EntryIter(ConcurrentHashMap<K, V> owner) { super(owner); }

        @Override
        public Map.Entry<K, V> next() {
            BucketEntry<K, V> cur = upcoming;
            if (cur == null) throw new NoSuchElementException();
            lastReturned = cur;
            advance();
            return new LiveEntry<>(cur.key, cur.val, owner);
        }
    }

    public static class KeySetView<K, V> extends AbstractSet<K> implements Set<K>, Serializable {
        private final ConcurrentHashMap<K, V> map;
        private final V mappedValue;

        KeySetView(ConcurrentHashMap<K, V> map, V mappedValue) {
            this.map = map;
            this.mappedValue = mappedValue;
        }

        public V getMappedValue() { return mappedValue; }
        public ConcurrentHashMap<K, V> getMap() { return map; }

        @Override public int size() { return map.size(); }
        @Override public boolean isEmpty() { return map.isEmpty(); }
        @Override public void clear() { map.clear(); }
        @Override public boolean contains(Object o) { return map.containsKey(o); }
        @Override public boolean remove(Object o) { return map.remove(o) != null; }
        @Override public Iterator<K> iterator() { return new KeyIter<>(map); }

        @Override
        public boolean add(K e) {
            V v = mappedValue;
            if (v == null) throw new UnsupportedOperationException();
            return map.putIfAbsent(e, v) == null;
        }

        @Override
        public boolean addAll(Collection<? extends K> c) {
            V v = mappedValue;
            if (v == null) throw new UnsupportedOperationException();
            boolean changed = false;
            for (K e : c) {
                if (map.putIfAbsent(e, v) == null) changed = true;
            }
            return changed;
        }

        @Override
        public void forEach(Consumer<? super K> action) {
            Objects.requireNonNull(action);
            map.forEach((k, v) -> action.accept(k));
        }

        @Override
        public Spliterator<K> spliterator() {
            return Spliterators.spliterator(iterator(), map.mappingCount(), Spliterator.CONCURRENT | Spliterator.DISTINCT | Spliterator.NONNULL);
        }
    }

    private static final class ValuesView<K, V> extends AbstractCollection<V> implements Serializable {
        private final ConcurrentHashMap<K, V> map;

        ValuesView(ConcurrentHashMap<K, V> map) { this.map = map; }

        @Override public int size() { return map.size(); }
        @Override public boolean isEmpty() { return map.isEmpty(); }
        @Override public void clear() { map.clear(); }
        @Override public boolean contains(Object o) { return map.containsValue(o); }
        @Override public Iterator<V> iterator() { return new ValueIter<>(map); }

        @Override
        public boolean remove(Object o) {
            if (o == null) return false;
            Iterator<V> it = iterator();
            while (it.hasNext()) {
                if (o.equals(it.next())) {
                    it.remove();
                    return true;
                }
            }
            return false;
        }

        @Override
        public void forEach(Consumer<? super V> action) {
            Objects.requireNonNull(action);
            map.forEach((k, v) -> action.accept(v));
        }

        @Override
        public Spliterator<V> spliterator() {
            return Spliterators.spliterator(iterator(), map.mappingCount(), Spliterator.CONCURRENT | Spliterator.NONNULL);
        }
    }

    private static final class EntrySetView<K, V> extends AbstractSet<Map.Entry<K, V>> implements Serializable {
        private final ConcurrentHashMap<K, V> map;

        EntrySetView(ConcurrentHashMap<K, V> map) { this.map = map; }

        @Override public int size() { return map.size(); }
        @Override public boolean isEmpty() { return map.isEmpty(); }
        @Override public void clear() { map.clear(); }
        @Override public Iterator<Map.Entry<K, V>> iterator() { return new EntryIter<>(map); }

        @Override
        public boolean contains(Object o) {
            if (!(o instanceof Map.Entry<?, ?> e)) return false;
            Object k = e.getKey(), v = e.getValue();
            if (k == null || v == null) return false;
            V got = map.get(k);
            return got != null && (got == v || v.equals(got));
        }

        @Override
        public boolean remove(Object o) {
            if (!(o instanceof Map.Entry<?, ?> e)) return false;
            Object k = e.getKey(), v = e.getValue();
            return k != null && v != null && map.remove(k, v);
        }

        @Override
        public boolean add(Map.Entry<K, V> e) {
            return map.put(e.getKey(), e.getValue()) == null;
        }

        @Override
        public boolean addAll(Collection<? extends Map.Entry<K, V>> c) {
            boolean changed = false;
            for (Map.Entry<K, V> e : c) {
                if (add(e)) changed = true;
            }
            return changed;
        }

        @Override
        public Spliterator<Map.Entry<K, V>> spliterator() {
            return Spliterators.spliterator(iterator(), map.mappingCount(), Spliterator.CONCURRENT | Spliterator.DISTINCT | Spliterator.NONNULL);
        }
    }

    // ---- Bulk operations (sequential execution, valid for any parallelismThreshold) ----

    public void forEach(long parallelismThreshold, BiConsumer<? super K, ? super V> action) {
        forEach(action);
    }

    public <U> void forEach(long parallelismThreshold, BiFunction<? super K, ? super V, ? extends U> transformer, Consumer<? super U> action) {
        Objects.requireNonNull(transformer);
        Objects.requireNonNull(action);
        forEach((k, v) -> {
            U u = transformer.apply(k, v);
            if (u != null) action.accept(u);
        });
    }

    public <U> U search(long parallelismThreshold, BiFunction<? super K, ? super V, ? extends U> searchFunction) {
        Objects.requireNonNull(searchFunction);
        BucketEntry<K, V>[] tab = buckets;
        if (tab == null) return null;
        for (int i = 0; i < tab.length; i++) {
            for (BucketEntry<K, V> cur = tab[i]; cur != null; cur = cur.link) {
                U found = searchFunction.apply(cur.key, cur.val);
                if (found != null) return found;
            }
        }
        return null;
    }

    public <U> U reduce(long parallelismThreshold, BiFunction<? super K, ? super V, ? extends U> transformer, BiFunction<? super U, ? super U, ? extends U> reducer) {
        Objects.requireNonNull(transformer);
        Objects.requireNonNull(reducer);
        U acc = null;
        BucketEntry<K, V>[] tab = buckets;
        if (tab == null) return null;
        for (int i = 0; i < tab.length; i++) {
            for (BucketEntry<K, V> cur = tab[i]; cur != null; cur = cur.link) {
                U u = transformer.apply(cur.key, cur.val);
                if (u != null) acc = (acc == null) ? u : reducer.apply(acc, u);
            }
        }
        return acc;
    }

    public double reduceToDouble(long parallelismThreshold, ToDoubleBiFunction<? super K, ? super V> transformer, double basis, DoubleBinaryOperator reducer) {
        Objects.requireNonNull(transformer);
        Objects.requireNonNull(reducer);
        double acc = basis;
        BucketEntry<K, V>[] tab = buckets;
        if (tab != null) {
            for (int i = 0; i < tab.length; i++) {
                for (BucketEntry<K, V> cur = tab[i]; cur != null; cur = cur.link) {
                    acc = reducer.applyAsDouble(acc, transformer.applyAsDouble(cur.key, cur.val));
                }
            }
        }
        return acc;
    }

    public long reduceToLong(long parallelismThreshold, ToLongBiFunction<? super K, ? super V> transformer, long basis, LongBinaryOperator reducer) {
        Objects.requireNonNull(transformer);
        Objects.requireNonNull(reducer);
        long acc = basis;
        BucketEntry<K, V>[] tab = buckets;
        if (tab != null) {
            for (int i = 0; i < tab.length; i++) {
                for (BucketEntry<K, V> cur = tab[i]; cur != null; cur = cur.link) {
                    acc = reducer.applyAsLong(acc, transformer.applyAsLong(cur.key, cur.val));
                }
            }
        }
        return acc;
    }

    public int reduceToInt(long parallelismThreshold, ToIntBiFunction<? super K, ? super V> transformer, int basis, IntBinaryOperator reducer) {
        Objects.requireNonNull(transformer);
        Objects.requireNonNull(reducer);
        int acc = basis;
        BucketEntry<K, V>[] tab = buckets;
        if (tab != null) {
            for (int i = 0; i < tab.length; i++) {
                for (BucketEntry<K, V> cur = tab[i]; cur != null; cur = cur.link) {
                    acc = reducer.applyAsInt(acc, transformer.applyAsInt(cur.key, cur.val));
                }
            }
        }
        return acc;
    }

    public void forEachKey(long parallelismThreshold, Consumer<? super K> action) {
        Objects.requireNonNull(action);
        forEach((k, v) -> action.accept(k));
    }

    public <U> void forEachKey(long parallelismThreshold, Function<? super K, ? extends U> transformer, Consumer<? super U> action) {
        Objects.requireNonNull(transformer);
        Objects.requireNonNull(action);
        forEach((k, v) -> {
            U u = transformer.apply(k);
            if (u != null) action.accept(u);
        });
    }

    public <U> U searchKeys(long parallelismThreshold, Function<? super K, ? extends U> searchFunction) {
        Objects.requireNonNull(searchFunction);
        return search(parallelismThreshold, (k, v) -> searchFunction.apply(k));
    }

    public K reduceKeys(long parallelismThreshold, BiFunction<? super K, ? super K, ? extends K> reducer) {
        Objects.requireNonNull(reducer);
        return reduce(parallelismThreshold, (k, v) -> k, reducer);
    }

    public <U> U reduceKeys(long parallelismThreshold, Function<? super K, ? extends U> transformer, BiFunction<? super U, ? super U, ? extends U> reducer) {
        Objects.requireNonNull(transformer);
        Objects.requireNonNull(reducer);
        return reduce(parallelismThreshold, (k, v) -> transformer.apply(k), reducer);
    }

    public double reduceKeysToDouble(long parallelismThreshold, ToDoubleFunction<? super K> transformer, double basis, DoubleBinaryOperator reducer) {
        Objects.requireNonNull(transformer);
        return reduceToDouble(parallelismThreshold, (k, v) -> transformer.applyAsDouble(k), basis, reducer);
    }

    public long reduceKeysToLong(long parallelismThreshold, ToLongFunction<? super K> transformer, long basis, LongBinaryOperator reducer) {
        Objects.requireNonNull(transformer);
        return reduceToLong(parallelismThreshold, (k, v) -> transformer.applyAsLong(k), basis, reducer);
    }

    public int reduceKeysToInt(long parallelismThreshold, ToIntFunction<? super K> transformer, int basis, IntBinaryOperator reducer) {
        Objects.requireNonNull(transformer);
        return reduceToInt(parallelismThreshold, (k, v) -> transformer.applyAsInt(k), basis, reducer);
    }

    public void forEachValue(long parallelismThreshold, Consumer<? super V> action) {
        Objects.requireNonNull(action);
        forEach((k, v) -> action.accept(v));
    }

    public <U> void forEachValue(long parallelismThreshold, Function<? super V, ? extends U> transformer, Consumer<? super U> action) {
        Objects.requireNonNull(transformer);
        Objects.requireNonNull(action);
        forEach((k, v) -> {
            U u = transformer.apply(v);
            if (u != null) action.accept(u);
        });
    }

    public <U> U searchValues(long parallelismThreshold, Function<? super V, ? extends U> searchFunction) {
        Objects.requireNonNull(searchFunction);
        return search(parallelismThreshold, (k, v) -> searchFunction.apply(v));
    }

    public V reduceValues(long parallelismThreshold, BiFunction<? super V, ? super V, ? extends V> reducer) {
        Objects.requireNonNull(reducer);
        return reduce(parallelismThreshold, (k, v) -> v, reducer);
    }

    public <U> U reduceValues(long parallelismThreshold, Function<? super V, ? extends U> transformer, BiFunction<? super U, ? super U, ? extends U> reducer) {
        Objects.requireNonNull(transformer);
        Objects.requireNonNull(reducer);
        return reduce(parallelismThreshold, (k, v) -> transformer.apply(v), reducer);
    }

    public double reduceValuesToDouble(long parallelismThreshold, ToDoubleFunction<? super V> transformer, double basis, DoubleBinaryOperator reducer) {
        Objects.requireNonNull(transformer);
        return reduceToDouble(parallelismThreshold, (k, v) -> transformer.applyAsDouble(v), basis, reducer);
    }

    public long reduceValuesToLong(long parallelismThreshold, ToLongFunction<? super V> transformer, long basis, LongBinaryOperator reducer) {
        Objects.requireNonNull(transformer);
        return reduceToLong(parallelismThreshold, (k, v) -> transformer.applyAsLong(v), basis, reducer);
    }

    public int reduceValuesToInt(long parallelismThreshold, ToIntFunction<? super V> transformer, int basis, IntBinaryOperator reducer) {
        Objects.requireNonNull(transformer);
        return reduceToInt(parallelismThreshold, (k, v) -> transformer.applyAsInt(v), basis, reducer);
    }

    public void forEachEntry(long parallelismThreshold, Consumer<? super Map.Entry<K, V>> action) {
        Objects.requireNonNull(action);
        forEach((k, v) -> action.accept(new LiveEntry<>(k, v, this)));
    }

    public <U> void forEachEntry(long parallelismThreshold, Function<Map.Entry<K, V>, ? extends U> transformer, Consumer<? super U> action) {
        Objects.requireNonNull(transformer);
        Objects.requireNonNull(action);
        forEach((k, v) -> {
            U u = transformer.apply(new LiveEntry<>(k, v, this));
            if (u != null) action.accept(u);
        });
    }

    public <U> U searchEntries(long parallelismThreshold, Function<Map.Entry<K, V>, ? extends U> searchFunction) {
        Objects.requireNonNull(searchFunction);
        return search(parallelismThreshold, (k, v) -> searchFunction.apply(new LiveEntry<>(k, v, this)));
    }

    public Map.Entry<K, V> reduceEntries(long parallelismThreshold, BiFunction<Map.Entry<K, V>, Map.Entry<K, V>, ? extends Map.Entry<K, V>> reducer) {
        Objects.requireNonNull(reducer);
        return reduce(parallelismThreshold, (k, v) -> new LiveEntry<>(k, v, this), reducer);
    }

    public <U> U reduceEntries(long parallelismThreshold, Function<Map.Entry<K, V>, ? extends U> transformer, BiFunction<? super U, ? super U, ? extends U> reducer) {
        Objects.requireNonNull(transformer);
        Objects.requireNonNull(reducer);
        return reduce(parallelismThreshold, (k, v) -> transformer.apply(new LiveEntry<>(k, v, this)), reducer);
    }

    public double reduceEntriesToDouble(long parallelismThreshold, ToDoubleFunction<Map.Entry<K, V>> transformer, double basis, DoubleBinaryOperator reducer) {
        Objects.requireNonNull(transformer);
        return reduceToDouble(parallelismThreshold, (k, v) -> transformer.applyAsDouble(new LiveEntry<>(k, v, this)), basis, reducer);
    }

    public long reduceEntriesToLong(long parallelismThreshold, ToLongFunction<Map.Entry<K, V>> transformer, long basis, LongBinaryOperator reducer) {
        Objects.requireNonNull(transformer);
        return reduceToLong(parallelismThreshold, (k, v) -> transformer.applyAsLong(new LiveEntry<>(k, v, this)), basis, reducer);
    }

    public int reduceEntriesToInt(long parallelismThreshold, ToIntFunction<Map.Entry<K, V>> transformer, int basis, IntBinaryOperator reducer) {
        Objects.requireNonNull(transformer);
        return reduceToInt(parallelismThreshold, (k, v) -> transformer.applyAsInt(new LiveEntry<>(k, v, this)), basis, reducer);
    }
}
