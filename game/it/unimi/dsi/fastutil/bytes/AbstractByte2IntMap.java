package it.unimi.dsi.fastutil.bytes;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Map;

/** The stand-in for fastutil's AbstractByte2IntMap: AbstractObject2LongMap's (see there) of bytes to ints, with an entry apart. */
public abstract class AbstractByte2IntMap extends AbstractByte2IntFunction implements Byte2IntMap, java.io.Serializable {
    protected AbstractByte2IntMap() {}

    @Override
    public boolean containsKey(byte k) {
        ObjectIterator<Byte2IntMap.Entry> i = byte2IntEntrySet().iterator();
        while (i.hasNext()) if (i.next().getByteKey() == k) return true;
        return false;
    }

    @Override
    public boolean containsValue(int v) {
        ObjectIterator<Byte2IntMap.Entry> i = byte2IntEntrySet().iterator();
        while (i.hasNext()) if (i.next().getIntValue() == v) return true;
        return false;
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public void putAll(Map<? extends Byte, ? extends Integer> m) {
        if (m instanceof Byte2IntMap from) {
            ObjectIterator<Byte2IntMap.Entry> i = Byte2IntMaps.fastIterator(from);
            while (i.hasNext()) {
                Byte2IntMap.Entry e = i.next();
                put(e.getByteKey(), e.getIntValue());
            }
        } else {
            for (Map.Entry<? extends Byte, ? extends Integer> e : m.entrySet()) put(e.getKey(), e.getValue());
        }
    }

    @Override
    public int hashCode() {
        int h = 0, n = size();
        ObjectIterator<Byte2IntMap.Entry> i = Byte2IntMaps.fastIterator(this);
        while (n-- != 0) h += i.next().hashCode();
        return h;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof Map<?, ?> m)) return false;
        if (m.size() != size()) return false;
        return byte2IntEntrySet().containsAll(m.entrySet());
    }

    @Override
    public String toString() {
        StringBuilder s = new StringBuilder("{");
        ObjectIterator<Byte2IntMap.Entry> i = Byte2IntMaps.fastIterator(this);
        int n = size();
        boolean first = true;
        while (n-- != 0) {
            if (first) first = false;
            else s.append(", ");
            Byte2IntMap.Entry e = i.next();
            s.append(String.valueOf(e.getByteKey())).append("=>").append(String.valueOf(e.getIntValue()));
        }
        return s.append('}').toString();
    }

    /** An entry apart: a key and a value, which a view's iterator hands out, or goes through with one. */
    public static class BasicEntry implements Byte2IntMap.Entry {
        protected byte key;
        protected int value;

        public BasicEntry() {}

        public BasicEntry(Byte key, Integer value) {
            this.key = key.byteValue();
            this.value = value.intValue();
        }

        public BasicEntry(byte key, int value) {
            this.key = key;
            this.value = value;
        }

        @Override
        public byte getByteKey() {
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
            if (!(o instanceof Map.Entry<?, ?> e) || !(e.getKey() instanceof Byte k) || !(e.getValue() instanceof Integer v)) return false;
            return key == k.byteValue() && value == v.intValue();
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
