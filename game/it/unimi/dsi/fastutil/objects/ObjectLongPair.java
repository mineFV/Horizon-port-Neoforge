package it.unimi.dsi.fastutil.objects;

/**
 * The stand-in for fastutil's ObjectLongPair: a pair whose right is a long, boxed as fastutil's default boxes it (read in
 * its bytecode); setting it refused unless the pair allows it. Not here: `of`, its comparator and its other names.
 */
public interface ObjectLongPair<K> extends it.unimi.dsi.fastutil.Pair<K, Long> {
    long rightLong();

    @Deprecated
    @Override
    default Long right() {
        return Long.valueOf(rightLong());
    }

    default ObjectLongPair<K> right(long r) {
        throw new UnsupportedOperationException();
    }
}
