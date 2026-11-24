package it.unimi.dsi.fastutil.ints;

import it.unimi.dsi.fastutil.objects.AbstractObjectCollection;
import it.unimi.dsi.fastutil.objects.ObjectCollection;
import it.unimi.dsi.fastutil.objects.ObjectIterator;

/** The stand-in for fastutil's AbstractInt2ObjectMap: a map's views, text, equality and hash from its entries (observed, `standins`). */
public abstract class AbstractInt2ObjectMap<V> extends AbstractInt2ObjectFunction<V> implements Int2ObjectMap<V>, java.io.Serializable {
    protected AbstractInt2ObjectMap() {}

    @Override
    public boolean containsKey(int k) {
        for (Entry<V> e : int2ObjectEntrySet()) if (e.getIntKey() == k) return true;
        return false;
    }

    @Override
    public boolean containsValue(Object v) {
        for (Entry<V> e : int2ObjectEntrySet()) if (java.util.Objects.equals(e.getValue(), v)) return true;
        return false;
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public void putAll(java.util.Map<? extends Integer, ? extends V> m) {
        for (java.util.Map.Entry<? extends Integer, ? extends V> e : m.entrySet()) put(e.getKey(), e.getValue());
    }

    /** Its keys, as its entries give them. */
    @Override
    public IntSet keySet() {
        return new AbstractIntSet() {
            @Override
            public boolean contains(int k) {
                return containsKey(k);
            }

            @Override
            public int size() {
                return AbstractInt2ObjectMap.this.size();
            }

            @Override
            public void clear() {
                AbstractInt2ObjectMap.this.clear();
            }

            @Override
            public IntIterator iterator() {
                java.util.Iterator<Entry<V>> i = int2ObjectEntrySet().iterator();
                return new IntIterator() {
                    @Override
                    public int nextInt() {
                        return i.next().getIntKey();
                    }

                    @Override
                    public boolean hasNext() {
                        return i.hasNext();
                    }

                    @Override
                    public void remove() {
                        i.remove();
                    }
                };
            }
        };
    }

    /** Its values, as its entries give them. */
    @Override
    public ObjectCollection<V> values() {
        return new AbstractObjectCollection<V>() {
            @Override
            public boolean contains(Object k) {
                return containsValue(k);
            }

            @Override
            public int size() {
                return AbstractInt2ObjectMap.this.size();
            }

            @Override
            public void clear() {
                AbstractInt2ObjectMap.this.clear();
            }

            @Override
            public ObjectIterator<V> iterator() {
                java.util.Iterator<Entry<V>> i = int2ObjectEntrySet().iterator();
                return new ObjectIterator<V>() {
                    @Override
                    public V next() {
                        return i.next().getValue();
                    }

                    @Override
                    public boolean hasNext() {
                        return i.hasNext();
                    }

                    @Override
                    public void remove() {
                        i.remove();
                    }
                };
            }
        };
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (Entry<V> e : int2ObjectEntrySet()) h += e.hashCode();
        return h;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof java.util.Map<?, ?> m)) return false;
        if (m.size() != size()) return false;
        return int2ObjectEntrySet().containsAll(m.entrySet());
    }

    @Override
    public String toString() {
        StringBuilder s = new StringBuilder("{");
        boolean first = true;
        for (Entry<V> e : int2ObjectEntrySet()) {
            if (first) first = false;
            else s.append(", ");
            s.append(String.valueOf(e.getIntKey())).append("=>").append(this == e.getValue() ? "(this map)" : String.valueOf(e.getValue()));
        }
        return s.append('}').toString();
    }

    /** The stand-in for AbstractInt2ObjectMap.BasicEntry: an int key and a value. */
    public static class BasicEntry<V> implements Entry<V> {
        protected int key;
        protected V value;

        public BasicEntry() {}

        public BasicEntry(Integer key, V value) {
            this(key.intValue(), value);
        }

        public BasicEntry(int key, V value) {
            this.key = key;
            this.value = value;
        }

        @Override
        public int getIntKey() {
            return key;
        }

        @Override
        public V getValue() {
            return value;
        }

        @Override
        public V setValue(V value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof java.util.Map.Entry<?, ?> e && e.getKey() instanceof Integer c && key == c.intValue() && java.util.Objects.equals(value, e.getValue());
        }

        @Override
        public int hashCode() {
            return key ^ (value == null ? 0 : value.hashCode());
        }

        @Override
        public String toString() {
            return key + "->" + value;
        }
    }
}
