package it.unimi.dsi.fastutil.bytes;

/** The stand-in for fastutil's ByteObjectPair: a byte and a value (an entry of a map of bytes is one). */
public interface ByteObjectPair<V> extends it.unimi.dsi.fastutil.Pair<Byte, V> {
    byte leftByte();

    @Override
    default Byte left() {
        return leftByte();
    }

    default ByteObjectPair<V> left(byte l) {
        throw new UnsupportedOperationException();
    }

    @Override
    default ByteObjectPair<V> left(Byte l) {
        return left(l.byteValue());
    }

    default byte firstByte() {
        return leftByte();
    }

    @Override
    default Byte first() {
        return firstByte();
    }

    default ByteObjectPair<V> first(byte l) {
        return left(l);
    }

    @Override
    default ByteObjectPair<V> first(Byte l) {
        return first(l.byteValue());
    }

    default byte keyByte() {
        return firstByte();
    }

    @Override
    default Byte key() {
        return keyByte();
    }

    default ByteObjectPair<V> key(byte l) {
        return left(l);
    }

    @Override
    default ByteObjectPair<V> key(Byte l) {
        return key(l.byteValue());
    }
}
