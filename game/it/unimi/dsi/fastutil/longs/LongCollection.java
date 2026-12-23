package it.unimi.dsi.fastutil.longs;

/**
 * The stand-in for fastutil's LongCollection: a collection of longs, its boxed methods unboxing them, its removal by a
 * predicate through its iterator; its stream, of its longs as they are when it is asked for (fastutil's looks at them when it
 * runs). Not here: its spliterators, its parallel stream.
 */
public interface LongCollection extends java.util.Collection<Long>, LongIterable {
    @Override
    LongIterator iterator();

    @Override
    default LongIterator longIterator() {
        return iterator();
    }

    boolean add(long key);

    boolean contains(long key);

    boolean rem(long key);

    @Override
    default boolean add(Long key) {
        return add(key.longValue());
    }

    @Override
    default boolean contains(Object key) {
        if (key == null) return false;
        return contains(((Long) key).longValue());
    }

    @Override
    default boolean remove(Object key) {
        if (key == null) return false;
        return rem(((Long) key).longValue());
    }

    long[] toLongArray();

    default long[] toLongArray(long[] a) {
        return toArray(a);
    }

    long[] toArray(long[] a);

    boolean addAll(LongCollection c);

    boolean containsAll(LongCollection c);

    boolean removeAll(LongCollection c);

    @Override
    default boolean removeIf(java.util.function.Predicate<? super Long> filter) {
        return removeIf(filter instanceof java.util.function.LongPredicate ? (java.util.function.LongPredicate) filter
                : (java.util.function.LongPredicate) key -> filter.test(Long.valueOf(key)));
    }

    default boolean removeIf(java.util.function.LongPredicate filter) {
        java.util.Objects.requireNonNull(filter);
        boolean removed = false;
        LongIterator each = iterator();
        while (each.hasNext()) {
            if (filter.test(each.nextLong())) {
                each.remove();
                removed = true;
            }
        }
        return removed;
    }

    boolean retainAll(LongCollection c);

    default java.util.stream.LongStream longStream() {
        return java.util.Arrays.stream(toLongArray());
    }
}
