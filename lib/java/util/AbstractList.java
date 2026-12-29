package java.util;

import java.util.function.Consumer;

/**
 * The model of java.util.AbstractList: skeletal List with fail-fast iterators, write-through subList views
 * (preserving RandomAccess when present), and RandomAccessSpliterator.
 */
public abstract class AbstractList<E> extends AbstractCollection<E> implements List<E> {
    protected transient int modCount = 0;

    protected AbstractList() {}

    @Override
    public boolean add(E e) {
        add(size(), e);
        return true;
    }

    @Override
    public abstract E get(int index);

    @Override
    public E set(int index, E element) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void add(int index, E element) {
        throw new UnsupportedOperationException();
    }

    @Override
    public E remove(int index) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int indexOf(Object o) {
        ListIterator<E> cursor = listIterator();
        if (o == null) {
            while (cursor.hasNext()) {
                if (cursor.next() == null) return cursor.previousIndex();
            }
        } else {
            while (cursor.hasNext()) {
                if (o.equals(cursor.next())) return cursor.previousIndex();
            }
        }
        return -1;
    }

    @Override
    public int lastIndexOf(Object o) {
        ListIterator<E> cursor = listIterator(size());
        if (o == null) {
            while (cursor.hasPrevious()) {
                if (cursor.previous() == null) return cursor.nextIndex();
            }
        } else {
            while (cursor.hasPrevious()) {
                if (o.equals(cursor.previous())) return cursor.nextIndex();
            }
        }
        return -1;
    }

    @Override
    public void clear() {
        removeRange(0, size());
    }

    @Override
    public boolean addAll(int index, Collection<? extends E> c) {
        verifyInsertPosition(index);
        boolean changed = false;
        for (E item : c) {
            add(index++, item);
            changed = true;
        }
        return changed;
    }

    @Override
    public Iterator<E> iterator() {
        return new ForwardIter();
    }

    @Override
    public ListIterator<E> listIterator() {
        return listIterator(0);
    }

    @Override
    public ListIterator<E> listIterator(int index) {
        verifyInsertPosition(index);
        return new BiIter(index);
    }

    @Override
    public List<E> subList(int fromIndex, int toIndex) {
        verifySliceBounds(fromIndex, toIndex, size());
        return (this instanceof RandomAccess)
                ? new RandomSlice<>(this, fromIndex, toIndex)
                : new SeqSlice<>(this, fromIndex, toIndex);
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof List<?> other)) return false;
        ListIterator<E> left = listIterator();
        ListIterator<?> right = other.listIterator();
        while (left.hasNext() && right.hasNext()) {
            if (!Objects.equals(left.next(), right.next())) return false;
        }
        return !left.hasNext() && !right.hasNext();
    }

    @Override
    public int hashCode() {
        int hash = 1;
        for (E item : this) {
            hash = 31 * hash + (item == null ? 0 : item.hashCode());
        }
        return hash;
    }

    protected void removeRange(int fromIndex, int toIndex) {
        ListIterator<E> cursor = listIterator(fromIndex);
        for (int remaining = toIndex - fromIndex; remaining > 0; remaining--) {
            cursor.next();
            cursor.remove();
        }
    }

    static String outOfBoundsMsg(int index, int size) {
        return "Index: ".concat(Integer.toString(index)).concat(", Size: ").concat(Integer.toString(size));
    }

    private void verifyInsertPosition(int index) {
        int n = size();
        if (index < 0 || index > n) {
            throw new IndexOutOfBoundsException(outOfBoundsMsg(index, n));
        }
    }

    static void verifySliceBounds(int fromIndex, int toIndex, int length) {
        if (fromIndex < 0) {
            throw new IndexOutOfBoundsException("fromIndex = ".concat(Integer.toString(fromIndex)));
        }
        if (toIndex > length) {
            throw new IndexOutOfBoundsException("toIndex = ".concat(Integer.toString(toIndex)));
        }
        if (fromIndex > toIndex) {
            throw new IllegalArgumentException("fromIndex(".concat(Integer.toString(fromIndex))
                    .concat(") > toIndex(").concat(Integer.toString(toIndex)).concat(")"));
        }
    }

    private class ForwardIter implements Iterator<E> {
        int pos;
        int visited = -1;
        int seenMod = modCount;

        @Override
        public boolean hasNext() {
            return pos != size();
        }

        @Override
        public E next() {
            verifyMod();
            try {
                int current = pos;
                E val = get(current);
                visited = current;
                pos = current + 1;
                return val;
            } catch (IndexOutOfBoundsException e) {
                verifyMod();
                throw new NoSuchElementException();
            }
        }

        @Override
        public void remove() {
            if (visited < 0) throw new IllegalStateException();
            verifyMod();
            try {
                AbstractList.this.remove(visited);
                if (visited < pos) pos--;
                visited = -1;
                seenMod = modCount;
            } catch (IndexOutOfBoundsException e) {
                throw new ConcurrentModificationException();
            }
        }

        final void verifyMod() {
            if (modCount != seenMod) throw new ConcurrentModificationException();
        }
    }

    private final class BiIter extends ForwardIter implements ListIterator<E> {
        BiIter(int start) {
            this.pos = start;
        }

        @Override
        public boolean hasPrevious() {
            return pos != 0;
        }

        @Override
        public E previous() {
            verifyMod();
            try {
                int prev = pos - 1;
                E val = get(prev);
                visited = prev;
                pos = prev;
                return val;
            } catch (IndexOutOfBoundsException e) {
                verifyMod();
                throw new NoSuchElementException();
            }
        }

        @Override
        public int nextIndex() {
            return pos;
        }

        @Override
        public int previousIndex() {
            return pos - 1;
        }

        @Override
        public void set(E e) {
            if (visited < 0) throw new IllegalStateException();
            verifyMod();
            try {
                AbstractList.this.set(visited, e);
                seenMod = modCount;
            } catch (IndexOutOfBoundsException ex) {
                throw new ConcurrentModificationException();
            }
        }

        @Override
        public void add(E e) {
            verifyMod();
            try {
                int at = pos;
                AbstractList.this.add(at, e);
                visited = -1;
                pos = at + 1;
                seenMod = modCount;
            } catch (IndexOutOfBoundsException ex) {
                throw new ConcurrentModificationException();
            }
        }
    }

    /** Write-through slice view over an AbstractList, tracking structural changes on the root list. */
    private static class SeqSlice<E> extends AbstractList<E> {
        private final AbstractList<E> backing;
        private final SeqSlice<E> parentView;
        private final int startOffset;
        private int length;

        SeqSlice(AbstractList<E> root, int fromIndex, int toIndex) {
            this.backing = root;
            this.parentView = null;
            this.startOffset = fromIndex;
            this.length = toIndex - fromIndex;
            this.modCount = root.modCount;
        }

        SeqSlice(SeqSlice<E> parent, int fromIndex, int toIndex) {
            this.backing = parent.backing;
            this.parentView = parent;
            this.startOffset = parent.startOffset + fromIndex;
            this.length = toIndex - fromIndex;
            this.modCount = parent.modCount;
        }

        @Override
        public E set(int index, E element) {
            Objects.checkIndex(index, length);
            verifyBackingMod();
            return backing.set(startOffset + index, element);
        }

        @Override
        public E get(int index) {
            Objects.checkIndex(index, length);
            verifyBackingMod();
            return backing.get(startOffset + index);
        }

        @Override
        public int size() {
            verifyBackingMod();
            return length;
        }

        @Override
        public void add(int index, E element) {
            verifySliceInsert(index);
            verifyBackingMod();
            backing.add(startOffset + index, element);
            propagateSizeDelta(1);
        }

        @Override
        public E remove(int index) {
            Objects.checkIndex(index, length);
            verifyBackingMod();
            E old = backing.remove(startOffset + index);
            propagateSizeDelta(-1);
            return old;
        }

        @Override
        protected void removeRange(int fromIndex, int toIndex) {
            verifyBackingMod();
            backing.removeRange(startOffset + fromIndex, startOffset + toIndex);
            propagateSizeDelta(fromIndex - toIndex);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return addAll(length, c);
        }

        @Override
        public boolean addAll(int index, Collection<? extends E> c) {
            verifySliceInsert(index);
            int incoming = c.size();
            if (incoming == 0) return false;
            verifyBackingMod();
            backing.addAll(startOffset + index, c);
            propagateSizeDelta(incoming);
            return true;
        }

        @Override
        public Iterator<E> iterator() {
            return listIterator();
        }

        @Override
        public ListIterator<E> listIterator(int index) {
            verifyBackingMod();
            verifySliceInsert(index);
            ListIterator<E> inner = backing.listIterator(startOffset + index);
            return new ListIterator<E>() {
                @Override
                public boolean hasNext() {
                    return nextIndex() < length;
                }

                @Override
                public E next() {
                    if (hasNext()) return inner.next();
                    throw new NoSuchElementException();
                }

                @Override
                public boolean hasPrevious() {
                    return previousIndex() >= 0;
                }

                @Override
                public E previous() {
                    if (hasPrevious()) return inner.previous();
                    throw new NoSuchElementException();
                }

                @Override
                public int nextIndex() {
                    return inner.nextIndex() - startOffset;
                }

                @Override
                public int previousIndex() {
                    return inner.previousIndex() - startOffset;
                }

                @Override
                public void remove() {
                    inner.remove();
                    propagateSizeDelta(-1);
                }

                @Override
                public void set(E e) {
                    inner.set(e);
                }

                @Override
                public void add(E e) {
                    inner.add(e);
                    propagateSizeDelta(1);
                }
            };
        }

        @Override
        public List<E> subList(int fromIndex, int toIndex) {
            verifySliceBounds(fromIndex, toIndex, length);
            return new SeqSlice<>(this, fromIndex, toIndex);
        }

        private void verifySliceInsert(int index) {
            if (index < 0 || index > length) {
                throw new IndexOutOfBoundsException(outOfBoundsMsg(index, length));
            }
        }

        private void verifyBackingMod() {
            if (backing.modCount != this.modCount) throw new ConcurrentModificationException();
        }

        private void propagateSizeDelta(int delta) {
            SeqSlice<E> cur = this;
            int latest = backing.modCount;
            while (cur != null) {
                cur.length += delta;
                cur.modCount = latest;
                cur = cur.parentView;
            }
        }
    }

    private static final class RandomSlice<E> extends SeqSlice<E> implements RandomAccess {
        RandomSlice(AbstractList<E> root, int fromIndex, int toIndex) {
            super(root, fromIndex, toIndex);
        }

        RandomSlice(RandomSlice<E> parent, int fromIndex, int toIndex) {
            super(parent, fromIndex, toIndex);
        }

        @Override
        public List<E> subList(int fromIndex, int toIndex) {
            verifySliceBounds(fromIndex, toIndex, size());
            return new RandomSlice<>(this, fromIndex, toIndex);
        }
    }

    /**
     * Late-binding spliterator for any RandomAccess List, used by List.spliterator().
     * Tracks modCount when the list extends AbstractList.
     */
    static final class RandomAccessSpliterator<E> implements Spliterator<E> {
        private final List<E> target;
        private final AbstractList<E> tracked;
        private int cursor;
        private int end;
        private int seenMod;

        @SuppressWarnings("unchecked")
        RandomAccessSpliterator(List<E> list) {
            this.target = list;
            this.tracked = (list instanceof AbstractList<?> al) ? (AbstractList<E>) al : null;
            this.cursor = 0;
            this.end = -1;
            this.seenMod = 0;
        }

        private RandomAccessSpliterator(RandomAccessSpliterator<E> origin, int start, int stop) {
            this.target = origin.target;
            this.tracked = origin.tracked;
            this.cursor = start;
            this.end = stop;
            this.seenMod = origin.seenMod;
        }

        private int bound() {
            int hi = end;
            if (hi < 0) {
                if (tracked != null) seenMod = tracked.modCount;
                hi = end = target.size();
            }
            return hi;
        }

        @Override
        public Spliterator<E> trySplit() {
            int hi = bound();
            int lo = cursor;
            int mid = (lo + hi) >>> 1;
            if (lo >= mid) return null;
            cursor = mid;
            return new RandomAccessSpliterator<>(this, lo, mid);
        }

        @Override
        public boolean tryAdvance(Consumer<? super E> action) {
            Objects.requireNonNull(action);
            int hi = bound();
            int i = cursor;
            if (i < hi) {
                cursor = i + 1;
                E item;
                try {
                    item = target.get(i);
                } catch (IndexOutOfBoundsException e) {
                    throw new ConcurrentModificationException();
                }
                action.accept(item);
                if (tracked != null && tracked.modCount != seenMod) {
                    throw new ConcurrentModificationException();
                }
                return true;
            }
            return false;
        }

        @Override
        public void forEachRemaining(Consumer<? super E> action) {
            Objects.requireNonNull(action);
            int hi = bound();
            int i = cursor;
            cursor = hi;
            try {
                for (; i < hi; i++) {
                    action.accept(target.get(i));
                }
            } catch (IndexOutOfBoundsException e) {
                throw new ConcurrentModificationException();
            }
            if (tracked != null && tracked.modCount != seenMod) {
                throw new ConcurrentModificationException();
            }
        }

        @Override
        public long estimateSize() {
            return bound() - cursor;
        }

        @Override
        public int characteristics() {
            return Spliterator.ORDERED | Spliterator.SIZED | Spliterator.SUBSIZED;
        }
    }
}
