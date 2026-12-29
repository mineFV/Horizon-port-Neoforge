package java.util;

import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * What SequencedMap's default sequencedValues, sequencedKeySet and sequencedEntrySet give: a view of the map's view of the
 * same name, whose every method it calls, adding refused (their specification). Two of them, or one and the map's own
 * view, are equal as sets are, and never as values: observed on Java 21 and 25, where its class has another name.
 */
class SequencedMapView<E> implements SequencedCollection<E> {
    final Collection<E> view;
    final Supplier<? extends SequencedCollection<E>> reverseView;

    SequencedMapView(Collection<E> view, Supplier<? extends SequencedCollection<E>> reverseView) {
        this.view = view;
        this.reverseView = reverseView;
    }

    @Override
    public SequencedCollection<E> reversed() {
        return reverseView.get();
    }

    @Override
    public int size() {
        return view.size();
    }

    @Override
    public boolean isEmpty() {
        return view.isEmpty();
    }

    @Override
    public boolean contains(Object o) {
        return view.contains(o);
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        return view.containsAll(c);
    }

    @Override
    public Iterator<E> iterator() {
        return view.iterator();
    }

    @Override
    public Object[] toArray() {
        return view.toArray();
    }

    @Override
    public <T> T[] toArray(T[] a) {
        return view.toArray(a);
    }

    @Override
    public boolean add(E e) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(Object o) {
        return view.remove(o);
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        return view.removeAll(c);
    }

    @Override
    public boolean removeIf(Predicate<? super E> filter) {
        return view.removeIf(filter);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        return view.retainAll(c);
    }

    @Override
    public void clear() {
        view.clear();
    }

    @Override
    public void forEach(Consumer<? super E> action) {
        view.forEach(action);
    }

    @Override
    public Spliterator<E> spliterator() {
        return view.spliterator();
    }

    @Override
    public Stream<E> stream() {
        return view.stream();
    }

    @Override
    public String toString() {
        return view.toString();
    }

    /** A map's keys or its entries: a set, equal to another of the same elements. */
    static final class OfSet<E> extends SequencedMapView<E> implements SequencedSet<E> {
        private final Supplier<? extends SequencedSet<E>> reverseSet;

        OfSet(Set<E> view, Supplier<? extends SequencedSet<E>> reverseSet) {
            super(view, reverseSet);
            this.reverseSet = reverseSet;
        }

        @Override
        public SequencedSet<E> reversed() {
            return reverseSet.get();
        }

        @Override
        public Spliterator<E> spliterator() {
            return view.spliterator();
        }

        @Override
        public boolean equals(Object o) {
            return view.equals(o);
        }

        @Override
        public int hashCode() {
            return view.hashCode();
        }
    }
}
