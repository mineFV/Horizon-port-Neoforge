package java.util.concurrent;

import java.io.Serializable;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * The model of java.util.concurrent.CopyOnWriteArraySet backed by CopyOnWriteArrayList.
 */
public class CopyOnWriteArraySet<E> extends AbstractSet<E> implements Serializable {
    private final CopyOnWriteArrayList<E> backing;

    public CopyOnWriteArraySet() {
        this.backing = new CopyOnWriteArrayList<>();
    }

    public CopyOnWriteArraySet(Collection<? extends E> c) {
        if (c.getClass() == CopyOnWriteArraySet.class) {
            @SuppressWarnings("unchecked")
            CopyOnWriteArraySet<E> other = (CopyOnWriteArraySet<E>) c;
            this.backing = new CopyOnWriteArrayList<>(other.backing);
        } else {
            this.backing = new CopyOnWriteArrayList<>();
            this.backing.addAllAbsent(c);
        }
    }

    @Override public int size() { return backing.size(); }
    @Override public boolean isEmpty() { return backing.isEmpty(); }
    @Override public boolean contains(Object o) { return backing.contains(o); }
    @Override public Object[] toArray() { return backing.toArray(); }
    @Override public <T> T[] toArray(T[] a) { return backing.toArray(a); }
    @Override public void clear() { backing.clear(); }
    @Override public boolean remove(Object o) { return backing.remove(o); }
    @Override public boolean add(E e) { return backing.addIfAbsent(e); }
    @Override public boolean containsAll(Collection<?> c) { return backing.containsAll(c); }
    @Override public boolean addAll(Collection<? extends E> c) { return backing.addAllAbsent(c) > 0; }
    @Override public boolean removeAll(Collection<?> c) { return backing.removeAll(c); }
    @Override public boolean retainAll(Collection<?> c) { return backing.retainAll(c); }
    @Override public Iterator<E> iterator() { return backing.iterator(); }
    @Override public boolean removeIf(Predicate<? super E> filter) { return backing.removeIf(filter); }
    @Override public void forEach(Consumer<? super E> action) { backing.forEach(action); }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof Set<?> other)) return false;
        Object[] mine = backing.toArray();
        boolean[] matched = new boolean[mine.length];
        int seen = 0;
        for (Object item : other) {
            if (++seen > mine.length) return false;
            boolean found = false;
            for (int i = 0; i < mine.length; i++) {
                if (!matched[i] && Objects.equals(item, mine[i])) {
                    matched[i] = true;
                    found = true;
                    break;
                }
            }
            if (!found) return false;
        }
        return seen == mine.length;
    }

    @Override
    public Spliterator<E> spliterator() {
        return Spliterators.spliterator(backing.toArray(), Spliterator.IMMUTABLE | Spliterator.DISTINCT);
    }
}
