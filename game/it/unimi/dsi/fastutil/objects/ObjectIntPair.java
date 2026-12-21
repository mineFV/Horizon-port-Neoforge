package it.unimi.dsi.fastutil.objects;

/**
 * The stand-in for fastutil's ObjectIntPair: a pair whose right is an int, boxed as fastutil's default boxes it (read in
 * its bytecode); setting it refused unless the pair allows it. Not here: `of`, its comparator and its other names.
 */
public interface ObjectIntPair<K> extends it.unimi.dsi.fastutil.Pair<K, Integer> {
    int rightInt();

    @Deprecated
    @Override
    default Integer right() {
        return Integer.valueOf(rightInt());
    }

    default ObjectIntPair<K> right(int r) {
        throw new UnsupportedOperationException();
    }
}
