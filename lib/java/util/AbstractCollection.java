package java.util;

/**
 * The model of java.util.AbstractCollection: skeletal Collection built on iterator() and size().
 */
public abstract class AbstractCollection<E> implements Collection<E> {
    protected AbstractCollection() {}

    @Override
    public abstract Iterator<E> iterator();

    @Override
    public abstract int size();

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public boolean contains(Object o) {
        Iterator<E> cursor = iterator();
        if (o == null) {
            while (cursor.hasNext()) {
                if (cursor.next() == null) return true;
            }
        } else {
            while (cursor.hasNext()) {
                if (o.equals(cursor.next())) return true;
            }
        }
        return false;
    }

    @Override
    public Object[] toArray() {
        int estimate = size();
        Object[] buf = new Object[estimate];
        Iterator<E> cursor = iterator();
        int count = 0;
        while (cursor.hasNext()) {
            if (count == buf.length) {
                buf = expandBuffer(buf, count);
            }
            buf[count++] = cursor.next();
        }
        return count == buf.length ? buf : Arrays.copyOf(buf, count);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        int estimate = size();
        T[] buf = a.length >= estimate ? a : (T[]) Arrays.newArrayLike(a, estimate);
        Iterator<E> cursor = iterator();
        int count = 0;
        while (cursor.hasNext()) {
            if (count == buf.length) {
                buf = (T[]) expandBuffer(buf, count);
            }
            buf[count++] = (T) cursor.next();
        }
        if (buf == a) {
            if (count < a.length) a[count] = null;
            return a;
        }
        return count == buf.length ? buf : Arrays.copyOf(buf, count);
    }

    /** Grows a destination array when an iterator yields more elements than size() initially reported. */
    private static Object[] expandBuffer(Object[] current, int used) {
        if (used == Integer.MAX_VALUE) throw new OutOfMemoryError("Required array size too large");
        int grown = used + (used >>> 1) + 1;
        if (grown <= used) grown = Integer.MAX_VALUE;
        return Arrays.copyOf(current, grown);
    }

    @Override
    public boolean add(E e) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(Object o) {
        Iterator<E> cursor = iterator();
        if (o == null) {
            while (cursor.hasNext()) {
                if (cursor.next() == null) {
                    cursor.remove();
                    return true;
                }
            }
        } else {
            while (cursor.hasNext()) {
                if (o.equals(cursor.next())) {
                    cursor.remove();
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object item : c) {
            if (!contains(item)) return false;
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E item : c) {
            if (add(item)) changed = true;
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        Objects.requireNonNull(c);
        boolean changed = false;
        Iterator<E> cursor = iterator();
        while (cursor.hasNext()) {
            if (c.contains(cursor.next())) {
                cursor.remove();
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        Objects.requireNonNull(c);
        boolean changed = false;
        Iterator<E> cursor = iterator();
        while (cursor.hasNext()) {
            if (!c.contains(cursor.next())) {
                cursor.remove();
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public void clear() {
        Iterator<E> cursor = iterator();
        while (cursor.hasNext()) {
            cursor.next();
            cursor.remove();
        }
    }

    @Override
    public String toString() {
        StringBuilder all = new StringBuilder("[");
        String apart = "";
        for (E element : this) {
            all.append(apart).append(element == this ? "(this Collection)" : element);
            apart = ", ";
        }
        return all.append(']').toString();
    }
}
