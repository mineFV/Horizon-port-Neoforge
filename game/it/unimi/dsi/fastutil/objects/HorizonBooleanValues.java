package it.unimi.dsi.fastutil.objects;

import java.util.Iterator;
import java.util.Map;

/** Not fastutil's by its name: the values of a map to booleans, a view of its entries (fastutil's BooleanCollection). */
final class HorizonBooleanValues extends java.util.AbstractCollection<Boolean> {
    private final Map<?, Boolean> of;

    HorizonBooleanValues(Map<?, Boolean> of) {
        this.of = of;
    }

    @Override
    public Iterator<Boolean> iterator() {
        return new HorizonBooleanIterator(of.entrySet().iterator());
    }

    @Override
    public int size() {
        return of.size();
    }

    @Override
    public void clear() {
        of.clear();
    }
}
