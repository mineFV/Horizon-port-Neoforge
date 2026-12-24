package it.unimi.dsi.fastutil.objects;

/** Not fastutil's by its name: a part of a list as a view (fastutil's ReferenceSubList): what is changed in it is in the list. */
final class HorizonReferencePart<K> extends AbstractReferenceList<K> {
    private final AbstractReferenceList<K> of;
    private final int from;
    private int to;

    HorizonReferencePart(AbstractReferenceList<K> of, int from, int to) {
        this.of = of;
        this.from = from;
        this.to = to;
    }

    @Override
    public void add(int index, K k) {
        ensureIndex(index);
        of.add(from + index, k);
        to++;
    }

    @Override
    public boolean add(K k) {
        of.add(to, k);
        to++;
        return true;
    }

    @Override
    public K get(int index) {
        ensureRestrictedIndex(index);
        return of.get(from + index);
    }

    @Override
    public K remove(int index) {
        ensureRestrictedIndex(index);
        to--;
        return of.remove(from + index);
    }

    @Override
    public K set(int index, K k) {
        ensureRestrictedIndex(index);
        return of.set(from + index, k);
    }

    @Override
    public int size() {
        return to - from;
    }
}
