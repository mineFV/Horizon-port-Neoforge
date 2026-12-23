package it.unimi.dsi.fastutil.ints;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Map;

/** The stand-in for fastutil's AbstractInt2IntMap: AbstractObject2LongMap's (see there) of ints to ints, with an entry apart. */
public abstract class AbstractInt2IntMap extends AbstractInt2IntFunction implements Int2IntMap, java.io.Serializable {
    protected AbstractInt2IntMap() {}

    @Override
    public boolean containsKey(int k) {
        ObjectIterator<Int2IntMap.Entry> i = int2IntEntrySet().iterator();
        while (i.hasNext()) if (i.next().getIntKey() == k) return true;
        return false;
    }

    @Override
    public boolean containsValue(int v) {
        ObjectIterator<Int2IntMap.Entry> i = int2IntEntrySet().iterator();
        while (i.hasNext()) if (i.next().getIntValue() == v) return true;
        return false;
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends Integer> m) {
        if (m instanceof Int2IntMap from) {
            ObjectIterator<Int2IntMap.Entry> i = Int2IntMaps.fastIterator(from);
            while (i.hasNext()) {
                Int2IntMap.Entry e = i.next();
                put(e.getIntKey(), e.getIntValue());
            }
        } else {
            for (Map.Entry<? extends Integer, ? extends Integer> e : m.entrySet()) put(e.getKey(), e.getValue());
        }
    }

    @Override
    public int hashCode() {
        int h = 0, n = size();
        ObjectIterator<Int2IntMap.Entry> i = Int2IntMaps.fastIterator(this);
        while (n-- != 0) h += i.next().hashCode();
        return h;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof Map<?, ?> m)) return false;
        if (m.size() != size()) return false;
        return int2IntEntrySet().containsAll(m.entrySet());
    }

    @Override
    public String toString() {
        StringBuilder s = new StringBuilder("{");
        ObjectIterator<Int2IntMap.Entry> i = Int2IntMaps.fastIterator(this);
        int n = size();
        boolean first = true;
        while (n-- != 0) {
            if (first) first = false;
            else s.append(", ");
            Int2IntMap.Entry e = i.next();
            s.append(String.valueOf(e.getIntKey())).append("=>").append(String.valueOf(e.getIntValue()));
        }
        return s.append('}').toString();
    }

    /** An entry apart: a key and a value, which a view's iterator hands out, or goes through with one. */
    public static class BasicEntry implements Int2IntMap.Entry {
        protected int key;
        protected int value;

        public BasicEntry() {}

        public BasicEntry(Integer key, Integer value) {
            this.key = key.intValue();
            this.value = value.intValue();
        }

        public BasicEntry(int key, int value) {
            this.key = key;
            this.value = value;
        }

        @Override
        public int getIntKey() {
            return key;
        }

        @Override
        public int getIntValue() {
            return value;
        }

        @Override
        public int setValue(int value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Map.Entry<?, ?> e) || !(e.getKey() instanceof Integer k) || !(e.getValue() instanceof Integer v)) return false;
            return key == k.intValue() && value == v.intValue();
        }

        @Override
        public int hashCode() {
            return key ^ value;
        }

        @Override
        public String toString() {
            return key + "->" + value;
        }
    }
}
