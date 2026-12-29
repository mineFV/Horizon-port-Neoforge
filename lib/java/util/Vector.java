package java.util;

import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/**
 * The model of java.util.Vector: synchronized resizable array list with the Java SE API protected fields
 * (elementData, elementCount, capacityIncrement) and legacy Enumeration/element methods.
 */
public class Vector<E> extends AbstractList<E> implements List<E>, RandomAccess, Cloneable, java.io.Serializable {
    protected Object[] elementData;
    protected int elementCount;
    protected int capacityIncrement;

    public Vector(int initialCapacity, int capacityIncrement) {
        if (initialCapacity < 0) {
            throw new IllegalArgumentException("Illegal Capacity: ".concat(Integer.toString(initialCapacity)));
        }
        this.elementData = new Object[initialCapacity];
        this.capacityIncrement = capacityIncrement;
    }

    public Vector(int initialCapacity) {
        this(initialCapacity, 0);
    }

    public Vector() {
        this(10);
    }

    public Vector(Collection<? extends E> c) {
        Object[] raw = c.toArray();
        this.elementCount = raw.length;
        this.elementData = Arrays.copyOfObjects(raw, raw.length);
    }

    private void expandIfNeeded(int minCapacity) {
        if (minCapacity <= elementData.length) return;
        int curCap = elementData.length;
        int nextCap = (capacityIncrement > 0) ? curCap + capacityIncrement : (curCap == 0 ? 1 : curCap * 2);
        if (nextCap < minCapacity) nextCap = minCapacity;
        elementData = Arrays.copyOf(elementData, nextCap);
    }

    public synchronized void copyInto(Object[] anArray) {
        System.arraycopy(elementData, 0, anArray, 0, elementCount);
    }

    public synchronized void trimToSize() {
        modCount++;
        if (elementCount < elementData.length) {
            elementData = Arrays.copyOf(elementData, elementCount);
        }
    }

    public synchronized void ensureCapacity(int minCapacity) {
        if (minCapacity > 0) {
            modCount++;
            expandIfNeeded(minCapacity);
        }
    }

    public synchronized void setSize(int newSize) {
        modCount++;
        if (newSize > elementCount) {
            expandIfNeeded(newSize);
        } else if (newSize >= 0) {
            for (int i = newSize; i < elementCount; i++) elementData[i] = null;
        } else {
            throw new ArrayIndexOutOfBoundsException("Index ".concat(Integer.toString(newSize))
                    .concat(" out of bounds for length ").concat(Integer.toString(elementCount)));
        }
        elementCount = newSize;
    }

    public synchronized int capacity() {
        return elementData.length;
    }

    @Override
    public synchronized int size() {
        return elementCount;
    }

    @Override
    public synchronized boolean isEmpty() {
        return elementCount == 0;
    }

    public Enumeration<E> elements() {
        return new Enumeration<E>() {
            private int pos = 0;

            @Override
            public boolean hasMoreElements() {
                return pos < elementCount;
            }

            @Override
            @SuppressWarnings("unchecked")
            public E nextElement() {
                synchronized (Vector.this) {
                    if (pos < elementCount) return (E) elementData[pos++];
                }
                throw new NoSuchElementException("Vector Enumeration");
            }
        };
    }

    @Override
    public boolean contains(Object o) {
        return indexOf(o, 0) >= 0;
    }

    @Override
    public int indexOf(Object o) {
        return indexOf(o, 0);
    }

    public synchronized int indexOf(Object o, int index) {
        for (int i = index; i < elementCount; i++) if (Objects.equals(o, elementData[i])) return i;
        return -1;
    }

    @Override
    public synchronized int lastIndexOf(Object o) {
        return lastIndexOf(o, elementCount - 1);
    }

    public synchronized int lastIndexOf(Object o, int index) {
        if (index >= elementCount) throw new IndexOutOfBoundsException(index + " >= " + elementCount);
        for (int i = index; i >= 0; i--) if (Objects.equals(o, elementData[i])) return i;
        return -1;
    }

    @SuppressWarnings("unchecked")
    public synchronized E elementAt(int index) {
        if (index >= elementCount) {
            throw new ArrayIndexOutOfBoundsException(Integer.toString(index).concat(" >= ").concat(Integer.toString(elementCount)));
        }
        return (E) elementData[index];
    }

    @SuppressWarnings("unchecked")
    public synchronized E firstElement() {
        if (elementCount == 0) throw new NoSuchElementException();
        return (E) elementData[0];
    }

    @SuppressWarnings("unchecked")
    public synchronized E lastElement() {
        if (elementCount == 0) throw new NoSuchElementException();
        return (E) elementData[elementCount - 1];
    }

    public synchronized void setElementAt(E obj, int index) {
        if (index >= elementCount) {
            throw new ArrayIndexOutOfBoundsException(Integer.toString(index).concat(" >= ").concat(Integer.toString(elementCount)));
        }
        elementData[index] = obj;
    }

    public synchronized void removeElementAt(int index) {
        if (index >= elementCount) {
            throw new ArrayIndexOutOfBoundsException(Integer.toString(index).concat(" >= ").concat(Integer.toString(elementCount)));
        }
        if (index < 0) {
            throw new ArrayIndexOutOfBoundsException("Array index out of range: ".concat(Integer.toString(index)));
        }
        int tail = elementCount - index - 1;
        if (tail > 0) System.arraycopy(elementData, index + 1, elementData, index, tail);
        modCount++;
        elementData[--elementCount] = null;
    }

    public synchronized void insertElementAt(E obj, int index) {
        if (index > elementCount) {
            throw new ArrayIndexOutOfBoundsException(Integer.toString(index).concat(" > ").concat(Integer.toString(elementCount)));
        }
        modCount++;
        expandIfNeeded(elementCount + 1);
        System.arraycopy(elementData, index, elementData, index + 1, elementCount - index);
        elementData[index] = obj;
        elementCount++;
    }

    public synchronized void addElement(E obj) {
        modCount++;
        expandIfNeeded(elementCount + 1);
        elementData[elementCount++] = obj;
    }

    public synchronized boolean removeElement(Object obj) {
        modCount++;
        int i = indexOf(obj);
        if (i < 0) return false;
        removeElementAt(i);
        return true;
    }

    public synchronized void removeAllElements() {
        for (int i = 0; i < elementCount; i++) elementData[i] = null;
        elementCount = 0;
        modCount++;
    }

    @Override
    @SuppressWarnings("unchecked")
    public synchronized Object clone() {
        try {
            Vector<E> copy = (Vector<E>) super.clone();
            copy.elementData = Arrays.copyOf(elementData, elementCount);
            copy.modCount = 0;
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new InternalError(e);
        }
    }

    @Override
    public synchronized Object[] toArray() {
        return Arrays.copyOfObjects(elementData, elementCount);
    }

    @Override
    @SuppressWarnings("unchecked")
    public synchronized <T> T[] toArray(T[] a) {
        T[] out = a.length >= elementCount ? a : (T[]) Arrays.newArrayLike(a, elementCount);
        System.arraycopy(elementData, 0, out, 0, elementCount);
        if (out.length > elementCount) out[elementCount] = null;
        return out;
    }

    @Override
    @SuppressWarnings("unchecked")
    public synchronized E get(int index) {
        if (index >= elementCount) throw new ArrayIndexOutOfBoundsException(index);
        return (E) elementData[index];
    }

    @Override
    @SuppressWarnings("unchecked")
    public synchronized E set(int index, E element) {
        if (index >= elementCount) throw new ArrayIndexOutOfBoundsException(index);
        E old = (E) elementData[index];
        elementData[index] = element;
        return old;
    }

    @Override
    public synchronized boolean add(E e) {
        modCount++;
        expandIfNeeded(elementCount + 1);
        elementData[elementCount++] = e;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        return removeElement(o);
    }

    @Override
    public void add(int index, E element) {
        insertElementAt(element, index);
    }

    @Override
    @SuppressWarnings("unchecked")
    public synchronized E remove(int index) {
        if (index >= elementCount) throw new ArrayIndexOutOfBoundsException(index);
        E old = (E) elementData[index];
        removeElementAt(index);
        return old;
    }

    @Override
    public void clear() {
        removeAllElements();
    }

    @Override
    public synchronized boolean containsAll(Collection<?> c) {
        return super.containsAll(c);
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        Object[] incoming = c.toArray();
        synchronized (this) {
            modCount++;
            if (incoming.length == 0) return false;
            expandIfNeeded(elementCount + incoming.length);
            System.arraycopy(incoming, 0, elementData, elementCount, incoming.length);
            elementCount += incoming.length;
            return true;
        }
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
    @SuppressWarnings("unchecked")
    public synchronized boolean removeIf(Predicate<? super E> filter) {
        Objects.requireNonNull(filter);
        int expected = modCount;
        int n = elementCount;
        boolean[] drop = new boolean[n];
        boolean any = false;
        for (int i = 0; i < n && modCount == expected; i++) {
            if (filter.test((E) elementData[i])) {
                drop[i] = true;
                any = true;
            }
        }
        if (modCount != expected) throw new ConcurrentModificationException();
        if (!any) return false;
        modCount++;
        int w = 0;
        for (int i = 0; i < n; i++) {
            if (!drop[i]) elementData[w++] = elementData[i];
        }
        for (int i = w; i < n; i++) elementData[i] = null;
        elementCount = w;
        return true;
    }

    @Override
    public synchronized boolean addAll(int index, Collection<? extends E> c) {
        if (index < 0 || index > elementCount) {
            throw new ArrayIndexOutOfBoundsException(index);
        }
        Object[] incoming = c.toArray();
        modCount++;
        if (incoming.length == 0) return false;
        expandIfNeeded(elementCount + incoming.length);
        int moved = elementCount - index;
        if (moved > 0) System.arraycopy(elementData, index, elementData, index + incoming.length, moved);
        System.arraycopy(incoming, 0, elementData, index, incoming.length);
        elementCount += incoming.length;
        return true;
    }

    @Override
    public synchronized boolean equals(Object o) {
        return super.equals(o);
    }

    @Override
    public synchronized int hashCode() {
        return super.hashCode();
    }

    @Override
    public synchronized String toString() {
        return super.toString();
    }

    @Override
    public synchronized List<E> subList(int fromIndex, int toIndex) {
        return Collections.synchronizedList(super.subList(fromIndex, toIndex));
    }

    @Override
    protected synchronized void removeRange(int fromIndex, int toIndex) {
        modCount++;
        int tail = elementCount - toIndex;
        System.arraycopy(elementData, toIndex, elementData, fromIndex, tail);
        int newSize = elementCount - (toIndex - fromIndex);
        for (int i = newSize; i < elementCount; i++) elementData[i] = null;
        elementCount = newSize;
    }

    @Override
    public synchronized ListIterator<E> listIterator(int index) {
        if (index < 0 || index > elementCount) {
            throw new IndexOutOfBoundsException("Index: ".concat(Integer.toString(index)));
        }
        return new VecCursor(index);
    }

    @Override
    public synchronized ListIterator<E> listIterator() {
        return new VecCursor(0);
    }

    @Override
    public synchronized Iterator<E> iterator() {
        return new VecCursor(0);
    }

    private final class VecCursor implements ListIterator<E> {
        private int pos;
        private int visited = -1;
        private int seenMod = modCount;

        VecCursor(int start) { this.pos = start; }

        private void verifyMod() {
            if (modCount != seenMod) throw new ConcurrentModificationException();
        }

        @Override public boolean hasNext() { return pos != elementCount; }
        @Override public boolean hasPrevious() { return pos != 0; }
        @Override public int nextIndex() { return pos; }
        @Override public int previousIndex() { return pos - 1; }

        @Override
        @SuppressWarnings("unchecked")
        public E next() {
            synchronized (Vector.this) {
                verifyMod();
                if (pos >= elementCount) throw new NoSuchElementException();
                visited = pos;
                return (E) elementData[pos++];
            }
        }

        @Override
        @SuppressWarnings("unchecked")
        public E previous() {
            synchronized (Vector.this) {
                verifyMod();
                int prev = pos - 1;
                if (prev < 0) throw new NoSuchElementException();
                pos = visited = prev;
                return (E) elementData[prev];
            }
        }

        @Override
        public void remove() {
            if (visited < 0) throw new IllegalStateException();
            synchronized (Vector.this) {
                verifyMod();
                Vector.this.remove(visited);
                if (visited < pos) pos--;
                visited = -1;
                seenMod = modCount;
            }
        }

        @Override
        public void set(E e) {
            if (visited < 0) throw new IllegalStateException();
            synchronized (Vector.this) {
                verifyMod();
                Vector.this.set(visited, e);
            }
        }

        @Override
        public void add(E e) {
            synchronized (Vector.this) {
                verifyMod();
                Vector.this.add(pos++, e);
                visited = -1;
                seenMod = modCount;
            }
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public synchronized void forEach(Consumer<? super E> action) {
        Objects.requireNonNull(action);
        int expected = modCount;
        int n = elementCount;
        for (int i = 0; i < n && modCount == expected; i++) {
            action.accept((E) elementData[i]);
        }
        if (modCount != expected) throw new ConcurrentModificationException();
    }

    @Override
    @SuppressWarnings("unchecked")
    public synchronized void replaceAll(UnaryOperator<E> operator) {
        Objects.requireNonNull(operator);
        int expected = modCount;
        int n = elementCount;
        for (int i = 0; i < n && modCount == expected; i++) {
            elementData[i] = operator.apply((E) elementData[i]);
        }
        if (modCount != expected) throw new ConcurrentModificationException();
        modCount++;
    }

    @Override
    @SuppressWarnings("unchecked")
    public synchronized void sort(Comparator<? super E> c) {
        int expected = modCount;
        Arrays.sort((E[]) elementData, 0, elementCount, c);
        if (modCount != expected) throw new ConcurrentModificationException();
        modCount++;
    }

    @Override
    public Spliterator<E> spliterator() {
        return new AbstractList.RandomAccessSpliterator<>(this);
    }
}
