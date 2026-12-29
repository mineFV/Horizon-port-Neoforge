package java.util;

/**
 * The model of java.util.AbstractSequentialList: skeletal List whose indexed operations delegate to
 * listIterator(int) as specified by the Java SE API.
 */
public abstract class AbstractSequentialList<E> extends AbstractList<E> {
    protected AbstractSequentialList() {}

    @Override
    public E get(int index) {
        try {
            return listIterator(index).next();
        } catch (NoSuchElementException e) {
            throw new IndexOutOfBoundsException("Index: ".concat(Integer.toString(index)));
        }
    }

    @Override
    public E set(int index, E element) {
        try {
            ListIterator<E> cursor = listIterator(index);
            E previous = cursor.next();
            cursor.set(element);
            return previous;
        } catch (NoSuchElementException e) {
            throw new IndexOutOfBoundsException("Index: ".concat(Integer.toString(index)));
        }
    }

    @Override
    public void add(int index, E element) {
        try {
            listIterator(index).add(element);
        } catch (NoSuchElementException e) {
            throw new IndexOutOfBoundsException("Index: ".concat(Integer.toString(index)));
        }
    }

    @Override
    public E remove(int index) {
        try {
            ListIterator<E> cursor = listIterator(index);
            E removed = cursor.next();
            cursor.remove();
            return removed;
        } catch (NoSuchElementException e) {
            throw new IndexOutOfBoundsException("Index: ".concat(Integer.toString(index)));
        }
    }

    @Override
    public boolean addAll(int index, Collection<? extends E> c) {
        try {
            boolean changed = false;
            ListIterator<E> cursor = listIterator(index);
            for (E item : c) {
                cursor.add(item);
                changed = true;
            }
            return changed;
        } catch (NoSuchElementException e) {
            throw new IndexOutOfBoundsException("Index: ".concat(Integer.toString(index)));
        }
    }

    @Override
    public Iterator<E> iterator() {
        return listIterator();
    }

    @Override
    public abstract ListIterator<E> listIterator(int index);
}
