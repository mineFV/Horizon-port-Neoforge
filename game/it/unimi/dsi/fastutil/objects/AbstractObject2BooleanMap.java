package it.unimi.dsi.fastutil.objects;

/**
 * The stand-in for fastutil's AbstractObject2BooleanMap: what it answers from the entries (a key, a value, emptiness)
 * and a map's text (observed, `standins`). Its equality, hash and values aren't modelled.
 */
public abstract class AbstractObject2BooleanMap<K> extends AbstractObject2BooleanFunction<K> implements Object2BooleanMap<K>, java.io.Serializable {
    protected AbstractObject2BooleanMap() {}

    @Override
    public boolean containsKey(Object k) {
        for (Entry<K> e : object2BooleanEntrySet()) if (java.util.Objects.equals(e.getKey(), k)) return true;
        return false;
    }

    @Override
    public boolean containsValue(boolean v) {
        for (Entry<K> e : object2BooleanEntrySet()) if (e.getBooleanValue() == v) return true;
        return false;
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public void putAll(java.util.Map<? extends K, ? extends Boolean> m) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.AbstractObject2BooleanMap.putAll");
    }

    @Override
    public java.util.Collection<Boolean> values() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.AbstractObject2BooleanMap.values");
    }

    @Override
    public boolean equals(Object o) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.AbstractObject2BooleanMap.equals");
    }

    @Override
    public int hashCode() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.AbstractObject2BooleanMap.hashCode");
    }

    @Override
    public String toString() {
        StringBuilder s = new StringBuilder("{");
        boolean first = true;
        for (Entry<K> e : object2BooleanEntrySet()) {
            if (first) first = false;
            else s.append(", ");
            s.append(this == e.getKey() ? "(this map)" : String.valueOf(e.getKey())).append("=>").append(e.getBooleanValue());
        }
        return s.append('}').toString();
    }

    /** An entry apart: a key and a boolean, which a view's iterator hands out, or goes through with one. */
    public static class BasicEntry<K> implements Object2BooleanMap.Entry<K> {
        protected K key;
        protected boolean value;

        public BasicEntry() {}

        public BasicEntry(K key, Boolean value) {
            this.key = key;
            this.value = value.booleanValue();
        }

        public BasicEntry(K key, boolean value) {
            this.key = key;
            this.value = value;
        }

        @Override
        public K getKey() {
            return key;
        }

        @Override
        public boolean getBooleanValue() {
            return value;
        }

        @Override
        public boolean setValue(boolean value) {
            throw new UnsupportedOperationException();
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean equals(Object o) {
            if (!(o instanceof java.util.Map.Entry<?, ?> e)) return false;
            if (o instanceof Object2BooleanMap.Entry) return java.util.Objects.equals(key, e.getKey()) && value == ((Object2BooleanMap.Entry<K>) o).getBooleanValue();
            Object v = e.getValue();
            return v instanceof Boolean w && java.util.Objects.equals(key, e.getKey()) && value == w.booleanValue();
        }

        @Override
        public int hashCode() {
            return (key == null ? 0 : key.hashCode()) ^ (value ? 1231 : 1237);
        }

        @Override
        public String toString() {
            return key + "->" + value;
        }
    }
}
