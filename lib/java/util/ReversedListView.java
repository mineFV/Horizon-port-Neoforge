package java.util;

/**
 * Write-through reversed view of a List, implementing RandomAccess when the backing list does.
 */
class ReversedListView<E> extends AbstractList<E> {
    final List<E> base;

    ReversedListView(List<E> base) {
        this.base = base;
    }

    static <E> List<E> of(List<E> list) {
        return (list instanceof RandomAccess) ? new Random<>(list) : new ReversedListView<>(list);
    }

    private int mapIndex(int index, int size) {
        Objects.checkIndex(index, size);
        return size - 1 - index;
    }

    private int mapInsert(int index, int size) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException(outOfBoundsMsg(index, size));
        }
        return size - index;
    }

    @Override
    public int size() {
        return base.size();
    }

    @Override
    public boolean isEmpty() {
        return base.isEmpty();
    }

    @Override
    public E get(int index) {
        return base.get(mapIndex(index, base.size()));
    }

    @Override
    public E set(int index, E element) {
        return base.set(mapIndex(index, base.size()), element);
    }

    @Override
    public boolean add(E e) {
        base.add(0, e);
        return true;
    }

    @Override
    public void add(int index, E element) {
        base.add(mapInsert(index, base.size()), element);
    }

    @Override
    public E remove(int index) {
        return base.remove(mapIndex(index, base.size()));
    }

    @Override
    public void addFirst(E e) {
        base.addLast(e);
    }

    @Override
    public void addLast(E e) {
        base.addFirst(e);
    }

    @Override
    public E getFirst() {
        return base.getLast();
    }

    @Override
    public E getLast() {
        return base.getFirst();
    }

    @Override
    public E removeFirst() {
        return base.removeLast();
    }

    @Override
    public E removeLast() {
        return base.removeFirst();
    }

    @Override
    public boolean contains(Object o) {
        return base.contains(o);
    }

    @Override
    public int indexOf(Object o) {
        int last = base.lastIndexOf(o);
        return last < 0 ? -1 : base.size() - 1 - last;
    }

    @Override
    public int lastIndexOf(Object o) {
        int first = base.indexOf(o);
        return first < 0 ? -1 : base.size() - 1 - first;
    }

    @Override
    public void clear() {
        base.clear();
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        return addAll(size(), c);
    }

    @Override
    public boolean addAll(int index, Collection<? extends E> c) {
        int pos = mapInsert(index, base.size());
        Object[] incoming = c.toArray();
        if (incoming.length == 0) return false;
        ArrayList<E> flipped = new ArrayList<>(incoming.length);
        for (int i = incoming.length - 1; i >= 0; i--) {
            @SuppressWarnings("unchecked")
            E elem = (E) incoming[i];
            flipped.add(elem);
        }
        return base.addAll(pos, flipped);
    }

    @Override
    public Iterator<E> iterator() {
        return listIterator(0);
    }

    @Override
    public ListIterator<E> listIterator(int index) {
        int sz = base.size();
        int mapped = mapInsert(index, sz);
        ListIterator<E> inner = base.listIterator(mapped);
        return new ListIterator<E>() {
            @Override
            public boolean hasNext() {
                return inner.hasPrevious();
            }

            @Override
            public E next() {
                return inner.previous();
            }

            @Override
            public boolean hasPrevious() {
                return inner.hasNext();
            }

            @Override
            public E previous() {
                return inner.next();
            }

            @Override
            public int nextIndex() {
                return base.size() - inner.nextIndex();
            }

            @Override
            public int previousIndex() {
                return base.size() - inner.nextIndex() - 1;
            }

            @Override
            public void remove() {
                inner.remove();
            }

            @Override
            public void set(E e) {
                inner.set(e);
            }

            @Override
            public void add(E e) {
                inner.add(e);
                inner.previous();
            }
        };
    }

    @Override
    public List<E> subList(int fromIndex, int toIndex) {
        int sz = base.size();
        verifySliceBounds(fromIndex, toIndex, sz);
        return ReversedListView.of(base.subList(sz - toIndex, sz - fromIndex));
    }

    @Override
    public List<E> reversed() {
        return base;
    }

    private static final class Random<E> extends ReversedListView<E> implements RandomAccess {
        Random(List<E> base) {
            super(base);
        }
    }
}
