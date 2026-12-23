package it.unimi.dsi.fastutil.objects;

/** The stand-in for fastutil's ObjectList: a list gone through both ways. */
public interface ObjectList<K> extends java.util.List<K>, Comparable<java.util.List<? extends K>>, ObjectCollection<K> {
    @Override
    ObjectListIterator<K> iterator();

    ObjectListIterator<K> listIterator();

    ObjectListIterator<K> listIterator(int index);

    @Override
    ObjectList<K> subList(int from, int to);

    void size(int size);
}
