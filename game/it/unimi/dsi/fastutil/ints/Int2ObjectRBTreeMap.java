package it.unimi.dsi.fastutil.ints;

import it.unimi.dsi.fastutil.objects.AbstractObjectSortedSet;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import it.unimi.dsi.fastutil.objects.ObjectCollection;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import it.unimi.dsi.fastutil.objects.ObjectSortedSet;

/**
 * The stand-in for fastutil's Int2ObjectRBTreeMap: a map of ints to values sorted by key, in their natural order.
 * fastutil keeps a threaded red-black tree, each node a link to the next and the one before; here the nodes are in a
 * list sorted by key, linked the same way, so its entries, its iterators (from a key, both ways, removing through
 * them) and what each method gives back are fastutil's (observed against fastutil, SortedMapProbe). Mekanism's
 * multiblocks keep their planes in one (Structure). Refusing: a comparator, its other constructors, its keys and values
 * as views, its parts (headMap, tailMap, subMap and the entries' own), a copy.
 */
public class Int2ObjectRBTreeMap<V> extends AbstractInt2ObjectSortedMap<V> implements java.io.Serializable, Cloneable {
    private static final long serialVersionUID = -7046029254386353129L;

    /** The entries, sorted by key; each also links to the next and the one before, as fastutil's threads do. */
    private final java.util.ArrayList<Entry<V>> sorted = new java.util.ArrayList<>();
    protected int count;
    protected transient Entry<V> firstEntry;
    protected transient Entry<V> lastEntry;
    protected transient ObjectSortedSet<Int2ObjectMap.Entry<V>> entries;
    protected transient boolean modified;

    public Int2ObjectRBTreeMap() {}

    public Int2ObjectRBTreeMap(java.util.Comparator<? super Integer> c) {
        throw new UnsupportedOperationException("a fastutil tree map with a comparator isn't modelled (horizon-port-neoforge)");
    }

    /** Where key is in the sorted list, or -(where it would go) - 1. */
    private int search(int key) {
        int low = 0, high = sorted.size() - 1;
        while (low <= high) {
            int mid = (low + high) >>> 1;
            int c = Integer.compare(sorted.get(mid).key, key);
            if (c < 0) low = mid + 1;
            else if (c > 0) high = mid - 1;
            else return mid;
        }
        return -(low + 1);
    }

    final Entry<V> findKey(int k) {
        int i = search(k);
        return i >= 0 ? sorted.get(i) : null;
    }

    /** The greatest entry whose key is k or less; null when there is none. */
    private Entry<V> floor(int k) {
        int i = search(k);
        if (i >= 0) return sorted.get(i);
        int at = -i - 1;
        return at == 0 ? null : sorted.get(at - 1);
    }

    @Override
    public V put(int k, V v) {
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
    public V remove(int k) {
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
    public boolean containsKey(int k) {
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
    public V get(int k) {
        Entry<V> e = findKey(k);
        return e == null ? defRetValue : e.value;
    }

    @Override
    public int firstIntKey() {
        if (count == 0) throw new java.util.NoSuchElementException();
        return firstEntry.key;
    }

    @Override
    public int lastIntKey() {
        if (count == 0) throw new java.util.NoSuchElementException();
        return lastEntry.key;
    }

    @Override
    public ObjectSortedSet<Int2ObjectMap.Entry<V>> int2ObjectEntrySet() {
        if (entries == null) entries = new AbstractObjectSortedSet<Int2ObjectMap.Entry<V>>() {
            final java.util.Comparator<? super Int2ObjectMap.Entry<V>> comparator = (x, y) -> Integer.compare(x.getIntKey(), y.getIntKey());

            @Override
            public java.util.Comparator<? super Int2ObjectMap.Entry<V>> comparator() {
                return comparator;
            }

            @Override
            public ObjectBidirectionalIterator<Int2ObjectMap.Entry<V>> iterator() {
                return new EntryIterator();
            }

            @Override
            public ObjectBidirectionalIterator<Int2ObjectMap.Entry<V>> iterator(Int2ObjectMap.Entry<V> from) {
                return new EntryIterator(from.getIntKey());
            }

            @Override
            public boolean contains(Object o) {
                if (!(o instanceof java.util.Map.Entry<?, ?> e)) return false;
                if (e.getKey() == null || !(e.getKey() instanceof Integer)) return false;
                Entry<V> f = findKey(((Integer) e.getKey()).intValue());
                return e.equals(f);
            }

            @Override
            public boolean remove(Object o) {
                if (!(o instanceof java.util.Map.Entry<?, ?> e)) return false;
                if (e.getKey() == null || !(e.getKey() instanceof Integer)) return false;
                Entry<V> f = findKey(((Integer) e.getKey()).intValue());
                if (f == null || !java.util.Objects.equals(f.getValue(), e.getValue())) return false;
                Int2ObjectRBTreeMap.this.remove(f.key);
                return true;
            }

            @Override
            public int size() {
                return count;
            }

            @Override
            public void clear() {
                Int2ObjectRBTreeMap.this.clear();
            }

            @Override
            public Int2ObjectMap.Entry<V> first() {
                return firstEntry;
            }

            @Override
            public Int2ObjectMap.Entry<V> last() {
                return lastEntry;
            }

            @Override
            public ObjectSortedSet<Int2ObjectMap.Entry<V>> subSet(Int2ObjectMap.Entry<V> from, Int2ObjectMap.Entry<V> to) {
                throw new UnsupportedOperationException("a fastutil tree map's parts aren't modelled (horizon-port-neoforge)");
            }

            @Override
            public ObjectSortedSet<Int2ObjectMap.Entry<V>> headSet(Int2ObjectMap.Entry<V> to) {
                throw new UnsupportedOperationException("a fastutil tree map's parts aren't modelled (horizon-port-neoforge)");
            }

            @Override
            public ObjectSortedSet<Int2ObjectMap.Entry<V>> tailSet(Int2ObjectMap.Entry<V> from) {
                throw new UnsupportedOperationException("a fastutil tree map's parts aren't modelled (horizon-port-neoforge)");
            }
        };
        return entries;
    }

    @Override
    public IntSortedSet keySet() {
        throw new UnsupportedOperationException("a fastutil tree map's keys as a view aren't modelled (horizon-port-neoforge)");
    }

    @Override
    public ObjectCollection<V> values() {
        throw new UnsupportedOperationException("a fastutil tree map's values as a view aren't modelled (horizon-port-neoforge)");
    }

    /** Its natural order: no comparator. */
    @Override
    public IntComparator comparator() {
        return null;
    }

    @Override
    public Int2ObjectSortedMap<V> headMap(int to) {
        throw new UnsupportedOperationException("a fastutil tree map's parts aren't modelled (horizon-port-neoforge)");
    }

    @Override
    public Int2ObjectSortedMap<V> tailMap(int from) {
        throw new UnsupportedOperationException("a fastutil tree map's parts aren't modelled (horizon-port-neoforge)");
    }

    @Override
    public Int2ObjectSortedMap<V> subMap(int from, int to) {
        throw new UnsupportedOperationException("a fastutil tree map's parts aren't modelled (horizon-port-neoforge)");
    }

    /** The stand-in for Int2ObjectRBTreeMap.Entry: a node, its value set in place; its text `key=>value`. */
    static final class Entry<V> extends AbstractInt2ObjectMap.BasicEntry<V> implements Cloneable {
        /** The next entry by key and the one before, as fastutil's threads link them. */
        Entry<V> next, prev;

        Entry(int k, V v) {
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
            return key == ((Integer) e.getKey()).intValue() && java.util.Objects.equals(value, e.getValue());
        }

        @Override
        public int hashCode() {
            return key ^ (value == null ? 0 : value.hashCode());
        }

        @Override
        public String toString() {
            return key + "=>" + value;
        }
    }

    /** The stand-in for Int2ObjectRBTreeMap.TreeIterator, as fastutil moves it: the entry before, the next, the last given. */
    class TreeIterator {
        Entry<V> prev;
        Entry<V> next;
        Entry<V> curr;
        int index = 0;

        TreeIterator() {
            next = firstEntry;
        }

        /** From a key: the next is the least entry above it, the one before the greatest at it or below. */
        TreeIterator(int k) {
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
            Int2ObjectRBTreeMap.this.remove(curr.key);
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

    /** The stand-in for Int2ObjectRBTreeMap.EntryIterator: the entries themselves, both ways. */
    class EntryIterator extends TreeIterator implements ObjectListIterator<Int2ObjectMap.Entry<V>> {
        EntryIterator() {}

        EntryIterator(int k) {
            super(k);
        }

        @Override
        public Int2ObjectMap.Entry<V> next() {
            return nextEntry();
        }

        @Override
        public Int2ObjectMap.Entry<V> previous() {
            return previousEntry();
        }
    }
}
