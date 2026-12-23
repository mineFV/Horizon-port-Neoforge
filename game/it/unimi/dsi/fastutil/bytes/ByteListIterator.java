package it.unimi.dsi.fastutil.bytes;

/** The stand-in for fastutil's ByteListIterator: changing the list through it is refused unless the list's allows it. */
public interface ByteListIterator extends ByteBidirectionalIterator, java.util.ListIterator<Byte> {
    default void set(byte k) {
        throw new UnsupportedOperationException();
    }

    default void add(byte k) {
        throw new UnsupportedOperationException();
    }

    @Override
    default void remove() {
        throw new UnsupportedOperationException();
    }

    @Override
    default void set(Byte k) {
        set(k.byteValue());
    }

    @Override
    default void add(Byte k) {
        add(k.byteValue());
    }

    @Override
    default Byte next() {
        return Byte.valueOf(nextByte());
    }

    @Override
    default Byte previous() {
        return Byte.valueOf(previousByte());
    }
}
