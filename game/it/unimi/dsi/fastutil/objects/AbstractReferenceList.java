package it.unimi.dsi.fastutil.objects;

import java.util.Iterator;
import java.util.List;

/**
 * The stand-in for fastutil's AbstractReferenceList: AbstractObjectList's (see there), its elements told apart by identity: its equality, its hash and what is looked for (read in fastutil, Apache 2.0;
 * observed, FastutilMoreProbe).
 */
public abstract class AbstractReferenceList<K> extends AbstractReferenceCollection<K> implements ReferenceList<K>, it.unimi.dsi.fastutil.Stack<K> {
    protected AbstractReferenceList() {}

    protected void ensureIndex(int index) {
        if (index < 0) throw new IndexOutOfBoundsException("Index (" + index + ") is negative");
        if (index > size()) throw new IndexOutOfBoundsException("Index (" + index + ") is greater than list size (" + size() + ")");
    }

    protected void ensureRestrictedIndex(int index) {
        if (index < 0) throw new IndexOutOfBoundsException("Index (" + index + ") is negative");
        if (index >= size()) throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + size() + ")");
    }

    @Override
    public void add(int index, K k) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean add(K k) {
        add(size(), k);
        return true;
    }

    @Override
    public K remove(int i) {
        throw new UnsupportedOperationException();
    }

    @Override
    public K set(int index, K k) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(int index, java.util.Collection<? extends K> c) {
        ensureIndex(index);
        Iterator<? extends K> i = c.iterator();
        boolean changed = i.hasNext();
        while (i.hasNext()) add(index++, i.next());
        return changed;
    }

    @Override
    public boolean addAll(java.util.Collection<? extends K> c) {
        return addAll(size(), c);
    }

    @Override
    public ObjectListIterator<K> iterator() {
        return listIterator();
    }

    @Override
    public ObjectListIterator<K> listIterator() {
        return listIterator(0);
    }

    @Override
    public ObjectListIterator<K> listIterator(int index) {
        ensureIndex(index);
        return new HorizonListIterator<>(this, index);
    }

    @Override
    public boolean contains(Object k) {
        return indexOf(k) >= 0;
    }

    @Override
    public int indexOf(Object k) {
        for (int i = 0; i < size(); i++) if (k == get(i)) return i;
        return -1;
    }

    @Override
    public int lastIndexOf(Object k) {
        for (int i = size(); i-- != 0;) if (k == get(i)) return i;
        return -1;
    }

    @Override
    public void size(int size) {
        int i = size();
        if (size > i) while (i++ < size) add(null);
        else while (i-- != size) remove(i);
    }

    @Override
    public ReferenceList<K> subList(int from, int to) {
        ensureIndex(from);
        ensureIndex(to);
        if (from > to) throw new IndexOutOfBoundsException("Start index (" + from + ") is greater than end index (" + to + ")");
        return new HorizonReferencePart<>(this, from, to);
    }

    @Override
    public void clear() {
        for (int i = size(); i-- != 0;) remove(i);
    }

    @Override
    public Object[] toArray() {
        Object[] a = new Object[size()];
        for (int i = 0; i < a.length; i++) a[i] = get(i);
        return a;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        int size = size();
        if (a.length < size) a = java.util.Arrays.copyOf(a, size);
        for (int i = 0; i < size; i++) a[i] = (T) get(i);
        if (a.length > size) a[size] = null;
        return a;
    }

    @Override
    public void forEach(java.util.function.Consumer<? super K> action) {
        for (int i = 0, max = size(); i < max; ++i) action.accept(get(i));
    }

    @Override
    public int hashCode() {
        int h = 1;
        for (int i = 0, n = size(); i < n; i++) {
            K k = get(i);
            h = 31 * h + (k == null ? 0 : System.identityHashCode(k));
        }
        return h;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof List<?> l)) return false;
        int s = size();
        if (s != l.size()) return false;
        Iterator<?> i = l.iterator();
        for (int k = 0; k < s; k++) if (get(k) != i.next()) return false;
        return true;
    }

    @Override
    public void push(K o) {
        add(o);
    }

    @Override
    public K pop() {
        if (isEmpty()) throw new java.util.NoSuchElementException();
        return remove(size() - 1);
    }

    @Override
    public K top() {
        if (isEmpty()) throw new java.util.NoSuchElementException();
        return get(size() - 1);
    }

    @Override
    public K peek(int i) {
        return get(size() - 1 - i);
    }

    @Override
    public String toString() {
        StringBuilder s = new StringBuilder("[");
        for (int i = 0, n = size(); i < n; i++) {
            if (i > 0) s.append(", ");
            K k = get(i);
            s.append(this == k ? "(this list)" : String.valueOf(k));
        }
        return s.append(']').toString();
    }
}
