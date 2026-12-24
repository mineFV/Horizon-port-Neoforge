package it.unimi.dsi.fastutil.objects;

/**
 * The stand-in for fastutil's ObjectArrayList: a list in a growing array (observed against fastutil, FastutilMoreProbe). What it holds is in a list of
 * Java's: how far its array has grown isn't shown.
 */
public class ObjectArrayList<K> extends AbstractObjectList<K> implements java.util.RandomAccess, Cloneable, java.io.Serializable {
    public static final int DEFAULT_INITIAL_CAPACITY = 10;
    private final java.util.ArrayList<K> held;

    public ObjectArrayList(int capacity) {
        if (capacity < 0) throw new IllegalArgumentException("Initial capacity (" + capacity + ") is negative");
        held = new java.util.ArrayList<>(capacity);
    }

    public ObjectArrayList() {
        held = new java.util.ArrayList<>();
    }

    public ObjectArrayList(java.util.Collection<? extends K> c) {
        held = new java.util.ArrayList<>(c);
    }

    public ObjectArrayList(ObjectCollection<? extends K> c) {
        held = new java.util.ArrayList<>(c);
    }

    public ObjectArrayList(ObjectList<? extends K> l) {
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
        return held.indexOf(k);
    }

    @Override
    public int lastIndexOf(Object k) {
        return held.lastIndexOf(k);
    }

    @Override
    public K remove(int index) {
        if (index >= size()) throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + size() + ")");
        return held.remove(index);
    }

    @Override
    public boolean remove(Object k) {
        return held.remove(k);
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
    public ObjectList<K> subList(int from, int to) {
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
    public int compareTo(java.util.List<? extends K> l) {
        return super.compareTo(l);
    }

    @Override
    public ObjectArrayList<K> clone() {
        return new ObjectArrayList<>(this);
    }

    @Override
    public boolean isEmpty() {
        return held.isEmpty();
    }
}
