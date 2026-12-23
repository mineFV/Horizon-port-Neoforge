package it.unimi.dsi.fastutil.longs;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Map;

/** The stand-in for fastutil's AbstractLong2DoubleMap: AbstractObject2LongMap's (see there) of longs to doubles, with an entry apart. */
public abstract class AbstractLong2DoubleMap extends AbstractLong2DoubleFunction implements Long2DoubleMap, java.io.Serializable {
    protected AbstractLong2DoubleMap() {}

    @Override
    public boolean containsKey(long k) {
        ObjectIterator<Long2DoubleMap.Entry> i = long2DoubleEntrySet().iterator();
        while (i.hasNext()) if (i.next().getLongKey() == k) return true;
        return false;
    }

    @Override
    public boolean containsValue(double v) {
        ObjectIterator<Long2DoubleMap.Entry> i = long2DoubleEntrySet().iterator();
        while (i.hasNext()) if (i.next().getDoubleValue() == v) return true;
        return false;
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public void putAll(Map<? extends Long, ? extends Double> m) {
        if (m instanceof Long2DoubleMap from) {
            ObjectIterator<Long2DoubleMap.Entry> i = Long2DoubleMaps.fastIterator(from);
            while (i.hasNext()) {
                Long2DoubleMap.Entry e = i.next();
                put(e.getLongKey(), e.getDoubleValue());
            }
        } else {
            for (Map.Entry<? extends Long, ? extends Double> e : m.entrySet()) put(e.getKey(), e.getValue());
        }
    }

    @Override
    public int hashCode() {
        int h = 0, n = size();
        ObjectIterator<Long2DoubleMap.Entry> i = Long2DoubleMaps.fastIterator(this);
        while (n-- != 0) h += i.next().hashCode();
        return h;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof Map<?, ?> m)) return false;
        if (m.size() != size()) return false;
        return long2DoubleEntrySet().containsAll(m.entrySet());
    }

    @Override
    public String toString() {
        StringBuilder s = new StringBuilder("{");
        ObjectIterator<Long2DoubleMap.Entry> i = Long2DoubleMaps.fastIterator(this);
        int n = size();
        boolean first = true;
        while (n-- != 0) {
            if (first) first = false;
            else s.append(", ");
            Long2DoubleMap.Entry e = i.next();
            s.append(String.valueOf(e.getLongKey())).append("=>").append(String.valueOf(e.getDoubleValue()));
        }
        return s.append('}').toString();
    }

    /** An entry apart: a key and a value, which a view's iterator hands out, or goes through with one. */
    public static class BasicEntry implements Long2DoubleMap.Entry {
        protected long key;
        protected double value;

        public BasicEntry() {}

        public BasicEntry(Long key, Double value) {
            this.key = key.longValue();
            this.value = value.doubleValue();
        }

        public BasicEntry(long key, double value) {
            this.key = key;
            this.value = value;
        }

        @Override
        public long getLongKey() {
            return key;
        }

        @Override
        public double getDoubleValue() {
            return value;
        }

        @Override
        public double setValue(double value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Map.Entry<?, ?> e) || !(e.getKey() instanceof Long k) || !(e.getValue() instanceof Double v)) return false;
            return key == k.longValue() && Double.doubleToLongBits(value) == Double.doubleToLongBits(v);
        }

        @Override
        public int hashCode() {
            return it.unimi.dsi.fastutil.HashCommon.long2int(key) ^ it.unimi.dsi.fastutil.HashCommon.double2int(value);
        }

        @Override
        public String toString() {
            return key + "->" + value;
        }
    }
}
