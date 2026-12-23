package it.unimi.dsi.fastutil.bytes;

/** The stand-in for fastutil's AbstractByteCollection: what a collection of bytes does from its iterator, and its text {a, b} (observed). */
public abstract class AbstractByteCollection extends java.util.AbstractCollection<Byte> implements ByteCollection {
    protected AbstractByteCollection() {}

    @Override
    public abstract ByteIterator iterator();

    @Override
    public boolean add(byte k) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean contains(byte k) {
        ByteIterator i = iterator();
        while (i.hasNext()) if (k == i.nextByte()) return true;
        return false;
    }

    @Override
    public boolean rem(byte k) {
        ByteIterator i = iterator();
        while (i.hasNext()) {
            if (k == i.nextByte()) {
                i.remove();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean addAll(java.util.Collection<? extends Byte> c) {
        return super.addAll(c);
    }

    @Override
    public boolean containsAll(java.util.Collection<?> c) {
        return super.containsAll(c);
    }

    @Override
    public boolean removeAll(java.util.Collection<?> c) {
        return super.removeAll(c);
    }

    @Override
    public boolean retainAll(java.util.Collection<?> c) {
        return super.retainAll(c);
    }

    @Override
    public boolean add(Byte key) {
        return ByteCollection.super.add(key);
    }

    @Override
    public boolean contains(Object key) {
        return ByteCollection.super.contains(key);
    }

    @Override
    public boolean remove(Object key) {
        return ByteCollection.super.remove(key);
    }

    @Override
    public String toString() {
        StringBuilder s = new StringBuilder("{");
        ByteIterator i = iterator();
        boolean first = true;
        while (i.hasNext()) {
            if (first) first = false;
            else s.append(", ");
            s.append(String.valueOf(i.nextByte()));
        }
        return s.append('}').toString();
    }
}
