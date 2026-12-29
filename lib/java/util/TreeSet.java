package java.util;

/**
 * Clean-room model of java.util.TreeSet backed by a NavigableMap (TreeMap or its RangeMap view).
 */
public class TreeSet<E> extends AbstractSet<E> implements NavigableSet<E>, Cloneable, java.io.Serializable {
    private static final Object MARKER = new Object();

    private transient NavigableMap<E, Object> backing;

    TreeSet(NavigableMap<E, Object> backing) {
        this.backing = backing;
    }

    public TreeSet() {
        this(new TreeMap<>());
    }

    public TreeSet(Comparator<? super E> comparator) {
        this(new TreeMap<>(comparator));
    }

    public TreeSet(Collection<? extends E> c) {
        this();
        addAll(c);
    }

    public TreeSet(SortedSet<E> s) {
        this(s.comparator());
        addAll(s);
    }

    @Override
    public Iterator<E> iterator() {
        return backing.navigableKeySet().iterator();
    }

    @Override
    public Iterator<E> descendingIterator() {
        return backing.descendingKeySet().iterator();
    }

    @Override
    public NavigableSet<E> descendingSet() {
        return new TreeSet<>(backing.descendingMap());
    }

    @Override
    public int size() {
        return backing.size();
    }

    @Override
    public boolean isEmpty() {
        return backing.isEmpty();
    }

    @Override
    public boolean contains(Object o) {
        return backing.containsKey(o);
    }

    @Override
    public boolean add(E e) {
        return backing.put(e, MARKER) == null;
    }

    @Override
    public boolean remove(Object o) {
        return backing.remove(o) == MARKER;
    }

    @Override
    public void clear() {
        backing.clear();
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        return super.addAll(c);
    }

    @Override
    public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
        return new TreeSet<>(backing.subMap(fromElement, fromInclusive, toElement, toInclusive));
    }

    @Override
    public NavigableSet<E> headSet(E toElement, boolean inclusive) {
        return new TreeSet<>(backing.headMap(toElement, inclusive));
    }

    @Override
    public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
        return new TreeSet<>(backing.tailMap(fromElement, inclusive));
    }

    @Override
    public SortedSet<E> subSet(E fromElement, E toElement) {
        return subSet(fromElement, true, toElement, false);
    }

    @Override
    public SortedSet<E> headSet(E toElement) {
        return headSet(toElement, false);
    }

    @Override
    public SortedSet<E> tailSet(E fromElement) {
        return tailSet(fromElement, true);
    }

    @Override
    public Comparator<? super E> comparator() {
        return backing.comparator();
    }

    @Override
    public E first() {
        return backing.firstKey();
    }

    @Override
    public E last() {
        return backing.lastKey();
    }

    @Override
    public E lower(E e) {
        return backing.lowerKey(e);
    }

    @Override
    public E floor(E e) {
        return backing.floorKey(e);
    }

    @Override
    public E ceiling(E e) {
        return backing.ceilingKey(e);
    }

    @Override
    public E higher(E e) {
        return backing.higherKey(e);
    }

    @Override
    public E pollFirst() {
        Map.Entry<E, ?> e = backing.pollFirstEntry();
        return e == null ? null : e.getKey();
    }

    @Override
    public E pollLast() {
        Map.Entry<E, ?> e = backing.pollLastEntry();
        return e == null ? null : e.getKey();
    }

    @Override
    public void addFirst(E e) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addLast(E e) {
        throw new UnsupportedOperationException();
    }

    @Override
    @SuppressWarnings("unchecked")
    public Object clone() {
        TreeSet<E> copy;
        try {
            copy = (TreeSet<E>) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new InternalError(e);
        }
        copy.backing = new TreeMap<>(backing);
        return copy;
    }

    @Override
    public Spliterator<E> spliterator() {
        return backing.navigableKeySet().spliterator();
    }
}
