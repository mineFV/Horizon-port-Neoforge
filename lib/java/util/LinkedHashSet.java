package java.util;

/**
 * Clean-room model of java.util.LinkedHashSet: a HashSet backed by a LinkedHashMap, supporting SequencedSet.
 */
public class LinkedHashSet<E> extends HashSet<E> implements SequencedSet<E>, Cloneable, java.io.Serializable {
    public LinkedHashSet(int initialCapacity, float loadFactor) {
        super(initialCapacity, loadFactor, true);
    }

    public LinkedHashSet(int initialCapacity) {
        super(initialCapacity, HashMap.STD_LOAD, true);
    }

    public LinkedHashSet() {
        super(HashMap.INITIAL_BUCKETS, HashMap.STD_LOAD, true);
    }

    public LinkedHashSet(Collection<? extends E> c) {
        super(Math.max(2 * c.size(), 11), HashMap.STD_LOAD, true);
        addAll(c);
    }

    public static <T> LinkedHashSet<T> newLinkedHashSet(int numElements) {
        if (numElements < 0) {
            throw new IllegalArgumentException("Negative number of elements: ".concat(Integer.toString(numElements)));
        }
        return new LinkedHashSet<>(HashMap.capacityFor(numElements));
    }

    private LinkedHashMap<E, Object> linkedStore() {
        return (LinkedHashMap<E, Object>) store;
    }

    @Override
    public Spliterator<E> spliterator() {
        return Spliterators.spliterator(this, Spliterator.DISTINCT | Spliterator.ORDERED);
    }

    @Override
    public void addFirst(E e) {
        linkedStore().putFirst(e, MARKER);
    }

    @Override
    public void addLast(E e) {
        linkedStore().putLast(e, MARKER);
    }

    @Override
    public E getFirst() {
        return linkedStore().oldestKey();
    }

    @Override
    public E getLast() {
        return linkedStore().newestKey();
    }

    @Override
    public E removeFirst() {
        Map.Entry<E, Object> first = linkedStore().pollFirstEntry();
        if (first == null) throw new NoSuchElementException();
        return first.getKey();
    }

    @Override
    public E removeLast() {
        Map.Entry<E, Object> last = linkedStore().pollLastEntry();
        if (last == null) throw new NoSuchElementException();
        return last.getKey();
    }

    @Override
    public SequencedSet<E> reversed() {
        return new ReversedLinkedSet();
    }

    private final class ReversedLinkedSet extends AbstractSet<E> implements SequencedSet<E> {
        @Override
        public Iterator<E> iterator() {
            return linkedStore().reversed().keySet().iterator();
        }

        @Override
        public int size() {
            return LinkedHashSet.this.size();
        }

        @Override
        public boolean contains(Object o) {
            return LinkedHashSet.this.contains(o);
        }

        @Override
        public boolean add(E e) {
            return LinkedHashSet.this.add(e);
        }

        @Override
        public boolean remove(Object o) {
            return LinkedHashSet.this.remove(o);
        }

        @Override
        public void clear() {
            LinkedHashSet.this.clear();
        }

        @Override
        public void addFirst(E e) {
            LinkedHashSet.this.addLast(e);
        }

        @Override
        public void addLast(E e) {
            LinkedHashSet.this.addFirst(e);
        }

        @Override
        public E getFirst() {
            return LinkedHashSet.this.getLast();
        }

        @Override
        public E getLast() {
            return LinkedHashSet.this.getFirst();
        }

        @Override
        public E removeFirst() {
            return LinkedHashSet.this.removeLast();
        }

        @Override
        public E removeLast() {
            return LinkedHashSet.this.removeFirst();
        }

        @Override
        public SequencedSet<E> reversed() {
            return LinkedHashSet.this;
        }
    }
}
