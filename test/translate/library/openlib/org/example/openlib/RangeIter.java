package org.example.openlib;

import java.util.Iterator;
import java.util.NoSuchElementException;

/** Custom Iterable and Iterator over library objects. */
public final class RangeIter implements Iterable<Key> {
    private final String group;
    private final int start;
    private final int end;
    private final int step;

    public RangeIter(String group, int start, int end, int step) {
        this.group = group;
        this.start = start;
        this.end = end;
        this.step = step;
    }

    @Override
    public Iterator<Key> iterator() {
        return new It();
    }

    private final class It implements Iterator<Key> {
        private int cur = start;

        @Override
        public boolean hasNext() {
            return cur < end;
        }

        @Override
        public Key next() {
            if (!hasNext()) throw new NoSuchElementException("done at " + cur);
            Key k = new Key(group, cur);
            cur += step;
            return k;
        }
    }
}
