package java.util;

import java.util.function.Consumer;

/**
 * The model of java.util.LinkedList. Its elements are kept round a ring, in an array, not in a chain of nodes: what goes in or comes out moves those of the nearer end alone, one is reached by its number at once, and nothing in it
 * refers to itself, which counted references would never let go of. What a program sees is the JDK's: the order, the exceptions, the iterators that fail fast.
 */
public class LinkedList<E> extends AbstractSequentialList<E> implements List<E>, Deque<E>, Cloneable, java.io.Serializable {
    private static final Object[] NONE = new Object[0];

    /** The first element is at `first`, the others follow, from the array's end on to its start. */
    private transient Object[] ring = NONE;
    private transient int first;
    private transient int count;

    public LinkedList() {}

    public LinkedList(Collection<? extends E> c) {
        addAll(c);
    }

    /** Where the element of a number is, or would be. */
    private int at(int index) {
        int place = first + index;
        return place < ring.length ? place : place - ring.length;
    }

    @SuppressWarnings("unchecked")
    private E held(int index) {
        return (E) ring[at(index)];
    }

    /** An array for that many at least, begun at its start. */
    private void widen(int least) {
        Object[] wider = new Object[Math.max(least, Math.max(8, ring.length * 2))];
        for (int i = 0; i < count; i++) wider[i] = ring[at(i)];
        ring = wider;
        first = 0;
    }

    /** One more, before the element of that number: those of the nearer end move by one. */
    private void put(int index, E element) {
        if (count == ring.length) widen(count + 1);
        if (index < count - index) {
            first = first == 0 ? ring.length - 1 : first - 1;
            for (int i = 0; i < index; i++) ring[at(i)] = ring[at(i + 1)];
        } else {
            for (int i = count; i > index; i--) ring[at(i)] = ring[at(i - 1)];
        }
        ring[at(index)] = element;
        count++;
        modCount++;
    }

    /** That one out, those of the nearer end moved into its place. */
    private E take(int index) {
        E gone = held(index);
        if (index < count - 1 - index) {
            for (int i = index; i > 0; i--) ring[at(i)] = ring[at(i - 1)];
            ring[first] = null;
            first = at(1);
        } else {
            for (int i = index; i < count - 1; i++) ring[at(i)] = ring[at(i + 1)];
            ring[at(count - 1)] = null;
        }
        count--;
        modCount++;
        return gone;
    }

    private void within(int index, int end) {
        if (index < 0 || index >= end) throw new IndexOutOfBoundsException(outOfBoundsMsg(index, count));
    }

    private void some() {
        if (count == 0) throw new NoSuchElementException();
    }

    @Override
    public int size() {
        return count;
    }

    @Override
    public E getFirst() {
        some();
        return held(0);
    }

    @Override
    public E getLast() {
        some();
        return held(count - 1);
    }

    @Override
    public E removeFirst() {
        some();
        return take(0);
    }

    @Override
    public E removeLast() {
        some();
        return take(count - 1);
    }

    @Override
    public void addFirst(E e) {
        put(0, e);
    }

    @Override
    public void addLast(E e) {
        put(count, e);
    }

    @Override
    public boolean add(E e) {
        put(count, e);
        return true;
    }

    @Override
    public void add(int index, E element) {
        within(index, count + 1);
        put(index, element);
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        return addAll(count, c);
    }

    @Override
    public boolean addAll(int index, Collection<? extends E> c) {
        within(index, count + 1);
        Object[] others = c.toArray();
        int more = others.length;
        if (more == 0) return false;
        if (count + more > ring.length) widen(count + more);
        for (int i = count - 1; i >= index; i--) ring[at(i + more)] = ring[at(i)];
        for (int i = 0; i < more; i++) ring[at(index + i)] = others[i];
        count += more;
        modCount++;
        return true;
    }

    @Override
    public void clear() {
        ring = NONE;
        first = 0;
        count = 0;
        modCount++;
    }

    @Override
    public E get(int index) {
        within(index, count);
        return held(index);
    }

    @Override
    public E set(int index, E element) {
        within(index, count);
        E old = held(index);
        ring[at(index)] = element;
        return old;
    }

    @Override
    public E remove(int index) {
        within(index, count);
        return take(index);
    }

    @Override
    public int indexOf(Object o) {
        for (int i = 0; i < count; i++) if (Objects.equals(o, held(i))) return i;
        return -1;
    }

    @Override
    public int lastIndexOf(Object o) {
        for (int i = count - 1; i >= 0; i--) if (Objects.equals(o, held(i))) return i;
        return -1;
    }

    @Override
    public boolean contains(Object o) {
        return indexOf(o) >= 0;
    }

    @Override
    public boolean remove(Object o) {
        return without(indexOf(o));
    }

    @Override
    public boolean removeFirstOccurrence(Object o) {
        return without(indexOf(o));
    }

    @Override
    public boolean removeLastOccurrence(Object o) {
        return without(lastIndexOf(o));
    }

    private boolean without(int index) {
        if (index >= 0) take(index);
        return index >= 0;
    }

    @Override
    public E peek() {
        return peekFirst();
    }

    @Override
    public E element() {
        return getFirst();
    }

    @Override
    public E poll() {
        return pollFirst();
    }

    @Override
    public E remove() {
        return removeFirst();
    }

    @Override
    public boolean offer(E e) {
        return add(e);
    }

    @Override
    public boolean offerFirst(E e) {
        addFirst(e);
        return true;
    }

    @Override
    public boolean offerLast(E e) {
        addLast(e);
        return true;
    }

    @Override
    public E peekFirst() {
        return count == 0 ? null : held(0);
    }

    @Override
    public E peekLast() {
        return count == 0 ? null : held(count - 1);
    }

    @Override
    public E pollFirst() {
        return count == 0 ? null : take(0);
    }

    @Override
    public E pollLast() {
        return count == 0 ? null : take(count - 1);
    }

    @Override
    public void push(E e) {
        addFirst(e);
    }

    @Override
    public E pop() {
        return removeFirst();
    }

    @Override
    public ListIterator<E> listIterator(int index) {
        within(index, count + 1);
        return new Walk(index);
    }

    /** Between two elements: the one after is of number `next`; `last` is the one it gave, -1 when that one can't be changed any more. */
    private final class Walk implements ListIterator<E> {
        private int next;
        private int last = -1;
        private int seen = modCount;

        Walk(int start) {
            next = start;
        }

        private void same() {
            if (modCount != seen) throw new ConcurrentModificationException();
        }

        @Override
        public boolean hasNext() {
            return next < count;
        }

        @Override
        public boolean hasPrevious() {
            return next > 0;
        }

        @Override
        public E next() {
            same();
            if (next >= count) throw new NoSuchElementException();
            last = next++;
            return held(last);
        }

        @Override
        public E previous() {
            same();
            if (next <= 0) throw new NoSuchElementException();
            last = --next;
            return held(last);
        }

        @Override
        public int nextIndex() {
            return next;
        }

        @Override
        public int previousIndex() {
            return next - 1;
        }

        @Override
        public void remove() {
            same();
            if (last < 0) throw new IllegalStateException();
            take(last);
            next = last;
            last = -1;
            seen = modCount;
        }

        @Override
        public void set(E e) {
            if (last < 0) throw new IllegalStateException();
            same();
            ring[at(last)] = e;
        }

        @Override
        public void add(E e) {
            same();
            put(next++, e);
            last = -1;
            seen = modCount;
        }

        @Override
        public void forEachRemaining(Consumer<? super E> action) {
            Objects.requireNonNull(action);
            while (modCount == seen && next < count) {
                action.accept(held(next));
                last = next++;
            }
            same();
        }
    }

    @Override
    public Iterator<E> descendingIterator() {
        ListIterator<E> back = listIterator(count);
        return new Iterator<E>() {
            @Override
            public boolean hasNext() {
                return back.hasPrevious();
            }

            @Override
            public E next() {
                return back.previous();
            }

            @Override
            public void remove() {
                back.remove();
            }
        };
    }

    @Override
    @SuppressWarnings("unchecked")
    public Object clone() {
        LinkedList<E> copy;
        try {
            copy = (LinkedList<E>) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new InternalError(e);
        }
        copy.ring = toArray();
        copy.first = 0;
        copy.modCount = 0;
        return copy;
    }

    @Override
    public Object[] toArray() {
        Object[] out = new Object[count];
        for (int i = 0; i < count; i++) out[i] = held(i);
        return out;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        T[] out = a.length >= count ? a : (T[]) Arrays.newArrayLike(a, count);
        for (int i = 0; i < count; i++) out[i] = (T) held(i);
        if (out.length > count) out[count] = null;
        return out;
    }

    @Override
    public Spliterator<E> spliterator() {
        return new Ahead();
    }

    /** What is left of it, as it was when first asked; it isn't split. */
    private final class Ahead implements Spliterator<E> {
        private int next;
        private int end = -1;
        private int seen;

        private int left() {
            if (end < 0) {
                end = count;
                seen = modCount;
            }
            return end - next;
        }

        private void same() {
            if (modCount != seen) throw new ConcurrentModificationException();
        }

        @Override
        public Spliterator<E> trySplit() {
            return null;
        }

        @Override
        public boolean tryAdvance(Consumer<? super E> action) {
            Objects.requireNonNull(action);
            if (left() == 0) return false;
            E given = next < count ? held(next) : null;
            next++;
            action.accept(given);
            same();
            return true;
        }

        @Override
        public void forEachRemaining(Consumer<? super E> action) {
            Objects.requireNonNull(action);
            left();
            while (next < end) {
                E given = next < count ? held(next) : null;
                next++;
                action.accept(given);
            }
            same();
        }

        @Override
        public long estimateSize() {
            return left();
        }

        @Override
        public int characteristics() {
            return Spliterator.ORDERED | Spliterator.SIZED | Spliterator.SUBSIZED;
        }
    }

    @Override
    public LinkedList<E> reversed() {
        return new ReversedLinkedView<>(this);
    }

    /**
     * Covariant LinkedList<E> view exposing a LinkedList in reverse order, writing through to the backing list.
     */
    private static final class ReversedLinkedView<E> extends LinkedList<E> {
        private final LinkedList<E> backing;

        ReversedLinkedView(LinkedList<E> backing) {
            this.backing = backing;
        }

        private int flipIndex(int index) {
            int sz = backing.size();
            if (index < 0 || index >= sz) {
                throw new IndexOutOfBoundsException(outOfBoundsMsg(index, sz));
            }
            return sz - 1 - index;
        }

        private int flipInsert(int index) {
            int sz = backing.size();
            if (index < 0 || index > sz) {
                throw new IndexOutOfBoundsException(outOfBoundsMsg(index, sz));
            }
            return sz - index;
        }

        @Override public int size() { return backing.size(); }
        @Override public boolean isEmpty() { return backing.isEmpty(); }
        @Override public boolean contains(Object o) { return backing.contains(o); }
        @Override public E getFirst() { return backing.getLast(); }
        @Override public E getLast() { return backing.getFirst(); }
        @Override public E removeFirst() { return backing.removeLast(); }
        @Override public E removeLast() { return backing.removeFirst(); }
        @Override public void addFirst(E e) { backing.addLast(e); }
        @Override public void addLast(E e) { backing.addFirst(e); }
        @Override public boolean add(E e) { backing.addFirst(e); return true; }
        @Override public boolean remove(Object o) { return backing.removeLastOccurrence(o); }
        @Override public void clear() { backing.clear(); }
        @Override public E get(int index) { return backing.get(flipIndex(index)); }
        @Override public E set(int index, E element) { return backing.set(flipIndex(index), element); }
        @Override public void add(int index, E element) { backing.add(flipInsert(index), element); }
        @Override public E remove(int index) { return backing.remove(flipIndex(index)); }
        @Override public E peek() { return backing.peekLast(); }
        @Override public E element() { return backing.getLast(); }
        @Override public E poll() { return backing.pollLast(); }
        @Override public E remove() { return backing.removeLast(); }
        @Override public boolean offer(E e) { return backing.offerFirst(e); }
        @Override public boolean offerFirst(E e) { return backing.offerLast(e); }
        @Override public boolean offerLast(E e) { return backing.offerFirst(e); }
        @Override public E peekFirst() { return backing.peekLast(); }
        @Override public E peekLast() { return backing.peekFirst(); }
        @Override public E pollFirst() { return backing.pollLast(); }
        @Override public E pollLast() { return backing.pollFirst(); }
        @Override public void push(E e) { backing.addLast(e); }
        @Override public E pop() { return backing.removeLast(); }
        @Override public boolean removeFirstOccurrence(Object o) { return backing.removeLastOccurrence(o); }
        @Override public boolean removeLastOccurrence(Object o) { return backing.removeFirstOccurrence(o); }
        @Override public Iterator<E> descendingIterator() { return backing.iterator(); }
        @Override public LinkedList<E> reversed() { return backing; }

        @Override
        public int indexOf(Object o) {
            int last = backing.lastIndexOf(o);
            return last < 0 ? -1 : backing.size() - 1 - last;
        }

        @Override
        public int lastIndexOf(Object o) {
            int first = backing.indexOf(o);
            return first < 0 ? -1 : backing.size() - 1 - first;
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return addAll(backing.size(), c);
        }

        @Override
        public boolean addAll(int index, Collection<? extends E> c) {
            int pos = flipInsert(index);
            Object[] items = c.toArray();
            if (items.length == 0) return false;
            ArrayList<E> rev = new ArrayList<>(items.length);
            for (int i = items.length - 1; i >= 0; i--) {
                @SuppressWarnings("unchecked")
                E elem = (E) items[i];
                rev.add(elem);
            }
            return backing.addAll(pos, rev);
        }

        @Override
        public ListIterator<E> listIterator(int index) {
            int mapped = flipInsert(index);
            ListIterator<E> inner = backing.listIterator(mapped);
            return new ListIterator<E>() {
                @Override public boolean hasNext() { return inner.hasPrevious(); }
                @Override public E next() { return inner.previous(); }
                @Override public boolean hasPrevious() { return inner.hasNext(); }
                @Override public E previous() { return inner.next(); }
                @Override public int nextIndex() { return backing.size() - inner.nextIndex(); }
                @Override public int previousIndex() { return backing.size() - inner.nextIndex() - 1; }
                @Override public void remove() { inner.remove(); }
                @Override public void set(E e) { inner.set(e); }
                @Override public void add(E e) { inner.add(e); inner.previous(); }
            };
        }

        @Override
        public Object[] toArray() {
            Object[] arr = backing.toArray();
            for (int l = 0, r = arr.length - 1; l < r; l++, r--) {
                Object tmp = arr[l];
                arr[l] = arr[r];
                arr[r] = tmp;
            }
            return arr;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T[] toArray(T[] a) {
            int sz = backing.size();
            T[] out = a.length >= sz ? a : (T[]) Arrays.newArrayLike(a, sz);
            int i = 0;
            for (Iterator<E> it = backing.descendingIterator(); it.hasNext(); ) {
                out[i++] = (T) it.next();
            }
            if (out.length > sz) out[sz] = null;
            return out;
        }

        @Override
        public Object clone() {
            LinkedList<E> copy = new LinkedList<>();
            for (Iterator<E> it = backing.descendingIterator(); it.hasNext(); ) {
                copy.add(it.next());
            }
            return copy;
        }

        @Override
        public Spliterator<E> spliterator() {
            return Spliterators.spliterator(this, Spliterator.ORDERED);
        }
    }
}
