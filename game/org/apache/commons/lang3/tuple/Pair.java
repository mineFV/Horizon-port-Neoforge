package org.apache.commons.lang3.tuple;

import java.io.Serializable;
import java.util.Map;
import java.util.Objects;

/** The stand-in for Apache commons' Pair (its public API; observed: LoadProbe): two values, one on the left and one on the right, compared left first. */
public abstract class Pair<L, R> implements Map.Entry<L, R>, Comparable<Pair<L, R>>, Serializable {
    public Pair() {}

    public static <L, R> Pair<L, R> of(L left, R right) {
        return ImmutablePair.of(left, right);
    }

    public static <L, R> Pair<L, R> of(Map.Entry<L, R> pair) {
        return ImmutablePair.of(pair);
    }

    public abstract L getLeft();

    public abstract R getRight();

    @Override
    public final L getKey() {
        return getLeft();
    }

    @Override
    public R getValue() {
        return getRight();
    }

    @Override
    @SuppressWarnings("unchecked")
    public int compareTo(Pair<L, R> other) {
        int left = compared(getLeft(), other.getLeft());
        return left != 0 ? left : compared(getRight(), other.getRight());
    }

    /** Nothing comes before anything. */
    @SuppressWarnings("unchecked")
    private static int compared(Object a, Object b) {
        if (a == b) return 0;
        if (a == null) return -1;
        return b == null ? 1 : ((Comparable<Object>) a).compareTo(b);
    }

    @Override
    public boolean equals(Object obj) {
        return obj == this || obj instanceof Map.Entry<?, ?> other && Objects.equals(getKey(), other.getKey()) && Objects.equals(getValue(), other.getValue());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getKey()) ^ Objects.hashCode(getValue());
    }

    @Override
    public String toString() {
        return "(" + getLeft() + "," + getRight() + ")";
    }

    public String toString(String format) {
        return String.format(format, getLeft(), getRight());
    }
}
