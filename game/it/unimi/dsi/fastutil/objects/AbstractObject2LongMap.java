package it.unimi.dsi.fastutil.objects;

import java.util.Iterator;
import java.util.Map;

/**
 * The stand-in for fastutil's AbstractObject2LongMap: what it answers from its entries (a key by identity, as fastutil's
 * code compares it, a value, emptiness), putAll entry by entry, and its equality, hash and text, as fastutil's code
 * does them (read in its bytecode; fastutil is Apache 2.0; observed, Object2LongProbe). Not here: its keys and values
 * as views of its entries (fastutil's anonymous classes), its BasicEntrySet.
 */
public abstract class AbstractObject2LongMap<K> extends AbstractObject2LongFunction<K> implements Object2LongMap<K>, java.io.Serializable {
    protected AbstractObject2LongMap() {}

    @Override
    public boolean containsKey(Object k) {
        ObjectIterator<Object2LongMap.Entry<K>> i = object2LongEntrySet().iterator();
        while (i.hasNext()) if (i.next().getKey() == k) return true;
        return false;
    }

    @Override
    public boolean containsValue(long v) {
        ObjectIterator<Object2LongMap.Entry<K>> i = object2LongEntrySet().iterator();
        while (i.hasNext()) if (i.next().getLongValue() == v) return true;
        return false;
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public final long mergeLong(K key, long value, it.unimi.dsi.fastutil.longs.LongBinaryOperator remappingFunction) {
        return mergeLong(key, value, (java.util.function.LongBinaryOperator) remappingFunction);
    }

    @Override
    @SuppressWarnings({"unchecked", "deprecation"})
    public void putAll(Map<? extends K, ? extends Long> m) {
        if (m instanceof Object2LongMap) {
            ObjectIterator<Object2LongMap.Entry<K>> i = Object2LongMaps.fastIterator((Object2LongMap<K>) m);
            while (i.hasNext()) {
                Object2LongMap.Entry<? extends K> e = i.next();
                put(e.getKey(), e.getLongValue());
            }
        } else {
            int n = m.size();
            Iterator<? extends Map.Entry<? extends K, ? extends Long>> i = m.entrySet().iterator();
            Map.Entry<? extends K, ? extends Long> e;
            while (n-- != 0) {
                e = i.next();
                put(e.getKey(), (Long) e.getValue());
            }
        }
    }

    @Override
    public int hashCode() {
        int h = 0, n = size();
        ObjectIterator<Object2LongMap.Entry<K>> i = Object2LongMaps.fastIterator(this);
        while (n-- != 0) h += i.next().hashCode();
        return h;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof Map<?, ?> m)) return false;
        if (m.size() != size()) return false;
        return object2LongEntrySet().containsAll(m.entrySet());
    }

    @Override
    public String toString() {
        StringBuilder s = new StringBuilder();
        ObjectIterator<Object2LongMap.Entry<K>> i = Object2LongMaps.fastIterator(this);
        int n = size();
        Object2LongMap.Entry<K> e;
        boolean first = true;
        s.append("{");
        while (n-- != 0) {
            if (first) first = false;
            else s.append(", ");
            e = i.next();
            if (this == e.getKey()) s.append("(this map)");
            else s.append(String.valueOf(e.getKey()));
            s.append("=>");
            s.append(String.valueOf(e.getLongValue()));
        }
        s.append("}");
        return s.toString();
    }

    /** An entry apart: a key and a long, which a view's iterator hands out, or goes through with one. */
    public static class BasicEntry<K> implements Object2LongMap.Entry<K> {
        protected K key;
        protected long value;

        public BasicEntry() {}

        public BasicEntry(K key, Long value) {
            this.key = key;
            this.value = value.longValue();
        }

        public BasicEntry(K key, long value) {
            this.key = key;
            this.value = value;
        }

        @Override
        public K getKey() {
            return key;
        }

        @Override
        public long getLongValue() {
            return value;
        }

        @Override
        public long setValue(long value) {
            throw new UnsupportedOperationException();
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean equals(Object o) {
            if (!(o instanceof java.util.Map.Entry<?, ?> e)) return false;
            if (o instanceof Object2LongMap.Entry) return java.util.Objects.equals(key, e.getKey()) && value == ((Object2LongMap.Entry<K>) o).getLongValue();
            Object v = e.getValue();
            return v instanceof Long w && java.util.Objects.equals(key, e.getKey()) && value == w.longValue();
        }

        @Override
        public int hashCode() {
            return (key == null ? 0 : key.hashCode()) ^ it.unimi.dsi.fastutil.HashCommon.long2int(value);
        }

        @Override
        public String toString() {
            return key + "->" + value;
        }
    }
}
