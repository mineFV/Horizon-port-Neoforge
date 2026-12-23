package it.unimi.dsi.fastutil.objects;

/** Not fastutil's: what goes through a list of objects both ways, changing it through the list's own methods. */
final class HorizonListIterator<K> implements ObjectListIterator<K> {
    private final AbstractObjectList<K> list;
    private int pos, last = -1;

    HorizonListIterator(AbstractObjectList<K> list, int index) {
        this.list = list;
        this.pos = index;
    }

    @Override
    public boolean hasNext() {
        return pos < list.size();
    }

    @Override
    public boolean hasPrevious() {
        return pos > 0;
    }

    @Override
    public K next() {
        if (!hasNext()) throw new java.util.NoSuchElementException();
        return list.get(last = pos++);
    }

    @Override
    public K previous() {
        if (!hasPrevious()) throw new java.util.NoSuchElementException();
        return list.get(last = --pos);
    }

    @Override
    public int nextIndex() {
        return pos;
    }

    @Override
    public int previousIndex() {
        return pos - 1;
    }

    @Override
    public void add(K k) {
        list.add(pos++, k);
        last = -1;
    }

    @Override
    public void set(K k) {
        if (last == -1) throw new IllegalStateException();
        list.set(last, k);
    }

    @Override
    public void remove() {
        if (last == -1) throw new IllegalStateException();
        list.remove(last);
        if (last < pos) pos--;
        last = -1;
    }
}
