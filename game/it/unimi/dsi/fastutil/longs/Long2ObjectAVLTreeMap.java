package it.unimi.dsi.fastutil.longs;

import it.unimi.dsi.fastutil.objects.AbstractObjectSortedSet;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import it.unimi.dsi.fastutil.objects.ObjectCollection;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import it.unimi.dsi.fastutil.objects.ObjectSortedSet;

/**
 * The stand-in for fastutil's Long2ObjectAVLTreeMap: Int2ObjectRBTreeMap's (see there) of longs: what a balanced tree of either kind shows is
 * the same, its entries in order, its iterators both ways, removing through them (observed against fastutil, FastutilMoreProbe). Mekanism keeps
 * what is where of a chunk in one (BiLongMultimap).
 */
public class Long2ObjectAVLTreeMap<V> extends AbstractLong2ObjectSortedMap<V> implements java.io.Serializable, Cloneable {
    private static final long serialVersionUID = -7046029254386353129L;

    /** The entries, sorted by key; each also links to the next and the one before, as fastutil's threads do. */
    private final java.util.ArrayList<Entry<V>> sorted = new java.util.ArrayList<>();
    protected int count;
    protected transient Entry<V> firstEntry;
    protected transient Entry<V> lastEntry;
    protected transient ObjectSortedSet<Long2ObjectMap.Entry<V>> entries;
    protected transient LongSortedSet keys;
    protected transient boolean modified;

    public Long2ObjectAVLTreeMap() {}

    public Long2ObjectAVLTreeMap(java.util.Comparator<? super Long> c) {
        throw new UnsupportedOperationException("a fastutil tree map with a comparator isn't modelled (horizon-port-neoforge)");
    }

    /** Where key is in the sorted list, or -(where it would go) - 1. */
    private int search(long key) {
        int low = 0, high = sorted.size() - 1;
        while (low <= high) {
            int mid = (low + high) >>> 1;
            int c = Long.compare(sorted.get(mid).key, key);
            if (c < 0) low = mid + 1;
            else if (c > 0) high = mid - 1;
            else return mid;
        }
        return -(low + 1);
    }

    final Entry<V> findKey(long k) {
        int i = search(k);
        return i >= 0 ? sorted.get(i) : null;
    }

    /** The greatest entry whose key is k or less; null when there is none. */
    private Entry<V> floor(long k) {
        int i = search(k);
        if (i >= 0) return sorted.get(i);
        int at = -i - 1;
        return at == 0 ? null : sorted.get(at - 1);
    }

    @Override
    public V put(long k, V v) {
        modified = false;
        int i = search(k);
        Entry<V> e;
        if (i >= 0) {
            e = sorted.get(i);
        } else {
            int at = -i - 1;
            e = new Entry<>(k, defRetValue);
            Entry<V> before = at == 0 ? null : sorted.get(at - 1);
            Entry<V> after = at == sorted.size() ? null : sorted.get(at);
            e.prev = before;
            e.next = after;
            if (before != null) before.next = e;
            else firstEntry = e;
            if (after != null) after.prev = e;
            else lastEntry = e;
            sorted.add(at, e);
            count++;
            modified = true;
        }
        V oldValue = e.value;
        e.value = v;
        return oldValue;
    }

    @Override
    public V remove(long k) {
        modified = false;
        int i = search(k);
        if (i < 0) return defRetValue;
        Entry<V> e = sorted.remove(i);
        if (e.prev != null) e.prev.next = e.next;
        else firstEntry = e.next;
        if (e.next != null) e.next.prev = e.prev;
        else lastEntry = e.prev;
        count--;
        modified = true;
        return e.value;
    }

    @Override
    public boolean containsValue(Object v) {
        for (Entry<V> e = firstEntry; e != null; e = e.next) if (java.util.Objects.equals(e.value, v)) return true;
        return false;
    }

    @Override
    public void clear() {
        count = 0;
        sorted.clear();
        entries = null;
        firstEntry = lastEntry = null;
    }

    @Override
    public boolean containsKey(long k) {
        return findKey(k) != null;
    }

    @Override
    public int size() {
        return count;
    }

    @Override
    public boolean isEmpty() {
        return count == 0;
    }

    @Override
    public V get(long k) {
        Entry<V> e = findKey(k);
        return e == null ? defRetValue : e.value;
    }

    @Override
    public long firstLongKey() {
        if (count == 0) throw new java.util.NoSuchElementException();
        return firstEntry.key;
    }

    @Override
    public long lastLongKey() {
        if (count == 0) throw new java.util.NoSuchElementException();
        return lastEntry.key;
    }

    @Override
    public ObjectSortedSet<Long2ObjectMap.Entry<V>> long2ObjectEntrySet() {
        if (entries == null) entries = new AbstractObjectSortedSet<Long2ObjectMap.Entry<V>>() {
            final java.util.Comparator<? super Long2ObjectMap.Entry<V>> comparator = (x, y) -> Long.compare(x.getLongKey(), y.getLongKey());

            @Override
            public java.util.Comparator<? super Long2ObjectMap.Entry<V>> comparator() {
                return comparator;
            }

            @Override
            public ObjectBidirectionalIterator<Long2ObjectMap.Entry<V>> iterator() {
                return new EntryIterator();
            }

            @Override
            public ObjectBidirectionalIterator<Long2ObjectMap.Entry<V>> iterator(Long2ObjectMap.Entry<V> from) {
                return new EntryIterator(from.getLongKey());
            }

            @Override
            public boolean contains(Object o) {
                if (!(o instanceof java.util.Map.Entry<?, ?> e)) return false;
                if (e.getKey() == null || !(e.getKey() instanceof Long)) return false;
                Entry<V> f = findKey(((Long) e.getKey()).longValue());
                return e.equals(f);
            }

            @Override
            public boolean remove(Object o) {
                if (!(o instanceof java.util.Map.Entry<?, ?> e)) return false;
                if (e.getKey() == null || !(e.getKey() instanceof Long)) return false;
                Entry<V> f = findKey(((Long) e.getKey()).longValue());
                if (f == null || !java.util.Objects.equals(f.getValue(), e.getValue())) return false;
                Long2ObjectAVLTreeMap.this.remove(f.key);
                return true;
            }

            @Override
            public int size() {
                return count;
            }

            @Override
            public void clear() {
                Long2ObjectAVLTreeMap.this.clear();
            }

            @Override
            public Long2ObjectMap.Entry<V> first() {
                return firstEntry;
            }

            @Override
            public Long2ObjectMap.Entry<V> last() {
                return lastEntry;
            }

            @Override
            public ObjectSortedSet<Long2ObjectMap.Entry<V>> subSet(Long2ObjectMap.Entry<V> from, Long2ObjectMap.Entry<V> to) {
                throw new UnsupportedOperationException("a fastutil tree map's parts aren't modelled (horizon-port-neoforge)");
            }

            @Override
            public ObjectSortedSet<Long2ObjectMap.Entry<V>> headSet(Long2ObjectMap.Entry<V> to) {
                throw new UnsupportedOperationException("a fastutil tree map's parts aren't modelled (horizon-port-neoforge)");
            }

            @Override
            public ObjectSortedSet<Long2ObjectMap.Entry<V>> tailSet(Long2ObjectMap.Entry<V> from) {
                throw new UnsupportedOperationException("a fastutil tree map's parts aren't modelled (horizon-port-neoforge)");
            }
        };
        return entries;
    }

    /** The view of its keys, made once. */
    @Override
    public LongSortedSet keySet() {
        if (keys == null) keys = new KeySet();
        return keys;
    }

    @Override
    public ObjectCollection<V> values() {
        throw new UnsupportedOperationException("a fastutil tree map's values as a view aren't modelled (horizon-port-neoforge)");
    }

    /** Its natural order: no comparator. */
    @Override
    public LongComparator comparator() {
        return null;
    }

    @Override
    public Long2ObjectSortedMap<V> headMap(long to) {
        throw new UnsupportedOperationException("a fastutil tree map's parts aren't modelled (horizon-port-neoforge)");
    }

    @Override
    public Long2ObjectSortedMap<V> tailMap(long from) {
        throw new UnsupportedOperationException("a fastutil tree map's parts aren't modelled (horizon-port-neoforge)");
    }

    @Override
    public Long2ObjectSortedMap<V> subMap(long from, long to) {
        throw new UnsupportedOperationException("a fastutil tree map's parts aren't modelled (horizon-port-neoforge)");
    }

    /** The stand-in for Long2ObjectAVLTreeMap.Entry: a node, its value set in place; its text `key=>value`. */
    static final class Entry<V> extends AbstractLong2ObjectMap.BasicEntry<V> implements Cloneable {
        /** The next entry by key and the one before, as fastutil's threads link them. */
        Entry<V> next, prev;

        Entry(long k, V v) {
            super(k, v);
        }

        Entry<V> next() {
            return next;
        }

        Entry<V> prev() {
            return prev;
        }

        @Override
        public V setValue(V value) {
            V oldValue = this.value;
            this.value = value;
            return oldValue;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof java.util.Map.Entry<?, ?> e)) return false;
            return key == ((Long) e.getKey()).longValue() && java.util.Objects.equals(value, e.getValue());
        }

        @Override
        public int hashCode() {
            return it.unimi.dsi.fastutil.HashCommon.long2int(key) ^ (value == null ? 0 : value.hashCode());
        }

        @Override
        public String toString() {
            return key + "=>" + value;
        }
    }

    /** The stand-in for Long2ObjectAVLTreeMap.TreeIterator, as fastutil moves it: the entry before, the next, the last given. */
    class TreeIterator {
        Entry<V> prev;
        Entry<V> next;
        Entry<V> curr;
        int index = 0;

        TreeIterator() {
            next = firstEntry;
        }

        /** From a key: the next is the least entry above it, the one before the greatest at it or below. */
        TreeIterator(long k) {
            prev = floor(k);
            next = prev != null ? prev.next() : firstEntry;
        }

        public boolean hasNext() {
            return next != null;
        }

        public boolean hasPrevious() {
            return prev != null;
        }

        void updateNext() {
            next = next.next();
        }

        Entry<V> nextEntry() {
            if (!hasNext()) throw new java.util.NoSuchElementException();
            curr = prev = next;
            index++;
            updateNext();
            return curr;
        }

        void updatePrevious() {
            prev = prev.prev();
        }

        Entry<V> previousEntry() {
            if (!hasPrevious()) throw new java.util.NoSuchElementException();
            curr = next = prev;
            index--;
            updatePrevious();
            return curr;
        }

        public int nextIndex() {
            return index;
        }

        public int previousIndex() {
            return index - 1;
        }

        public void remove() {
            if (curr == null) throw new IllegalStateException();
            if (curr == prev) index--;
            next = prev = curr;
            updatePrevious();
            updateNext();
            Long2ObjectAVLTreeMap.this.remove(curr.key);
            curr = null;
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
    }

    /** The stand-in for Long2ObjectAVLTreeMap.EntryIterator: the entries themselves, both ways. */
    class EntryIterator extends TreeIterator implements ObjectListIterator<Long2ObjectMap.Entry<V>> {
        EntryIterator() {}

        EntryIterator(long k) {
            super(k);
        }

        @Override
        public Long2ObjectMap.Entry<V> next() {
            return nextEntry();
        }

        @Override
        public Long2ObjectMap.Entry<V> previous() {
            return previousEntry();
        }
    }
}
