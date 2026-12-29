package java.util;

import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/**
 * The model of java.util.ImmutableCollections backing List.of, Set.of, Map.of, and their copyOf factories.
 * Immutable sets and maps iterate in the order their elements were supplied (the JDK's iteration order is randomly
 * salted per JVM start, so callers cannot depend on it) while indexing lookups through a compact hash table.
 * Their classes have the names a program sees in the JDK (ListN, SetN, MapN), which has others for one and two
 * elements.
 */
final class ImmutableCollections {
    private ImmutableCollections() {}

    static final List<Object> EMPTY_LIST = new ListN<>(new Object[0], false);
    static final Set<Object> EMPTY_SET = new SetN<>(new Object[0]);
    static final Map<Object, Object> EMPTY_MAP = new MapN<>(new Object[0], new Object[0]);

    @SuppressWarnings("unchecked")
    static <E> List<E> listOf(Object[] items) {
        Objects.requireNonNull(items);
        if (items.length == 0) return (List<E>) EMPTY_LIST;
        Object[] snapshot = new Object[items.length];
        for (int i = 0; i < items.length; i++) {
            snapshot[i] = Objects.requireNonNull(items[i]);
        }
        return new ListN<>(snapshot, false);
    }

    @SuppressWarnings("unchecked")
    static <E> List<E> listCopy(Collection<? extends E> coll) {
        Objects.requireNonNull(coll);
        if (coll instanceof ListN<?> frozen && !frozen.nullsPermitted) {
            return (List<E>) frozen;
        }
        return listOf(coll.toArray());
    }

    /** Unmodifiable list backing Stream.toList(), which permits null elements. */
    static <E> List<E> nullableListFromTrusted(Object[] items) {
        return new ListN<>(items, true);
    }

    @SuppressWarnings("unchecked")
    static <E> Set<E> setOf(Object[] items) {
        Objects.requireNonNull(items);
        if (items.length == 0) return (Set<E>) EMPTY_SET;
        Object[] snapshot = new Object[items.length];
        for (int i = 0; i < items.length; i++) {
            snapshot[i] = Objects.requireNonNull(items[i]);
        }
        return new SetN<>(snapshot);
    }

    @SuppressWarnings("unchecked")
    static <K, V> Map<K, V> mapOf(Object[] kv) {
        Objects.requireNonNull(kv);
        if (kv.length == 0) return (Map<K, V>) EMPTY_MAP;
        int pairs = kv.length >>> 1;
        Object[] ks = new Object[pairs];
        Object[] vs = new Object[pairs];
        for (int i = 0; i < pairs; i++) {
            ks[i] = Objects.requireNonNull(kv[i << 1]);
            vs[i] = Objects.requireNonNull(kv[(i << 1) + 1]);
        }
        return new MapN<>(ks, vs);
    }

    private static UnsupportedOperationException rejectMutation() {
        return new UnsupportedOperationException();
    }

    abstract static class AbstractImmutableList<E> extends AbstractList<E> implements RandomAccess {
        @Override public boolean add(E e) { throw rejectMutation(); }
        @Override public void add(int index, E element) { throw rejectMutation(); }
        @Override public boolean addAll(Collection<? extends E> c) { throw rejectMutation(); }
        @Override public boolean addAll(int index, Collection<? extends E> c) { throw rejectMutation(); }
        @Override public void addFirst(E e) { throw rejectMutation(); }
        @Override public void addLast(E e) { throw rejectMutation(); }
        @Override public void clear() { throw rejectMutation(); }
        @Override public E remove(int index) { throw rejectMutation(); }
        @Override public boolean remove(Object o) { throw rejectMutation(); }
        @Override public boolean removeAll(Collection<?> c) { throw rejectMutation(); }
        @Override public E removeFirst() { throw rejectMutation(); }
        @Override public E removeLast() { throw rejectMutation(); }
        @Override public boolean removeIf(Predicate<? super E> filter) { throw rejectMutation(); }
        @Override public void replaceAll(UnaryOperator<E> operator) { throw rejectMutation(); }
        @Override public boolean retainAll(Collection<?> c) { throw rejectMutation(); }
        @Override public E set(int index, E element) { throw rejectMutation(); }
        @Override public void sort(Comparator<? super E> c) { throw rejectMutation(); }
    }

    static final class ListN<E> extends AbstractImmutableList<E> implements java.io.Serializable {
        private final Object[] items;
        final boolean nullsPermitted;

        ListN(Object[] items, boolean nullsPermitted) {
            this.items = items;
            this.nullsPermitted = nullsPermitted;
        }

        @Override
        public int size() {
            return items.length;
        }

        @Override
        @SuppressWarnings("unchecked")
        public E get(int index) {
            if (items.length == 1 || items.length == 2) {
                if (index < 0 || index >= items.length) {
                    throw new IndexOutOfBoundsException("Index: " + index + " Size: " + items.length);
                }
            }
            return (E) items[index];
        }

        @Override
        public int indexOf(Object o) {
            if (!nullsPermitted) Objects.requireNonNull(o);
            for (int i = 0; i < items.length; i++) {
                if (Objects.equals(o, items[i])) return i;
            }
            return -1;
        }

        @Override
        public int lastIndexOf(Object o) {
            if (!nullsPermitted) Objects.requireNonNull(o);
            for (int i = items.length - 1; i >= 0; i--) {
                if (Objects.equals(o, items[i])) return i;
            }
            return -1;
        }

        @Override
        public boolean contains(Object o) {
            return indexOf(o) >= 0;
        }

        @Override
        public Object[] toArray() {
            return Arrays.copyOfObjects(items, items.length);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T[] toArray(T[] a) {
            T[] out = a.length >= items.length ? a : (T[]) Arrays.newArrayLike(a, items.length);
            for (int i = 0; i < items.length; i++) out[i] = (T) items[i];
            if (out.length > items.length) out[items.length] = null;
            return out;
        }

        @Override
        public Iterator<E> iterator() {
            return listIterator(0);
        }

        @Override
        public ListIterator<E> listIterator() {
            return listIterator(0);
        }

        @Override
        public ListIterator<E> listIterator(int index) {
            if (index < 0 || index > items.length) {
                throw new IndexOutOfBoundsException(outOfBoundsMsg(index, items.length));
            }
            return new ListCursor<>(items, 0, items.length, index);
        }

        @Override
        public List<E> subList(int fromIndex, int toIndex) {
            verifySliceBounds(fromIndex, toIndex, items.length);
            return new SubList<>(items, fromIndex, toIndex - fromIndex, nullsPermitted);
        }
    }

    /** Slice view over a ListN; intentionally distinct from ListN so List.copyOf creates a compact copy. */
    private static final class SubList<E> extends AbstractImmutableList<E> {
        private final Object[] items;
        private final int offset;
        private final int length;
        private final boolean nullsPermitted;

        SubList(Object[] items, int offset, int length, boolean nullsPermitted) {
            this.items = items;
            this.offset = offset;
            this.length = length;
            this.nullsPermitted = nullsPermitted;
        }

        @Override
        public int size() {
            return length;
        }

        @Override
        @SuppressWarnings("unchecked")
        public E get(int index) {
            Objects.checkIndex(index, length);
            return (E) items[offset + index];
        }

        @Override
        public int indexOf(Object o) {
            if (!nullsPermitted) Objects.requireNonNull(o);
            for (int i = 0; i < length; i++) {
                if (Objects.equals(o, items[offset + i])) return i;
            }
            return -1;
        }

        @Override
        public int lastIndexOf(Object o) {
            if (!nullsPermitted) Objects.requireNonNull(o);
            for (int i = length - 1; i >= 0; i--) {
                if (Objects.equals(o, items[offset + i])) return i;
            }
            return -1;
        }

        @Override
        public boolean contains(Object o) {
            return indexOf(o) >= 0;
        }

        @Override
        public Iterator<E> iterator() {
            return listIterator(0);
        }

        @Override
        public ListIterator<E> listIterator(int index) {
            if (index < 0 || index > length) {
                throw new IndexOutOfBoundsException(outOfBoundsMsg(index, length));
            }
            return new ListCursor<>(items, offset, length, index);
        }

        @Override
        public List<E> subList(int fromIndex, int toIndex) {
            verifySliceBounds(fromIndex, toIndex, length);
            return new SubList<>(items, offset + fromIndex, toIndex - fromIndex, nullsPermitted);
        }
    }

    private static final class ListCursor<E> implements ListIterator<E> {
        private final Object[] items;
        private final int offset;
        private final int length;
        private int pos;

        ListCursor(Object[] items, int offset, int length, int pos) {
            this.items = items;
            this.offset = offset;
            this.length = length;
            this.pos = pos;
        }

        @Override public boolean hasNext() { return pos < length; }
        @Override public boolean hasPrevious() { return pos > 0; }
        @Override public int nextIndex() { return pos; }
        @Override public int previousIndex() { return pos - 1; }

        @Override
        @SuppressWarnings("unchecked")
        public E next() {
            if (pos >= length) throw new NoSuchElementException();
            return (E) items[offset + pos++];
        }

        @Override
        @SuppressWarnings("unchecked")
        public E previous() {
            if (pos <= 0) throw new NoSuchElementException();
            return (E) items[offset + (--pos)];
        }

        @Override public void remove() { throw rejectMutation(); }
        @Override public void set(E e) { throw rejectMutation(); }
        @Override public void add(E e) { throw rejectMutation(); }
    }

    abstract static class AbstractImmutableSet<E> extends AbstractSet<E> {
        @Override public boolean add(E e) { throw rejectMutation(); }
        @Override public boolean addAll(Collection<? extends E> c) { throw rejectMutation(); }
        @Override public void clear() { throw rejectMutation(); }
        @Override public boolean remove(Object o) { throw rejectMutation(); }
        @Override public boolean removeAll(Collection<?> c) { throw rejectMutation(); }
        @Override public boolean removeIf(Predicate<? super E> filter) { throw rejectMutation(); }
        @Override public boolean retainAll(Collection<?> c) { throw rejectMutation(); }
    }

    private static int chooseIndexCapacity(int count) {
        int cap = 2;
        int want = Math.max(2, count * 2);
        while (cap < want && cap < (1 << 30)) cap <<= 1;
        return cap;
    }

    private static int mix(Object key) {
        int h = key.hashCode();
        return h ^ (h >>> 16);
    }

    /** Unmodifiable set storing elements in supplied order alongside an open-addressing index of 1-based positions. */
    private static final class SetN<E> extends AbstractImmutableSet<E> implements java.io.Serializable {
        private final Object[] ordered;
        private final int[] indexTable;

        SetN(Object[] items) {
            this.ordered = items;
            if (items.length == 0) {
                this.indexTable = null;
                return;
            }
            int cap = chooseIndexCapacity(items.length);
            int mask = cap - 1;
            int[] table = new int[cap];
            for (int i = 0; i < items.length; i++) {
                Object elem = items[i];
                int slot = mix(elem) & mask;
                while (table[slot] != 0) {
                    if (elem.equals(items[table[slot] - 1])) {
                        throw new IllegalArgumentException("duplicate element: ".concat(String.valueOf(elem)));
                    }
                    slot = (slot + 1) & mask;
                }
                table[slot] = i + 1;
            }
            this.indexTable = table;
        }

        @Override
        public int size() {
            return ordered.length;
        }

        @Override
        public boolean contains(Object o) {
            Objects.requireNonNull(o);
            if (indexTable == null) return false;
            int mask = indexTable.length - 1;
            int slot = mix(o) & mask;
            while (indexTable[slot] != 0) {
                if (o.equals(ordered[indexTable[slot] - 1])) return true;
                slot = (slot + 1) & mask;
            }
            return false;
        }

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {
                private int pos;

                @Override
                public boolean hasNext() {
                    return pos < ordered.length;
                }

                @Override
                @SuppressWarnings("unchecked")
                public E next() {
                    if (pos >= ordered.length) throw new NoSuchElementException();
                    return (E) ordered[pos++];
                }
            };
        }

        @Override
        public int hashCode() {
            int sum = 0;
            for (Object item : ordered) sum += item.hashCode();
            return sum;
        }
    }

    abstract static class AbstractImmutableMap<K, V> extends AbstractMap<K, V> {
        @Override public void clear() { throw rejectMutation(); }
        @Override public V compute(K key, BiFunction<? super K, ? super V, ? extends V> rf) { throw rejectMutation(); }
        @Override public V computeIfAbsent(K key, Function<? super K, ? extends V> mf) { throw rejectMutation(); }
        @Override public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> rf) { throw rejectMutation(); }
        @Override public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> rf) { throw rejectMutation(); }
        @Override public V put(K key, V value) { throw rejectMutation(); }
        @Override public void putAll(Map<? extends K, ? extends V> m) { throw rejectMutation(); }
        @Override public V putIfAbsent(K key, V value) { throw rejectMutation(); }
        @Override public V remove(Object key) { throw rejectMutation(); }
        @Override public boolean remove(Object key, Object value) { throw rejectMutation(); }
        @Override public V replace(K key, V value) { throw rejectMutation(); }
        @Override public boolean replace(K key, V oldValue, V newValue) { throw rejectMutation(); }
        @Override public void replaceAll(BiFunction<? super K, ? super V, ? extends V> f) { throw rejectMutation(); }
    }

    static final class SingleMap<K, V> extends AbstractImmutableMap<K, V> {
        private final K singleKey;
        private final V singleVal;

        SingleMap(K key, V value) {
            this.singleKey = Objects.requireNonNull(key);
            this.singleVal = Objects.requireNonNull(value);
        }

        @Override
        public int size() {
            return 1;
        }

        @Override
        public boolean containsKey(Object o) {
            return o.equals(singleKey);
        }

        @Override
        public boolean containsValue(Object o) {
            return o.equals(singleVal);
        }

        @Override
        public V get(Object o) {
            return o.equals(singleKey) ? singleVal : null;
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return Set.of(new KeyValueHolder<>(singleKey, singleVal));
        }

        @Override
        public int hashCode() {
            return singleKey.hashCode() ^ singleVal.hashCode();
        }
    }

    /** Unmodifiable map preserving supplied key order with an open-addressing hash index for O(1) lookups. */
    private static final class MapN<K, V> extends AbstractImmutableMap<K, V> implements java.io.Serializable {
        private final Object[] keys;
        private final Object[] vals;
        private final int[] indexTable;

        MapN(Object[] keys, Object[] vals) {
            this.keys = keys;
            this.vals = vals;
            if (keys.length == 0) {
                this.indexTable = null;
                return;
            }
            int cap = chooseIndexCapacity(keys.length);
            int mask = cap - 1;
            int[] table = new int[cap];
            for (int i = 0; i < keys.length; i++) {
                Object k = keys[i];
                int slot = mix(k) & mask;
                while (table[slot] != 0) {
                    if (k.equals(keys[table[slot] - 1])) {
                        throw new IllegalArgumentException("duplicate key: ".concat(String.valueOf(k)));
                    }
                    slot = (slot + 1) & mask;
                }
                table[slot] = i + 1;
            }
            this.indexTable = table;
        }

        private int locateKey(Object key) {
            Objects.requireNonNull(key);
            if (indexTable == null) return -1;
            int mask = indexTable.length - 1;
            int slot = mix(key) & mask;
            while (indexTable[slot] != 0) {
                int idx = indexTable[slot] - 1;
                if (key.equals(keys[idx])) return idx;
                slot = (slot + 1) & mask;
            }
            return -1;
        }

        @Override
        public int size() {
            return keys.length;
        }

        @Override
        public boolean containsKey(Object key) {
            return locateKey(key) >= 0;
        }

        @Override
        public boolean containsValue(Object value) {
            Objects.requireNonNull(value);
            for (Object v : vals) {
                if (value.equals(v)) return true;
            }
            return false;
        }

        @Override
        @SuppressWarnings("unchecked")
        public V get(Object key) {
            int idx = locateKey(key);
            return idx >= 0 ? (V) vals[idx] : null;
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return new AbstractImmutableSet<Entry<K, V>>() {
                @Override
                public int size() {
                    return keys.length;
                }

                @Override
                public boolean contains(Object o) {
                    if (!(o instanceof Entry<?, ?> e)) return false;
                    Object k = e.getKey();
                    Object v = e.getValue();
                    if (k == null || v == null) return false;
                    int idx = locateKey(k);
                    return idx >= 0 && v.equals(vals[idx]);
                }

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    return new Iterator<Entry<K, V>>() {
                        private int pos;

                        @Override
                        public boolean hasNext() {
                            return pos < keys.length;
                        }

                        @Override
                        @SuppressWarnings("unchecked")
                        public Entry<K, V> next() {
                            if (pos >= keys.length) throw new NoSuchElementException();
                            int i = pos++;
                            return new KeyValueHolder<>((K) keys[i], (V) vals[i]);
                        }
                    };
                }
            };
        }

        @Override
        public int hashCode() {
            int total = 0;
            for (int i = 0; i < keys.length; i++) {
                total += keys[i].hashCode() ^ vals[i].hashCode();
            }
            return total;
        }
    }
}
