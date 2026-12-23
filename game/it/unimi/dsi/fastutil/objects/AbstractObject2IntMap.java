package it.unimi.dsi.fastutil.objects;

import java.util.Iterator;
import java.util.Map;

/**
 * The stand-in for fastutil's AbstractObject2IntMap: what it answers from its entries (a key by identity, as fastutil's
 * code compares it, a value, emptiness), putAll entry by entry, and its equality, hash and text, as fastutil's code
 * does them (read in its bytecode; fastutil is Apache 2.0; observed, Object2IntProbe). Not here: its keys and values
 * as views of its entries (fastutil's anonymous classes), its BasicEntrySet.
 */
public abstract class AbstractObject2IntMap<K> extends AbstractObject2IntFunction<K> implements Object2IntMap<K>, java.io.Serializable {
    protected AbstractObject2IntMap() {}

    @Override
    public boolean containsKey(Object k) {
        ObjectIterator<Object2IntMap.Entry<K>> i = object2IntEntrySet().iterator();
        while (i.hasNext()) if (i.next().getKey() == k) return true;
        return false;
    }

    @Override
    public boolean containsValue(int v) {
        ObjectIterator<Object2IntMap.Entry<K>> i = object2IntEntrySet().iterator();
        while (i.hasNext()) if (i.next().getIntValue() == v) return true;
        return false;
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public final int mergeInt(K key, int value, it.unimi.dsi.fastutil.ints.IntBinaryOperator remappingFunction) {
        return mergeInt(key, value, (java.util.function.IntBinaryOperator) remappingFunction);
    }

    @Override
    @SuppressWarnings({"unchecked", "deprecation"})
    public void putAll(Map<? extends K, ? extends Integer> m) {
        if (m instanceof Object2IntMap) {
            ObjectIterator<Object2IntMap.Entry<K>> i = Object2IntMaps.fastIterator((Object2IntMap<K>) m);
            while (i.hasNext()) {
                Object2IntMap.Entry<? extends K> e = i.next();
                put(e.getKey(), e.getIntValue());
            }
        } else {
            int n = m.size();
            Iterator<? extends Map.Entry<? extends K, ? extends Integer>> i = m.entrySet().iterator();
            Map.Entry<? extends K, ? extends Integer> e;
            while (n-- != 0) {
                e = i.next();
                put(e.getKey(), (Integer) e.getValue());
            }
        }
    }

    @Override
    public int hashCode() {
        int h = 0, n = size();
        ObjectIterator<Object2IntMap.Entry<K>> i = Object2IntMaps.fastIterator(this);
        while (n-- != 0) h += i.next().hashCode();
        return h;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof Map<?, ?> m)) return false;
        if (m.size() != size()) return false;
        return object2IntEntrySet().containsAll(m.entrySet());
    }

    @Override
    public String toString() {
        StringBuilder s = new StringBuilder();
        ObjectIterator<Object2IntMap.Entry<K>> i = Object2IntMaps.fastIterator(this);
        int n = size();
        Object2IntMap.Entry<K> e;
        boolean first = true;
        s.append("{");
        while (n-- != 0) {
            if (first) first = false;
            else s.append(", ");
            e = i.next();
            if (this == e.getKey()) s.append("(this map)");
            else s.append(String.valueOf(e.getKey()));
            s.append("=>");
            s.append(String.valueOf(e.getIntValue()));
        }
        s.append("}");
        return s.toString();
    }

    /** An entry apart: a key and an int, which a view's iterator hands out, or goes through with one. */
    public static class BasicEntry<K> implements Object2IntMap.Entry<K> {
        protected K key;
        protected int value;

        public BasicEntry() {}

        public BasicEntry(K key, Integer value) {
            this.key = key;
            this.value = value.intValue();
        }

        public BasicEntry(K key, int value) {
            this.key = key;
            this.value = value;
        }

        @Override
        public K getKey() {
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
        @SuppressWarnings("unchecked")
        public boolean equals(Object o) {
            if (!(o instanceof java.util.Map.Entry<?, ?> e)) return false;
            if (o instanceof Object2IntMap.Entry) return java.util.Objects.equals(key, e.getKey()) && value == ((Object2IntMap.Entry<K>) o).getIntValue();
            Object v = e.getValue();
            return v instanceof Integer w && java.util.Objects.equals(key, e.getKey()) && value == w.intValue();
        }

        @Override
        public int hashCode() {
            return (key == null ? 0 : key.hashCode()) ^ value;
        }

        @Override
        public String toString() {
            return key + "->" + value;
        }
    }
}
