package java.util;

/** The model of java.util.SortedSet. */
public interface SortedSet<E> extends Set<E>, SequencedSet<E> {
    Comparator<? super E> comparator();

    SortedSet<E> subSet(E fromElement, E toElement);

    SortedSet<E> headSet(E toElement);

    SortedSet<E> tailSet(E fromElement);

    E first();

    E last();

    @Override
    default Spliterator<E> spliterator() {
        return new Spliterators.IteratorSpliterator<E>(this, Spliterator.DISTINCT | Spliterator.SORTED | Spliterator.ORDERED) {
            @Override
            public Comparator<? super E> getComparator() {
                return SortedSet.this.comparator();
            }
        };
    }

    @Override
    default void addFirst(E e) {
        throw new UnsupportedOperationException();
    }

    @Override
    default void addLast(E e) {
        throw new UnsupportedOperationException();
    }

    @Override
    default E getFirst() {
        return this.first();
    }

    @Override
    default E getLast() {
        return this.last();
    }

    @Override
    default E removeFirst() {
        E e = this.first();
        this.remove(e);
        return e;
    }

    @Override
    default E removeLast() {
        E e = this.last();
        this.remove(e);
        return e;
    }

    @Override
    default SortedSet<E> reversed() {
        throw new UnsupportedOperationException("SortedSet.reversed isn't modelled (horizon-port-neoforge)");
    }
}
