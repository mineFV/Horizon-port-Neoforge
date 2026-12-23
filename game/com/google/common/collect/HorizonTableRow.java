package com.google.common.collect;

import java.util.Iterator;
import java.util.Map;

/** Not Guava's: a table's row as a map over it (StandardTable's Row): what is put in it goes in the table, and an emptied row leaves it (observed, FastutilMoreProbe). */
final class HorizonTableRow<R, C, V> extends java.util.AbstractMap<C, V> {
    private final StandardTable<R, C, V> table;
    private final R row;

    HorizonTableRow(StandardTable<R, C, V> table, R row) {
        this.table = table;
        this.row = java.util.Objects.requireNonNull(row);
    }

    private Map<C, V> there() {
        return table.backingMap.get(row);
    }

    @Override
    public int size() {
        Map<C, V> there = there();
        return there == null ? 0 : there.size();
    }

    @Override
    public boolean containsKey(Object key) {
        return table.contains(row, key);
    }

    @Override
    public V get(Object key) {
        return table.get(row, key);
    }

    @Override
    public V put(C key, V value) {
        return table.put(row, key, value);
    }

    @Override
    public V remove(Object key) {
        return table.remove(row, key);
    }

    @Override
    public void clear() {
        table.backingMap.remove(row);
    }

    @Override
    public java.util.Set<Map.Entry<C, V>> entrySet() {
        return new java.util.AbstractSet<Map.Entry<C, V>>() {
            @Override
            public int size() {
                return HorizonTableRow.this.size();
            }

            @Override
            public Iterator<Map.Entry<C, V>> iterator() {
                Map<C, V> there = there();
                Iterator<Map.Entry<C, V>> i = there == null ? java.util.Collections.<Map.Entry<C, V>>emptyIterator() : there.entrySet().iterator();
                return new Iterator<Map.Entry<C, V>>() {
                    @Override
                    public boolean hasNext() {
                        return i.hasNext();
                    }

                    @Override
                    public Map.Entry<C, V> next() {
                        return i.next();
                    }

                    @Override
                    public void remove() {
                        i.remove();
                        if (there.isEmpty()) table.backingMap.remove(row);
                    }
                };
            }
        };
    }
}
