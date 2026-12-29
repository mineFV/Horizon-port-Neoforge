package java.util.concurrent;

import java.io.Serializable;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * The model of java.util.concurrent.ConcurrentLinkedQueue: thread-safe unbounded FIFO queue with volatile
 * singly-linked nodes and weakly consistent iterators that never throw ConcurrentModificationException.
 */
public class ConcurrentLinkedQueue<E> extends AbstractQueue<E> implements Queue<E>, Serializable {
    private static final class QNode<E> {
        volatile E payload;
        volatile QNode<E> next;

        QNode(E payload) {
            this.payload = payload;
        }
    }

    private final transient Object lock = new Object();
    private volatile QNode<E> head;
    private volatile QNode<E> tail;

    public ConcurrentLinkedQueue() {
        QNode<E> sentinel = new QNode<>(null);
        this.head = sentinel;
        this.tail = sentinel;
    }

    public ConcurrentLinkedQueue(Collection<? extends E> c) {
        this();
        addAll(c);
    }

    @Override
    public boolean add(E e) {
        return offer(e);
    }

    @Override
    public boolean offer(E e) {
        Objects.requireNonNull(e);
        QNode<E> fresh = new QNode<>(e);
        synchronized (lock) {
            tail.next = fresh;
            tail = fresh;
        }
        return true;
    }

    @Override
    public E poll() {
        synchronized (lock) {
            QNode<E> cur = head.next;
            while (cur != null) {
                E val = cur.payload;
                head = cur;
                if (val != null) {
                    cur.payload = null;
                    return val;
                }
                cur = cur.next;
            }
            return null;
        }
    }

    @Override
    public E peek() {
        for (QNode<E> cur = head.next; cur != null; cur = cur.next) {
            E val = cur.payload;
            if (val != null) return val;
        }
        return null;
    }

    @Override
    public boolean isEmpty() {
        return peek() == null;
    }

    @Override
    public int size() {
        int count = 0;
        for (QNode<E> cur = head.next; cur != null; cur = cur.next) {
            if (cur.payload != null) {
                if (++count == Integer.MAX_VALUE) break;
            }
        }
        return count;
    }

    @Override
    public boolean contains(Object o) {
        if (o == null) return false;
        for (QNode<E> cur = head.next; cur != null; cur = cur.next) {
            E val = cur.payload;
            if (val != null && o.equals(val)) return true;
        }
        return false;
    }

    @Override
    public boolean remove(Object o) {
        if (o == null) return false;
        synchronized (lock) {
            QNode<E> prev = head;
            for (QNode<E> cur = prev.next; cur != null; cur = cur.next) {
                E val = cur.payload;
                if (val != null && o.equals(val)) {
                    cur.payload = null;
                    if (cur != tail) prev.next = cur.next;
                    return true;
                }
                if (val != null) prev = cur;
            }
            return false;
        }
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        if (c == this) throw new IllegalArgumentException();
        QNode<E> first = null, last = null;
        for (E item : c) {
            Objects.requireNonNull(item);
            QNode<E> n = new QNode<>(item);
            if (first == null) first = last = n;
            else { last.next = n; last = n; }
        }
        if (first == null) return false;
        synchronized (lock) {
            tail.next = first;
            tail = last;
        }
        return true;
    }

    @Override
    public void clear() {
        synchronized (lock) {
            for (QNode<E> cur = head.next; cur != null; cur = cur.next) {
                cur.payload = null;
            }
            QNode<E> fresh = new QNode<>(null);
            head = fresh;
            tail = fresh;
        }
    }

    @Override
    public Object[] toArray() {
        ArrayList<E> out = new ArrayList<>();
        for (QNode<E> cur = head.next; cur != null; cur = cur.next) {
            E val = cur.payload;
            if (val != null) out.add(val);
        }
        return out.toArray();
    }

    @Override
    public <T> T[] toArray(T[] a) {
        ArrayList<E> out = new ArrayList<>();
        for (QNode<E> cur = head.next; cur != null; cur = cur.next) {
            E val = cur.payload;
            if (val != null) out.add(val);
        }
        return out.toArray(a);
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder();
        out.append('[');
        boolean first = true;
        for (QNode<E> cur = head.next; cur != null; cur = cur.next) {
            E val = cur.payload;
            if (val != null) {
                if (!first) out.append(", ");
                first = false;
                out.append(val == this ? "(this Collection)" : val);
            }
        }
        return out.append(']').toString();
    }

    @Override
    public Iterator<E> iterator() {
        return new WeakQueueIter();
    }

    private final class WeakQueueIter implements Iterator<E> {
        private QNode<E> upcoming;
        private E upcomingVal;
        private QNode<E> lastNode;

        WeakQueueIter() {
            advance(head.next);
        }

        private void advance(QNode<E> from) {
            for (QNode<E> cur = from; cur != null; cur = cur.next) {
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

        @Override
        public boolean hasNext() {
            return upcomingVal != null;
        }

        @Override
        public E next() {
            E val = upcomingVal;
            if (val == null) throw new NoSuchElementException();
            lastNode = upcoming;
            advance(upcoming.next);
            return val;
        }

        @Override
        public void remove() {
            QNode<E> target = lastNode;
            if (target == null) throw new IllegalStateException();
            lastNode = null;
            synchronized (lock) {
                target.payload = null;
            }
        }
    }

    @Override
    public boolean removeIf(Predicate<? super E> filter) {
        Objects.requireNonNull(filter);
        boolean changed = false;
        for (QNode<E> cur = head.next; cur != null; cur = cur.next) {
            E val = cur.payload;
            if (val != null && filter.test(val)) {
                synchronized (lock) {
                    if (cur.payload != null) {
                        cur.payload = null;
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
        for (QNode<E> cur = head.next; cur != null; cur = cur.next) {
            E val = cur.payload;
            if (val != null) action.accept(val);
        }
    }

    @Override
    public Spliterator<E> spliterator() {
        return Spliterators.spliteratorUnknownSize(iterator(), Spliterator.ORDERED | Spliterator.NONNULL | Spliterator.CONCURRENT);
    }
}
