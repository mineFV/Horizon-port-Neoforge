package it.unimi.dsi.fastutil.objects;

/** The stand-in for fastutil's ReferenceList: a list gone through both ways, whose elements are told apart by identity. */
public interface ReferenceList<K> extends java.util.List<K>, ReferenceCollection<K> {
    @Override
    ObjectListIterator<K> iterator();

    ObjectListIterator<K> listIterator();

    ObjectListIterator<K> listIterator(int index);

    @Override
    ReferenceList<K> subList(int from, int to);

    void size(int size);
}
