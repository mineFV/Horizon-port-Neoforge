package it.unimi.dsi.fastutil.objects;

/** The stand-in for fastutil's ObjectIntImmutablePair: an object and an int (observed, FastutilMoreProbe). */
public class ObjectIntImmutablePair<K> implements ObjectIntPair<K>, java.io.Serializable {
    protected final K left;
    protected final int right;

    public ObjectIntImmutablePair(K left, int right) {
        this.left = left;
        this.right = right;
    }

    public static <K> ObjectIntImmutablePair<K> of(K left, int right) {
        return new ObjectIntImmutablePair<>(left, right);
    }

    @Override
    public K left() {
        return left;
    }

    @Override
    public int rightInt() {
        return right;
    }

    @Override
    public boolean equals(Object other) {
        if (other == null) return false;
        if (other instanceof ObjectIntPair<?> p) return java.util.Objects.equals(left, p.left()) && right == p.rightInt();
        return other instanceof it.unimi.dsi.fastutil.Pair<?, ?> p && java.util.Objects.equals(left, p.left()) && java.util.Objects.equals(Integer.valueOf(right), p.right());
    }

    @Override
    public int hashCode() {
        return (left == null ? 0 : left.hashCode()) * 19 + right;
    }

    @Override
    public String toString() {
        return "<" + left() + "," + rightInt() + ">";
    }
}
