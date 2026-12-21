package it.unimi.dsi.fastutil.longs;

/** The stand-in for fastutil's LongListIterator: changing the list through it is refused unless the list's allows it. */
public interface LongListIterator extends LongBidirectionalIterator, java.util.ListIterator<Long> {
    default void set(long k) {
        throw new UnsupportedOperationException();
    }

    default void add(long k) {
        throw new UnsupportedOperationException();
    }

    @Override
    default void remove() {
        throw new UnsupportedOperationException();
    }

    @Override
    default void set(Long k) {
        set(k.longValue());
    }

    @Override
    default void add(Long k) {
        add(k.longValue());
    }

    @Override
    default Long next() {
        return Long.valueOf(nextLong());
    }

    @Override
    default Long previous() {
        return Long.valueOf(previousLong());
    }
}
