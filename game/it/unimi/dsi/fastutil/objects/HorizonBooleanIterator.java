package it.unimi.dsi.fastutil.objects;

import java.util.Iterator;
import java.util.Map;

/** Not fastutil's: goes through the values of entries. */
final class HorizonBooleanIterator implements Iterator<Boolean> {
    private final Iterator<? extends Map.Entry<?, Boolean>> of;

    HorizonBooleanIterator(Iterator<? extends Map.Entry<?, Boolean>> of) {
        this.of = of;
    }

    @Override
    public boolean hasNext() {
        return of.hasNext();
    }

    @Override
    public Boolean next() {
        return of.next().getValue();
    }

    @Override
    public void remove() {
        of.remove();
    }
}
