package org.apache.commons.lang3.tuple;

import java.util.Map;

/** The stand-in for Apache commons' ImmutablePair: a Pair whose two values stay (observed: LoadProbe). */
public class ImmutablePair<L, R> extends Pair<L, R> {
    private static final ImmutablePair<?, ?> NULL = new ImmutablePair<>(null, null);

    public final L left;
    public final R right;

    public ImmutablePair(L left, R right) {
        this.left = left;
        this.right = right;
    }

    public static <L, R> ImmutablePair<L, R> of(L left, R right) {
        return left == null && right == null ? nullPair() : new ImmutablePair<>(left, right);
    }

    public static <L, R> ImmutablePair<L, R> of(Map.Entry<L, R> pair) {
        return pair == null ? nullPair() : new ImmutablePair<>(pair.getKey(), pair.getValue());
    }

    @SuppressWarnings("unchecked")
    public static <L, R> ImmutablePair<L, R> nullPair() {
        return (ImmutablePair<L, R>) NULL;
    }

    @Override
    public L getLeft() {
        return left;
    }

    @Override
    public R getRight() {
        return right;
    }

    @Override
    public R setValue(R value) {
        throw new UnsupportedOperationException();
    }
}
