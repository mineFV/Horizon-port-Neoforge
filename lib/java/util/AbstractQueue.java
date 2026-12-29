package java.util;

/**
 * The model of java.util.AbstractQueue: skeletal Queue implementing throwing operations in terms of offer,
 * poll, and peek.
 */
public abstract class AbstractQueue<E> extends AbstractCollection<E> implements Queue<E> {
    protected AbstractQueue() {}

    @Override
    public boolean add(E e) {
        if (offer(e)) return true;
        throw new IllegalStateException("Queue full");
    }

    @Override
    public E remove() {
        E head = poll();
        if (head != null) return head;
        throw new NoSuchElementException();
    }

    @Override
    public E element() {
        E head = peek();
        if (head != null) return head;
        throw new NoSuchElementException();
    }

    @Override
    public void clear() {
        while (poll() != null) {}
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        Objects.requireNonNull(c);
        if (c == this) throw new IllegalArgumentException();
        boolean changed = false;
        for (E item : c) {
            if (add(item)) changed = true;
        }
        return changed;
    }
}
