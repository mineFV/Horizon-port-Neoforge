package java.util.concurrent;

import java.io.Serializable;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * The model of java.util.concurrent.ConcurrentLinkedDeque: thread-safe unbounded double-ended queue with
 * weakly consistent forward and descending iterators.
 */
public class ConcurrentLinkedDeque<E> extends AbstractCollection<E> implements Deque<E>, Serializable {
    private static final class DNode<E> {
        volatile E payload;
        volatile DNode<E> prev;
        volatile DNode<E> next;

        DNode(E payload) {
            this.payload = payload;
        }
    }

    private final transient Object lock = new Object();
    private volatile DNode<E> first;
    private volatile DNode<E> last;

    public ConcurrentLinkedDeque() {}

    public ConcurrentLinkedDeque(Collection<? extends E> c) {
        addAll(c);
    }

    private void attachFirst(E e) {
        Objects.requireNonNull(e);
        DNode<E> fresh = new DNode<>(e);
        synchronized (lock) {
            DNode<E> h = first;
            fresh.next = h;
            if (h == null) last = fresh;
            else h.prev = fresh;
            first = fresh;
        }
    }

    private void attachLast(E e) {
        Objects.requireNonNull(e);
        DNode<E> fresh = new DNode<>(e);
        synchronized (lock) {
            DNode<E> t = last;
            fresh.prev = t;
            if (t == null) first = fresh;
            else t.next = fresh;
            last = fresh;
        }
    }

    private void unlinkLocked(DNode<E> node) {
        node.payload = null;
        DNode<E> p = node.prev;
        DNode<E> n = node.next;
        if (p == null) first = n;
        else p.next = n;
        if (n == null) last = p;
        else n.prev = p;
    }

    @Override public void addFirst(E e) { attachFirst(e); }
    @Override public void addLast(E e) { attachLast(e); }
    @Override public boolean offerFirst(E e) { attachFirst(e); return true; }
    @Override public boolean offerLast(E e) { attachLast(e); return true; }
    @Override public boolean offer(E e) { return offerLast(e); }
    @Override public boolean add(E e) { return offerLast(e); }
    @Override public void push(E e) { addFirst(e); }

    @Override
    public E peekFirst() {
        for (DNode<E> cur = first; cur != null; cur = cur.next) {
            E val = cur.payload;
            if (val != null) return val;
        }
        return null;
    }

    @Override
    public E peekLast() {
        for (DNode<E> cur = last; cur != null; cur = cur.prev) {
            E val = cur.payload;
            if (val != null) return val;
        }
        return null;
    }

    @Override public E peek() { return peekFirst(); }

    @Override
    public E getFirst() {
        E val = peekFirst();
        if (val == null) throw new NoSuchElementException();
        return val;
    }

    @Override
    public E getLast() {
        E val = peekLast();
        if (val == null) throw new NoSuchElementException();
        return val;
    }

    @Override public E element() { return getFirst(); }

    @Override
    public E pollFirst() {
        synchronized (lock) {
            for (DNode<E> cur = first; cur != null; cur = cur.next) {
                E val = cur.payload;
                unlinkLocked(cur);
                if (val != null) return val;
            }
            return null;
        }
    }

    @Override
    public E pollLast() {
        synchronized (lock) {
            for (DNode<E> cur = last; cur != null; cur = cur.prev) {
                E val = cur.payload;
                unlinkLocked(cur);
                if (val != null) return val;
            }
            return null;
        }
    }

    @Override public E poll() { return pollFirst(); }

    @Override
    public E removeFirst() {
        E val = pollFirst();
        if (val == null) throw new NoSuchElementException();
        return val;
    }

    @Override
    public E removeLast() {
        E val = pollLast();
        if (val == null) throw new NoSuchElementException();
        return val;
    }

    @Override public E remove() { return removeFirst(); }
    @Override public E pop() { return removeFirst(); }

    @Override
    public boolean removeFirstOccurrence(Object o) {
        Objects.requireNonNull(o);
        synchronized (lock) {
            for (DNode<E> cur = first; cur != null; cur = cur.next) {
                E val = cur.payload;
                if (val != null && o.equals(val)) {
                    unlinkLocked(cur);
                    return true;
                }
            }
            return false;
        }
    }

    @Override
    public boolean removeLastOccurrence(Object o) {
        Objects.requireNonNull(o);
        synchronized (lock) {
            for (DNode<E> cur = last; cur != null; cur = cur.prev) {
                E val = cur.payload;
                if (val != null && o.equals(val)) {
                    unlinkLocked(cur);
                    return true;
                }
            }
            return false;
        }
    }

    @Override
    public boolean remove(Object o) {
        return o != null && removeFirstOccurrence(o);
    }

    @Override
    public boolean contains(Object o) {
        if (o == null) return false;
        for (DNode<E> cur = first; cur != null; cur = cur.next) {
            E val = cur.payload;
            if (val != null && o.equals(val)) return true;
        }
        return false;
    }

    @Override
    public boolean isEmpty() {
        return peekFirst() == null;
    }

    @Override
    public int size() {
        int count = 0;
        for (DNode<E> cur = first; cur != null; cur = cur.next) {
            if (cur.payload != null) {
                if (++count == Integer.MAX_VALUE) break;
            }
        }
        return count;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        if (c == this) throw new IllegalArgumentException();
        DNode<E> head = null, tail = null;
        for (E item : c) {
            Objects.requireNonNull(item);
            DNode<E> n = new DNode<>(item);
            if (head == null) head = tail = n;
            else { tail.next = n; n.prev = tail; tail = n; }
        }
        if (head == null) return false;
        synchronized (lock) {
            DNode<E> t = last;
            if (t == null) {
                first = head;
                last = tail;
            } else {
                t.next = head;
                head.prev = t;
                last = tail;
            }
        }
        return true;
    }

    @Override
    public void clear() {
        synchronized (lock) {
            for (DNode<E> cur = first; cur != null; cur = cur.next) {
                cur.payload = null;
            }
            first = null;
            last = null;
        }
    }

    @Override
    public Object[] toArray() {
        ArrayList<E> out = new ArrayList<>();
        for (DNode<E> cur = first; cur != null; cur = cur.next) {
            E val = cur.payload;
            if (val != null) out.add(val);
        }
        return out.toArray();
    }

    @Override
    public <T> T[] toArray(T[] a) {
        ArrayList<E> out = new ArrayList<>();
        for (DNode<E> cur = first; cur != null; cur = cur.next) {
            E val = cur.payload;
            if (val != null) out.add(val);
        }
        return out.toArray(a);
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder();
        out.append('[');
        boolean fst = true;
        for (DNode<E> cur = first; cur != null; cur = cur.next) {
            E val = cur.payload;
            if (val != null) {
                if (!fst) out.append(", ");
                fst = false;
                out.append(val == this ? "(this Collection)" : val);
            }
        }
        return out.append(']').toString();
    }

    @Override
    public Iterator<E> iterator() {
        return new DequeIter(true);
    }

    @Override
    public Iterator<E> descendingIterator() {
        return new DequeIter(false);
    }

    private final class DequeIter implements Iterator<E> {
        private final boolean forward;
        private DNode<E> upcoming;
        private E upcomingVal;
        private DNode<E> lastNode;

        DequeIter(boolean forward) {
            this.forward = forward;
            advance(forward ? first : last);
        }

        private void advance(DNode<E> from) {
            for (DNode<E> cur = from; cur != null; cur = forward ? cur.next : cur.prev) {
                E val = cur.payload;
                if (val != null) {
                    upcoming = cur;
                    upcomingVal = val;
                    return;
                }
            }
            upcoming = null;
            upcomingVal = null;
        }

        @Override public boolean hasNext() { return upcomingVal != null; }

        @Override
        public E next() {
            E val = upcomingVal;
            if (val == null) throw new NoSuchElementException();
            lastNode = upcoming;
            advance(forward ? upcoming.next : upcoming.prev);
            return val;
        }

        @Override
        public void remove() {
            DNode<E> target = lastNode;
            if (target == null) throw new IllegalStateException();
            lastNode = null;
            synchronized (lock) {
                if (target.payload != null) unlinkLocked(target);
            }
        }
    }

    @Override
    public boolean removeIf(Predicate<? super E> filter) {
        Objects.requireNonNull(filter);
        boolean changed = false;
        for (DNode<E> cur = first; cur != null; cur = cur.next) {
            E val = cur.payload;
            if (val != null && filter.test(val)) {
                synchronized (lock) {
                    if (cur.payload != null) {
                        unlinkLocked(cur);
                        changed = true;
                    }
                }
            }
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        Objects.requireNonNull(c);
        return removeIf(c::contains);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        Objects.requireNonNull(c);
        return removeIf(e -> !c.contains(e));
    }

    @Override
    public void forEach(Consumer<? super E> action) {
        Objects.requireNonNull(action);
        for (DNode<E> cur = first; cur != null; cur = cur.next) {
            E val = cur.payload;
            if (val != null) action.accept(val);
        }
    }

    @Override
    public Spliterator<E> spliterator() {
        return Spliterators.spliteratorUnknownSize(iterator(), Spliterator.ORDERED | Spliterator.NONNULL | Spliterator.CONCURRENT);
    }
}
