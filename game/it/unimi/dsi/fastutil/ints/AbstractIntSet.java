package it.unimi.dsi.fastutil.ints;

/** The stand-in for fastutil's AbstractIntSet: a set's equality, and its hash, the sum of its ints. */
public abstract class AbstractIntSet extends AbstractIntCollection implements Cloneable, IntSet {
    protected AbstractIntSet() {}

    @Override
    public abstract IntIterator iterator();

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof java.util.Set<?> s)) return false;
        if (s.size() != size()) return false;
        return containsAll(s);
    }

    @Override
    public int hashCode() {
        int h = 0, n = size();
        IntIterator i = iterator();
        while (n-- != 0) h += i.nextInt();
        return h;
    }

    @Override
    public boolean remove(int k) {
        return super.rem(k);
    }

    @Override
    public boolean rem(int k) {
        return remove(k);
    }
}
