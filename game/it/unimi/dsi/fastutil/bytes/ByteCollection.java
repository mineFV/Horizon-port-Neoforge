package it.unimi.dsi.fastutil.bytes;

/** The stand-in for fastutil's ByteCollection: a collection of bytes, its boxed methods unboxing them. */
public interface ByteCollection extends java.util.Collection<Byte>, ByteIterable {
    @Override
    ByteIterator iterator();

    boolean add(byte key);

    boolean contains(byte key);

    boolean rem(byte key);

    @Override
    default boolean add(Byte key) {
        return add(key.byteValue());
    }

    @Override
    default boolean contains(Object key) {
        if (key == null) return false;
        return contains(((Byte) key).byteValue());
    }

    @Override
    default boolean remove(Object key) {
        if (key == null) return false;
        return rem(((Byte) key).byteValue());
    }
}
