package it.unimi.dsi.fastutil.objects;

/**
 * The stand-in for fastutil's ReferenceArrayList: ObjectArrayList's (see there), its elements told apart by identity; what it takes out for another collection (removeAll) is what that one
 * says it contains (observed against fastutil, FastutilMoreProbe).
 */
public class ReferenceArrayList<K> extends AbstractReferenceList<K> implements java.util.RandomAccess, Cloneable, java.io.Serializable {
    public static final int DEFAULT_INITIAL_CAPACITY = 10;
    private final java.util.ArrayList<K> held;

    public ReferenceArrayList(int capacity) {
        if (capacity < 0) throw new IllegalArgumentException("Initial capacity (" + capacity + ") is negative");
        held = new java.util.ArrayList<>(capacity);
    }

    public ReferenceArrayList() {
        held = new java.util.ArrayList<>();
    }

    public ReferenceArrayList(java.util.Collection<? extends K> c) {
        held = new java.util.ArrayList<>(c);
    }

    public ReferenceArrayList(ReferenceCollection<? extends K> c) {
        held = new java.util.ArrayList<>(c);
    }

    public ReferenceArrayList(ReferenceList<? extends K> l) {
        held = new java.util.ArrayList<>(l);
    }

    @Override
    public void add(int index, K k) {
        ensureIndex(index);
        held.add(index, k);
    }

    @Override
    public boolean add(K k) {
        return held.add(k);
    }

    @Override
    public K get(int index) {
        if (index >= size()) throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + size() + ")");
        return held.get(index);
    }

    @Override
    public int indexOf(Object k) {
        return super.indexOf(k);
    }

    @Override
    public int lastIndexOf(Object k) {
        return super.lastIndexOf(k);
    }

    @Override
    public K remove(int index) {
        if (index >= size()) throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + size() + ")");
        return held.remove(index);
    }

    @Override
    public boolean remove(Object k) {
        int index = indexOf(k);
        if (index == -1) return false;
        held.remove(index);
        return true;
    }

    @Override
    public K set(int index, K k) {
        if (index >= size()) throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + size() + ")");
        return held.set(index, k);
    }

    @Override
    public void clear() {
        held.clear();
    }

    @Override
    public int size() {
        return held.size();
    }

    @Override
    public void size(int size) {
        super.size(size);
    }

    @Override
    public Object[] toArray() {
        return held.toArray();
    }

    @Override
    public <T> T[] toArray(T[] a) {
        return held.toArray(a);
    }

    @Override
    public ReferenceList<K> subList(int from, int to) {
        return super.subList(from, to);
    }

    public void sort(java.util.Comparator<? super K> comparator) {
        held.sort(comparator);
    }

    @Override
    public void forEach(java.util.function.Consumer<? super K> action) {
        held.forEach(action);
    }

    @Override
    public boolean addAll(int index, java.util.Collection<? extends K> c) {
        ensureIndex(index);
        return held.addAll(index, c);
    }

    @Override
    public boolean removeAll(java.util.Collection<?> c) {
        return held.removeAll(c);
    }

    @Override
    public ObjectListIterator<K> listIterator(int index) {
        return super.listIterator(index);
    }

    @Override
    public boolean equals(Object o) {
        return super.equals(o);
    }

    @Override
    public ReferenceArrayList<K> clone() {
        return new ReferenceArrayList<>(this);
    }

    @Override
    public boolean isEmpty() {
        return held.isEmpty();
    }
}
