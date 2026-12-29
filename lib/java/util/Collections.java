package java.util;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

/**
 * The model of java.util.Collections: algorithms (documented Fisher-Yates shuffle, three-reversal rotate,
 * binary search, min/max, copy, replaceAll, subList search), singletons, empties, nCopies, unmodifiable,
 * synchronized, and checked collection/map views, and set/LIFO adapters.
 */
public class Collections {
    private Collections() {}

    @SuppressWarnings("rawtypes")
    public static final Set EMPTY_SET = new EmptySet<>();
    @SuppressWarnings("rawtypes")
    public static final List EMPTY_LIST = new EmptyList<>();
    @SuppressWarnings("rawtypes")
    public static final Map EMPTY_MAP = new EmptyMap<>();

    private static final Iterator<Object> NO_ITEMS = new EmptyIter<>();
    private static final ListIterator<Object> NO_LIST_ITEMS = new EmptyListIter<>();
    private static final Enumeration<Object> NO_ENUM_ITEMS = new EmptyEnum<>();
    private static final NavigableSet<Object> EMPTY_NAV_SET = new EmptyNavigableSet<>();
    private static final NavigableMap<Object, Object> EMPTY_NAV_MAP = new EmptyNavigableMap<>();

    private static Random sharedRandom;

    /** Called by Stream.toList(): immutable list allowing null elements, wrapping a freshly created array. */
    public static <E> List<E> jListFromTrustedArrayNullsAllowed(Object[] a) {
        return ImmutableCollections.nullableListFromTrusted(a);
    }

    // ---- Algorithms ----

    public static <T extends Comparable<? super T>> void sort(List<T> list) {
        list.sort(null);
    }

    public static <T> void sort(List<T> list, Comparator<? super T> c) {
        list.sort(c);
    }

    public static <T> int binarySearch(List<? extends Comparable<? super T>> list, T key) {
        if (list instanceof RandomAccess || list.size() < 5000) {
            int lo = 0, hi = list.size() - 1;
            while (lo <= hi) {
                int mid = (lo + hi) >>> 1;
                int cmp = list.get(mid).compareTo(key);
                if (cmp < 0) lo = mid + 1;
                else if (cmp > 0) hi = mid - 1;
                else return mid;
            }
            return -(lo + 1);
        }
        return binarySearchSequential(list, key);
    }

    private static <T> int binarySearchSequential(List<? extends Comparable<? super T>> list, T key) {
        int lo = 0, hi = list.size() - 1;
        ListIterator<? extends Comparable<? super T>> cursor = list.listIterator();
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int cmp = fetchAt(cursor, mid).compareTo(key);
            if (cmp < 0) lo = mid + 1;
            else if (cmp > 0) hi = mid - 1;
            else return mid;
        }
        return -(lo + 1);
    }

    public static <T> int binarySearch(List<? extends T> list, T key, Comparator<? super T> c) {
        if (c == null) {
            @SuppressWarnings("unchecked")
            List<? extends Comparable<? super T>> natural = (List<? extends Comparable<? super T>>) list;
            return binarySearch(natural, key);
        }
        if (list instanceof RandomAccess || list.size() < 5000) {
            int lo = 0, hi = list.size() - 1;
            while (lo <= hi) {
                int mid = (lo + hi) >>> 1;
                int cmp = c.compare(list.get(mid), key);
                if (cmp < 0) lo = mid + 1;
                else if (cmp > 0) hi = mid - 1;
                else return mid;
            }
            return -(lo + 1);
        }
        int lo = 0, hi = list.size() - 1;
        ListIterator<? extends T> cursor = list.listIterator();
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int cmp = c.compare(fetchAt(cursor, mid), key);
            if (cmp < 0) lo = mid + 1;
            else if (cmp > 0) hi = mid - 1;
            else return mid;
        }
        return -(lo + 1);
    }

    private static <T> T fetchAt(ListIterator<? extends T> cursor, int target) {
        int pos = cursor.nextIndex();
        if (pos <= target) {
            T val;
            do {
                val = cursor.next();
            } while (pos++ < target);
            return val;
        }
        T val;
        do {
            val = cursor.previous();
        } while (--pos > target);
        return val;
    }

    public static void reverse(List<?> list) {
        int n = list.size();
        if (n < 2) return;
        if (list instanceof RandomAccess || n < 18) {
            for (int l = 0, r = n - 1; l < r; l++, r--) swap(list, l, r);
            return;
        }
        reverseViaIterators(list);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void reverseViaIterators(List list) {
        ListIterator fwd = list.listIterator();
        ListIterator bwd = list.listIterator(list.size());
        for (int i = 0, half = list.size() >>> 1; i < half; i++) {
            Object a = fwd.next();
            fwd.set(bwd.previous());
            bwd.set(a);
        }
    }

    public static void shuffle(List<?> list) {
        Random rnd = sharedRandom;
        if (rnd == null) sharedRandom = rnd = new Random();
        shuffle(list, rnd);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void shuffle(List<?> list, Random rnd) {
        int n = list.size();
        if (n < 2) return;
        if (list instanceof RandomAccess || n < 5) {
            for (int i = n; i > 1; i--) {
                swap(list, i - 1, rnd.nextInt(i));
            }
            return;
        }
        Object[] buf = list.toArray();
        for (int i = n; i > 1; i--) {
            int pick = rnd.nextInt(i);
            Object tmp = buf[i - 1];
            buf[i - 1] = buf[pick];
            buf[pick] = tmp;
        }
        ListIterator cursor = list.listIterator();
        for (Object item : buf) {
            cursor.next();
            cursor.set(item);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void swap(List<?> list, int i, int j) {
        List raw = list;
        raw.set(i, raw.set(j, raw.get(i)));
    }

    public static <T> void fill(List<? super T> list, T obj) {
        int n = list.size();
        if (list instanceof RandomAccess || n < 25) {
            for (int i = 0; i < n; i++) list.set(i, obj);
        } else {
            ListIterator<? super T> cursor = list.listIterator();
            while (cursor.hasNext()) {
                cursor.next();
                cursor.set(obj);
            }
        }
    }

    public static <T> void copy(List<? super T> dest, List<? extends T> src) {
        int srcLen = src.size();
        if (srcLen > dest.size()) throw new IndexOutOfBoundsException("Source does not fit in dest");
        if (srcLen == 0) return;
        if ((src instanceof RandomAccess && dest instanceof RandomAccess) || srcLen < 10) {
            for (int i = 0; i < srcLen; i++) dest.set(i, src.get(i));
        } else {
            ListIterator<? super T> d = dest.listIterator();
            ListIterator<? extends T> s = src.listIterator();
            for (int i = 0; i < srcLen; i++) {
                d.next();
                d.set(s.next());
            }
        }
    }

    public static <T extends Object & Comparable<? super T>> T min(Collection<? extends T> coll) {
        Iterator<? extends T> cursor = coll.iterator();
        T best = cursor.next();
        while (cursor.hasNext()) {
            T cur = cursor.next();
            if (cur.compareTo(best) < 0) best = cur;
        }
        return best;
    }

    public static <T> T min(Collection<? extends T> coll, Comparator<? super T> comp) {
        if (comp == null) {
            @SuppressWarnings("unchecked")
            T res = (T) min((Collection) coll);
            return res;
        }
        Iterator<? extends T> cursor = coll.iterator();
        T best = cursor.next();
        while (cursor.hasNext()) {
            T cur = cursor.next();
            if (comp.compare(cur, best) < 0) best = cur;
        }
        return best;
    }

    public static <T extends Object & Comparable<? super T>> T max(Collection<? extends T> coll) {
        Iterator<? extends T> cursor = coll.iterator();
        T best = cursor.next();
        while (cursor.hasNext()) {
            T cur = cursor.next();
            if (cur.compareTo(best) > 0) best = cur;
        }
        return best;
    }

    public static <T> T max(Collection<? extends T> coll, Comparator<? super T> comp) {
        if (comp == null) {
            @SuppressWarnings("unchecked")
            T res = (T) max((Collection) coll);
            return res;
        }
        Iterator<? extends T> cursor = coll.iterator();
        T best = cursor.next();
        while (cursor.hasNext()) {
            T cur = cursor.next();
            if (comp.compare(cur, best) > 0) best = cur;
        }
        return best;
    }

    /** Rotates list by distance using three slice reversals (works uniformly on any List). */
    public static void rotate(List<?> list, int distance) {
        int n = list.size();
        if (n <= 1) return;
        int shift = distance % n;
        if (shift < 0) shift += n;
        if (shift == 0) return;
        int split = n - shift;
        reverse(list.subList(0, split));
        reverse(list.subList(split, n));
        reverse(list);
    }

    public static <T> boolean replaceAll(List<T> list, T oldVal, T newVal) {
        boolean changed = false;
        int n = list.size();
        if (list instanceof RandomAccess || n < 11) {
            for (int i = 0; i < n; i++) {
                if (Objects.equals(oldVal, list.get(i))) {
                    list.set(i, newVal);
                    changed = true;
                }
            }
        } else {
            ListIterator<T> cursor = list.listIterator();
            while (cursor.hasNext()) {
                if (Objects.equals(oldVal, cursor.next())) {
                    cursor.set(newVal);
                    changed = true;
                }
            }
        }
        return changed;
    }

    public static int indexOfSubList(List<?> source, List<?> target) {
        int srcSize = source.size();
        int tgtSize = target.size();
        int maxStart = srcSize - tgtSize;
        if (tgtSize == 0) return 0;
        if (maxStart < 0) return -1;
        if (source instanceof RandomAccess && target instanceof RandomAccess) {
            for (int start = 0; start <= maxStart; start++) {
                boolean match = true;
                for (int j = 0; j < tgtSize; j++) {
                    if (!Objects.equals(target.get(j), source.get(start + j))) {
                        match = false;
                        break;
                    }
                }
                if (match) return start;
            }
            return -1;
        }
        Object[] srcArr = source.toArray();
        Object[] tgtArr = target.toArray();
        for (int start = 0; start <= maxStart; start++) {
            boolean match = true;
            for (int j = 0; j < tgtSize; j++) {
                if (!Objects.equals(tgtArr[j], srcArr[start + j])) {
                    match = false;
                    break;
                }
            }
            if (match) return start;
        }
        return -1;
    }

    public static int lastIndexOfSubList(List<?> source, List<?> target) {
        int srcSize = source.size();
        int tgtSize = target.size();
        int maxStart = srcSize - tgtSize;
        if (tgtSize == 0) return srcSize;
        if (maxStart < 0) return -1;
        Object[] srcArr = source.toArray();
        Object[] tgtArr = target.toArray();
        for (int start = maxStart; start >= 0; start--) {
            boolean match = true;
            for (int j = 0; j < tgtSize; j++) {
                if (!Objects.equals(tgtArr[j], srcArr[start + j])) {
                    match = false;
                    break;
                }
            }
            if (match) return start;
        }
        return -1;
    }

    public static int frequency(Collection<?> c, Object o) {
        int hits = 0;
        if (o == null) {
            for (Object item : c) if (item == null) hits++;
        } else {
            for (Object item : c) if (o.equals(item)) hits++;
        }
        return hits;
    }

    public static boolean disjoint(Collection<?> c1, Collection<?> c2) {
        Collection<?> iterated = c1;
        Collection<?> lookup = c2;
        if ((c1 instanceof Set) && !(c2 instanceof Set)) {
            iterated = c2;
            lookup = c1;
        } else if (!(c2 instanceof Set) && c1.size() > c2.size()) {
            iterated = c2;
            lookup = c1;
        }
        for (Object item : iterated) {
            if (lookup.contains(item)) return false;
        }
        return true;
    }

    @SafeVarargs
    public static <T> boolean addAll(Collection<? super T> c, T... elements) {
        boolean changed = false;
        for (T elem : elements) changed |= c.add(elem);
        return changed;
    }

    // ---- Reverse comparators ----

    @SuppressWarnings("unchecked")
    public static <T> Comparator<T> reverseOrder() {
        return (Comparator<T>) NaturalReverse.INSTANCE;
    }

    @SuppressWarnings("unchecked")
    public static <T> Comparator<T> reverseOrder(Comparator<T> cmp) {
        if (cmp == null) return reverseOrder();
        if (cmp instanceof ReversedCmp<?> rc) return (Comparator<T>) rc.inner;
        if (cmp == NaturalReverse.INSTANCE) return (Comparator<T>) Comparators.NaturalOrderComparator.INSTANCE;
        return new ReversedCmp<>(cmp);
    }

    private static final class NaturalReverse implements Comparator<Comparable<Object>>, java.io.Serializable {
        static final NaturalReverse INSTANCE = new NaturalReverse();

        @Override
        public int compare(Comparable<Object> a, Comparable<Object> b) {
            return b.compareTo(a);
        }

        @Override
        public Comparator<Comparable<Object>> reversed() {
            return Comparator.naturalOrder();
        }
    }

    private static final class ReversedCmp<T> implements Comparator<T>, java.io.Serializable {
        final Comparator<T> inner;

        ReversedCmp(Comparator<T> inner) {
            this.inner = inner;
        }

        @Override
        public int compare(T a, T b) {
            return inner.compare(b, a);
        }

        @Override
        public boolean equals(Object o) {
            return o == this || (o instanceof ReversedCmp<?> other && inner.equals(other.inner));
        }

        @Override
        public int hashCode() {
            return inner.hashCode() ^ Integer.MIN_VALUE;
        }

        @Override
        public Comparator<T> reversed() {
            return inner;
        }
    }

    // ---- Enumeration adapters ----

    public static <T> Enumeration<T> enumeration(Collection<T> c) {
        Iterator<T> cursor = c.iterator();
        return new Enumeration<T>() {
            @Override public boolean hasMoreElements() { return cursor.hasNext(); }
            @Override public T nextElement() { return cursor.next(); }
        };
    }

    public static <T> ArrayList<T> list(Enumeration<T> e) {
        ArrayList<T> out = new ArrayList<>();
        while (e.hasMoreElements()) out.add(e.nextElement());
        return out;
    }

    // ---- Set-from-map & LIFO queue adapters ----

    public static <E> Set<E> newSetFromMap(Map<E, Boolean> map) {
        if (!map.isEmpty()) throw new IllegalArgumentException("Map is non-empty");
        return new MapBackedSet<>(map);
    }

    public static <E> SequencedSet<E> newSequencedSetFromMap(SequencedMap<E, Boolean> map) {
        if (!map.isEmpty()) throw new IllegalArgumentException("Map is non-empty");
        return new SequencedMapBackedSet<>(map);
    }

    public static <T> Queue<T> asLifoQueue(Deque<T> deque) {
        return new LifoQueueView<>(Objects.requireNonNull(deque));
    }

    private static class MapBackedSet<E> extends AbstractSet<E> implements java.io.Serializable {
        final Map<E, Boolean> map;
        final Set<E> keys;

        MapBackedSet(Map<E, Boolean> map) {
            this.map = map;
            this.keys = map.keySet();
        }

        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
        @Override public boolean isEmpty() { return map.isEmpty(); }
        @Override public boolean contains(Object o) { return map.containsKey(o); }
        @Override public boolean remove(Object o) { return map.remove(o) != null; }
        @Override public boolean add(E e) { return map.put(e, Boolean.TRUE) == null; }
        @Override public Iterator<E> iterator() { return keys.iterator(); }
        @Override public Object[] toArray() { return keys.toArray(); }
        @Override public <T> T[] toArray(T[] a) { return keys.toArray(a); }
        @Override public String toString() { return keys.toString(); }
        @Override public int hashCode() { return keys.hashCode(); }
        @Override public boolean equals(Object o) { return o == this || keys.equals(o); }
        @Override public boolean containsAll(Collection<?> c) { return keys.containsAll(c); }
        @Override public boolean removeAll(Collection<?> c) { return keys.removeAll(c); }
        @Override public boolean retainAll(Collection<?> c) { return keys.retainAll(c); }
        @Override public void forEach(Consumer<? super E> action) { keys.forEach(action); }
        @Override public boolean removeIf(Predicate<? super E> filter) { return keys.removeIf(filter); }
        @Override public Spliterator<E> spliterator() { return keys.spliterator(); }
        @Override public Stream<E> stream() { return keys.stream(); }
    }

    private static final class SequencedMapBackedSet<E> extends MapBackedSet<E> implements SequencedSet<E> {
        private final SequencedMap<E, Boolean> seqMap;

        SequencedMapBackedSet(SequencedMap<E, Boolean> map) {
            super(map);
            this.seqMap = map;
        }

        @Override public void addFirst(E e) { seqMap.putFirst(e, Boolean.TRUE); }
        @Override public void addLast(E e) { seqMap.putLast(e, Boolean.TRUE); }
        @Override public E getFirst() { return seqMap.sequencedKeySet().getFirst(); }
        @Override public E getLast() { return seqMap.sequencedKeySet().getLast(); }
        @Override public E removeFirst() { return seqMap.sequencedKeySet().removeFirst(); }
        @Override public E removeLast() { return seqMap.sequencedKeySet().removeLast(); }
        @Override public SequencedSet<E> reversed() { return new SequencedMapBackedSet<>(seqMap.reversed()); }
    }

    private static final class LifoQueueView<E> extends AbstractCollection<E> implements Queue<E>, java.io.Serializable {
        private final Deque<E> deque;

        LifoQueueView(Deque<E> deque) {
            this.deque = deque;
        }

        @Override public boolean add(E e) { deque.addFirst(e); return true; }
        @Override public boolean offer(E e) { return deque.offerFirst(e); }
        @Override public E poll() { return deque.pollFirst(); }
        @Override public E remove() { return deque.removeFirst(); }
        @Override public E peek() { return deque.peekFirst(); }
        @Override public E element() { return deque.getFirst(); }
        @Override public void clear() { deque.clear(); }
        @Override public int size() { return deque.size(); }
        @Override public boolean isEmpty() { return deque.isEmpty(); }
        @Override public boolean contains(Object o) { return deque.contains(o); }
        @Override public boolean remove(Object o) { return deque.remove(o); }
        @Override public Iterator<E> iterator() { return deque.iterator(); }
        @Override public Object[] toArray() { return deque.toArray(); }
        @Override public <T> T[] toArray(T[] a) { return deque.toArray(a); }
        @Override public String toString() { return deque.toString(); }
        @Override public boolean containsAll(Collection<?> c) { return deque.containsAll(c); }
        @Override public boolean removeAll(Collection<?> c) { return deque.removeAll(c); }
        @Override public boolean retainAll(Collection<?> c) { return deque.retainAll(c); }
        @Override public void forEach(Consumer<? super E> action) { deque.forEach(action); }
        @Override public boolean removeIf(Predicate<? super E> filter) { return deque.removeIf(filter); }
        @Override public Spliterator<E> spliterator() { return deque.spliterator(); }
    }

    // ---- Empties ----

    @SuppressWarnings("unchecked") public static <T> Iterator<T> emptyIterator() { return (Iterator<T>) NO_ITEMS; }
    @SuppressWarnings("unchecked") public static <T> ListIterator<T> emptyListIterator() { return (ListIterator<T>) NO_LIST_ITEMS; }
    @SuppressWarnings("unchecked") public static <T> Enumeration<T> emptyEnumeration() { return (Enumeration<T>) NO_ENUM_ITEMS; }
    @SuppressWarnings("unchecked") public static <T> Set<T> emptySet() { return (Set<T>) EMPTY_SET; }
    @SuppressWarnings("unchecked") public static <E> SortedSet<E> emptySortedSet() { return (SortedSet<E>) EMPTY_NAV_SET; }
    @SuppressWarnings("unchecked") public static <E> NavigableSet<E> emptyNavigableSet() { return (NavigableSet<E>) EMPTY_NAV_SET; }
    @SuppressWarnings("unchecked") public static <T> List<T> emptyList() { return (List<T>) EMPTY_LIST; }
    @SuppressWarnings("unchecked") public static <K, V> Map<K, V> emptyMap() { return (Map<K, V>) EMPTY_MAP; }
    @SuppressWarnings("unchecked") public static <K, V> SortedMap<K, V> emptySortedMap() { return (SortedMap<K, V>) EMPTY_NAV_MAP; }
    @SuppressWarnings("unchecked") public static <K, V> NavigableMap<K, V> emptyNavigableMap() { return (NavigableMap<K, V>) EMPTY_NAV_MAP; }

    private static class EmptyIter<E> implements Iterator<E> {
        @Override public boolean hasNext() { return false; }
        @Override public E next() { throw new NoSuchElementException(); }
        @Override public void remove() { throw new IllegalStateException(); }
        @Override public void forEachRemaining(Consumer<? super E> action) { Objects.requireNonNull(action); }
    }

    private static final class EmptyListIter<E> extends EmptyIter<E> implements ListIterator<E> {
        @Override public boolean hasPrevious() { return false; }
        @Override public E previous() { throw new NoSuchElementException(); }
        @Override public int nextIndex() { return 0; }
        @Override public int previousIndex() { return -1; }
        @Override public void set(E e) { throw new IllegalStateException(); }
        @Override public void add(E e) { throw new UnsupportedOperationException(); }
    }

    private static final class EmptyEnum<E> implements Enumeration<E> {
        @Override public boolean hasMoreElements() { return false; }
        @Override public E nextElement() { throw new NoSuchElementException(); }
    }

    private static final class EmptySet<E> extends AbstractSet<E> implements java.io.Serializable {
        @Override public Iterator<E> iterator() { return emptyIterator(); }
        @Override public int size() { return 0; }
        @Override public boolean isEmpty() { return true; }
        @Override public void clear() {}
        @Override public boolean contains(Object o) { return false; }
        @Override public boolean containsAll(Collection<?> c) { return c.isEmpty(); }
        @Override public Object[] toArray() { return new Object[0]; }
        @Override public <T> T[] toArray(T[] a) { if (a.length > 0) a[0] = null; return a; }
        @Override public void forEach(Consumer<? super E> action) { Objects.requireNonNull(action); }
        @Override public boolean removeIf(Predicate<? super E> filter) { Objects.requireNonNull(filter); return false; }
        @Override public Spliterator<E> spliterator() { return Spliterators.emptySpliterator(); }
    }

    private static final class EmptyList<E> extends AbstractList<E> implements RandomAccess, java.io.Serializable {
        @Override public Iterator<E> iterator() { return emptyIterator(); }
        @Override public ListIterator<E> listIterator() { return emptyListIterator(); }
        @Override public ListIterator<E> listIterator(int index) {
            if (index != 0) throw new IndexOutOfBoundsException("Index: ".concat(Integer.toString(index)));
            return emptyListIterator();
        }
        @Override public int size() { return 0; }
        @Override public boolean isEmpty() { return true; }
        @Override public void clear() {}
        @Override public boolean contains(Object o) { return false; }
        @Override public boolean containsAll(Collection<?> c) { return c.isEmpty(); }
        @Override public Object[] toArray() { return new Object[0]; }
        @Override public <T> T[] toArray(T[] a) { if (a.length > 0) a[0] = null; return a; }
        @Override public E get(int index) { throw new IndexOutOfBoundsException("Index: ".concat(Integer.toString(index))); }
        @Override public boolean equals(Object o) { return (o instanceof List<?> l) && l.isEmpty(); }
        @Override public int hashCode() { return 1; }
        @Override public void forEach(Consumer<? super E> action) { Objects.requireNonNull(action); }
        @Override public boolean removeIf(Predicate<? super E> filter) { Objects.requireNonNull(filter); return false; }
        @Override public void replaceAll(UnaryOperator<E> operator) { Objects.requireNonNull(operator); }
        @Override public void sort(Comparator<? super E> c) {}
        @Override public Spliterator<E> spliterator() { return Spliterators.emptySpliterator(); }
    }

    private static final class EmptyMap<K, V> extends AbstractMap<K, V> implements java.io.Serializable {
        @Override public int size() { return 0; }
        @Override public boolean isEmpty() { return true; }
        @Override public void clear() {}
        @Override public boolean containsKey(Object key) { return false; }
        @Override public boolean containsValue(Object value) { return false; }
        @Override public V get(Object key) { return null; }
        @Override public V getOrDefault(Object key, V defaultValue) { return defaultValue; }
        @Override public Set<K> keySet() { return emptySet(); }
        @Override public Collection<V> values() { return emptySet(); }
        @Override public Set<Entry<K, V>> entrySet() { return emptySet(); }
        @Override public boolean equals(Object o) { return (o instanceof Map<?, ?> m) && m.isEmpty(); }
        @Override public int hashCode() { return 0; }
        @Override public void forEach(BiConsumer<? super K, ? super V> action) { Objects.requireNonNull(action); }
        @Override public void replaceAll(BiFunction<? super K, ? super V, ? extends V> fn) { Objects.requireNonNull(fn); }
        @Override public V putIfAbsent(K key, V value) { throw new UnsupportedOperationException(); }
        @Override public boolean remove(Object key, Object value) { throw new UnsupportedOperationException(); }
        @Override public boolean replace(K key, V oldValue, V newValue) { throw new UnsupportedOperationException(); }
        @Override public V replace(K key, V value) { throw new UnsupportedOperationException(); }
        @Override public V computeIfAbsent(K key, Function<? super K, ? extends V> fn) { throw new UnsupportedOperationException(); }
        @Override public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> fn) { throw new UnsupportedOperationException(); }
        @Override public V compute(K key, BiFunction<? super K, ? super V, ? extends V> fn) { throw new UnsupportedOperationException(); }
        @Override public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> fn) { throw new UnsupportedOperationException(); }
    }

    private static final class EmptyNavigableSet<E> extends AbstractSet<E> implements NavigableSet<E>, java.io.Serializable {
        @Override public int size() { return 0; }
        @Override public boolean isEmpty() { return true; }
        @Override public boolean contains(Object o) { return false; }
        @Override public Iterator<E> iterator() { return emptyIterator(); }
        @Override public Iterator<E> descendingIterator() { return emptyIterator(); }
        @Override public Spliterator<E> spliterator() { return Spliterators.emptySpliterator(); }
        @Override public Comparator<? super E> comparator() { return null; }
        @Override public E first() { throw new NoSuchElementException(); }
        @Override public E last() { throw new NoSuchElementException(); }
        @Override public E lower(E e) { return null; }
        @Override public E floor(E e) { return null; }
        @Override public E ceiling(E e) { return null; }
        @Override public E higher(E e) { return null; }
        @Override public E pollFirst() { return null; }
        @Override public E pollLast() { return null; }
        @Override public NavigableSet<E> descendingSet() { return this; }
        @Override public SortedSet<E> subSet(E from, E to) { return subSet(from, true, to, false); }
        @Override public SortedSet<E> headSet(E to) { return headSet(to, false); }
        @Override public SortedSet<E> tailSet(E from) { return tailSet(from, true); }
        @Override public NavigableSet<E> subSet(E from, boolean fi, E to, boolean ti) {
            Objects.requireNonNull(from);
            Objects.requireNonNull(to);
            @SuppressWarnings("unchecked")
            int cmp = ((Comparable<Object>) from).compareTo(to);
            if (cmp > 0) throw new IllegalArgumentException("fromKey > toKey");
            return this;
        }
        @Override public NavigableSet<E> headSet(E to, boolean ti) { Objects.requireNonNull(to); return this; }
        @Override public NavigableSet<E> tailSet(E from, boolean fi) { Objects.requireNonNull(from); return this; }
    }

    private static final class EmptyNavigableMap<K, V> extends AbstractMap<K, V> implements NavigableMap<K, V>, java.io.Serializable {
        @Override public int size() { return 0; }
        @Override public boolean isEmpty() { return true; }
        @Override public Set<Entry<K, V>> entrySet() { return emptySet(); }
        @Override public Comparator<? super K> comparator() { return null; }
        @Override public K firstKey() { throw new NoSuchElementException(); }
        @Override public K lastKey() { throw new NoSuchElementException(); }
        @Override public Entry<K, V> lowerEntry(K key) { return null; }
        @Override public K lowerKey(K key) { return null; }
        @Override public Entry<K, V> floorEntry(K key) { return null; }
        @Override public K floorKey(K key) { return null; }
        @Override public Entry<K, V> ceilingEntry(K key) { return null; }
        @Override public K ceilingKey(K key) { return null; }
        @Override public Entry<K, V> higherEntry(K key) { return null; }
        @Override public K higherKey(K key) { return null; }
        @Override public Entry<K, V> firstEntry() { return null; }
        @Override public Entry<K, V> lastEntry() { return null; }
        @Override public Entry<K, V> pollFirstEntry() { return null; }
        @Override public Entry<K, V> pollLastEntry() { return null; }
        @Override public NavigableMap<K, V> descendingMap() { return this; }
        @Override public NavigableSet<K> navigableKeySet() { return emptyNavigableSet(); }
        @Override public NavigableSet<K> descendingKeySet() { return emptyNavigableSet(); }
        @Override public SortedMap<K, V> subMap(K from, K to) { return subMap(from, true, to, false); }
        @Override public SortedMap<K, V> headMap(K to) { return headMap(to, false); }
        @Override public SortedMap<K, V> tailMap(K from) { return tailMap(from, true); }
        @Override public NavigableMap<K, V> subMap(K from, boolean fi, K to, boolean ti) {
            Objects.requireNonNull(from);
            Objects.requireNonNull(to);
            @SuppressWarnings("unchecked")
            int cmp = ((Comparable<Object>) from).compareTo(to);
            if (cmp > 0) throw new IllegalArgumentException("fromKey > toKey");
            return this;
        }
        @Override public NavigableMap<K, V> headMap(K to, boolean ti) { Objects.requireNonNull(to); return this; }
        @Override public NavigableMap<K, V> tailMap(K from, boolean fi) { Objects.requireNonNull(from); return this; }
    }

    // ---- Singletons and nCopies ----

    public static <T> Set<T> singleton(T o) {
        return new OneSet<>(o);
    }

    public static <T> List<T> singletonList(T o) {
        return new OneList<>(o);
    }

    public static <K, V> Map<K, V> singletonMap(K key, V value) {
        return new OneMap<>(key, value);
    }

    public static <T> List<T> nCopies(int n, T o) {
        if (n < 0) throw new IllegalArgumentException("List length = ".concat(Integer.toString(n)));
        return new RepeatedList<>(n, o);
    }

    private static <E> Iterator<E> singleIter(E value) {
        return new Iterator<E>() {
            private boolean pending = true;
            @Override public boolean hasNext() { return pending; }
            @Override public E next() {
                if (!pending) throw new NoSuchElementException();
                pending = false;
                return value;
            }
            @Override public void forEachRemaining(Consumer<? super E> action) {
                Objects.requireNonNull(action);
                if (pending) {
                    pending = false;
                    action.accept(value);
                }
            }
        };
    }

    private static final class OneSet<E> extends AbstractSet<E> implements java.io.Serializable {
        private final E item;
        OneSet(E item) { this.item = item; }
        @Override public Iterator<E> iterator() { return singleIter(item); }
        @Override public int size() { return 1; }
        @Override public boolean contains(Object o) { return Objects.equals(o, item); }
        @Override public void forEach(Consumer<? super E> action) { action.accept(item); }
        @Override public boolean removeIf(Predicate<? super E> filter) { throw new UnsupportedOperationException(); }
        @Override public int hashCode() { return Objects.hashCode(item); }
    }

    private static final class OneList<E> extends AbstractList<E> implements RandomAccess, java.io.Serializable {
        private final E item;
        OneList(E item) { this.item = item; }
        @Override public Iterator<E> iterator() { return singleIter(item); }
        @Override public int size() { return 1; }
        @Override public boolean contains(Object o) { return Objects.equals(o, item); }
        @Override public E get(int index) {
            if (index != 0) throw new IndexOutOfBoundsException("Index: ".concat(Integer.toString(index)).concat(", Size: 1"));
            return item;
        }
        @Override public void forEach(Consumer<? super E> action) { action.accept(item); }
        @Override public boolean removeIf(Predicate<? super E> filter) { throw new UnsupportedOperationException(); }
        @Override public void replaceAll(UnaryOperator<E> op) { throw new UnsupportedOperationException(); }
        @Override public void sort(Comparator<? super E> c) {}
    }

    private static final class OneMap<K, V> extends AbstractMap<K, V> implements java.io.Serializable {
        private final K key;
        private final V value;
        OneMap(K key, V value) { this.key = key; this.value = value; }
        @Override public int size() { return 1; }
        @Override public boolean isEmpty() { return false; }
        @Override public boolean containsKey(Object k) { return Objects.equals(k, key); }
        @Override public boolean containsValue(Object v) { return Objects.equals(v, value); }
        @Override public V get(Object k) { return Objects.equals(k, key) ? value : null; }
        @Override public Set<K> keySet() { return singleton(key); }
        @Override public Collection<V> values() { return singleton(value); }
        @Override public Set<Entry<K, V>> entrySet() { return singleton(new SimpleImmutableEntry<>(key, value)); }
        @Override public V getOrDefault(Object k, V def) { return Objects.equals(k, key) ? value : def; }
        @Override public void forEach(BiConsumer<? super K, ? super V> action) { action.accept(key, value); }
        @Override public void replaceAll(BiFunction<? super K, ? super V, ? extends V> fn) { throw new UnsupportedOperationException(); }
        @Override public V putIfAbsent(K k, V v) { throw new UnsupportedOperationException(); }
        @Override public boolean remove(Object k, Object v) { throw new UnsupportedOperationException(); }
        @Override public boolean replace(K k, V oldV, V newV) { throw new UnsupportedOperationException(); }
        @Override public V replace(K k, V v) { throw new UnsupportedOperationException(); }
        @Override public V computeIfAbsent(K k, Function<? super K, ? extends V> fn) { throw new UnsupportedOperationException(); }
        @Override public V computeIfPresent(K k, BiFunction<? super K, ? super V, ? extends V> fn) { throw new UnsupportedOperationException(); }
        @Override public V compute(K k, BiFunction<? super K, ? super V, ? extends V> fn) { throw new UnsupportedOperationException(); }
        @Override public V merge(K k, V v, BiFunction<? super V, ? super V, ? extends V> fn) { throw new UnsupportedOperationException(); }
        @Override public int hashCode() { return Objects.hashCode(key) ^ Objects.hashCode(value); }
    }

    private static final class RepeatedList<E> extends AbstractList<E> implements RandomAccess, java.io.Serializable {
        private final int length;
        private final E item;

        RepeatedList(int length, E item) {
            this.length = length;
            this.item = item;
        }

        @Override public int size() { return length; }
        @Override public boolean contains(Object o) { return length > 0 && Objects.equals(o, item); }
        @Override public int indexOf(Object o) { return contains(o) ? 0 : -1; }
        @Override public int lastIndexOf(Object o) { return contains(o) ? length - 1 : -1; }

        @Override
        public E get(int index) {
            if (index < 0 || index >= length) {
                throw new IndexOutOfBoundsException("Index: ".concat(Integer.toString(index)).concat(", Size: ").concat(Integer.toString(length)));
            }
            return item;
        }

        @Override
        public Object[] toArray() {
            Object[] out = new Object[length];
            if (item != null) Arrays.fill(out, item);
            return out;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T[] toArray(T[] a) {
            T[] out = a.length >= length ? a : (T[]) Arrays.newArrayLike(a, length);
            Arrays.fill(out, 0, length, item);
            if (out.length > length) out[length] = null;
            return out;
        }

        @Override
        public List<E> subList(int fromIndex, int toIndex) {
            verifySliceBounds(fromIndex, toIndex, length);
            return new RepeatedList<>(toIndex - fromIndex, item);
        }

        @Override
        public int hashCode() {
            if (length == 0) return 1;
            int elemHash = Objects.hashCode(item);
            int acc = 1;
            for (int i = 0; i < length; i++) acc = 31 * acc + elemHash;
            return acc;
        }
    }

    // ---- Unmodifiable wrappers ----

    public static <T> Collection<T> unmodifiableCollection(Collection<? extends T> c) {
        return new ReadOnlyCollection<>(c);
    }

    public static <T> SequencedCollection<T> unmodifiableSequencedCollection(SequencedCollection<? extends T> c) {
        return new ReadOnlySequencedCollection<>(c);
    }

    public static <T> Set<T> unmodifiableSet(Set<? extends T> s) {
        return new ReadOnlySet<>(s);
    }

    public static <T> SequencedSet<T> unmodifiableSequencedSet(SequencedSet<? extends T> s) {
        return new ReadOnlySequencedSet<>(s);
    }

    public static <T> SortedSet<T> unmodifiableSortedSet(SortedSet<T> s) {
        return new ReadOnlySortedSet<>(s);
    }

    public static <T> NavigableSet<T> unmodifiableNavigableSet(NavigableSet<T> s) {
        return new ReadOnlyNavigableSet<>(s);
    }

    @SuppressWarnings("unchecked")
    public static <T> List<T> unmodifiableList(List<? extends T> list) {
        Objects.requireNonNull(list);
        if (list.getClass() == ReadOnlyList.class || list.getClass() == ReadOnlyRandomList.class) {
            return (List<T>) list;
        }
        return (list instanceof RandomAccess) ? new ReadOnlyRandomList<>(list) : new ReadOnlyList<>(list);
    }

    public static <K, V> Map<K, V> unmodifiableMap(Map<? extends K, ? extends V> m) {
        return new ReadOnlyMap<>(m);
    }

    @SuppressWarnings("unchecked")
    public static <K, V> SequencedMap<K, V> unmodifiableSequencedMap(SequencedMap<? extends K, ? extends V> m) {
        Objects.requireNonNull(m);
        if (m.getClass() == UnmodifiableSequencedMap.class) {
            return (SequencedMap<K, V>) m;
        }
        return new UnmodifiableSequencedMap<>(m);
    }

    public static <K, V> SortedMap<K, V> unmodifiableSortedMap(SortedMap<K, ? extends V> m) {
        return new ReadOnlySortedMap<>(m);
    }

    public static <K, V> NavigableMap<K, V> unmodifiableNavigableMap(NavigableMap<K, ? extends V> m) {
        return new ReadOnlyNavigableMap<>(m);
    }

    private static class ReadOnlyCollection<E> implements Collection<E>, java.io.Serializable {
        final Collection<? extends E> wrapped;

        ReadOnlyCollection(Collection<? extends E> c) {
            this.wrapped = Objects.requireNonNull(c);
        }

        @Override public int size() { return wrapped.size(); }
        @Override public boolean isEmpty() { return wrapped.isEmpty(); }
        @Override public boolean contains(Object o) { return wrapped.contains(o); }
        @Override public Object[] toArray() { return wrapped.toArray(); }
        @Override public <T> T[] toArray(T[] a) { return wrapped.toArray(a); }
        @Override public <T> T[] toArray(IntFunction<T[]> gen) { return wrapped.toArray(gen); }
        @Override public String toString() { return wrapped.toString(); }
        @Override public boolean containsAll(Collection<?> c) { return wrapped.containsAll(c); }
        @Override public void forEach(Consumer<? super E> action) { wrapped.forEach(action); }
        @Override @SuppressWarnings("unchecked") public Spliterator<E> spliterator() { return (Spliterator<E>) wrapped.spliterator(); }
        @Override @SuppressWarnings("unchecked") public Stream<E> stream() { return (Stream<E>) wrapped.stream(); }
        @Override @SuppressWarnings("unchecked") public Stream<E> parallelStream() { return (Stream<E>) wrapped.parallelStream(); }

        @Override
        public Iterator<E> iterator() {
            Iterator<? extends E> inner = wrapped.iterator();
            return new Iterator<E>() {
                @Override public boolean hasNext() { return inner.hasNext(); }
                @Override public E next() { return inner.next(); }
                @Override public void remove() { throw new UnsupportedOperationException(); }
                @Override public void forEachRemaining(Consumer<? super E> action) { inner.forEachRemaining(action); }
            };
        }

        @Override public boolean add(E e) { throw new UnsupportedOperationException(); }
        @Override public boolean remove(Object o) { throw new UnsupportedOperationException(); }
        @Override public boolean addAll(Collection<? extends E> c) { throw new UnsupportedOperationException(); }
        @Override public boolean removeAll(Collection<?> c) { throw new UnsupportedOperationException(); }
        @Override public boolean retainAll(Collection<?> c) { throw new UnsupportedOperationException(); }
        @Override public void clear() { throw new UnsupportedOperationException(); }
        @Override public boolean removeIf(Predicate<? super E> filter) { throw new UnsupportedOperationException(); }
    }

    private static class ReadOnlySequencedCollection<E> extends ReadOnlyCollection<E> implements SequencedCollection<E> {
        final SequencedCollection<? extends E> seq;

        ReadOnlySequencedCollection(SequencedCollection<? extends E> c) {
            super(c);
            this.seq = c;
        }

        @Override public SequencedCollection<E> reversed() { return new ReadOnlySequencedCollection<>(seq.reversed()); }
        @Override public E getFirst() { return seq.getFirst(); }
        @Override public E getLast() { return seq.getLast(); }
        @Override public void addFirst(E e) { throw new UnsupportedOperationException(); }
        @Override public void addLast(E e) { throw new UnsupportedOperationException(); }
        @Override public E removeFirst() { throw new UnsupportedOperationException(); }
        @Override public E removeLast() { throw new UnsupportedOperationException(); }
    }

    private static class ReadOnlySet<E> extends ReadOnlyCollection<E> implements Set<E> {
        ReadOnlySet(Set<? extends E> s) { super(s); }
        @Override public boolean equals(Object o) { return o == this || wrapped.equals(o); }
        @Override public int hashCode() { return wrapped.hashCode(); }
    }

    private static class ReadOnlySequencedSet<E> extends ReadOnlySet<E> implements SequencedSet<E> {
        private final SequencedSet<? extends E> seq;

        ReadOnlySequencedSet(SequencedSet<? extends E> s) {
            super(s);
            this.seq = s;
        }

        @Override public SequencedSet<E> reversed() { return new ReadOnlySequencedSet<>(seq.reversed()); }
        @Override public E getFirst() { return seq.getFirst(); }
        @Override public E getLast() { return seq.getLast(); }
        @Override public void addFirst(E e) { throw new UnsupportedOperationException(); }
        @Override public void addLast(E e) { throw new UnsupportedOperationException(); }
        @Override public E removeFirst() { throw new UnsupportedOperationException(); }
        @Override public E removeLast() { throw new UnsupportedOperationException(); }
    }

    private static class ReadOnlySortedSet<E> extends ReadOnlySet<E> implements SortedSet<E> {
        final SortedSet<E> sorted;

        ReadOnlySortedSet(SortedSet<E> s) {
            super(s);
            this.sorted = s;
        }

        @Override public Comparator<? super E> comparator() { return sorted.comparator(); }
        @Override public SortedSet<E> subSet(E from, E to) { return new ReadOnlySortedSet<>(sorted.subSet(from, to)); }
        @Override public SortedSet<E> headSet(E to) { return new ReadOnlySortedSet<>(sorted.headSet(to)); }
        @Override public SortedSet<E> tailSet(E from) { return new ReadOnlySortedSet<>(sorted.tailSet(from)); }
        @Override public E first() { return sorted.first(); }
        @Override public E last() { return sorted.last(); }
    }

    private static final class ReadOnlyNavigableSet<E> extends ReadOnlySortedSet<E> implements NavigableSet<E> {
        private final NavigableSet<E> nav;

        ReadOnlyNavigableSet(NavigableSet<E> s) {
            super(s);
            this.nav = s;
        }

        @Override public E lower(E e) { return nav.lower(e); }
        @Override public E floor(E e) { return nav.floor(e); }
        @Override public E ceiling(E e) { return nav.ceiling(e); }
        @Override public E higher(E e) { return nav.higher(e); }
        @Override public E pollFirst() { throw new UnsupportedOperationException(); }
        @Override public E pollLast() { throw new UnsupportedOperationException(); }
        @Override public NavigableSet<E> descendingSet() { return new ReadOnlyNavigableSet<>(nav.descendingSet()); }
        @Override public Iterator<E> descendingIterator() { return descendingSet().iterator(); }
        @Override public NavigableSet<E> subSet(E f, boolean fi, E t, boolean ti) { return new ReadOnlyNavigableSet<>(nav.subSet(f, fi, t, ti)); }
        @Override public NavigableSet<E> headSet(E t, boolean ti) { return new ReadOnlyNavigableSet<>(nav.headSet(t, ti)); }
        @Override public NavigableSet<E> tailSet(E f, boolean fi) { return new ReadOnlyNavigableSet<>(nav.tailSet(f, fi)); }
    }

    private static class ReadOnlyList<E> extends ReadOnlyCollection<E> implements List<E> {
        final List<? extends E> list;

        ReadOnlyList(List<? extends E> list) {
            super(list);
            this.list = list;
        }

        @Override public boolean equals(Object o) { return o == this || list.equals(o); }
        @Override public int hashCode() { return list.hashCode(); }
        @Override public E get(int index) { return list.get(index); }
        @Override public E set(int index, E element) { throw new UnsupportedOperationException(); }
        @Override public void add(int index, E element) { throw new UnsupportedOperationException(); }
        @Override public E remove(int index) { throw new UnsupportedOperationException(); }
        @Override public int indexOf(Object o) { return list.indexOf(o); }
        @Override public int lastIndexOf(Object o) { return list.lastIndexOf(o); }
        @Override public boolean addAll(int index, Collection<? extends E> c) { throw new UnsupportedOperationException(); }
        @Override public void replaceAll(UnaryOperator<E> op) { throw new UnsupportedOperationException(); }
        @Override public void sort(Comparator<? super E> c) { throw new UnsupportedOperationException(); }
        @Override public ListIterator<E> listIterator() { return listIterator(0); }

        @Override
        public ListIterator<E> listIterator(int index) {
            ListIterator<? extends E> inner = list.listIterator(index);
            return new ListIterator<E>() {
                @Override public boolean hasNext() { return inner.hasNext(); }
                @Override public E next() { return inner.next(); }
                @Override public boolean hasPrevious() { return inner.hasPrevious(); }
                @Override public E previous() { return inner.previous(); }
                @Override public int nextIndex() { return inner.nextIndex(); }
                @Override public int previousIndex() { return inner.previousIndex(); }
                @Override public void remove() { throw new UnsupportedOperationException(); }
                @Override public void set(E e) { throw new UnsupportedOperationException(); }
                @Override public void add(E e) { throw new UnsupportedOperationException(); }
                @Override public void forEachRemaining(Consumer<? super E> action) { inner.forEachRemaining(action); }
            };
        }

        @Override
        public List<E> subList(int fromIndex, int toIndex) {
            return new ReadOnlyList<>(list.subList(fromIndex, toIndex));
        }
    }

    private static final class ReadOnlyRandomList<E> extends ReadOnlyList<E> implements RandomAccess {
        ReadOnlyRandomList(List<? extends E> list) { super(list); }
        @Override public List<E> subList(int fromIndex, int toIndex) { return new ReadOnlyRandomList<>(list.subList(fromIndex, toIndex)); }
    }

    private static final class ReadOnlyEntry<K, V> implements Map.Entry<K, V> {
        private final Map.Entry<? extends K, ? extends V> backing;

        ReadOnlyEntry(Map.Entry<? extends K, ? extends V> backing) {
            this.backing = Objects.requireNonNull(backing);
        }

        @Override public K getKey() { return backing.getKey(); }
        @Override public V getValue() { return backing.getValue(); }
        @Override public V setValue(V value) { throw new UnsupportedOperationException(); }
        @Override public int hashCode() { return backing.hashCode(); }
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            return o instanceof Map.Entry<?, ?> e && Objects.equals(getKey(), e.getKey()) && Objects.equals(getValue(), e.getValue());
        }
        @Override public String toString() { return backing.toString(); }
    }

    private static final class ReadOnlyEntrySet<K, V> extends ReadOnlySet<Map.Entry<K, V>> {
        @SuppressWarnings({"unchecked", "rawtypes"})
        ReadOnlyEntrySet(Set<? extends Map.Entry<? extends K, ? extends V>> entries) {
            super((Set) entries);
        }

        @Override
        public Iterator<Map.Entry<K, V>> iterator() {
            Iterator<? extends Map.Entry<K, V>> inner = wrapped.iterator();
            return new Iterator<Map.Entry<K, V>>() {
                @Override public boolean hasNext() { return inner.hasNext(); }
                @Override public Map.Entry<K, V> next() { return new ReadOnlyEntry<>(inner.next()); }
                @Override public void remove() { throw new UnsupportedOperationException(); }
            };
        }

        @Override
        public Object[] toArray() {
            Object[] arr = wrapped.toArray();
            for (int i = 0; i < arr.length; i++) {
                @SuppressWarnings("unchecked")
                Map.Entry<K, V> e = (Map.Entry<K, V>) arr[i];
                arr[i] = new ReadOnlyEntry<>(e);
            }
            return arr;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T[] toArray(T[] a) {
            Object[] raw = wrapped.toArray(a.length == 0 ? a : Arrays.copyOf(a, 0));
            for (int i = 0; i < raw.length; i++) {
                raw[i] = new ReadOnlyEntry<>((Map.Entry<K, V>) raw[i]);
            }
            if (raw.length > a.length) return (T[]) raw;
            System.arraycopy(raw, 0, a, 0, raw.length);
            if (a.length > raw.length) a[raw.length] = null;
            return a;
        }

        @Override
        public boolean contains(Object o) {
            if (!(o instanceof Map.Entry<?, ?> e)) return false;
            return wrapped.contains(new ReadOnlyEntry<>(e));
        }

        @Override
        public boolean equals(Object o) {
            if (o == this) return true;
            if (!(o instanceof Set<?> other)) return false;
            return other.size() == wrapped.size() && containsAll(other);
        }
    }

    private static class ReadOnlyMap<K, V> implements Map<K, V>, java.io.Serializable {
        final Map<? extends K, ? extends V> map;

        ReadOnlyMap(Map<? extends K, ? extends V> m) {
            this.map = Objects.requireNonNull(m);
        }

        @Override public int size() { return map.size(); }
        @Override public boolean isEmpty() { return map.isEmpty(); }
        @Override public boolean containsKey(Object key) { return map.containsKey(key); }
        @Override public boolean containsValue(Object val) { return map.containsValue(val); }
        @Override public V get(Object key) { return map.get(key); }
        @Override public Set<K> keySet() { return unmodifiableSet(map.keySet()); }
        @Override public Collection<V> values() { return unmodifiableCollection(map.values()); }
        @Override public Set<Entry<K, V>> entrySet() { return new ReadOnlyEntrySet<>(map.entrySet()); }
        @Override public boolean equals(Object o) { return o == this || map.equals(o); }
        @Override public int hashCode() { return map.hashCode(); }
        @Override public String toString() { return map.toString(); }
        @Override @SuppressWarnings("unchecked") public V getOrDefault(Object k, V def) { return ((Map<Object, V>) map).getOrDefault(k, def); }
        @Override public void forEach(BiConsumer<? super K, ? super V> action) { map.forEach(action); }

        @Override public V put(K key, V value) { throw new UnsupportedOperationException(); }
        @Override public V remove(Object key) { throw new UnsupportedOperationException(); }
        @Override public void putAll(Map<? extends K, ? extends V> m) { throw new UnsupportedOperationException(); }
        @Override public void clear() { throw new UnsupportedOperationException(); }
        @Override public void replaceAll(BiFunction<? super K, ? super V, ? extends V> fn) { throw new UnsupportedOperationException(); }
        @Override public V putIfAbsent(K key, V value) { throw new UnsupportedOperationException(); }
        @Override public boolean remove(Object key, Object value) { throw new UnsupportedOperationException(); }
        @Override public boolean replace(K key, V oldValue, V newValue) { throw new UnsupportedOperationException(); }
        @Override public V replace(K key, V value) { throw new UnsupportedOperationException(); }
        @Override public V computeIfAbsent(K key, Function<? super K, ? extends V> fn) { throw new UnsupportedOperationException(); }
        @Override public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> fn) { throw new UnsupportedOperationException(); }
        @Override public V compute(K key, BiFunction<? super K, ? super V, ? extends V> fn) { throw new UnsupportedOperationException(); }
        @Override public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> fn) { throw new UnsupportedOperationException(); }
    }

    private static class UnmodifiableSequencedMap<K, V> extends ReadOnlyMap<K, V> implements SequencedMap<K, V> {
        private final SequencedMap<? extends K, ? extends V> seq;

        UnmodifiableSequencedMap(SequencedMap<? extends K, ? extends V> m) {
            super(m);
            this.seq = m;
        }

        @Override public SequencedMap<K, V> reversed() { return new UnmodifiableSequencedMap<>(seq.reversed()); }
        @Override public Entry<K, V> firstEntry() {
            Entry<? extends K, ? extends V> e = seq.firstEntry();
            return e == null ? null : new ReadOnlyEntry<>(e);
        }
        @Override public Entry<K, V> lastEntry() {
            Entry<? extends K, ? extends V> e = seq.lastEntry();
            return e == null ? null : new ReadOnlyEntry<>(e);
        }
        @Override public Entry<K, V> pollFirstEntry() { throw new UnsupportedOperationException(); }
        @Override public Entry<K, V> pollLastEntry() { throw new UnsupportedOperationException(); }
        @Override public V putFirst(K k, V v) { throw new UnsupportedOperationException(); }
        @Override public V putLast(K k, V v) { throw new UnsupportedOperationException(); }
    }

    private static class ReadOnlySortedMap<K, V> extends ReadOnlyMap<K, V> implements SortedMap<K, V> {
        final SortedMap<K, ? extends V> sorted;

        ReadOnlySortedMap(SortedMap<K, ? extends V> m) {
            super(m);
            this.sorted = m;
        }

        @Override public Comparator<? super K> comparator() { return sorted.comparator(); }
        @Override public SortedMap<K, V> subMap(K f, K t) { return new ReadOnlySortedMap<>(sorted.subMap(f, t)); }
        @Override public SortedMap<K, V> headMap(K t) { return new ReadOnlySortedMap<>(sorted.headMap(t)); }
        @Override public SortedMap<K, V> tailMap(K f) { return new ReadOnlySortedMap<>(sorted.tailMap(f)); }
        @Override public K firstKey() { return sorted.firstKey(); }
        @Override public K lastKey() { return sorted.lastKey(); }
    }

    private static final class ReadOnlyNavigableMap<K, V> extends ReadOnlySortedMap<K, V> implements NavigableMap<K, V> {
        private final NavigableMap<K, ? extends V> nav;

        ReadOnlyNavigableMap(NavigableMap<K, ? extends V> m) {
            super(m);
            this.nav = m;
        }

        private static <K, V> Entry<K, V> wrap(Entry<K, ? extends V> e) {
            return e == null ? null : new ReadOnlyEntry<>(e);
        }

        @Override public Entry<K, V> lowerEntry(K k) { return wrap(nav.lowerEntry(k)); }
        @Override public K lowerKey(K k) { return nav.lowerKey(k); }
        @Override public Entry<K, V> floorEntry(K k) { return wrap(nav.floorEntry(k)); }
        @Override public K floorKey(K k) { return nav.floorKey(k); }
        @Override public Entry<K, V> ceilingEntry(K k) { return wrap(nav.ceilingEntry(k)); }
        @Override public K ceilingKey(K k) { return nav.ceilingKey(k); }
        @Override public Entry<K, V> higherEntry(K k) { return wrap(nav.higherEntry(k)); }
        @Override public K higherKey(K k) { return nav.higherKey(k); }
        @Override public Entry<K, V> firstEntry() { return wrap(nav.firstEntry()); }
        @Override public Entry<K, V> lastEntry() { return wrap(nav.lastEntry()); }
        @Override public Entry<K, V> pollFirstEntry() { throw new UnsupportedOperationException(); }
        @Override public Entry<K, V> pollLastEntry() { throw new UnsupportedOperationException(); }
        @Override public NavigableMap<K, V> descendingMap() { return new ReadOnlyNavigableMap<>(nav.descendingMap()); }
        @Override public NavigableSet<K> navigableKeySet() { return unmodifiableNavigableSet(nav.navigableKeySet()); }
        @Override public NavigableSet<K> descendingKeySet() { return unmodifiableNavigableSet(nav.descendingKeySet()); }
        @Override public NavigableMap<K, V> subMap(K f, boolean fi, K t, boolean ti) { return new ReadOnlyNavigableMap<>(nav.subMap(f, fi, t, ti)); }
        @Override public NavigableMap<K, V> headMap(K t, boolean ti) { return new ReadOnlyNavigableMap<>(nav.headMap(t, ti)); }
        @Override public NavigableMap<K, V> tailMap(K f, boolean fi) { return new ReadOnlyNavigableMap<>(nav.tailMap(f, fi)); }
    }

    // ---- Synchronized wrappers ----

    public static <T> Collection<T> synchronizedCollection(Collection<T> c) { return new SyncCollection<>(c); }
    public static <T> Set<T> synchronizedSet(Set<T> s) { return new SyncSet<>(s); }
    public static <T> SortedSet<T> synchronizedSortedSet(SortedSet<T> s) { return new SyncSortedSet<>(s); }
    public static <T> NavigableSet<T> synchronizedNavigableSet(NavigableSet<T> s) { return new SyncNavigableSet<>(s); }
    public static <T> List<T> synchronizedList(List<T> list) {
        Objects.requireNonNull(list);
        return (list instanceof RandomAccess) ? new SyncRandomList<>(list) : new SyncList<>(list);
    }
    public static <K, V> Map<K, V> synchronizedMap(Map<K, V> m) { return new SyncMap<>(m); }
    public static <K, V> SortedMap<K, V> synchronizedSortedMap(SortedMap<K, V> m) { return new SyncSortedMap<>(m); }
    public static <K, V> NavigableMap<K, V> synchronizedNavigableMap(NavigableMap<K, V> m) { return new SyncNavigableMap<>(m); }

    private static class SyncCollection<E> implements Collection<E>, java.io.Serializable {
        final Collection<E> wrapped;
        final Object guard;

        SyncCollection(Collection<E> c) {
            this.wrapped = Objects.requireNonNull(c);
            this.guard = this;
        }

        SyncCollection(Collection<E> c, Object guard) {
            this.wrapped = Objects.requireNonNull(c);
            this.guard = Objects.requireNonNull(guard);
        }

        @Override public int size() { synchronized (guard) { return wrapped.size(); } }
        @Override public boolean isEmpty() { synchronized (guard) { return wrapped.isEmpty(); } }
        @Override public boolean contains(Object o) { synchronized (guard) { return wrapped.contains(o); } }
        @Override public Object[] toArray() { synchronized (guard) { return wrapped.toArray(); } }
        @Override public <T> T[] toArray(T[] a) { synchronized (guard) { return wrapped.toArray(a); } }
        @Override public <T> T[] toArray(IntFunction<T[]> gen) { synchronized (guard) { return wrapped.toArray(gen); } }
        @Override public Iterator<E> iterator() { return wrapped.iterator(); }
        @Override public boolean add(E e) { synchronized (guard) { return wrapped.add(e); } }
        @Override public boolean remove(Object o) { synchronized (guard) { return wrapped.remove(o); } }
        @Override public boolean containsAll(Collection<?> c) { synchronized (guard) { return wrapped.containsAll(c); } }
        @Override public boolean addAll(Collection<? extends E> c) { synchronized (guard) { return wrapped.addAll(c); } }
        @Override public boolean removeAll(Collection<?> c) { synchronized (guard) { return wrapped.removeAll(c); } }
        @Override public boolean retainAll(Collection<?> c) { synchronized (guard) { return wrapped.retainAll(c); } }
        @Override public void clear() { synchronized (guard) { wrapped.clear(); } }
        @Override public String toString() { synchronized (guard) { return wrapped.toString(); } }
        @Override public void forEach(Consumer<? super E> action) { synchronized (guard) { wrapped.forEach(action); } }
        @Override public boolean removeIf(Predicate<? super E> filter) { synchronized (guard) { return wrapped.removeIf(filter); } }
        @Override public Spliterator<E> spliterator() { return wrapped.spliterator(); }
        @Override public Stream<E> stream() { return wrapped.stream(); }
        @Override public Stream<E> parallelStream() { return wrapped.parallelStream(); }
    }

    private static class SyncSet<E> extends SyncCollection<E> implements Set<E> {
        SyncSet(Set<E> s) { super(s); }
        SyncSet(Set<E> s, Object guard) { super(s, guard); }
        @Override public boolean equals(Object o) { if (this == o) return true; synchronized (guard) { return wrapped.equals(o); } }
        @Override public int hashCode() { synchronized (guard) { return wrapped.hashCode(); } }
    }

    private static class SyncSortedSet<E> extends SyncSet<E> implements SortedSet<E> {
        final SortedSet<E> sorted;
        SyncSortedSet(SortedSet<E> s) { super(s); this.sorted = s; }
        SyncSortedSet(SortedSet<E> s, Object guard) { super(s, guard); this.sorted = s; }
        @Override public Comparator<? super E> comparator() { synchronized (guard) { return sorted.comparator(); } }
        @Override public SortedSet<E> subSet(E f, E t) { synchronized (guard) { return new SyncSortedSet<>(sorted.subSet(f, t), guard); } }
        @Override public SortedSet<E> headSet(E t) { synchronized (guard) { return new SyncSortedSet<>(sorted.headSet(t), guard); } }
        @Override public SortedSet<E> tailSet(E f) { synchronized (guard) { return new SyncSortedSet<>(sorted.tailSet(f), guard); } }
        @Override public E first() { synchronized (guard) { return sorted.first(); } }
        @Override public E last() { synchronized (guard) { return sorted.last(); } }
    }

    private static final class SyncNavigableSet<E> extends SyncSortedSet<E> implements NavigableSet<E> {
        private final NavigableSet<E> nav;
        SyncNavigableSet(NavigableSet<E> s) { super(s); this.nav = s; }
        SyncNavigableSet(NavigableSet<E> s, Object guard) { super(s, guard); this.nav = s; }
        @Override public E lower(E e) { synchronized (guard) { return nav.lower(e); } }
        @Override public E floor(E e) { synchronized (guard) { return nav.floor(e); } }
        @Override public E ceiling(E e) { synchronized (guard) { return nav.ceiling(e); } }
        @Override public E higher(E e) { synchronized (guard) { return nav.higher(e); } }
        @Override public E pollFirst() { synchronized (guard) { return nav.pollFirst(); } }
        @Override public E pollLast() { synchronized (guard) { return nav.pollLast(); } }
        @Override public NavigableSet<E> descendingSet() { synchronized (guard) { return new SyncNavigableSet<>(nav.descendingSet(), guard); } }
        @Override public Iterator<E> descendingIterator() { return nav.descendingIterator(); }
        @Override public NavigableSet<E> subSet(E f, boolean fi, E t, boolean ti) { synchronized (guard) { return new SyncNavigableSet<>(nav.subSet(f, fi, t, ti), guard); } }
        @Override public NavigableSet<E> headSet(E t, boolean ti) { synchronized (guard) { return new SyncNavigableSet<>(nav.headSet(t, ti), guard); } }
        @Override public NavigableSet<E> tailSet(E f, boolean fi) { synchronized (guard) { return new SyncNavigableSet<>(nav.tailSet(f, fi), guard); } }
    }

    private static class SyncList<E> extends SyncCollection<E> implements List<E> {
        final List<E> list;
        SyncList(List<E> list) { super(list); this.list = list; }
        SyncList(List<E> list, Object guard) { super(list, guard); this.list = list; }
        @Override public boolean equals(Object o) { if (this == o) return true; synchronized (guard) { return list.equals(o); } }
        @Override public int hashCode() { synchronized (guard) { return list.hashCode(); } }
        @Override public E get(int i) { synchronized (guard) { return list.get(i); } }
        @Override public E set(int i, E e) { synchronized (guard) { return list.set(i, e); } }
        @Override public void add(int i, E e) { synchronized (guard) { list.add(i, e); } }
        @Override public E remove(int i) { synchronized (guard) { return list.remove(i); } }
        @Override public int indexOf(Object o) { synchronized (guard) { return list.indexOf(o); } }
        @Override public int lastIndexOf(Object o) { synchronized (guard) { return list.lastIndexOf(o); } }
        @Override public boolean addAll(int i, Collection<? extends E> c) { synchronized (guard) { return list.addAll(i, c); } }
        @Override public ListIterator<E> listIterator() { return list.listIterator(); }
        @Override public ListIterator<E> listIterator(int i) { return list.listIterator(i); }
        @Override public List<E> subList(int f, int t) { synchronized (guard) { return new SyncList<>(list.subList(f, t), guard); } }
        @Override public void replaceAll(UnaryOperator<E> op) { synchronized (guard) { list.replaceAll(op); } }
        @Override public void sort(Comparator<? super E> c) { synchronized (guard) { list.sort(c); } }
    }

    private static final class SyncRandomList<E> extends SyncList<E> implements RandomAccess {
        SyncRandomList(List<E> list) { super(list); }
        SyncRandomList(List<E> list, Object guard) { super(list, guard); }
        @Override public List<E> subList(int f, int t) { synchronized (guard) { return new SyncRandomList<>(list.subList(f, t), guard); } }
    }

    private static class SyncMap<K, V> implements Map<K, V>, java.io.Serializable {
        final Map<K, V> map;
        final Object guard;

        SyncMap(Map<K, V> m) {
            this.map = Objects.requireNonNull(m);
            this.guard = this;
        }

        SyncMap(Map<K, V> m, Object guard) {
            this.map = Objects.requireNonNull(m);
            this.guard = Objects.requireNonNull(guard);
        }

        @Override public int size() { synchronized (guard) { return map.size(); } }
        @Override public boolean isEmpty() { synchronized (guard) { return map.isEmpty(); } }
        @Override public boolean containsKey(Object k) { synchronized (guard) { return map.containsKey(k); } }
        @Override public boolean containsValue(Object v) { synchronized (guard) { return map.containsValue(v); } }
        @Override public V get(Object k) { synchronized (guard) { return map.get(k); } }
        @Override public V put(K k, V v) { synchronized (guard) { return map.put(k, v); } }
        @Override public V remove(Object k) { synchronized (guard) { return map.remove(k); } }
        @Override public void putAll(Map<? extends K, ? extends V> m) { synchronized (guard) { map.putAll(m); } }
        @Override public void clear() { synchronized (guard) { map.clear(); } }
        @Override public Set<K> keySet() { synchronized (guard) { return new SyncSet<>(map.keySet(), guard); } }
        @Override public Collection<V> values() { synchronized (guard) { return new SyncCollection<>(map.values(), guard); } }
        @Override public Set<Entry<K, V>> entrySet() { synchronized (guard) { return new SyncSet<>(map.entrySet(), guard); } }
        @Override public boolean equals(Object o) { if (this == o) return true; synchronized (guard) { return map.equals(o); } }
        @Override public int hashCode() { synchronized (guard) { return map.hashCode(); } }
        @Override public String toString() { synchronized (guard) { return map.toString(); } }
        @Override public V getOrDefault(Object k, V def) { synchronized (guard) { return map.getOrDefault(k, def); } }
        @Override public void forEach(BiConsumer<? super K, ? super V> a) { synchronized (guard) { map.forEach(a); } }
        @Override public void replaceAll(BiFunction<? super K, ? super V, ? extends V> fn) { synchronized (guard) { map.replaceAll(fn); } }
        @Override public V putIfAbsent(K k, V v) { synchronized (guard) { return map.putIfAbsent(k, v); } }
        @Override public boolean remove(Object k, Object v) { synchronized (guard) { return map.remove(k, v); } }
        @Override public boolean replace(K k, V oldV, V newV) { synchronized (guard) { return map.replace(k, oldV, newV); } }
        @Override public V replace(K k, V v) { synchronized (guard) { return map.replace(k, v); } }
        @Override public V computeIfAbsent(K k, Function<? super K, ? extends V> fn) { synchronized (guard) { return map.computeIfAbsent(k, fn); } }
        @Override public V computeIfPresent(K k, BiFunction<? super K, ? super V, ? extends V> fn) { synchronized (guard) { return map.computeIfPresent(k, fn); } }
        @Override public V compute(K k, BiFunction<? super K, ? super V, ? extends V> fn) { synchronized (guard) { return map.compute(k, fn); } }
        @Override public V merge(K k, V v, BiFunction<? super V, ? super V, ? extends V> fn) { synchronized (guard) { return map.merge(k, v, fn); } }
    }

    private static class SyncSortedMap<K, V> extends SyncMap<K, V> implements SortedMap<K, V> {
        final SortedMap<K, V> sorted;
        SyncSortedMap(SortedMap<K, V> m) { super(m); this.sorted = m; }
        SyncSortedMap(SortedMap<K, V> m, Object guard) { super(m, guard); this.sorted = m; }
        @Override public Comparator<? super K> comparator() { synchronized (guard) { return sorted.comparator(); } }
        @Override public SortedMap<K, V> subMap(K f, K t) { synchronized (guard) { return new SyncSortedMap<>(sorted.subMap(f, t), guard); } }
        @Override public SortedMap<K, V> headMap(K t) { synchronized (guard) { return new SyncSortedMap<>(sorted.headMap(t), guard); } }
        @Override public SortedMap<K, V> tailMap(K f) { synchronized (guard) { return new SyncSortedMap<>(sorted.tailMap(f), guard); } }
        @Override public K firstKey() { synchronized (guard) { return sorted.firstKey(); } }
        @Override public K lastKey() { synchronized (guard) { return sorted.lastKey(); } }
    }

    private static final class SyncNavigableMap<K, V> extends SyncSortedMap<K, V> implements NavigableMap<K, V> {
        private final NavigableMap<K, V> nav;
        SyncNavigableMap(NavigableMap<K, V> m) { super(m); this.nav = m; }
        SyncNavigableMap(NavigableMap<K, V> m, Object guard) { super(m, guard); this.nav = m; }
        @Override public Entry<K, V> lowerEntry(K k) { synchronized (guard) { return nav.lowerEntry(k); } }
        @Override public K lowerKey(K k) { synchronized (guard) { return nav.lowerKey(k); } }
        @Override public Entry<K, V> floorEntry(K k) { synchronized (guard) { return nav.floorEntry(k); } }
        @Override public K floorKey(K k) { synchronized (guard) { return nav.floorKey(k); } }
        @Override public Entry<K, V> ceilingEntry(K k) { synchronized (guard) { return nav.ceilingEntry(k); } }
        @Override public K ceilingKey(K k) { synchronized (guard) { return nav.ceilingKey(k); } }
        @Override public Entry<K, V> higherEntry(K k) { synchronized (guard) { return nav.higherEntry(k); } }
        @Override public K higherKey(K k) { synchronized (guard) { return nav.higherKey(k); } }
        @Override public Entry<K, V> firstEntry() { synchronized (guard) { return nav.firstEntry(); } }
        @Override public Entry<K, V> lastEntry() { synchronized (guard) { return nav.lastEntry(); } }
        @Override public Entry<K, V> pollFirstEntry() { synchronized (guard) { return nav.pollFirstEntry(); } }
        @Override public Entry<K, V> pollLastEntry() { synchronized (guard) { return nav.pollLastEntry(); } }
        @Override public NavigableMap<K, V> descendingMap() { synchronized (guard) { return new SyncNavigableMap<>(nav.descendingMap(), guard); } }
        @Override public NavigableSet<K> navigableKeySet() { synchronized (guard) { return new SyncNavigableSet<>(nav.navigableKeySet(), guard); } }
        @Override public NavigableSet<K> descendingKeySet() { synchronized (guard) { return new SyncNavigableSet<>(nav.descendingKeySet(), guard); } }
        @Override public NavigableMap<K, V> subMap(K f, boolean fi, K t, boolean ti) { synchronized (guard) { return new SyncNavigableMap<>(nav.subMap(f, fi, t, ti), guard); } }
        @Override public NavigableMap<K, V> headMap(K t, boolean ti) { synchronized (guard) { return new SyncNavigableMap<>(nav.headMap(t, ti), guard); } }
        @Override public NavigableMap<K, V> tailMap(K f, boolean fi) { synchronized (guard) { return new SyncNavigableMap<>(nav.tailMap(f, fi), guard); } }
    }

    // ---- Checked wrappers ----

    public static <E> Collection<E> checkedCollection(Collection<E> c, Class<E> type) { return new TypedCollection<>(c, type); }
    public static <E> Queue<E> checkedQueue(Queue<E> queue, Class<E> type) { return new TypedQueue<>(queue, type); }
    public static <E> Set<E> checkedSet(Set<E> s, Class<E> type) { return new TypedSet<>(s, type); }
    public static <E> SortedSet<E> checkedSortedSet(SortedSet<E> s, Class<E> type) { return new TypedSortedSet<>(s, type); }
    public static <E> NavigableSet<E> checkedNavigableSet(NavigableSet<E> s, Class<E> type) { return new TypedNavigableSet<>(s, type); }
    public static <E> List<E> checkedList(List<E> list, Class<E> type) {
        Objects.requireNonNull(list, "c");
        return (list instanceof RandomAccess) ? new TypedRandomList<>(list, type) : new TypedList<>(list, type);
    }
    public static <K, V> Map<K, V> checkedMap(Map<K, V> m, Class<K> keyType, Class<V> valueType) { return new TypedMap<>(m, keyType, valueType); }
    public static <K, V> SortedMap<K, V> checkedSortedMap(SortedMap<K, V> m, Class<K> keyType, Class<V> valueType) { return new TypedSortedMap<>(m, keyType, valueType); }
    public static <K, V> NavigableMap<K, V> checkedNavigableMap(NavigableMap<K, V> m, Class<K> keyType, Class<V> valueType) { return new TypedNavigableMap<>(m, keyType, valueType); }

    @SuppressWarnings("unchecked")
    private static <T> T verifyType(Object o, Class<T> type) {
        if (o != null && !type.isInstance(o)) {
            throw new ClassCastException("Attempt to insert ".concat(o.getClass().toString())
                    .concat(" element into collection with element type ").concat(type.toString()));
        }
        return (T) o;
    }

    private static class TypedCollection<E> implements Collection<E>, java.io.Serializable {
        final Collection<E> wrapped;
        final Class<E> elemType;

        TypedCollection(Collection<E> c, Class<E> type) {
            this.wrapped = Objects.requireNonNull(c, "c");
            this.elemType = Objects.requireNonNull(type, "type");
        }

        @SuppressWarnings("unchecked")
        Collection<E> verifyIncoming(Collection<? extends E> c) {
            Object[] items = c.toArray();
            for (Object item : items) verifyType(item, elemType);
            return (List<E>) Arrays.asList(items);
        }

        @Override public int size() { return wrapped.size(); }
        @Override public boolean isEmpty() { return wrapped.isEmpty(); }
        @Override public boolean contains(Object o) { return wrapped.contains(o); }
        @Override public Object[] toArray() { return wrapped.toArray(); }
        @Override public <T> T[] toArray(T[] a) { return wrapped.toArray(a); }
        @Override public <T> T[] toArray(IntFunction<T[]> gen) { return wrapped.toArray(gen); }
        @Override public String toString() { return wrapped.toString(); }
        @Override public boolean remove(Object o) { return wrapped.remove(o); }
        @Override public void clear() { wrapped.clear(); }
        @Override public boolean containsAll(Collection<?> c) { return wrapped.containsAll(c); }
        @Override public boolean removeAll(Collection<?> c) { return wrapped.removeAll(c); }
        @Override public boolean retainAll(Collection<?> c) { return wrapped.retainAll(c); }
        @Override public Iterator<E> iterator() { return wrapped.iterator(); }
        @Override public boolean add(E e) { return wrapped.add(verifyType(e, elemType)); }
        @Override public boolean addAll(Collection<? extends E> c) { return wrapped.addAll(verifyIncoming(c)); }
        @Override public void forEach(Consumer<? super E> a) { wrapped.forEach(a); }
        @Override public boolean removeIf(Predicate<? super E> f) { return wrapped.removeIf(f); }
        @Override public Spliterator<E> spliterator() { return wrapped.spliterator(); }
        @Override public Stream<E> stream() { return wrapped.stream(); }
        @Override public Stream<E> parallelStream() { return wrapped.parallelStream(); }
    }

    private static final class TypedQueue<E> extends TypedCollection<E> implements Queue<E> {
        private final Queue<E> q;
        TypedQueue(Queue<E> q, Class<E> type) { super(q, type); this.q = q; }
        @Override public E element() { return q.element(); }
        @Override public boolean equals(Object o) { return o == this || q.equals(o); }
        @Override public int hashCode() { return q.hashCode(); }
        @Override public E peek() { return q.peek(); }
        @Override public E poll() { return q.poll(); }
        @Override public E remove() { return q.remove(); }
        @Override public boolean offer(E e) { return q.offer(verifyType(e, elemType)); }
    }

    private static class TypedSet<E> extends TypedCollection<E> implements Set<E> {
        TypedSet(Set<E> s, Class<E> type) { super(s, type); }
        @Override public boolean equals(Object o) { return o == this || wrapped.equals(o); }
        @Override public int hashCode() { return wrapped.hashCode(); }
    }

    private static class TypedSortedSet<E> extends TypedSet<E> implements SortedSet<E> {
        final SortedSet<E> sorted;
        TypedSortedSet(SortedSet<E> s, Class<E> type) { super(s, type); this.sorted = s; }
        @Override public Comparator<? super E> comparator() { return sorted.comparator(); }
        @Override public E first() { return sorted.first(); }
        @Override public E last() { return sorted.last(); }
        @Override public SortedSet<E> subSet(E f, E t) { return new TypedSortedSet<>(sorted.subSet(f, t), elemType); }
        @Override public SortedSet<E> headSet(E t) { return new TypedSortedSet<>(sorted.headSet(t), elemType); }
        @Override public SortedSet<E> tailSet(E f) { return new TypedSortedSet<>(sorted.tailSet(f), elemType); }
    }

    private static final class TypedNavigableSet<E> extends TypedSortedSet<E> implements NavigableSet<E> {
        private final NavigableSet<E> nav;
        TypedNavigableSet(NavigableSet<E> s, Class<E> type) { super(s, type); this.nav = s; }
        @Override public E lower(E e) { return nav.lower(e); }
        @Override public E floor(E e) { return nav.floor(e); }
        @Override public E ceiling(E e) { return nav.ceiling(e); }
        @Override public E higher(E e) { return nav.higher(e); }
        @Override public E pollFirst() { return nav.pollFirst(); }
        @Override public E pollLast() { return nav.pollLast(); }
        @Override public NavigableSet<E> descendingSet() { return new TypedNavigableSet<>(nav.descendingSet(), elemType); }
        @Override public Iterator<E> descendingIterator() { return nav.descendingIterator(); }
        @Override public NavigableSet<E> subSet(E f, boolean fi, E t, boolean ti) { return new TypedNavigableSet<>(nav.subSet(f, fi, t, ti), elemType); }
        @Override public NavigableSet<E> headSet(E t, boolean ti) { return new TypedNavigableSet<>(nav.headSet(t, ti), elemType); }
        @Override public NavigableSet<E> tailSet(E f, boolean fi) { return new TypedNavigableSet<>(nav.tailSet(f, fi), elemType); }
    }

    private static class TypedList<E> extends TypedCollection<E> implements List<E> {
        final List<E> list;
        TypedList(List<E> list, Class<E> type) { super(list, type); this.list = list; }
        @Override public boolean equals(Object o) { return o == this || list.equals(o); }
        @Override public int hashCode() { return list.hashCode(); }
        @Override public E get(int i) { return list.get(i); }
        @Override public E remove(int i) { return list.remove(i); }
        @Override public int indexOf(Object o) { return list.indexOf(o); }
        @Override public int lastIndexOf(Object o) { return list.lastIndexOf(o); }
        @Override public E set(int i, E e) { return list.set(i, verifyType(e, elemType)); }
        @Override public void add(int i, E e) { list.add(i, verifyType(e, elemType)); }
        @Override public boolean addAll(int i, Collection<? extends E> c) { return list.addAll(i, verifyIncoming(c)); }
        @Override public ListIterator<E> listIterator() { return listIterator(0); }
        @Override public ListIterator<E> listIterator(int index) {
            ListIterator<E> inner = list.listIterator(index);
            return new ListIterator<E>() {
                @Override public boolean hasNext() { return inner.hasNext(); }
                @Override public E next() { return inner.next(); }
                @Override public boolean hasPrevious() { return inner.hasPrevious(); }
                @Override public E previous() { return inner.previous(); }
                @Override public int nextIndex() { return inner.nextIndex(); }
                @Override public int previousIndex() { return inner.previousIndex(); }
                @Override public void remove() { inner.remove(); }
                @Override public void set(E e) { inner.set(verifyType(e, elemType)); }
                @Override public void add(E e) { inner.add(verifyType(e, elemType)); }
            };
        }
        @Override public List<E> subList(int f, int t) { return new TypedList<>(list.subList(f, t), elemType); }
        @Override public void replaceAll(UnaryOperator<E> op) {
            Objects.requireNonNull(op);
            list.replaceAll(e -> verifyType(op.apply(e), elemType));
        }
        @Override public void sort(Comparator<? super E> c) { list.sort(c); }
    }

    private static final class TypedRandomList<E> extends TypedList<E> implements RandomAccess {
        TypedRandomList(List<E> list, Class<E> type) { super(list, type); }
        @Override public List<E> subList(int f, int t) { return new TypedRandomList<>(list.subList(f, t), elemType); }
    }

    private static class TypedMap<K, V> implements Map<K, V>, java.io.Serializable {
        final Map<K, V> map;
        final Class<K> kType;
        final Class<V> vType;

        TypedMap(Map<K, V> m, Class<K> kType, Class<V> vType) {
            this.map = Objects.requireNonNull(m);
            this.kType = Objects.requireNonNull(kType);
            this.vType = Objects.requireNonNull(vType);
        }

        private void verifyPair(Object k, Object v) {
            verifyType(k, kType);
            verifyType(v, vType);
        }

        @Override public int size() { return map.size(); }
        @Override public boolean isEmpty() { return map.isEmpty(); }
        @Override public boolean containsKey(Object k) { return map.containsKey(k); }
        @Override public boolean containsValue(Object v) { return map.containsValue(v); }
        @Override public V get(Object k) { return map.get(k); }
        @Override public V remove(Object k) { return map.remove(k); }
        @Override public void clear() { map.clear(); }
        @Override public Set<K> keySet() { return map.keySet(); }
        @Override public Collection<V> values() { return map.values(); }
        @Override public boolean equals(Object o) { return o == this || map.equals(o); }
        @Override public int hashCode() { return map.hashCode(); }
        @Override public String toString() { return map.toString(); }

        @Override
        public V put(K key, V value) {
            verifyPair(key, value);
            return map.put(key, value);
        }

        @Override
        @SuppressWarnings("unchecked")
        public void putAll(Map<? extends K, ? extends V> m) {
            Object[] entries = m.entrySet().toArray();
            List<Entry<K, V>> checked = new ArrayList<>(entries.length);
            for (Object raw : entries) {
                Entry<K, V> e = (Entry<K, V>) raw;
                verifyPair(e.getKey(), e.getValue());
                checked.add(e);
            }
            for (Entry<K, V> e : checked) map.put(e.getKey(), e.getValue());
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            Set<Entry<K, V>> raw = map.entrySet();
            return new AbstractSet<Entry<K, V>>() {
                @Override public int size() { return raw.size(); }
                @Override public void clear() { raw.clear(); }
                @Override public Iterator<Entry<K, V>> iterator() {
                    Iterator<Entry<K, V>> it = raw.iterator();
                    return new Iterator<Entry<K, V>>() {
                        @Override public boolean hasNext() { return it.hasNext(); }
                        @Override public void remove() { it.remove(); }
                        @Override public Entry<K, V> next() {
                            Entry<K, V> e = it.next();
                            return new Entry<K, V>() {
                                @Override public K getKey() { return e.getKey(); }
                                @Override public V getValue() { return e.getValue(); }
                                @Override public V setValue(V val) { return e.setValue(verifyType(val, vType)); }
                                @Override public boolean equals(Object o) { return e.equals(o); }
                                @Override public int hashCode() { return e.hashCode(); }
                                @Override public String toString() { return e.toString(); }
                            };
                        }
                    };
                }
            };
        }

        @Override public V putIfAbsent(K k, V v) { verifyPair(k, v); return map.putIfAbsent(k, v); }
        @Override public boolean remove(Object k, Object v) { return map.remove(k, v); }
        @Override public boolean replace(K k, V oldV, V newV) { verifyPair(k, newV); return map.replace(k, oldV, newV); }
        @Override public V replace(K k, V v) { verifyPair(k, v); return map.replace(k, v); }
        @Override public void replaceAll(BiFunction<? super K, ? super V, ? extends V> fn) {
            Objects.requireNonNull(fn);
            map.replaceAll((k, v) -> verifyType(fn.apply(k, v), vType));
        }
        @Override public V computeIfAbsent(K k, Function<? super K, ? extends V> fn) {
            Objects.requireNonNull(fn);
            return map.computeIfAbsent(k, key -> {
                V res = fn.apply(key);
                if (res != null) verifyPair(key, res);
                return res;
            });
        }
        @Override public V computeIfPresent(K k, BiFunction<? super K, ? super V, ? extends V> fn) {
            Objects.requireNonNull(fn);
            return map.computeIfPresent(k, (key, val) -> {
                V res = fn.apply(key, val);
                if (res != null) verifyPair(key, res);
                return res;
            });
        }
        @Override public V compute(K k, BiFunction<? super K, ? super V, ? extends V> fn) {
            Objects.requireNonNull(fn);
            return map.compute(k, (key, val) -> {
                V res = fn.apply(key, val);
                if (res != null) verifyPair(key, res);
                return res;
            });
        }
        @Override public V merge(K k, V v, BiFunction<? super V, ? super V, ? extends V> fn) {
            Objects.requireNonNull(fn);
            verifyPair(k, v);
            return map.merge(k, v, (v1, v2) -> {
                V res = fn.apply(v1, v2);
                if (res != null) verifyType(res, vType);
                return res;
            });
        }
    }

    private static class TypedSortedMap<K, V> extends TypedMap<K, V> implements SortedMap<K, V> {
        final SortedMap<K, V> sorted;
        TypedSortedMap(SortedMap<K, V> m, Class<K> kType, Class<V> vType) { super(m, kType, vType); this.sorted = m; }
        @Override public Comparator<? super K> comparator() { return sorted.comparator(); }
        @Override public K firstKey() { return sorted.firstKey(); }
        @Override public K lastKey() { return sorted.lastKey(); }
        @Override public SortedMap<K, V> subMap(K f, K t) { return new TypedSortedMap<>(sorted.subMap(f, t), kType, vType); }
        @Override public SortedMap<K, V> headMap(K t) { return new TypedSortedMap<>(sorted.headMap(t), kType, vType); }
        @Override public SortedMap<K, V> tailMap(K f) { return new TypedSortedMap<>(sorted.tailMap(f), kType, vType); }
    }

    private static final class TypedNavigableMap<K, V> extends TypedSortedMap<K, V> implements NavigableMap<K, V> {
        private final NavigableMap<K, V> nav;
        TypedNavigableMap(NavigableMap<K, V> m, Class<K> kType, Class<V> vType) { super(m, kType, vType); this.nav = m; }
        @Override public Entry<K, V> lowerEntry(K k) { return nav.lowerEntry(k); }
        @Override public K lowerKey(K k) { return nav.lowerKey(k); }
        @Override public Entry<K, V> floorEntry(K k) { return nav.floorEntry(k); }
        @Override public K floorKey(K k) { return nav.floorKey(k); }
        @Override public Entry<K, V> ceilingEntry(K k) { return nav.ceilingEntry(k); }
        @Override public K ceilingKey(K k) { return nav.ceilingKey(k); }
        @Override public Entry<K, V> higherEntry(K k) { return nav.higherEntry(k); }
        @Override public K higherKey(K k) { return nav.higherKey(k); }
        @Override public Entry<K, V> firstEntry() { return nav.firstEntry(); }
        @Override public Entry<K, V> lastEntry() { return nav.lastEntry(); }
        @Override public Entry<K, V> pollFirstEntry() { return nav.pollFirstEntry(); }
        @Override public Entry<K, V> pollLastEntry() { return nav.pollLastEntry(); }
        @Override public NavigableMap<K, V> descendingMap() { return new TypedNavigableMap<>(nav.descendingMap(), kType, vType); }
        @Override public NavigableSet<K> navigableKeySet() { return checkedNavigableSet(nav.navigableKeySet(), kType); }
        @Override public NavigableSet<K> descendingKeySet() { return checkedNavigableSet(nav.descendingKeySet(), kType); }
        @Override public NavigableMap<K, V> subMap(K f, boolean fi, K t, boolean ti) { return new TypedNavigableMap<>(nav.subMap(f, fi, t, ti), kType, vType); }
        @Override public NavigableMap<K, V> headMap(K t, boolean ti) { return new TypedNavigableMap<>(nav.headMap(t, ti), kType, vType); }
        @Override public NavigableMap<K, V> tailMap(K f, boolean fi) { return new TypedNavigableMap<>(nav.tailMap(f, fi), kType, vType); }
    }
}
