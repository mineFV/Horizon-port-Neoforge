package it.unimi.dsi.fastutil.bytes;

/** The stand-in for fastutil's AbstractByteSet: a set's equality, and its hash, the sum of its bytes (observed). */
public abstract class AbstractByteSet extends AbstractByteCollection implements Cloneable, ByteSet {
    protected AbstractByteSet() {}

    @Override
    public abstract ByteIterator iterator();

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
        ByteIterator i = iterator();
        while (n-- != 0) h += i.nextByte();
        return h;
    }

    @Override
    public boolean remove(byte k) {
        return super.rem(k);
    }

    @Override
    public boolean rem(byte k) {
        return remove(k);
    }

    @Override
    public boolean remove(Object o) {
        return ByteSet.super.remove(o);
    }
}
