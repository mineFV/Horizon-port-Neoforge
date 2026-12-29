package java.util;

/**
 * The model of java.util.AbstractSet: skeletal Set implementing order-independent equals, hashCode, and
 * size-guided removeAll.
 */
public abstract class AbstractSet<E> extends AbstractCollection<E> implements Set<E> {
    protected AbstractSet() {}

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof Set<?> other)) return false;
        if (other.size() != size()) return false;
        try {
            return containsAll(other);
        } catch (ClassCastException | NullPointerException unused) {
            return false;
        }
    }

    @Override
    public int hashCode() {
        int total = 0;
        for (E item : this) {
            if (item != null) total += item.hashCode();
        }
        return total;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        Objects.requireNonNull(c);
        boolean changed = false;
        if (size() > c.size()) {
            for (Object item : c) {
                if (remove(item)) changed = true;
            }
        } else {
            Iterator<E> cursor = iterator();
            while (cursor.hasNext()) {
                if (c.contains(cursor.next())) {
                    cursor.remove();
                    changed = true;
                }
            }
        }
        return changed;
    }
}
