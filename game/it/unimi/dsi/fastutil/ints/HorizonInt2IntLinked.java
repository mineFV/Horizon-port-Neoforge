package it.unimi.dsi.fastutil.ints;

import it.unimi.dsi.fastutil.objects.ObjectIterator;

/**
 * Not fastutil's: the entries of the stand-in Int2IntLinkedOpenHashMap, in the order its keys were first put, each a
 * view of the map's (its value set through it), as fastutil's MapEntrySet, EntryIterator and FastEntryIterator give
 * them; the fast iterator gives one entry again and again, as fastutil's does. Their classes aren't fastutil's.
 */
final class HorizonInt2IntLinked {
    private HorizonInt2IntLinked() {}

    /** An entry of the map: its key and value as they are now, its text `k=>v`, its hash the key xored with the value. */
    static final class Entry implements Int2IntMap.Entry {
        java.util.Map.Entry<Integer, Integer> at;

        Entry(java.util.Map.Entry<Integer, Integer> at) {
            this.at = at;
        }

        @Override
        public int getIntKey() {
            return at.getKey().intValue();
        }

        @Override
        public int getIntValue() {
            return at.getValue().intValue();
        }

        @Override
        public int setValue(int v) {
            return at.setValue(Integer.valueOf(v)).intValue();
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof java.util.Map.Entry<?, ?> e)) return false;
            return getIntKey() == ((Integer) e.getKey()).intValue() && getIntValue() == ((Integer) e.getValue()).intValue();
        }

        @Override
        public int hashCode() {
            return getIntKey() ^ getIntValue();
        }

        @Override
        public String toString() {
            return getIntKey() + "=>" + getIntValue();
        }
    }

    /** Over the map's entries: `fast` gives one Entry again and again, else a new one each time. */
    static final class Iterator implements ObjectIterator<Int2IntMap.Entry> {
        private final java.util.Iterator<java.util.Map.Entry<Integer, Integer>> i;
        private final Entry reused;

        Iterator(Int2IntLinkedOpenHashMap map, boolean fast) {
            this.i = map.held.entrySet().iterator();
            this.reused = fast ? new Entry(null) : null;
        }

        @Override
        public boolean hasNext() {
            return i.hasNext();
        }

        @Override
        public Int2IntMap.Entry next() {
            java.util.Map.Entry<Integer, Integer> e = i.next();
            if (reused == null) return new Entry(e);
            reused.at = e;
            return reused;
        }

        @Override
        public void remove() {
            i.remove();
        }
    }

    static final class Entries extends it.unimi.dsi.fastutil.objects.AbstractObjectSet<Int2IntMap.Entry> implements Int2IntMap.FastEntrySet {
        private final Int2IntLinkedOpenHashMap map;

        Entries(Int2IntLinkedOpenHashMap map) {
            this.map = map;
        }

        @Override
        public ObjectIterator<Int2IntMap.Entry> iterator() {
            return new Iterator(map, false);
        }

        @Override
        public ObjectIterator<Int2IntMap.Entry> fastIterator() {
            return new Iterator(map, true);
        }

        @Override
        public int size() {
            return map.size();
        }

        @Override
        public void clear() {
            map.clear();
        }

        @Override
        public boolean contains(Object o) {
            throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.ints.Int2IntLinkedOpenHashMap$MapEntrySet.contains");
        }

        @Override
        public boolean remove(Object o) {
            throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.ints.Int2IntLinkedOpenHashMap$MapEntrySet.remove");
        }
    }
}
