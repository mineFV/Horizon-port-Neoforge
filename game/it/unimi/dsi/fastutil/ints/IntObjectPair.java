package it.unimi.dsi.fastutil.ints;

/** The stand-in for fastutil's IntObjectPair: an int and a value (an entry of a map of ints is one). */
public interface IntObjectPair<V> extends it.unimi.dsi.fastutil.Pair<Integer, V> {
    int leftInt();

    @Override
    default Integer left() {
        return leftInt();
    }

    default IntObjectPair<V> left(int l) {
        throw new UnsupportedOperationException();
    }

    @Override
    default IntObjectPair<V> left(Integer l) {
        return left(l.intValue());
    }

    default int firstInt() {
        return leftInt();
    }

    @Override
    default Integer first() {
        return firstInt();
    }

    default IntObjectPair<V> first(int l) {
        return left(l);
    }

    @Override
    default IntObjectPair<V> first(Integer l) {
        return first(l.intValue());
    }

    default int keyInt() {
        return firstInt();
    }

    @Override
    default Integer key() {
        return keyInt();
    }

    default IntObjectPair<V> key(int l) {
        return left(l);
    }

    @Override
    default IntObjectPair<V> key(Integer l) {
        return key(l.intValue());
    }
}
