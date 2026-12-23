package it.unimi.dsi.fastutil.bytes;

/** The stand-in for fastutil's ByteSet. */
public interface ByteSet extends ByteCollection, java.util.Set<Byte> {
    @Override
    ByteIterator iterator();

    default boolean remove(byte k) {
        return rem(k);
    }

    @Override
    default boolean remove(Object o) {
        return ByteCollection.super.remove(o);
    }

    @Override
    default boolean add(Byte o) {
        return ByteCollection.super.add(o);
    }

    @Override
    default boolean contains(Object o) {
        return ByteCollection.super.contains(o);
    }
}
