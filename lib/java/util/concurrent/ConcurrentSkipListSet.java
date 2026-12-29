package java.util.concurrent;

import java.io.Serializable;
import java.util.*;

/**
 * The model of java.util.concurrent.ConcurrentSkipListSet backed by a ConcurrentNavigableMap.
 */
public class ConcurrentSkipListSet<E> extends AbstractSet<E> implements NavigableSet<E>, Cloneable, Serializable {
    private final ConcurrentNavigableMap<E, Object> backing;

    public ConcurrentSkipListSet() {
        this.backing = new ConcurrentSkipListMap<>();
    }

    public ConcurrentSkipListSet(Comparator<? super E> comparator) {
        this.backing = new ConcurrentSkipListMap<>(comparator);
    }

    public ConcurrentSkipListSet(Collection<? extends E> c) {
        this.backing = new ConcurrentSkipListMap<>();
        addAll(c);
    }

    public ConcurrentSkipListSet(SortedSet<E> s) {
        this.backing = new ConcurrentSkipListMap<>(s.comparator());
        addAll(s);
    }

    private ConcurrentSkipListSet(ConcurrentNavigableMap<E, Object> backing) {
        this.backing = backing;
    }

    @Override
    public ConcurrentSkipListSet<E> clone() {
        ConcurrentSkipListSet<E> copy = new ConcurrentSkipListSet<>(backing.comparator());
        copy.addAll(this);
        return copy;
    }

    @Override public int size() { return backing.size(); }
    @Override public boolean isEmpty() { return backing.isEmpty(); }
    @Override public boolean contains(Object o) { return backing.containsKey(o); }
    @Override public boolean add(E e) { return backing.putIfAbsent(e, Boolean.TRUE) == null; }
    @Override public boolean remove(Object o) { return backing.remove(o, Boolean.TRUE); }
    @Override public void clear() { backing.clear(); }
    @Override public Iterator<E> iterator() { return backing.navigableKeySet().iterator(); }
    @Override public Iterator<E> descendingIterator() { return backing.descendingKeySet().iterator(); }
    @Override public E lower(E e) { return backing.lowerKey(e); }
    @Override public E floor(E e) { return backing.floorKey(e); }
    @Override public E ceiling(E e) { return backing.ceilingKey(e); }
    @Override public E higher(E e) { return backing.higherKey(e); }
    @Override public E pollFirst() { Map.Entry<E, Object> e = backing.pollFirstEntry(); return e == null ? null : e.getKey(); }
    @Override public E pollLast() { Map.Entry<E, Object> e = backing.pollLastEntry(); return e == null ? null : e.getKey(); }
    @Override public Comparator<? super E> comparator() { return backing.comparator(); }
    @Override public E first() { return backing.firstKey(); }
    @Override public E last() { return backing.lastKey(); }
    @Override public void addFirst(E e) { throw new UnsupportedOperationException(); }
    @Override public void addLast(E e) { throw new UnsupportedOperationException(); }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof Set<?> other)) return false;
        try {
            return containsAll(other) && other.containsAll(this);
        } catch (ClassCastException | NullPointerException unused) {
            return false;
        }
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        Objects.requireNonNull(c);
        boolean changed = false;
        for (Object item : c) {
            if (remove(item)) changed = true;
        }
        return changed;
    }

    @Override public NavigableSet<E> subSet(E from, boolean fromInc, E to, boolean toInc) { return new ConcurrentSkipListSet<>(backing.subMap(from, fromInc, to, toInc)); }
    @Override public NavigableSet<E> headSet(E to, boolean inc) { return new ConcurrentSkipListSet<>(backing.headMap(to, inc)); }
    @Override public NavigableSet<E> tailSet(E from, boolean inc) { return new ConcurrentSkipListSet<>(backing.tailMap(from, inc)); }
    @Override public NavigableSet<E> subSet(E from, E to) { return subSet(from, true, to, false); }
    @Override public NavigableSet<E> headSet(E to) { return headSet(to, false); }
    @Override public NavigableSet<E> tailSet(E from) { return tailSet(from, true); }
    @Override public NavigableSet<E> descendingSet() { return new ConcurrentSkipListSet<>(backing.descendingMap()); }

    @Override
    public Spliterator<E> spliterator() {
        return backing.navigableKeySet().spliterator();
    }
}
