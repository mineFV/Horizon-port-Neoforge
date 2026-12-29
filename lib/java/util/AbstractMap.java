package java.util;

/**
 * The model of java.util.AbstractMap: skeletal Map built on entrySet(), with SimpleEntry and
 * SimpleImmutableEntry.
 */
public abstract class AbstractMap<K, V> implements Map<K, V> {
    transient Set<K> keySet;
    transient Collection<V> values;

    protected AbstractMap() {}

    @Override
    public int size() {
        return entrySet().size();
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public boolean containsValue(Object value) {
        Iterator<Entry<K, V>> cursor = entrySet().iterator();
        if (value == null) {
            while (cursor.hasNext()) {
                if (cursor.next().getValue() == null) return true;
            }
        } else {
            while (cursor.hasNext()) {
                if (value.equals(cursor.next().getValue())) return true;
            }
        }
        return false;
    }

    @Override
    public boolean containsKey(Object key) {
        Iterator<Entry<K, V>> cursor = entrySet().iterator();
        if (key == null) {
            while (cursor.hasNext()) {
                if (cursor.next().getKey() == null) return true;
            }
        } else {
            while (cursor.hasNext()) {
                if (key.equals(cursor.next().getKey())) return true;
            }
        }
        return false;
    }

    @Override
    public V get(Object key) {
        Iterator<Entry<K, V>> cursor = entrySet().iterator();
        if (key == null) {
            while (cursor.hasNext()) {
                Entry<K, V> e = cursor.next();
                if (e.getKey() == null) return e.getValue();
            }
        } else {
            while (cursor.hasNext()) {
                Entry<K, V> e = cursor.next();
                if (key.equals(e.getKey())) return e.getValue();
            }
        }
        return null;
    }

    @Override
    public V put(K key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(Object key) {
        Iterator<Entry<K, V>> cursor = entrySet().iterator();
        Entry<K, V> found = null;
        if (key == null) {
            while (cursor.hasNext()) {
                Entry<K, V> e = cursor.next();
                if (e.getKey() == null) {
                    found = e;
                    break;
                }
            }
        } else {
            while (cursor.hasNext()) {
                Entry<K, V> e = cursor.next();
                if (key.equals(e.getKey())) {
                    found = e;
                    break;
                }
            }
        }
        if (found == null) return null;
        V old = found.getValue();
        cursor.remove();
        return old;
    }

    @Override
    public void putAll(Map<? extends K, ? extends V> m) {
        for (Entry<? extends K, ? extends V> e : m.entrySet()) {
            put(e.getKey(), e.getValue());
        }
    }

    @Override
    public void clear() {
        entrySet().clear();
    }

    @Override
    public Set<K> keySet() {
        Set<K> ks = keySet;
        if (ks == null) {
            ks = new AbstractSet<K>() {
                @Override
                public Iterator<K> iterator() {
                    Iterator<Entry<K, V>> backing = entrySet().iterator();
                    return new Iterator<K>() {
                        @Override
                        public boolean hasNext() {
                            return backing.hasNext();
                        }

                        @Override
                        public K next() {
                            return backing.next().getKey();
                        }

                        @Override
                        public void remove() {
                            backing.remove();
                        }
                    };
                }

                @Override
                public int size() {
                    return AbstractMap.this.size();
                }

                @Override
                public boolean isEmpty() {
                    return AbstractMap.this.isEmpty();
                }

                @Override
                public void clear() {
                    AbstractMap.this.clear();
                }

                @Override
                public boolean contains(Object k) {
                    return AbstractMap.this.containsKey(k);
                }
            };
            keySet = ks;
        }
        return ks;
    }

    @Override
    public Collection<V> values() {
        Collection<V> vs = values;
        if (vs == null) {
            vs = new AbstractCollection<V>() {
                @Override
                public Iterator<V> iterator() {
                    Iterator<Entry<K, V>> backing = entrySet().iterator();
                    return new Iterator<V>() {
                        @Override
                        public boolean hasNext() {
                            return backing.hasNext();
                        }

                        @Override
                        public V next() {
                            return backing.next().getValue();
                        }

                        @Override
                        public void remove() {
                            backing.remove();
                        }
                    };
                }

                @Override
                public int size() {
                    return AbstractMap.this.size();
                }

                @Override
                public boolean isEmpty() {
                    return AbstractMap.this.isEmpty();
                }

                @Override
                public void clear() {
                    AbstractMap.this.clear();
                }

                @Override
                public boolean contains(Object v) {
                    return AbstractMap.this.containsValue(v);
                }
            };
            values = vs;
        }
        return vs;
    }

    @Override
    public abstract Set<Entry<K, V>> entrySet();

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof Map<?, ?> other) || other.size() != size()) return false;
        try {
            for (Entry<K, V> e : entrySet()) if (!gives(other, e.getKey(), e.getValue())) return false;
            return true;
        } catch (ClassCastException | NullPointerException e) {
            // It takes no such key.
            return false;
        }
    }

    /** Whether a map has that key, for that value. */
    private static boolean gives(Map<?, ?> map, Object key, Object value) {
        Object there = map.get(key);
        return value != null ? value.equals(there) : there == null && map.containsKey(key);
    }

    @Override
    public int hashCode() {
        int total = 0;
        for (Entry<K, V> e : entrySet()) {
            total += e.hashCode();
        }
        return total;
    }

    @Override
    public String toString() {
        StringBuilder all = new StringBuilder("{");
        String apart = "";
        for (Entry<K, V> e : entrySet()) {
            Object key = e.getKey(), value = e.getValue();
            all.append(apart).append(key == this ? "(this Map)" : key).append('=').append(value == this ? "(this Map)" : value);
            apart = ", ";
        }
        return all.append('}').toString();
    }

    @Override
    protected Object clone() throws CloneNotSupportedException {
        AbstractMap<?, ?> copy = (AbstractMap<?, ?>) super.clone();
        copy.keySet = null;
        copy.values = null;
        return copy;
    }

    public static class SimpleEntry<K, V> implements Entry<K, V>, java.io.Serializable {
        private final K key;
        private V value;

        public SimpleEntry(K key, V value) {
            this.key = key;
            this.value = value;
        }

        public SimpleEntry(Entry<? extends K, ? extends V> entry) {
            this.key = entry.getKey();
            this.value = entry.getValue();
        }

        @Override
        public K getKey() {
            return key;
        }

        @Override
        public V getValue() {
            return value;
        }

        @Override
        public V setValue(V value) {
            V previous = this.value;
            this.value = value;
            return previous;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Entry<?, ?> e
                    && Objects.equals(key, e.getKey())
                    && Objects.equals(value, e.getValue());
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(key) ^ Objects.hashCode(value);
        }

        @Override
        public String toString() {
            return String.valueOf(key).concat("=").concat(String.valueOf(value));
        }
    }

    public static class SimpleImmutableEntry<K, V> implements Entry<K, V>, java.io.Serializable {
        private final K key;
        private final V value;

        public SimpleImmutableEntry(K key, V value) {
            this.key = key;
            this.value = value;
        }

        public SimpleImmutableEntry(Entry<? extends K, ? extends V> entry) {
            this.key = entry.getKey();
            this.value = entry.getValue();
        }

        @Override
        public K getKey() {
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
            return o instanceof Entry<?, ?> e
                    && Objects.equals(key, e.getKey())
                    && Objects.equals(value, e.getValue());
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(key) ^ Objects.hashCode(value);
        }

        @Override
        public String toString() {
            return String.valueOf(key).concat("=").concat(String.valueOf(value));
        }
    }
}
