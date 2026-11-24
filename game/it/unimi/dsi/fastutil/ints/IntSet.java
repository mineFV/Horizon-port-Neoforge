package it.unimi.dsi.fastutil.ints;

/** The stand-in for fastutil's IntSet. */
public interface IntSet extends IntCollection, java.util.Set<Integer> {
    @Override
    IntIterator iterator();

    boolean remove(int k);

    @Override
    default boolean remove(Object o) {
        return IntCollection.super.remove(o);
    }

    @Override
    default boolean add(Integer o) {
        return IntCollection.super.add(o);
    }

    @Override
    default boolean contains(Object o) {
        return IntCollection.super.contains(o);
    }

    @Override
    default boolean rem(int k) {
        return remove(k);
    }
}
